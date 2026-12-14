import React, { useCallback, useEffect, useMemo, useRef, useState } from "react";
import {
  Building2,
  Cloud,
  KeyRound,
  LayoutDashboard,
  LogOut,
  ShieldAlert,
  Sliders,
  Ticket
} from "lucide-react";
import {
  authenticateTempleOperator,
  createTempleWithCredentials,
  dispatchSecurityAlert,
  subscribeTemples,
  subscribeTempleScope,
  syncTempleLiveStatus,
  toggleTempleCamera,
  updateTempleCapacity,
  updateTempleCredentials
} from "./firebase/templeService";
import CameraConfigApp from "./components/CameraConfigApp";
import TempleLoginScreen from "./components/TempleLoginScreen";
import ChangeCredentialsModal from "./components/ChangeCredentialsModal";
import DashboardPage from "./pages/DashboardPage";
import SlotsTicketsPage from "./pages/SlotsTicketsPage";
import SecurityAlertsPage from "./pages/SecurityAlertsPage";
import CloudSyncLogPage from "./pages/CloudSyncLogPage";
import { parseBinaryFramePacket } from "./utils/constants";

const FALLBACK_CONFIG = {
  httpUrl: "http://127.0.0.1:8765",
  wsUrl: "ws://127.0.0.1:8765/ws/stream"
};

const SESSION_KEY = "temple_operator_session";

function loadSavedSession() {
  try {
    const raw = sessionStorage.getItem(SESSION_KEY) || localStorage.getItem(SESSION_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw);
    return parsed?.templeId ? parsed : null;
  } catch {
    return null;
  }
}

function MainControlRoom() {
  const [backendConfig, setBackendConfig] = useState(null);
  const [wsConnected, setWsConnected] = useState(false);
  const [firestoreConnected, setFirestoreConnected] = useState(false);

  const [temples, setTemples] = useState([]);
  const [authSession, setAuthSession] = useState(() => loadSavedSession());
  const activeTempleId = authSession?.templeId || "";
  const activeTempleIdRef = useRef(activeTempleId);

  useEffect(() => {
    activeTempleIdRef.current = activeTempleId;
  }, [activeTempleId]);

  const activeTemple = useMemo(
    () => temples.find((t) => t.id === activeTempleId) || null,
    [temples, activeTempleId]
  );

  const [fsCameras, setFsCameras] = useState([]);
  const [slots, setSlots] = useState([]);
  const [tickets, setTickets] = useState([]);
  const [liveStatusDoc, setLiveStatusDoc] = useState(null);
  const [alerts, setAlerts] = useState([]);

  const [cvCameras, setCvCameras] = useState([]);
  const [cvSummary, setCvSummary] = useState(null);
  const [cvSettings, setCvSettings] = useState(null);
  const [models, setModels] = useState([]);
  const [openvinoAvailable, setOpenvinoAvailable] = useState(false);

  const [activePage, setActivePage] = useState("dashboard");
  const [credModalOpen, setCredModalOpen] = useState(false);
  const [autoCloudSync, setAutoCloudSync] = useState(true);
  const [lastSyncTime, setLastSyncTime] = useState(null);
  const [syncWriteCount, setSyncWriteCount] = useState(0);
  const [lastSyncedPayload, setLastSyncedPayload] = useState(null);
  const [eventLogs, setEventLogs] = useState([]);
  const [toast, setToast] = useState(null);

  const frameListenersRef = useRef(new Map());
  const cvSummaryRef = useRef(null);
  const lastSyncedSigRef = useRef("");
  const lastSyncedAtRef = useRef(0);
  const autoAlertCooldownRef = useRef(new Map());

  useEffect(() => {
    cvSummaryRef.current = cvSummary;
  }, [cvSummary]);

  const addLog = useCallback((message, tid = activeTempleIdRef.current) => {
    const entry = {
      time: new Date().toLocaleTimeString(),
      templeId: tid,
      message
    };
    setEventLogs((prev) => [entry, ...prev].slice(0, 120));
  }, []);

  const showToast = useCallback((message) => {
    setToast({ message, id: Date.now() });
  }, []);

  useEffect(() => {
    if (!toast) return;
    const t = setTimeout(() => setToast(null), 3200);
    return () => clearTimeout(t);
  }, [toast]);

  const registerFrameListener = useCallback((cameraId, callback) => {
    frameListenersRef.current.set(cameraId, callback);
    return () => {
      if (frameListenersRef.current.get(cameraId) === callback) {
        frameListenersRef.current.delete(cameraId);
      }
    };
  }, []);

  useEffect(() => {
    let mounted = true;
    (async () => {
      try {
        if (window.templeAPI?.getBackendConfig) {
          const cfg = await window.templeAPI.getBackendConfig();
          if (mounted) setBackendConfig(cfg);
          return;
        }
      } catch {
        // fallback
      }
      if (mounted) setBackendConfig(FALLBACK_CONFIG);
    })();
    return () => {
      mounted = false;
    };
  }, []);

  useEffect(() => {
    const unsub = subscribeTemples(
      (list) => {
        setFirestoreConnected(true);
        setTemples(list);
      },
      (err) => {
        addLog(`Firestore temples subscription error: ${err.message}`, "global");
      }
    );
    return () => unsub();
  }, [addLog]);

  useEffect(() => {
    setFsCameras([]);
    setSlots([]);
    setTickets([]);
    setLiveStatusDoc(null);
    setAlerts([]);
    setCvCameras([]);
    setCvSummary(null);
    lastSyncedSigRef.current = "";
    lastSyncedAtRef.current = 0;

    if (!activeTempleId) {
      window.templeAPI?.setActiveTemple?.({ templeId: "", templeName: "" });
      return undefined;
    }

    addLog(`Authenticated session started -> temples/${activeTempleId}`, activeTempleId);

    const unsubScope = subscribeTempleScope(activeTempleId, {
      onCameras: (cams) => setFsCameras(cams),
      onSlots: (s) => setSlots(s),
      onTickets: (t) => setTickets(t),
      onLiveStatus: (docData) => setLiveStatusDoc(docData),
      onAlerts: (a) => setAlerts(a),
      onError: (col, err) => addLog(`Firestore ${col} error: ${err.message}`, activeTempleId)
    });

    return () => {
      unsubScope();
    };
  }, [activeTempleId, addLog]);

  useEffect(() => {
    if (!activeTempleId) return;
    window.templeAPI?.setActiveTemple?.({
      templeId: activeTempleId,
      templeName: activeTemple?.name || authSession?.templeName || activeTempleId
    });
  }, [activeTempleId, activeTemple?.name, authSession?.templeName]);

  const syncCamerasToPython = useCallback(async () => {
    if (!backendConfig || !activeTempleId) return;
    try {
      const payload = {
        temple_id: activeTempleId,
        temple_name: activeTemple?.name || authSession?.templeName || activeTempleId,
        max_capacity: activeTemple?.maxCapacity || 500,
        cameras: fsCameras.map((c) => ({
          id: c.id,
          name: c.name,
          source: c.source,
          posting: c.posting,
          duty: c.duty,
          enabled: c.enabled,
          gate_capacity: c.gateCapacity || 50,
          line_config: c.lineConfig,
          roi_config: c.roiConfig
        }))
      };
      const res = await fetch(`${backendConfig.httpUrl}/api/temple/sync`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
      });
      if (res.ok) {
        const data = await res.json();
        if (data.temple_id === activeTempleIdRef.current) {
          setCvCameras(data.cameras || []);
          setCvSummary(data.summary || null);
        }
      }
    } catch {
      // Backend still starting
    }
  }, [backendConfig, activeTempleId, activeTemple?.name, activeTemple?.maxCapacity, authSession?.templeName, fsCameras]);

  useEffect(() => {
    syncCamerasToPython();
  }, [syncCamerasToPython]);

  const fetchPythonMeta = useCallback(async (httpUrl) => {
    const res = await fetch(`${httpUrl}/api/state`);
    if (!res.ok) throw new Error("Backend starting");
    const data = await res.json();
    setCvSettings(data.settings);
    setModels(data.models || []);
    setOpenvinoAvailable(Boolean(data.openvino_available));
  }, []);

  useEffect(() => {
    if (!backendConfig) return undefined;
    let cancelled = false;
    let ws = null;
    let timer = null;

    const connect = async () => {
      if (cancelled) return;
      try {
        await fetchPythonMeta(backendConfig.httpUrl);
        if (activeTempleIdRef.current) {
          await syncCamerasToPython();
        }
      } catch {
        if (!cancelled) timer = setTimeout(connect, 1000);
        return;
      }
      if (cancelled) return;

      ws = new WebSocket(backendConfig.wsUrl);
      ws.binaryType = "arraybuffer";

      ws.onopen = () => {
        if (!cancelled) {
          setWsConnected(true);
          if (activeTempleIdRef.current) syncCamerasToPython();
        }
      };

      ws.onmessage = (event) => {
        if (cancelled) return;
        const currentTemple = activeTempleIdRef.current;
        if (!currentTemple) return;

        if (typeof event.data === "string") {
          try {
            const payload = JSON.parse(event.data);
            if (payload.type === "telemetry" && payload.temple_id === currentTemple) {
              setCvSummary(payload.summary);
              setCvCameras(payload.cameras);
              if (payload.settings) setCvSettings(payload.settings);
            }
          } catch {
            // ignore
          }
        } else if (event.data instanceof ArrayBuffer) {
          const parsed = parseBinaryFramePacket(event.data);
          if (
            parsed &&
            parsed.meta?.temple_id === currentTemple &&
            parsed.meta?.camera_id
          ) {
            const cb = frameListenersRef.current.get(parsed.meta.camera_id);
            if (cb) cb(parsed.blob);
          }
        }
      };

      ws.onclose = () => {
        if (!cancelled) {
          setWsConnected(false);
          timer = setTimeout(connect, 1500);
        }
      };

      ws.onerror = () => ws?.close();
    };

    connect();
    return () => {
      cancelled = true;
      if (timer) clearTimeout(timer);
      ws?.close();
    };
  }, [backendConfig, fetchPythonMeta, syncCamerasToPython]);

  const pushLiveStatusToFirestore = useCallback(
    async (force = false) => {
      const tid = activeTempleIdRef.current;
      const sum = cvSummaryRef.current;
      if (!tid || !sum || sum.temple_id !== tid) return;

      const payload = {
        totalEntries: sum.total_entries,
        totalExits: sum.total_exits,
        currentlyInside: sum.calculated_inside,
        livePresent: sum.live_present_count,
        effectiveOccupancy: sum.effective_occupancy,
        maxCapacity: sum.max_capacity,
        occupancyPct: sum.occupancy_pct,
        status: sum.alert_label || "Normal",
        activeCameras: sum.active_cameras,
        gateSnapshots: sum.gate_stats || []
      };

      const sig = JSON.stringify(payload);
      const now = Date.now();
      if (!force && sig === lastSyncedSigRef.current && now - lastSyncedAtRef.current < 15000) {
        return;
      }

      lastSyncedSigRef.current = sig;
      lastSyncedAtRef.current = now;
      try {
        await syncTempleLiveStatus(tid, payload);
        setLastSyncTime(now);
        setSyncWriteCount((c) => c + 1);
        setLastSyncedPayload(payload);
      } catch (err) {
        addLog(`Cloud sync error: ${err.message}`, tid);
      }
    },
    [addLog]
  );

  useEffect(() => {
    if (!autoCloudSync || !activeTempleId) return undefined;
    const interval = setInterval(() => {
      pushLiveStatusToFirestore(false);
    }, 1500);
    return () => clearInterval(interval);
  }, [autoCloudSync, activeTempleId, pushLiveStatusToFirestore]);

  useEffect(() => {
    if (!activeTempleId || !cvSummary?.gate_stats?.length) return;
    const now = Date.now();
    for (const g of cvSummary.gate_stats) {
      if (g.alert_level !== "warning" && g.alert_level !== "critical") continue;
      if (g.gate_load <= 0) continue;

      const sev = g.alert_level === "critical" ? "Critical" : "Warning";
      const coolKey = `${activeTempleId}:${g.posting}:${sev}`;
      const lastFired = autoAlertCooldownRef.current.get(coolKey) || 0;
      const alreadyActive = alerts.some(
        (a) => a.status === "Active" && a.location === g.posting && a.severity === sev
      );

      if (alreadyActive || now - lastFired < 60000) continue;
      autoAlertCooldownRef.current.set(coolKey, now);

      dispatchSecurityAlert(activeTempleId, {
        severity: sev,
        location: g.posting,
        currentCount: g.gate_load,
        threshold: g.gate_capacity,
        instruction:
          sev === "Critical"
            ? `CRITICAL: ${g.posting} at ${g.pct}% capacity (${g.gate_load}/${g.gate_capacity}). Hold incoming flow.`
            : `Warning: ${g.posting} approaching threshold (${g.gate_load}/${g.gate_capacity}).`,
        source: "auto"
      })
        .then(() => addLog(`Auto-alert ${sev}: ${g.posting}`, activeTempleId))
        .catch(() => {});
    }
  }, [activeTempleId, cvSummary, alerts, addLog]);

  const handleSignIn = async ({ templeId, username, password, rememberMe }) => {
    const res = await authenticateTempleOperator({ templeId, username, password });
    const session = {
      templeId: res.temple.id,
      templeName: res.temple.name,
      username: res.username,
      role: res.role
    };
    sessionStorage.setItem(SESSION_KEY, JSON.stringify(session));
    if (rememberMe) {
      localStorage.setItem(SESSION_KEY, JSON.stringify(session));
    } else {
      localStorage.removeItem(SESSION_KEY);
    }
    setActivePage("dashboard");
    setAuthSession(session);
  };

  const handleRegisterTemple = async (form) => {
    const newId = await createTempleWithCredentials(form);
    const session = {
      templeId: newId,
      templeName: form.name,
      username: form.username,
      role: "Temple Administrator"
    };
    sessionStorage.setItem(SESSION_KEY, JSON.stringify(session));
    if (form.rememberMe) {
      localStorage.setItem(SESSION_KEY, JSON.stringify(session));
    }
    setActivePage("dashboard");
    setAuthSession(session);
  };

  const handleSignOut = useCallback(async () => {
    const prevId = activeTempleIdRef.current;
    sessionStorage.removeItem(SESSION_KEY);
    localStorage.removeItem(SESSION_KEY);
    setAuthSession(null);
    setEventLogs([]);
    setSyncWriteCount(0);
    setLastSyncedPayload(null);
    setLastSyncTime(null);
    window.templeAPI?.setActiveTemple?.({ templeId: "", templeName: "" });
    if (backendConfig && prevId) {
      try {
        await fetch(`${backendConfig.httpUrl}/api/temple/logout`, { method: "POST" });
      } catch {
        // ignore
      }
    }
  }, [backendConfig]);

  const handleResetCounters = useCallback(async () => {
    if (!backendConfig || !activeTempleIdRef.current) return;
    await fetch(`${backendConfig.httpUrl}/api/counters/reset`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ temple_id: activeTempleIdRef.current })
    });
    addLog("Reset temple counters to 0");
    showToast("Temple counters reset");
    setTimeout(() => pushLiveStatusToFirestore(true), 250);
  }, [backendConfig, addLog, showToast, pushLiveStatusToFirestore]);

  useEffect(() => {
    const u1 = window.templeAPI?.onMenuSwitchTempleLogout?.(() => handleSignOut());
    const u2 = window.templeAPI?.onMenuResetCounters?.(() => handleResetCounters());
    const u3 = window.templeAPI?.onCamerasUpdated?.((tid) => {
      if (tid === activeTempleIdRef.current) {
        addLog("Camera configuration updated", tid);
      }
    });
    return () => {
      u1?.();
      u2?.();
      u3?.();
    };
  }, [handleSignOut, handleResetCounters, addLog]);

  const handleUpdateCredentials = async (payload) => {
    const updatedUsername = await updateTempleCredentials(payload);
    const updatedSession = { ...authSession, username: updatedUsername };
    setAuthSession(updatedSession);
    sessionStorage.setItem(SESSION_KEY, JSON.stringify(updatedSession));
    if (localStorage.getItem(SESSION_KEY)) {
      localStorage.setItem(SESSION_KEY, JSON.stringify(updatedSession));
    }
    addLog(`Updated operator credentials (${updatedUsername})`);
    showToast("Temple operator credentials updated");
  };

  const handleToggleCameraEnabled = async (camId, enabled) => {
    if (!activeTempleId) return;
    await toggleTempleCamera(activeTempleId, camId, enabled);
    addLog(`${enabled ? "Enabled" : "Paused"} channel ${camId}`);
  };

  const handleUpdateTempleCapacity = async (newCap) => {
    if (!activeTempleId) return;
    await updateTempleCapacity(activeTempleId, newCap);
    addLog(`Updated maxCapacity -> ${newCap}`);
    showToast(`Capacity updated: ${newCap}`);
  };

  const handleUpdateCvSettings = async (patch) => {
    if (!backendConfig) return;
    const res = await fetch(`${backendConfig.httpUrl}/api/settings`, {
      method: "PATCH",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(patch)
    });
    if (res.ok) {
      const updated = await res.json();
      setCvSettings(updated);
      showToast("CV engine settings updated");
    }
  };

  const handleQuickDispatchGateAlert = async (alertPayload) => {
    if (!activeTempleId) return;
    await dispatchSecurityAlert(activeTempleId, { ...alertPayload, source: "manual" });
    addLog(`Alert dispatched -> ${alertPayload.location}`);
    showToast(`Alert dispatched: ${alertPayload.location}`);
  };

  if (!authSession) {
    return (
      <TempleLoginScreen
        temples={temples}
        firestoreConnected={firestoreConnected}
        wsConnected={wsConnected}
        onSignIn={handleSignIn}
        onRegisterTemple={handleRegisterTemple}
      />
    );
  }

  const effectiveTemple = activeTemple || {
    id: authSession.templeId,
    name: authSession.templeName || authSession.templeId,
    code: authSession.templeId.slice(0, 4).toUpperCase(),
    location: "Firestore",
    maxCapacity: 500
  };

  const activeAlertsCount = alerts.filter((a) => a.status === "Active").length;

  const navItems = [
    { id: "dashboard", label: "Live Dashboard", icon: LayoutDashboard },
    {
      id: "slots",
      label: "Slots & Tickets",
      icon: Ticket,
      badge: tickets.filter((t) => t.status === "Checked-In").length || null
    },
    {
      id: "alerts",
      label: "Security Alerts",
      icon: ShieldAlert,
      badge: activeAlertsCount || null,
      alert: activeAlertsCount > 0
    },
    { id: "sync", label: "Cloud Sync & Log", icon: Cloud }
  ];

  return (
    <div className="min-h-screen bg-[#f5f7fb] text-slate-900 flex flex-col">
      {/* Subtle Signature Top Bar */}
      <div className="h-1 w-full bg-gradient-to-r from-blue-700 via-blue-600 to-orange-500" />

      {/* Pleasant Rounded Corporate Header */}
      <header className="sticky top-0 z-30 border-b border-slate-200/90 bg-white/95 backdrop-blur-md px-5 py-2.5">
        <div className="mx-auto flex max-w-[1900px] flex-wrap items-center justify-between gap-3">
          <div className="flex flex-wrap items-center gap-3.5">
            <div className="flex items-center gap-2.5 pr-3.5 border-r border-slate-200">
              <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-blue-50 border border-blue-100 text-blue-700">
                <Building2 className="h-5 w-5" />
              </div>
              <div className="leading-tight">
                <div className="text-xs font-bold tracking-wide text-slate-900 uppercase">
                  YatraSetu VMS
                </div>
                <div className="text-[10px] font-bold text-orange-600 uppercase">
                  Temple Control Console
                </div>
              </div>
            </div>

            <div className="rounded-xl border border-slate-200 bg-slate-50/80 px-3.5 py-1.5">
              <div className="flex items-center gap-2">
                <span className="rounded-full bg-orange-500 px-2 py-0.5 font-mono text-[10px] font-bold text-white">
                  {effectiveTemple.code}
                </span>
                <span className="text-sm font-bold text-slate-900">
                  {effectiveTemple.name}
                </span>
              </div>
              <div className="mt-0.5 text-[10px] text-slate-500 font-mono">
                temples/{effectiveTemple.id} • Operator: {authSession.username}
              </div>
            </div>
          </div>

          <div className="flex flex-wrap items-center gap-2">
            <div className="hidden xl:flex items-center gap-2.5 rounded-full border border-slate-200 bg-slate-50 px-3.5 py-1.5 text-[11px] font-semibold">
              <span className="flex items-center gap-1.5 text-slate-700">
                <span
                  className={`h-2 w-2 rounded-full ${
                    firestoreConnected ? "bg-emerald-500" : "bg-slate-400"
                  }`}
                />
                Firestore: {firestoreConnected ? "Online" : "Connecting"}
              </span>
              <span className="text-slate-300">•</span>
              <span className="flex items-center gap-1.5 text-slate-700">
                <span
                  className={`h-2 w-2 rounded-full ${
                    wsConnected ? "bg-blue-600" : "bg-red-500"
                  }`}
                />
                CV: {wsConnected ? cvSettings?.model_name || "Ready" : "Offline"}
              </span>
            </div>

            <button
              type="button"
              onClick={() =>
                window.templeAPI?.openCameraConfig?.({
                  templeId: effectiveTemple.id,
                  templeName: effectiveTemple.name
                })
              }
              className="inline-flex items-center gap-1.5 rounded-xl bg-blue-600 px-3.5 py-2 text-xs font-bold text-white hover:bg-blue-700 shadow-sm transition"
            >
              <Sliders className="h-3.5 w-3.5" />
              Configure Cameras
            </button>

            <button
              type="button"
              onClick={() => setCredModalOpen(true)}
              className="inline-flex items-center gap-1.5 rounded-xl border border-slate-200 bg-white px-3 py-2 text-xs font-bold text-slate-700 hover:border-blue-300 hover:bg-blue-50/40 hover:text-blue-700 transition"
            >
              <KeyRound className="h-3.5 w-3.5 text-orange-500" />
              Credentials
            </button>

            <button
              type="button"
              onClick={handleSignOut}
              className="inline-flex items-center gap-1.5 rounded-xl border border-slate-200 bg-white px-3 py-2 text-xs font-bold text-slate-700 hover:border-red-300 hover:bg-red-50 hover:text-red-700 transition"
            >
              <LogOut className="h-3.5 w-3.5" />
              Sign Out
            </button>
          </div>
        </div>
      </header>

      <div className="mx-auto flex w-full max-w-[1900px] flex-1 flex-col md:flex-row">
        {/* Pleasant Rounded Navigation Rail */}
        <nav className="border-b md:border-b-0 md:border-r border-slate-200/90 bg-white p-3 md:w-56 flex md:flex-col gap-1.5 overflow-x-auto">
          <div className="hidden md:block px-3 py-1.5 text-[10px] font-bold uppercase tracking-wider text-slate-400">
            Operations Menu
          </div>
          {navItems.map((item) => {
            const Icon = item.icon;
            const active = activePage === item.id;
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => setActivePage(item.id)}
                className={`flex items-center justify-between gap-2 rounded-xl px-3.5 py-2.5 text-xs font-bold transition whitespace-nowrap ${
                  active
                    ? "bg-blue-50 text-blue-700 border border-blue-200/80 shadow-sm"
                    : "text-slate-600 hover:bg-slate-50 hover:text-slate-900 border border-transparent"
                }`}
              >
                <span className="flex items-center gap-2.5">
                  <Icon className={`h-4 w-4 shrink-0 ${active ? "text-blue-600" : "text-slate-400"}`} />
                  {item.label}
                </span>
                {item.badge != null && (
                  <span
                    className={`rounded-full px-2 py-0.5 text-[10px] font-bold tabular-nums ${
                      item.alert
                        ? "bg-red-600 text-white"
                        : "bg-orange-100 text-orange-700"
                    }`}
                  >
                    {item.badge}
                  </span>
                )}
              </button>
            );
          })}

          <div className="hidden md:block mt-auto rounded-2xl border border-blue-100 bg-blue-50/50 p-3.5 text-[10px] text-slate-600 space-y-1 font-mono">
            <div className="font-bold text-blue-900 uppercase">Active Scope</div>
            <div className="text-blue-700 break-all">temples/{effectiveTemple.id}</div>
            <div className="text-slate-400 pt-0.5">Tools -&gt; Configure Cameras</div>
          </div>
        </nav>

        <main className="flex-1 p-5 overflow-y-auto bg-[#f5f7fb]">
          {activePage === "dashboard" ? (
            <DashboardPage
              temple={effectiveTemple}
              summary={cvSummary}
              liveStatusDoc={liveStatusDoc}
              cameras={cvCameras}
              slots={slots}
              tickets={tickets}
              registerFrameListener={registerFrameListener}
              onToggleCameraEnabled={handleToggleCameraEnabled}
              onOpenCameraConfig={() =>
                window.templeAPI?.openCameraConfig?.({
                  templeId: effectiveTemple.id,
                  templeName: effectiveTemple.name
                })
              }
              onResetCounters={handleResetCounters}
              onUpdateTempleCapacity={handleUpdateTempleCapacity}
              onQuickDispatchGateAlert={handleQuickDispatchGateAlert}
            />
          ) : activePage === "slots" ? (
            <SlotsTicketsPage
              temple={effectiveTemple}
              slots={slots}
              tickets={tickets}
              onLogEvent={(m) => addLog(m, effectiveTemple.id)}
            />
          ) : activePage === "alerts" ? (
            <SecurityAlertsPage
              temple={effectiveTemple}
              summary={cvSummary}
              cameras={cvCameras}
              alerts={alerts}
              onLogEvent={(m) => addLog(m, effectiveTemple.id)}
            />
          ) : (
            <CloudSyncLogPage
              temple={effectiveTemple}
              wsConnected={wsConnected}
              firestoreConnected={firestoreConnected}
              autoCloudSync={autoCloudSync}
              onToggleAutoSync={setAutoCloudSync}
              onForceSyncNow={() => pushLiveStatusToFirestore(true)}
              lastSyncTime={lastSyncTime}
              syncWriteCount={syncWriteCount}
              lastSyncedPayload={lastSyncedPayload}
              cvSettings={cvSettings}
              models={models}
              openvinoAvailable={openvinoAvailable}
              onUpdateCvSettings={handleUpdateCvSettings}
              eventLogs={eventLogs}
            />
          )}
        </main>
      </div>

      <ChangeCredentialsModal
        isOpen={credModalOpen}
        templeId={effectiveTemple.id}
        templeName={effectiveTemple.name}
        currentUsername={authSession.username}
        onSave={handleUpdateCredentials}
        onClose={() => setCredModalOpen(false)}
      />

      {toast && (
        <div className="fixed bottom-4 right-4 z-50 rounded-xl border border-blue-200 bg-white px-4 py-2.5 text-xs font-bold text-slate-900 shadow-lg">
          {toast.message}
        </div>
      )}
    </div>
  );
}

export default function App() {
  const params = new URLSearchParams(window.location.search);
  const mode = params.get("mode");
  if (mode === "camera-config") {
    return (
      <CameraConfigApp
        initialTempleId={params.get("templeId") || ""}
        initialTempleName={params.get("templeName") || ""}
      />
    );
  }
  return <MainControlRoom />;
}
