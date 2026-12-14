from __future__ import annotations

import hashlib
import os
import re
import secrets
import time
from pathlib import Path
from typing import Any

ROOT_DIR = Path(__file__).resolve().parent.parent
DEFAULT_KEY_PATH = ROOT_DIR / "serviceAccountKey.json"


def sha256_salted(salt: str, password: str) -> str:
    return hashlib.sha256(f"{salt}:{password}".encode("utf-8")).hexdigest()


def normalize_temple_dict(temple_id: str, d: dict[str, Any]) -> dict[str, Any]:
    location = d.get("location") or ", ".join(
        x for x in (d.get("city"), d.get("state")) if x
    ) or "India"
    raw_cap = d.get("maxCapacity") or d.get("capacity") or 500
    try:
        max_cap = max(1, int(raw_cap))
    except Exception:
        max_cap = 500
    code = str(d.get("code") or d.get("hubStation") or temple_id[:6]).upper()
    return {
        "id": temple_id,
        "name": d.get("name") or temple_id,
        "code": code,
        "location": location,
        "maxCapacity": max_cap,
    }


def slugify_temple_id(name: str, explicit_id: str | None = None) -> str:
    raw = (explicit_id or name).lower().strip()
    slug = re.sub(r"[^a-z0-9]+", "_", raw).strip("_")
    return slug or f"temple_{int(time.time())}"


class FirebaseAdminBridge:
    """Server-side Firestore Admin SDK bridge using local serviceAccountKey.json."""

    def __init__(self, key_path: Path | None = None) -> None:
        self.key_path = key_path or Path(
            os.environ.get("FIREBASE_SERVICE_ACCOUNT", str(DEFAULT_KEY_PATH))
        )
        self._db: Any = None
        self._init_error: str | None = None

    @property
    def available(self) -> bool:
        return self._ensure_client() is not None

    @property
    def init_error(self) -> str | None:
        return self._init_error

    def _ensure_client(self) -> Any:
        if self._db is not None:
            return self._db
        if not self.key_path.exists():
            self._init_error = f"Service account key not found: {self.key_path}"
            return None
        try:
            import firebase_admin
            from firebase_admin import credentials, firestore

            if not firebase_admin._apps:
                cred = credentials.Certificate(str(self.key_path))
                firebase_admin.initialize_app(cred)
            self._db = firestore.client()
            self._init_error = None
            return self._db
        except Exception as exc:
            self._init_error = str(exc)
            return None

    def _require_db(self) -> Any:
        db = self._ensure_client()
        if db is None:
            raise RuntimeError(self._init_error or "Firebase Admin SDK unavailable")
        return db

    def authenticate_temple(self, temple_id: str, username: str, password: str) -> dict[str, Any]:
        db = self._require_db()
        from firebase_admin import firestore as fb_fs

        clean_id = temple_id.strip()
        clean_user = username.strip()
        if not clean_id or not clean_user or not password:
            raise ValueError("Temple, operator username, and password are required.")

        temple_ref = db.collection("temples").document(clean_id)
        temple_snap = temple_ref.get(timeout=8)
        if not temple_snap.exists:
            raise ValueError(f'Temple "{clean_id}" not found in Firestore.')

        auth_ref = temple_ref.collection("operator_auth").document("default")
        auth_snap = auth_ref.get(timeout=8)

        if auth_snap.exists:
            data = auth_snap.to_dict() or {}
            expected_user = str(data.get("username", "")).strip().lower()
            salt = str(data.get("salt", ""))
            expected_hash = str(data.get("passwordHash", ""))
            if clean_user.lower() != expected_user or sha256_salted(salt, password) != expected_hash:
                raise ValueError("Invalid operator username or password for this temple.")
            return {
                "temple": normalize_temple_dict(clean_id, temple_snap.to_dict() or {}),
                "username": data.get("username", clean_user),
                "role": data.get("role", "Temple Administrator"),
            }

        # First-time bootstrap for temples pre-seeded via ingest.py
        default_pass = f"{clean_id}@123"
        if clean_user.lower() != "admin" or password != default_pass:
            raise ValueError(
                f'Invalid credentials. First-time login for seeded temple "{clean_id}" is username "admin" and password "{default_pass}".'
            )

        salt = secrets.token_hex(16)
        password_hash = sha256_salted(salt, password)
        auth_ref.set(
            {
                "username": "admin",
                "salt": salt,
                "passwordHash": password_hash,
                "role": "Temple Administrator",
                "templeId": clean_id,
                "updatedAt": fb_fs.SERVER_TIMESTAMP,
            },
            timeout=8,
        )
        return {
            "temple": normalize_temple_dict(clean_id, temple_snap.to_dict() or {}),
            "username": "admin",
            "role": "Temple Administrator",
        }

    def register_temple(
        self,
        name: str,
        code: str,
        location: str,
        max_capacity: int,
        username: str,
        password: str,
        explicit_id: str | None = None,
    ) -> dict[str, Any]:
        db = self._require_db()
        from firebase_admin import firestore as fb_fs

        clean_user = username.strip()
        if not name.strip() or not clean_user or len(password) < 4:
            raise ValueError("Temple name, operator username, and password (min 4 chars) are required.")

        slug = slugify_temple_id(name, explicit_id)
        temple_ref = db.collection("temples").document(slug)
        if temple_ref.get(timeout=8).exists:
            raise ValueError(f'Temple ID "{slug}" already exists.')

        cap = max(10, int(max_capacity or 500))
        short_code = (code or slug[:4]).strip().upper()
        loc = location.strip() or "Temple Complex"

        batch = db.batch()
        batch.set(
            temple_ref,
            {
                "id": slug,
                "name": name.strip(),
                "code": short_code,
                "location": loc,
                "maxCapacity": cap,
                "capacity": cap,
                "updatedAt": fb_fs.SERVER_TIMESTAMP,
            },
        )
        batch.set(
            temple_ref.collection("crowd_telemetry").document("live_status"),
            {
                "templeId": slug,
                "totalEntries": 0,
                "totalExits": 0,
                "currentlyInside": 0,
                "livePresent": 0,
                "effectiveOccupancy": 0,
                "maxCapacity": cap,
                "status": "Normal",
                "gateSnapshots": [],
                "updatedAt": fb_fs.SERVER_TIMESTAMP,
            },
        )
        starter_slots = [
            ("slot_morning", "Morning Suprabhata Darshan", "06:00", "09:00", max(50, round(cap * 0.4))),
            ("slot_midday", "Midday General Darshan", "10:00", "14:00", max(50, round(cap * 0.5))),
            ("slot_evening", "Evening Sandhya Aarti", "17:30", "20:30", max(50, round(cap * 0.4))),
        ]
        for sid, label, start_t, end_t, scap in starter_slots:
            batch.set(
                temple_ref.collection("time_slots").document(sid),
                {
                    "id": sid,
                    "label": label,
                    "startTime": start_t,
                    "endTime": end_t,
                    "capacity": scap,
                    "bookedCount": 0,
                    "checkedInCount": 0,
                    "status": "Open",
                    "updatedAt": fb_fs.SERVER_TIMESTAMP,
                },
            )

        salt = secrets.token_hex(16)
        batch.set(
            temple_ref.collection("operator_auth").document("default"),
            {
                "username": clean_user,
                "salt": salt,
                "passwordHash": sha256_salted(salt, password),
                "role": "Temple Administrator",
                "templeId": slug,
                "updatedAt": fb_fs.SERVER_TIMESTAMP,
            },
        )
        batch.commit()
        return {"templeId": slug, "username": clean_user}

    def update_credentials(
        self,
        temple_id: str,
        current_password: str,
        new_username: str,
        new_password: str,
    ) -> str:
        db = self._require_db()
        from firebase_admin import firestore as fb_fs

        clean_user = new_username.strip()
        if not clean_user or len(new_password) < 4:
            raise ValueError("New username and password (min 4 chars) are required.")

        auth_ref = (
            db.collection("temples")
            .document(temple_id)
            .collection("operator_auth")
            .document("default")
        )
        snap = auth_ref.get(timeout=8)
        if snap.exists:
            data = snap.to_dict() or {}
            if sha256_salted(str(data.get("salt", "")), current_password) != data.get("passwordHash"):
                raise ValueError("Current password is incorrect.")
        elif current_password != f"{temple_id}@123":
            raise ValueError("Current password is incorrect.")

        salt = secrets.token_hex(16)
        auth_ref.set(
            {
                "username": clean_user,
                "salt": salt,
                "passwordHash": sha256_salted(salt, new_password),
                "role": "Temple Administrator",
                "templeId": temple_id,
                "updatedAt": fb_fs.SERVER_TIMESTAMP,
            },
            merge=True,
        )
        return clean_user

    def update_capacity(self, temple_id: str, max_capacity: int) -> None:
        db = self._require_db()
        from firebase_admin import firestore as fb_fs

        cap = max(1, int(max_capacity))
        db.collection("temples").document(temple_id).set(
            {
                "maxCapacity": cap,
                "capacity": cap,
                "updatedAt": fb_fs.SERVER_TIMESTAMP,
            },
            merge=True,
        )

    def save_camera(self, temple_id: str, camera_id: str | None, data: dict[str, Any]) -> str:
        db = self._require_db()
        from firebase_admin import firestore as fb_fs

        cam_id = camera_id or f"cam_{int(time.time() * 1000):x}_{secrets.token_hex(2)}"
        payload = {
            "name": str(data.get("name", "Camera")).strip(),
            "source": str(data.get("source", "0")).strip(),
            "posting": str(data.get("posting", "Entry Cam")).strip(),
            "duty": data.get("duty", "bidirectional"),
            "enabled": bool(data.get("enabled", False)),
            "gateCapacity": max(1, int(data.get("gateCapacity", 50))),
            "lineConfig": data.get("lineConfig", {}),
            "roiConfig": data.get("roiConfig", {}),
            "updatedAt": fb_fs.SERVER_TIMESTAMP,
        }
        (
            db.collection("temples")
            .document(temple_id)
            .collection("cameras")
            .document(cam_id)
            .set(payload, merge=True)
        )
        return cam_id

    def toggle_camera(self, temple_id: str, camera_id: str, enabled: bool) -> None:
        db = self._require_db()
        from firebase_admin import firestore as fb_fs

        (
            db.collection("temples")
            .document(temple_id)
            .collection("cameras")
            .document(camera_id)
            .update({"enabled": bool(enabled), "updatedAt": fb_fs.SERVER_TIMESTAMP})
        )

    def delete_camera(self, temple_id: str, camera_id: str) -> None:
        db = self._require_db()
        (
            db.collection("temples")
            .document(temple_id)
            .collection("cameras")
            .document(camera_id)
            .delete()
        )

    def save_slot(self, temple_id: str, slot_id: str | None, data: dict[str, Any]) -> str:
        db = self._require_db()
        from firebase_admin import firestore as fb_fs

        sid = slot_id or f"slot_{int(time.time() * 1000):x}"
        payload: dict[str, Any] = {
            "label": str(data.get("label", "Darshan Slot")).strip(),
            "startTime": data.get("startTime", "08:00"),
            "endTime": data.get("endTime", "10:00"),
            "capacity": max(1, int(data.get("capacity", 100))),
            "status": data.get("status", "Open"),
            "updatedAt": fb_fs.SERVER_TIMESTAMP,
        }
        if not slot_id:
            payload["bookedCount"] = int(data.get("bookedCount", 0))
            payload["checkedInCount"] = int(data.get("checkedInCount", 0))
        (
            db.collection("temples")
            .document(temple_id)
            .collection("time_slots")
            .document(sid)
            .set(payload, merge=True)
        )
        return sid

    def seed_slots(self, temple_id: str, temple_capacity: int = 500) -> None:
        db = self._require_db()
        from firebase_admin import firestore as fb_fs

        cap = max(50, int(temple_capacity or 500))
        batch = db.batch()
        slots = [
            ("slot_morning", "Morning Suprabhata Darshan", "06:00", "09:00", max(50, round(cap * 0.4))),
            ("slot_midday", "Midday General Darshan", "10:00", "14:00", max(50, round(cap * 0.5))),
            ("slot_evening", "Evening Sandhya Aarti", "17:30", "20:30", max(50, round(cap * 0.4))),
        ]
        col = db.collection("temples").document(temple_id).collection("time_slots")
        for sid, label, start_t, end_t, scap in slots:
            batch.set(
                col.document(sid),
                {
                    "id": sid,
                    "label": label,
                    "startTime": start_t,
                    "endTime": end_t,
                    "capacity": scap,
                    "bookedCount": 0,
                    "checkedInCount": 0,
                    "status": "Open",
                    "updatedAt": fb_fs.SERVER_TIMESTAMP,
                },
                merge=True,
            )
        batch.commit()

    def issue_ticket(
        self,
        temple_id: str,
        pilgrim_name: str,
        phone: str,
        party_size: int,
        slot_id: str,
        slot_label: str,
    ) -> dict[str, str]:
        db = self._require_db()
        from firebase_admin import firestore as fb_fs

        count = max(1, int(party_size or 1))
        ticket_id = f"tkt_{int(time.time() * 1000):x}_{secrets.token_hex(2)}"
        code = f"{temple_id[:3].upper()}-{100000 + secrets.randbelow(899999)}"
        temple_ref = db.collection("temples").document(temple_id)
        slot_ref = temple_ref.collection("time_slots").document(slot_id)
        ticket_ref = temple_ref.collection("tickets").document(ticket_id)

        transaction = db.transaction()

        @fb_fs.transactional
        def _txn(tx: Any) -> None:
            slot_snap = slot_ref.get(transaction=tx)
            if not slot_snap.exists:
                raise ValueError("Selected time slot no longer exists.")
            slot = slot_snap.to_dict() or {}
            booked = int(slot.get("bookedCount", 0))
            cap = int(slot.get("capacity", 0))
            if slot.get("status") == "Closed":
                raise ValueError("Selected time slot is closed.")
            if booked + count > cap:
                raise ValueError(f"Slot capacity exceeded ({booked}/{cap} booked).")

            next_booked = booked + count
            next_status = (
                "Full"
                if next_booked >= cap
                else "Filling Fast"
                if next_booked >= cap * 0.8
                else "Open"
                if slot.get("status") == "Full"
                else slot.get("status", "Open")
            )
            tx.update(
                slot_ref,
                {
                    "bookedCount": next_booked,
                    "status": next_status,
                    "updatedAt": fb_fs.SERVER_TIMESTAMP,
                },
            )
            tx.set(
                ticket_ref,
                {
                    "ticketCode": code,
                    "pilgrimName": pilgrim_name.strip(),
                    "phone": phone.strip(),
                    "partySize": count,
                    "slotId": slot_id,
                    "slotLabel": slot_label or slot.get("label") or slot_id,
                    "status": "Booked",
                    "createdAtMs": int(time.time() * 1000),
                    "createdAt": fb_fs.SERVER_TIMESTAMP,
                    "updatedAt": fb_fs.SERVER_TIMESTAMP,
                },
            )

        _txn(transaction)
        return {"ticketId": ticket_id, "ticketCode": code}

    def transition_ticket(
        self,
        temple_id: str,
        ticket_id: str,
        slot_id: str,
        party_size: int,
        next_status: str,
    ) -> None:
        db = self._require_db()
        from firebase_admin import firestore as fb_fs

        count = max(1, int(party_size or 1))
        temple_ref = db.collection("temples").document(temple_id)
        ticket_ref = temple_ref.collection("tickets").document(ticket_id)
        slot_ref = temple_ref.collection("time_slots").document(slot_id)
        transaction = db.transaction()

        @fb_fs.transactional
        def _txn(tx: Any) -> None:
            t_snap = ticket_ref.get(transaction=tx)
            s_snap = slot_ref.get(transaction=tx)
            if not t_snap.exists:
                raise ValueError("Ticket not found.")
            t_data = t_snap.to_dict() or {}
            curr = t_data.get("status")
            if curr == next_status:
                return

            delta = 0
            if curr == "Booked" and next_status == "Checked-In":
                delta = count
            elif curr == "Checked-In" and next_status == "Exited":
                delta = -count
            elif curr == "Exited" and next_status == "Checked-In":
                delta = count

            now_ms = int(time.time() * 1000)
            tx.update(
                ticket_ref,
                {
                    "status": next_status,
                    "checkedInAtMs": now_ms if next_status == "Checked-In" else t_data.get("checkedInAtMs"),
                    "exitedAtMs": now_ms if next_status == "Exited" else t_data.get("exitedAtMs"),
                    "updatedAt": fb_fs.SERVER_TIMESTAMP,
                },
            )
            if s_snap.exists and delta != 0:
                curr_checked = int((s_snap.to_dict() or {}).get("checkedInCount", 0))
                tx.update(
                    slot_ref,
                    {
                        "checkedInCount": max(0, curr_checked + delta),
                        "updatedAt": fb_fs.SERVER_TIMESTAMP,
                    },
                )

        _txn(transaction)

    def dispatch_alert(self, temple_id: str, data: dict[str, Any]) -> str:
        db = self._require_db()
        from firebase_admin import firestore as fb_fs

        alert_id = f"alert_{int(time.time() * 1000):x}_{secrets.token_hex(2)}"
        sev = "Critical" if data.get("severity") == "Critical" else "Warning"
        (
            db.collection("temples")
            .document(temple_id)
            .collection("security_alerts")
            .document(alert_id)
            .set(
                {
                    "severity": sev,
                    "location": str(data.get("location", "Main Gate")).strip(),
                    "currentCount": int(data.get("currentCount", 0)),
                    "threshold": int(data.get("threshold", 0)),
                    "instruction": str(data.get("instruction", "Monitor flow")).strip(),
                    "source": data.get("source", "manual"),
                    "status": "Active",
                    "createdAtMs": int(time.time() * 1000),
                    "createdAt": fb_fs.SERVER_TIMESTAMP,
                    "updatedAt": fb_fs.SERVER_TIMESTAMP,
                }
            )
        )
        return alert_id

    def update_alert_status(
        self,
        temple_id: str,
        alert_id: str,
        next_status: str,
        resolution_note: str = "",
    ) -> None:
        db = self._require_db()
        from firebase_admin import firestore as fb_fs

        (
            db.collection("temples")
            .document(temple_id)
            .collection("security_alerts")
            .document(alert_id)
            .update(
                {
                    "status": next_status,
                    "resolutionNote": resolution_note,
                    "updatedAt": fb_fs.SERVER_TIMESTAMP,
                }
            )
        )

    def sync_live_status(self, temple_id: str, payload: dict[str, Any]) -> None:
        db = self._require_db()
        from firebase_admin import firestore as fb_fs

        data = {**payload, "templeId": temple_id, "updatedAt": fb_fs.SERVER_TIMESTAMP}
        (
            db.collection("temples")
            .document(temple_id)
            .collection("crowd_telemetry")
            .document("live_status")
            .set(data, merge=True)
        )
