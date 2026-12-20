import {
  collection,
  deleteDoc,
  doc,
  getDoc,
  onSnapshot,
  orderBy,
  query,
  runTransaction,
  serverTimestamp,
  setDoc,
  updateDoc,
  writeBatch
} from "firebase/firestore";
import { db } from "./config";

let cachedHttpUrl = null;
let preferAdminBridge = null; // null = unknown, true/false once probed or fallback triggered

async function getBackendHttpUrl() {
  if (cachedHttpUrl) return cachedHttpUrl;
  try {
    const cfg = await window.templeAPI?.getBackendConfig?.();
    if (cfg?.httpUrl) {
      cachedHttpUrl = cfg.httpUrl;
      return cachedHttpUrl;
    }
  } catch {
    // ignore
  }
  cachedHttpUrl = "http://127.0.0.1:8765";
  return cachedHttpUrl;
}

async function callAdminBridge(path, method = "POST", body = undefined) {
  const httpUrl = await getBackendHttpUrl();
  let lastErr = null;
  for (let attempt = 0; attempt < 6; attempt++) {
    try {
      const res = await fetch(`${httpUrl}${path}`, {
        method,
        headers: { "Content-Type": "application/json" },
        body: body !== undefined ? JSON.stringify(body) : undefined
      });
      if (!res.ok) {
        let detail = `Server error (${res.status})`;
        try {
          const j = await res.json();
          if (j?.detail) detail = j.detail;
        } catch {
          // ignore
        }
        const err = new Error(detail);
        err.status = res.status;
        throw err;
      }
      return res.json();
    } catch (err) {
      lastErr = err;
      // Retry brief startup window only on network error (no HTTP status)
      if (!err?.status && attempt < 5) {
        await new Promise((r) => setTimeout(r, 600));
        continue;
      }
      throw err;
    }
  }
  throw lastErr;
}

async function shouldUseAdminBridge() {
  if (preferAdminBridge !== null) return preferAdminBridge;
  try {
    const httpUrl = await getBackendHttpUrl();
    const res = await fetch(`${httpUrl}/api/health`);
    if (res.ok) {
      const data = await res.json();
      if (data?.firebase_admin_ready) {
        preferAdminBridge = true;
        return true;
      }
    }
  } catch {
    // ignore
  }
  return false;
}

function isPermissionError(err) {
  const code = String(err?.code || "").toLowerCase();
  const msg = String(err?.message || "").toLowerCase();
  return code.includes("permission-denied") || msg.includes("insufficient permissions");
}

async function runWrite(clientFn, adminPath, adminMethod = "POST", adminBody = undefined) {
  if (await shouldUseAdminBridge()) {
    return callAdminBridge(adminPath, adminMethod, adminBody);
  }
  try {
    return await Promise.race([
      clientFn(),
      new Promise((_, reject) =>
        setTimeout(() => reject(new Error("client-write-timeout")), 4000)
      ),
    ]);
  } catch (err) {
    if (isPermissionError(err) || err?.message === "client-write-timeout") {
      preferAdminBridge = true;
      return callAdminBridge(adminPath, adminMethod, adminBody);
    }
    throw err;
  }
}

export function normalizeTempleDoc(docSnap) {
  const d = docSnap.data() || {};
  const location =
    d.location ||
    [d.city, d.state].filter(Boolean).join(", ") ||
    "India";
  const maxCapacity = Number(d.maxCapacity || d.capacity || 500);
  const code =
    d.code ||
    d.hubStation ||
    docSnap.id.slice(0, 6).toUpperCase();
  return {
    id: docSnap.id,
    name: d.name || docSnap.id,
    code,
    location,
    maxCapacity: Number.isFinite(maxCapacity) && maxCapacity > 0 ? maxCapacity : 500,
    updatedAt: d.updatedAt || null
  };
}

export function normalizeCameraDoc(docSnap) {
  const d = docSnap.data() || {};
  return {
    id: docSnap.id,
    name: d.name || "Camera",
    source: d.source || "0",
    posting: d.posting || "Entry Cam",
    duty: d.duty || "bidirectional",
    enabled: Boolean(d.enabled),
    gateCapacity: Number(d.gateCapacity || d.gate_capacity || 50),
    lineConfig: {
      orientation: d.lineConfig?.orientation || d.line_config?.orientation || "horizontal",
      line_outer: Number(d.lineConfig?.line_outer ?? d.line_config?.line_outer ?? 0.38),
      line_inner: Number(d.lineConfig?.line_inner ?? d.line_config?.line_inner ?? 0.62),
      direction: d.lineConfig?.direction || d.line_config?.direction || "forward"
    },
    roiConfig: {
      enabled: Boolean(d.roiConfig?.enabled ?? d.roi_config?.enabled ?? false),
      x1: Number(d.roiConfig?.x1 ?? d.roi_config?.x1 ?? 0.1),
      y1: Number(d.roiConfig?.y1 ?? d.roi_config?.y1 ?? 0.1),
      x2: Number(d.roiConfig?.x2 ?? d.roi_config?.x2 ?? 0.9),
      y2: Number(d.roiConfig?.y2 ?? d.roi_config?.y2 ?? 0.9)
    }
  };
}

export function subscribeTemples(onData, onError) {
  const q = query(collection(db, "temples"));
  return onSnapshot(
    q,
    (snap) => {
      const list = snap.docs.map(normalizeTempleDoc).sort((a, b) => a.name.localeCompare(b.name));
      onData(list);
    },
    (err) => onError?.(err)
  );
}

export async function createTempleWithStarters({ id, name, code, location, maxCapacity }) {
  const slug =
    (id || name)
      .toLowerCase()
      .replace(/[^a-z0-9]+/g, "_")
      .replace(/^_+|_+$/g, "") || `temple_${Date.now()}`;

  const templeRef = doc(db, "temples", slug);
  const existing = await getDoc(templeRef);
  if (existing.exists()) {
    throw new Error(`Temple ID "${slug}" already exists.`);
  }

  const cap = Math.max(10, Number(maxCapacity) || 500);
  const batch = writeBatch(db);

  batch.set(templeRef, {
    id: slug,
    name: name.trim(),
    code: (code || slug.slice(0, 4)).trim().toUpperCase(),
    location: location.trim() || "Temple Complex",
    maxCapacity: cap,
    capacity: cap,
    updatedAt: serverTimestamp()
  });

  batch.set(doc(db, "temples", slug, "crowd_telemetry", "live_status"), {
    templeId: slug,
    totalEntries: 0,
    totalExits: 0,
    currentlyInside: 0,
    livePresent: 0,
    effectiveOccupancy: 0,
    maxCapacity: cap,
    status: "Normal",
    gateSnapshots: [],
    updatedAt: serverTimestamp()
  });

  const starterSlots = [
    {
      id: "slot_morning",
      label: "Morning Suprabhata Darshan",
      startTime: "06:00",
      endTime: "09:00",
      capacity: Math.max(50, Math.round(cap * 0.4)),
      bookedCount: 0,
      checkedInCount: 0,
      status: "Open"
    },
    {
      id: "slot_midday",
      label: "Midday General Darshan",
      startTime: "10:00",
      endTime: "14:00",
      capacity: Math.max(50, Math.round(cap * 0.5)),
      bookedCount: 0,
      checkedInCount: 0,
      status: "Open"
    },
    {
      id: "slot_evening",
      label: "Evening Sandhya Aarti",
      startTime: "17:30",
      endTime: "20:30",
      capacity: Math.max(50, Math.round(cap * 0.4)),
      bookedCount: 0,
      checkedInCount: 0,
      status: "Open"
    }
  ];

  for (const s of starterSlots) {
    batch.set(doc(db, "temples", slug, "time_slots", s.id), {
      ...s,
      updatedAt: serverTimestamp()
    });
  }

  await batch.commit();
  return slug;
}

export async function updateTempleCapacity(templeId, maxCapacity) {
  const cap = Math.max(1, Number(maxCapacity) || 100);
  await runWrite(
    () =>
      setDoc(
        doc(db, "temples", templeId),
        { maxCapacity: cap, capacity: cap, updatedAt: serverTimestamp() },
        { merge: true }
      ),
    `/api/fs/temples/${encodeURIComponent(templeId)}/capacity`,
    "POST",
    { max_capacity: cap }
  );
}

/**
 * Strictly attaches Firestore listeners ONLY for `temples/{templeId}/...`.
 */
export function subscribeTempleScope(templeId, handlers) {
  if (!templeId) return () => {};

  const unsubs = [];

  unsubs.push(
    onSnapshot(
      collection(db, "temples", templeId, "cameras"),
      (snap) => {
        const cameras = snap.docs
          .map(normalizeCameraDoc)
          .sort((a, b) => a.name.localeCompare(b.name));
        handlers.onCameras?.(cameras);
      },
      (err) => handlers.onError?.("cameras", err)
    )
  );

  unsubs.push(
    onSnapshot(
      query(collection(db, "temples", templeId, "time_slots"), orderBy("startTime", "asc")),
      (snap) => {
        const slots = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
        handlers.onSlots?.(slots);
      },
      (err) => handlers.onError?.("time_slots", err)
    )
  );

  unsubs.push(
    onSnapshot(
      collection(db, "temples", templeId, "tickets"),
      (snap) => {
        const tickets = snap.docs
          .map((d) => ({ id: d.id, ...d.data() }))
          .sort((a, b) => (b.createdAtMs || 0) - (a.createdAtMs || 0));
        handlers.onTickets?.(tickets);
      },
      (err) => handlers.onError?.("tickets", err)
    )
  );

  unsubs.push(
    onSnapshot(
      doc(db, "temples", templeId, "crowd_telemetry", "live_status"),
      (snap) => {
        handlers.onLiveStatus?.(snap.exists() ? { id: snap.id, ...snap.data() } : null);
      },
      (err) => handlers.onError?.("live_status", err)
    )
  );

  unsubs.push(
    onSnapshot(
      collection(db, "temples", templeId, "security_alerts"),
      (snap) => {
        const alerts = snap.docs
          .map((d) => ({ id: d.id, ...d.data() }))
          .sort((a, b) => (b.createdAtMs || 0) - (a.createdAtMs || 0));
        handlers.onAlerts?.(alerts);
      },
      (err) => handlers.onError?.("security_alerts", err)
    )
  );

  return () => {
    for (const u of unsubs) {
      try {
        u();
      } catch {
        // ignore cleanup error
      }
    }
  };
}

// =========================================================================
// PER-TEMPLE CAMERAS (temples/{templeId}/cameras/{cameraId})
// =========================================================================

export async function saveTempleCamera(templeId, cameraData, existingId = null) {
  const camId = existingId || `cam_${Date.now().toString(36)}_${Math.random().toString(36).slice(2, 6)}`;
  const payload = {
    name: String(cameraData.name || "Camera").trim(),
    source: String(cameraData.source || "0").trim(),
    posting: String(cameraData.posting || "Entry Cam").trim(),
    duty: cameraData.duty || "bidirectional",
    enabled: Boolean(cameraData.enabled),
    gateCapacity: Math.max(1, Number(cameraData.gateCapacity || 50)),
    lineConfig: {
      orientation: cameraData.lineConfig?.orientation || "horizontal",
      line_outer: Number(cameraData.lineConfig?.line_outer ?? 0.38),
      line_inner: Number(cameraData.lineConfig?.line_inner ?? 0.62),
      direction: cameraData.lineConfig?.direction || "forward"
    },
    roiConfig: {
      enabled: Boolean(cameraData.roiConfig?.enabled),
      x1: Number(cameraData.roiConfig?.x1 ?? 0.1),
      y1: Number(cameraData.roiConfig?.y1 ?? 0.1),
      x2: Number(cameraData.roiConfig?.x2 ?? 0.9),
      y2: Number(cameraData.roiConfig?.y2 ?? 0.9)
    }
  };
  await runWrite(
    () =>
      setDoc(
        doc(db, "temples", templeId, "cameras", camId),
        { ...payload, updatedAt: serverTimestamp() },
        { merge: true }
      ),
    `/api/fs/temples/${encodeURIComponent(templeId)}/cameras`,
    "POST",
    { camera_id: camId, data: payload }
  );
  return camId;
}

export async function toggleTempleCamera(templeId, cameraId, enabled) {
  await runWrite(
    () =>
      updateDoc(doc(db, "temples", templeId, "cameras", cameraId), {
        enabled: Boolean(enabled),
        updatedAt: serverTimestamp()
      }),
    `/api/fs/temples/${encodeURIComponent(templeId)}/cameras/${encodeURIComponent(cameraId)}/toggle`,
    "PATCH",
    { enabled: Boolean(enabled) }
  );
}

export async function deleteTempleCamera(templeId, cameraId) {
  await runWrite(
    () => deleteDoc(doc(db, "temples", templeId, "cameras", cameraId)),
    `/api/fs/temples/${encodeURIComponent(templeId)}/cameras/${encodeURIComponent(cameraId)}`,
    "DELETE"
  );
}

// =========================================================================
// PER-TEMPLE TIME SLOTS & TICKETS
// =========================================================================

export async function saveTimeSlot(templeId, slotData, existingId = null) {
  const slotId = existingId || `slot_${Date.now().toString(36)}`;
  const cap = Math.max(1, Number(slotData.capacity || 100));
  const payload = {
    label: String(slotData.label || "Darshan Slot").trim(),
    startTime: slotData.startTime || "08:00",
    endTime: slotData.endTime || "10:00",
    capacity: cap,
    status: slotData.status || "Open"
  };
  if (!existingId) {
    payload.bookedCount = Number(slotData.bookedCount || 0);
    payload.checkedInCount = Number(slotData.checkedInCount || 0);
  }
  await runWrite(
    () =>
      setDoc(
        doc(db, "temples", templeId, "time_slots", slotId),
        { ...payload, updatedAt: serverTimestamp() },
        { merge: true }
      ),
    `/api/fs/temples/${encodeURIComponent(templeId)}/slots`,
    "POST",
    { slot_id: slotId, data: payload }
  );
  return slotId;
}

export async function seedStarterTimeSlots(templeId, templeCapacity = 500) {
  await runWrite(
    async () => {
      const batch = writeBatch(db);
      const slots = [
        {
          id: "slot_morning",
          label: "Morning Suprabhata Darshan",
          startTime: "06:00",
          endTime: "09:00",
          capacity: Math.max(50, Math.round(templeCapacity * 0.4))
        },
        {
          id: "slot_midday",
          label: "Midday General Darshan",
          startTime: "10:00",
          endTime: "14:00",
          capacity: Math.max(50, Math.round(templeCapacity * 0.5))
        },
        {
          id: "slot_evening",
          label: "Evening Sandhya Aarti",
          startTime: "17:30",
          endTime: "20:30",
          capacity: Math.max(50, Math.round(templeCapacity * 0.4))
        }
      ];
      for (const s of slots) {
        batch.set(
          doc(db, "temples", templeId, "time_slots", s.id),
          {
            ...s,
            bookedCount: 0,
            checkedInCount: 0,
            status: "Open",
            updatedAt: serverTimestamp()
          },
          { merge: true }
        );
      }
      await batch.commit();
    },
    `/api/fs/temples/${encodeURIComponent(templeId)}/slots/seed`,
    "POST",
    { temple_capacity: Number(templeCapacity || 500) }
  );
}

export async function issueTicket(templeId, { pilgrimName, phone, partySize, slotId, slotLabel }) {
  const count = Math.max(1, Number(partySize || 1));
  return runWrite(
    async () => {
      const ticketId = `tkt_${Date.now().toString(36)}_${Math.random().toString(36).slice(2, 5)}`;
      const code = `${templeId.slice(0, 3).toUpperCase()}-${Math.floor(100000 + Math.random() * 899999)}`;
      const slotRef = doc(db, "temples", templeId, "time_slots", slotId);
      const ticketRef = doc(db, "temples", templeId, "tickets", ticketId);

      await runTransaction(db, async (tx) => {
        const slotSnap = await tx.get(slotRef);
        if (!slotSnap.exists()) throw new Error("Selected time slot no longer exists.");
        const slot = slotSnap.data();
        const booked = Number(slot.bookedCount || 0);
        const cap = Number(slot.capacity || 0);
        if (slot.status === "Closed") throw new Error("Selected time slot is closed.");
        if (booked + count > cap) throw new Error(`Slot capacity exceeded (${booked}/${cap} booked).`);

        const nextBooked = booked + count;
        const nextStatus =
          nextBooked >= cap
            ? "Full"
            : nextBooked >= cap * 0.8
            ? "Filling Fast"
            : slot.status === "Full"
            ? "Open"
            : slot.status || "Open";

        tx.update(slotRef, { bookedCount: nextBooked, status: nextStatus, updatedAt: serverTimestamp() });
        tx.set(ticketRef, {
          ticketCode: code,
          pilgrimName: pilgrimName.trim(),
          phone: (phone || "").trim(),
          partySize: count,
          slotId,
          slotLabel: slotLabel || slot.label || slotId,
          status: "Booked",
          createdAtMs: Date.now(),
          createdAt: serverTimestamp(),
          updatedAt: serverTimestamp()
        });
      });

      return { ticketId, ticketCode: code };
    },
    `/api/fs/temples/${encodeURIComponent(templeId)}/tickets`,
    "POST",
    {
      pilgrim_name: pilgrimName.trim(),
      phone: (phone || "").trim(),
      party_size: count,
      slot_id: slotId,
      slot_label: slotLabel || slotId
    }
  );
}

export async function transitionTicketStatus(templeId, ticket, nextStatus) {
  const count = Math.max(1, Number(ticket.partySize || 1));
  await runWrite(
    async () => {
      const ticketRef = doc(db, "temples", templeId, "tickets", ticket.id);
      const slotRef = doc(db, "temples", templeId, "time_slots", ticket.slotId);
      await runTransaction(db, async (tx) => {
        const tSnap = await tx.get(ticketRef);
        const sSnap = await tx.get(slotRef);
        if (!tSnap.exists()) throw new Error("Ticket not found.");

        const currentStatus = tSnap.data().status;
        if (currentStatus === nextStatus) return;

        let deltaCheckedIn = 0;
        if (currentStatus === "Booked" && nextStatus === "Checked-In") deltaCheckedIn = count;
        else if (currentStatus === "Checked-In" && nextStatus === "Exited") deltaCheckedIn = -count;
        else if (currentStatus === "Exited" && nextStatus === "Checked-In") deltaCheckedIn = count;

        tx.update(ticketRef, {
          status: nextStatus,
          checkedInAtMs: nextStatus === "Checked-In" ? Date.now() : tSnap.data().checkedInAtMs || null,
          exitedAtMs: nextStatus === "Exited" ? Date.now() : tSnap.data().exitedAtMs || null,
          updatedAt: serverTimestamp()
        });

        if (sSnap.exists() && deltaCheckedIn !== 0) {
          const currChecked = Number(sSnap.data().checkedInCount || 0);
          tx.update(slotRef, {
            checkedInCount: Math.max(0, currChecked + deltaCheckedIn),
            updatedAt: serverTimestamp()
          });
        }
      });
    },
    `/api/fs/temples/${encodeURIComponent(templeId)}/tickets/${encodeURIComponent(ticket.id)}`,
    "PATCH",
    {
      slot_id: ticket.slotId,
      party_size: count,
      next_status: nextStatus
    }
  );
}

// =========================================================================
// PER-TEMPLE SECURITY ALERTS & LIVE CROWD TELEMETRY
// =========================================================================

export async function dispatchSecurityAlert(
  templeId,
  { severity, location, currentCount, threshold, instruction, source = "manual" }
) {
  const alertId = `alert_${Date.now().toString(36)}_${Math.random().toString(36).slice(2, 5)}`;
  const body = {
    severity: severity === "Critical" ? "Critical" : "Warning",
    location: String(location || "Main Gate").trim(),
    currentCount: Number(currentCount || 0),
    threshold: Number(threshold || 0),
    instruction: String(instruction || "Hold queue and monitor flow.").trim(),
    source
  };
  const res = await runWrite(
    async () => {
      await setDoc(doc(db, "temples", templeId, "security_alerts", alertId), {
        ...body,
        status: "Active",
        createdAtMs: Date.now(),
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      });
      return { alertId };
    },
    `/api/fs/temples/${encodeURIComponent(templeId)}/alerts`,
    "POST",
    { data: body }
  );
  return res?.alertId || alertId;
}

export async function updateSecurityAlertStatus(templeId, alertId, nextStatus, resolutionNote = "") {
  await runWrite(
    () =>
      updateDoc(doc(db, "temples", templeId, "security_alerts", alertId), {
        status: nextStatus,
        resolutionNote,
        updatedAt: serverTimestamp()
      }),
    `/api/fs/temples/${encodeURIComponent(templeId)}/alerts/${encodeURIComponent(alertId)}`,
    "PATCH",
    { next_status: nextStatus, resolution_note: resolutionNote }
  );
}

export async function syncTempleLiveStatus(templeId, telemetryPayload) {
  await runWrite(
    () =>
      setDoc(
        doc(db, "temples", templeId, "crowd_telemetry", "live_status"),
        { ...telemetryPayload, templeId, updatedAt: serverTimestamp() },
        { merge: true }
      ),
    `/api/fs/temples/${encodeURIComponent(templeId)}/live-status`,
    "POST",
    { payload: telemetryPayload }
  );
}

// =========================================================================
// PER-TEMPLE OPERATOR AUTHENTICATION (temples/{templeId}/operator_auth/default)
// =========================================================================

async function sha256Hex(value) {
  const bytes = new TextEncoder().encode(value);
  const digest = await window.crypto.subtle.digest("SHA-256", bytes);
  return Array.from(new Uint8Array(digest))
    .map((b) => b.toString(16).padStart(2, "0"))
    .join("");
}

function generateSaltHex() {
  const arr = new Uint8Array(16);
  window.crypto.getRandomValues(arr);
  return Array.from(arr)
    .map((b) => b.toString(16).padStart(2, "0"))
    .join("");
}

export async function authenticateTempleOperator({ templeId, username, password }) {
  const cleanId = String(templeId || "").trim();
  const cleanUser = String(username || "").trim();
  if (!cleanId || !cleanUser || !password) {
    throw new Error("Temple, operator username, and password are required.");
  }

  return runWrite(
    async () => {
      const templeRef = doc(db, "temples", cleanId);
      const templeSnap = await getDoc(templeRef);
      if (!templeSnap.exists()) {
        throw new Error(`Temple "${cleanId}" not found in Firestore.`);
      }

      const authRef = doc(db, "temples", cleanId, "operator_auth", "default");
      const authSnap = await getDoc(authRef);

      if (authSnap.exists()) {
        const data = authSnap.data();
        const expectedUser = String(data.username || "").trim().toLowerCase();
        const computedHash = await sha256Hex(`${data.salt}:${password}`);
        if (cleanUser.toLowerCase() !== expectedUser || computedHash !== data.passwordHash) {
          throw new Error("Invalid operator username or password for this temple.");
        }
        return {
          temple: normalizeTempleDoc(templeSnap),
          username: data.username,
          role: data.role || "Temple Administrator"
        };
      }

      const defaultPass = `${cleanId}@123`;
      if (cleanUser.toLowerCase() !== "admin" || password !== defaultPass) {
        throw new Error(
          `Invalid credentials. First-time login for seeded temple "${cleanId}" is username "admin" and password "${defaultPass}".`
        );
      }

      const salt = generateSaltHex();
      const passwordHash = await sha256Hex(`${salt}:${password}`);
      await setDoc(authRef, {
        username: "admin",
        salt,
        passwordHash,
        role: "Temple Administrator",
        templeId: cleanId,
        updatedAt: serverTimestamp()
      });

      return {
        temple: normalizeTempleDoc(templeSnap),
        username: "admin",
        role: "Temple Administrator"
      };
    },
    "/api/fs/auth/login",
    "POST",
    { temple_id: cleanId, username: cleanUser, password }
  );
}

export async function createTempleWithCredentials({
  id,
  name,
  code,
  location,
  maxCapacity,
  username,
  password
}) {
  const cleanUser = String(username || "").trim();
  if (!cleanUser || !password || password.length < 4) {
    throw new Error("Operator username and password (min 4 characters) are required.");
  }

  const res = await runWrite(
    async () => {
      const slug = await createTempleWithStarters({ id, name, code, location, maxCapacity });
      const salt = generateSaltHex();
      const passwordHash = await sha256Hex(`${salt}:${password}`);
      await setDoc(doc(db, "temples", slug, "operator_auth", "default"), {
        username: cleanUser,
        salt,
        passwordHash,
        role: "Temple Administrator",
        templeId: slug,
        updatedAt: serverTimestamp()
      });
      return { templeId: slug };
    },
    "/api/fs/auth/register-temple",
    "POST",
    {
      id: id || null,
      name,
      code: code || "",
      location: location || "",
      max_capacity: Number(maxCapacity || 500),
      username: cleanUser,
      password
    }
  );
  return res.templeId;
}

export async function updateTempleCredentials({
  templeId,
  currentPassword,
  newUsername,
  newPassword
}) {
  const cleanUser = String(newUsername || "").trim();
  if (!cleanUser || !newPassword || newPassword.length < 4) {
    throw new Error("New username and password (min 4 characters) are required.");
  }

  const res = await runWrite(
    async () => {
      const authRef = doc(db, "temples", templeId, "operator_auth", "default");
      const authSnap = await getDoc(authRef);
      if (authSnap.exists()) {
        const data = authSnap.data();
        const checkHash = await sha256Hex(`${data.salt}:${currentPassword}`);
        if (checkHash !== data.passwordHash) {
          throw new Error("Current password is incorrect.");
        }
      } else if (currentPassword !== `${templeId}@123`) {
        throw new Error("Current password is incorrect.");
      }

      const salt = generateSaltHex();
      const passwordHash = await sha256Hex(`${salt}:${newPassword}`);
      await setDoc(
        authRef,
        {
          username: cleanUser,
          salt,
          passwordHash,
          role: "Temple Administrator",
          templeId,
          updatedAt: serverTimestamp()
        },
        { merge: true }
      );
      return { username: cleanUser };
    },
    "/api/fs/auth/update-credentials",
    "POST",
    {
      temple_id: templeId,
      current_password: currentPassword,
      new_username: cleanUser,
      new_password: newPassword
    }
  );
  return res.username;
}
