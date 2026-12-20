import React, { useEffect, useState } from "react";
import { CustomIcon } from "./AppIcons";
import {
  deleteTempleCamera,
  normalizeCameraDoc,
  saveTempleCamera,
  toggleTempleCamera
} from "../firebase/templeService";
import { collection, onSnapshot } from "firebase/firestore";
import { db } from "../firebase/config";
import { DEFAULT_CAMERA_FORM, DUTY_MAP, DUTY_OPTIONS, POSTING_PRESETS } from "../utils/constants";
import LineCalibrationCanvas from "./LineCalibrationCanvas";

export default function CameraConfigApp({ initialTempleId, initialTempleName }) {
  const [temple, setTemple] = useState({
    templeId: initialTempleId || "",
    templeName: initialTempleName || "Select a Temple"
  });
  const [cameras, setCameras] = useState([]);
  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState(DEFAULT_CAMERA_FORM);
  const [snapshotUrl, setSnapshotUrl] = useState(null);
  const [loadingSnap, setLoadingSnap] = useState(false);
  const [saving, setSaving] = useState(false);
  const [statusMsg, setStatusMsg] = useState("");
  const [errorMsg, setErrorMsg] = useState("");

  const [httpUrl, setHttpUrl] = useState("http://127.0.0.1:8765");
  const [cvSettings, setCvSettings] = useState(null);
  const [models, setModels] = useState([]);
  const [openvinoAvail, setOpenvinoAvail] = useState(false);
  const [exportingOv, setExportingOv] = useState(false);
  const [scannedSources, setScannedSources] = useState([]);
  const [scanningSources, setScanningSources] = useState(false);

  useEffect(() => {
    window.templeAPI?.getBackendConfig?.().then((cfg) => {
      if (cfg?.httpUrl) setHttpUrl(cfg.httpUrl);
    });
    window.templeAPI?.getActiveTemple?.().then((info) => {
      if (info?.templeId) setTemple(info);
    });
    const unsub = window.templeAPI?.onActiveTempleChanged?.((info) => {
      if (info?.templeId) {
        setTemple(info);
        setEditingId(null);
        setForm({
          ...DEFAULT_CAMERA_FORM,
          lineConfig: { ...DEFAULT_CAMERA_FORM.lineConfig },
          roiConfig: { ...DEFAULT_CAMERA_FORM.roiConfig }
        });
        setSnapshotUrl(null);
      }
    });
    return () => unsub?.();
  }, []);

  useEffect(() => {
    fetch(`${httpUrl}/api/state`)
      .then((r) => (r.ok ? r.json() : null))
      .then((data) => {
        if (!data) return;
        setCvSettings(data.settings);
        setModels(data.models || []);
        setOpenvinoAvail(Boolean(data.openvino_available));
      })
      .catch(() => {});
  }, [httpUrl]);

  useEffect(() => {
    if (!temple.templeId) {
      setCameras([]);
      return;
    }
    const unsub = onSnapshot(
      collection(db, "temples", temple.templeId, "cameras"),
      (snap) => {
        const list = snap.docs
          .map(normalizeCameraDoc)
          .sort((a, b) => a.name.localeCompare(b.name));
        setCameras(list);
      },
      (err) => setErrorMsg(`Firestore error: ${err.message}`)
    );
    return () => unsub();
  }, [temple.templeId]);

  const startNewCamera = () => {
    setEditingId(null);
    setForm({
      ...DEFAULT_CAMERA_FORM,
      lineConfig: { ...DEFAULT_CAMERA_FORM.lineConfig },
      roiConfig: { ...DEFAULT_CAMERA_FORM.roiConfig }
    });
    setSnapshotUrl(null);
    setErrorMsg("");
    setStatusMsg("");
  };

  const selectForEdit = async (cam) => {
    setEditingId(cam.id);
    setForm({
      name: cam.name,
      source: cam.source,
      posting: cam.posting,
      duty: cam.duty,
      enabled: cam.enabled,
      gateCapacity: cam.gateCapacity,
      lineConfig: { ...cam.lineConfig },
      roiConfig: { ...cam.roiConfig }
    });
    setErrorMsg("");
    setStatusMsg("");
    try {
      const res = await fetch(`${httpUrl}/api/cameras/${cam.id}/snapshot`);
      if (res.ok) {
        const blob = await res.blob();
        setSnapshotUrl((prev) => {
          if (prev) URL.revokeObjectURL(prev);
          return URL.createObjectURL(blob);
        });
      }
    } catch {
      // ignore
    }
  };

  const handleBrowseVideo = async () => {
    const picked = await window.templeAPI?.selectVideoFile?.();
    if (picked) setForm((f) => ({ ...f, source: picked }));
  };

  const handleGrabPreview = async () => {
    if (!form.source.trim()) return;
    setLoadingSnap(true);
    setErrorMsg("");
    try {
      const res = await fetch(`${httpUrl}/api/cameras/probe-snapshot`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ source: form.source.trim() })
      });
      if (!res.ok) {
        let detail = "Could not grab frame from source. Check URL/index or save directly.";
        try {
          const errBody = await res.json();
          if (errBody?.detail) detail = errBody.detail;
        } catch {
          // ignore non-json error
        }
        setErrorMsg(detail);
        return;
      }
      const blob = await res.blob();
      setSnapshotUrl((prev) => {
        if (prev) URL.revokeObjectURL(prev);
        return URL.createObjectURL(blob);
      });
    } catch (err) {
      setErrorMsg(`Preview error: ${err.message}`);
    } finally {
      setLoadingSnap(false);
    }
  };

  const handleScanCameras = async () => {
    setScanningSources(true);
    setErrorMsg("");
    setStatusMsg("");
    try {
      const res = await fetch(`${httpUrl}/api/cameras/scan-sources`);
      if (!res.ok) throw new Error("Scan failed");
      const data = await res.json();
      const list = data?.sources || [];
      setScannedSources(list);
      if (list.length > 0) {
        setStatusMsg(`Detected ${list.length} active camera source(s). Click any chip below to select it.`);
      } else {
        setErrorMsg(
          "No active local webcams or USB DroidCam (127.0.0.1:4747) detected. For Wi-Fi DroidCam, enter http://<phone-ip>:4747/video."
        );
      }
    } catch (err) {
      setErrorMsg(`Camera scan error: ${err.message}`);
    } finally {
      setScanningSources(false);
    }
  };

  const handleSaveCamera = async (e) => {
    e.preventDefault();
    if (!temple.templeId) {
      setErrorMsg("No active temple selected in main window.");
      return;
    }
    if (!form.name.trim() || !form.source.trim()) {
      setErrorMsg("Camera Name and Stream URL/Source are required.");
      return;
    }
    setSaving(true);
    setErrorMsg("");
    setStatusMsg("");
    try {
      const withTimeout = (promise, ms, label) =>
        Promise.race([
          promise,
          new Promise((_, reject) =>
            setTimeout(() => reject(new Error(`${label} timed out after ${ms / 1000}s`)), ms)
          ),
        ]);

      const savedId = await withTimeout(
        saveTempleCamera(temple.templeId, form, editingId),
        8000,
        "Save camera"
      );
      setEditingId(savedId);
      // Notify main window / Python worker without blocking the Save button if stream is connecting
      Promise.resolve(window.templeAPI?.notifyCamerasUpdated?.(temple.templeId)).catch(() => {});
      setStatusMsg(`Saved "${form.name.trim()}" — stream starting now.`);
    } catch (err) {
      setErrorMsg(err.message || "Failed to save camera to Firestore.");
    } finally {
      setSaving(false);
    }
  };

  const handleToggleCam = async (cam) => {
    try {
      await toggleTempleCamera(temple.templeId, cam.id, !cam.enabled);
      await window.templeAPI?.notifyCamerasUpdated?.(temple.templeId);
    } catch (err) {
      setErrorMsg(err.message);
    }
  };

  const handleDeleteCam = async (cam) => {
    try {
      await deleteTempleCamera(temple.templeId, cam.id);
      if (editingId === cam.id) startNewCamera();
      await window.templeAPI?.notifyCamerasUpdated?.(temple.templeId);
      setStatusMsg(`Deleted "${cam.name}"`);
    } catch (err) {
      setErrorMsg(err.message);
    }
  };

  const handleUpdateCvSetting = async (patch) => {
    try {
      const res = await fetch(`${httpUrl}/api/settings`, {
        method: "PATCH",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(patch)
      });
      if (res.ok) {
        const updated = await res.json();
        setCvSettings(updated);
        setStatusMsg("Updated CV worker parameters.");
      }
    } catch (err) {
      setErrorMsg(`CV settings error: ${err.message}`);
    }
  };

  const handleExportOv = async () => {
    setExportingOv(true);
    try {
      const res = await fetch(`${httpUrl}/api/models/export-openvino`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ pt_model: "yolo26n.pt", imgsz: cvSettings?.imgsz || 480 })
      });
      if (!res.ok) throw new Error("Export failed");
      const data = await res.json();
      setModels(data.models || []);
      await handleUpdateCvSetting({ model_name: data.exported.name });
      setStatusMsg(`Exported and activated ${data.exported.name}`);
    } catch (err) {
      setErrorMsg(err.message);
    } finally {
      setExportingOv(false);
    }
  };

  const isLineDuty = form.duty !== "count_present";
  const isHoriz = form.lineConfig.orientation === "horizontal";

  const dutyIconFor = (duty) =>
    duty === "count_entry"
      ? "entry"
      : duty === "count_exit"
      ? "exit"
      : duty === "count_present"
      ? "hall"
      : "cctv";

  return (
    <div className="min-h-screen bg-[#f5f7fb] text-slate-900 flex flex-col">
      <div className="h-1 w-full bg-gradient-to-r from-blue-700 via-blue-600 to-orange-500" />

      <header className="border-b border-slate-200/80 bg-white px-5 py-3 flex flex-wrap items-center justify-between gap-3">
        <div className="flex items-center gap-3">
          <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-blue-50 border border-blue-100 p-1.5">
            <CustomIcon name="cctv" className="h-7 w-7" />
          </div>
          <div>
            <h1 className="text-sm font-bold text-slate-900">
              Camera Configuration — {temple.templeName}
            </h1>
            <p className="text-[11px] text-slate-500 font-mono">
              temples/{temple.templeId || "..."}/cameras
            </p>
          </div>
        </div>

        <button
          type="button"
          onClick={startNewCamera}
          className="inline-flex items-center gap-1.5 rounded-xl bg-orange-500 px-3.5 py-2 text-xs font-bold text-white hover:bg-orange-600 transition shadow-sm"
        >
          + Add Camera
        </button>
      </header>

      <div className="flex-1 grid lg:grid-cols-12 overflow-hidden">
        <aside className="lg:col-span-4 border-b lg:border-b-0 lg:border-r border-slate-200 bg-[#f5f7fb] flex flex-col overflow-y-auto p-4 space-y-3.5">
          <div className="flex items-center justify-between px-1">
            <span className="text-[11px] font-bold uppercase tracking-wider text-slate-500">
              Channels ({cameras.length})
            </span>
            <span className="rounded-full bg-blue-50 border border-blue-200 px-2.5 py-0.5 font-mono text-[10px] font-bold text-blue-700">
              {temple.templeId}
            </span>
          </div>

          <div className="space-y-2.5">
            {cameras.length === 0 ? (
              <div className="rounded-2xl border border-dashed border-slate-300 bg-white p-5 text-center text-xs text-slate-500">
                No cameras registered for this temple.
              </div>
            ) : (
              cameras.map((cam) => {
                const dutyMeta = DUTY_MAP[cam.duty] || DUTY_MAP.bidirectional;
                const activeEdit = editingId === cam.id;
                return (
                  <div
                    key={cam.id}
                    onClick={() => selectForEdit(cam)}
                    className={`cursor-pointer rounded-2xl border p-3.5 transition bg-white shadow-sm ${
                      activeEdit
                        ? "border-blue-500 ring-2 ring-blue-500/15"
                        : "border-slate-200 hover:border-blue-300"
                    }`}
                  >
                    <div className="flex items-start justify-between gap-2">
                      <div className="flex items-start gap-2.5 min-w-0">
                        <div className="flex h-8 w-8 items-center justify-center rounded-xl bg-slate-50 border border-slate-200 p-1 shrink-0 mt-0.5">
                          <CustomIcon name={dutyIconFor(cam.duty)} className="h-5 w-5" />
                        </div>
                        <div className="min-w-0">
                          <div className="truncate text-sm font-bold text-slate-900">
                            {cam.name}
                          </div>
                          <div className="mt-1 flex flex-wrap items-center gap-1">
                            <span className="rounded-full border border-orange-200 bg-orange-50 px-2 py-0.5 text-[10px] font-bold text-orange-700">
                              {cam.posting}
                            </span>
                            <span
                              className={`rounded-full border px-2 py-0.5 text-[10px] font-bold ${dutyMeta.badgeClass}`}
                            >
                              {dutyMeta.shortLabel}
                            </span>
                            <span className="rounded-full border border-slate-200 bg-slate-50 px-2 py-0.5 font-mono text-[10px] text-slate-600">
                              Cap {cam.gateCapacity}
                            </span>
                          </div>
                          <p className="mt-1 truncate font-mono text-[10px] text-slate-400">
                            {cam.source}
                          </p>
                        </div>
                      </div>

                      <div className="flex items-center gap-1 shrink-0" onClick={(e) => e.stopPropagation()}>
                        <button
                          type="button"
                          onClick={() => handleToggleCam(cam)}
                          title={cam.enabled ? "Disable" : "Enable"}
                          className={`rounded-xl border px-2 py-1 text-[10px] font-bold transition ${
                            cam.enabled
                              ? "border-emerald-200 bg-emerald-50 text-emerald-700"
                              : "border-slate-200 bg-slate-50 text-slate-400"
                          }`}
                        >
                          {cam.enabled ? "ON" : "OFF"}
                        </button>
                        <button
                          type="button"
                          onClick={() => handleDeleteCam(cam)}
                          title="Delete"
                          className="rounded-xl border border-slate-200 bg-white px-2 py-1 text-[11px] font-bold text-slate-400 hover:border-red-300 hover:text-red-600 transition"
                        >
                          ✕
                        </button>
                      </div>
                    </div>
                  </div>
                );
              })
            )}
          </div>

          {cvSettings && (
            <div className="mt-auto rounded-2xl border border-slate-200 bg-white p-4 space-y-3 shadow-sm">
              <div className="flex items-center justify-between text-xs font-bold text-slate-800">
                <span className="flex items-center gap-2">
                  <CustomIcon name="cctv" className="h-4 w-4" />
                  Laptop CPU Tuning
                </span>
                {openvinoAvail && (
                  <button
                    type="button"
                    onClick={handleExportOv}
                    disabled={exportingOv}
                    className="rounded-full border border-orange-200 bg-orange-50 px-2.5 py-0.5 text-[10px] font-bold text-orange-700 hover:bg-orange-100"
                  >
                    {exportingOv ? "Exporting..." : "Export OpenVINO"}
                  </button>
                )}
              </div>

              <select
                value={cvSettings.model_name}
                onChange={(e) => handleUpdateCvSetting({ model_name: e.target.value })}
                className="w-full rounded-xl border border-slate-200 bg-slate-50 px-3 py-2 text-xs text-slate-900 focus:border-blue-500 focus:outline-none"
              >
                {models.map((m) => (
                  <option key={m.name} value={m.name}>
                    {m.name} ({m.kind})
                  </option>
                ))}
              </select>

              <div className="grid grid-cols-3 gap-2 text-[11px]">
                <div>
                  <span className="text-slate-500 font-semibold">imgsz</span>
                  <select
                    value={cvSettings.imgsz}
                    onChange={(e) => handleUpdateCvSetting({ imgsz: Number(e.target.value) })}
                    className="mt-1 w-full rounded-xl border border-slate-200 bg-slate-50 px-2 py-1.5"
                  >
                    {[320, 416, 480, 640].map((v) => (
                      <option key={v} value={v}>
                        {v}
                      </option>
                    ))}
                  </select>
                </div>
                <div>
                  <span className="text-slate-500 font-semibold">Stride</span>
                  <select
                    value={cvSettings.frame_stride}
                    onChange={(e) =>
                      handleUpdateCvSetting({ frame_stride: Number(e.target.value) })
                    }
                    className="mt-1 w-full rounded-xl border border-slate-200 bg-slate-50 px-2 py-1.5"
                  >
                    {[1, 2, 3, 4].map((v) => (
                      <option key={v} value={v}>
                        {v}x
                      </option>
                    ))}
                  </select>
                </div>
                <div>
                  <span className="text-slate-500 font-semibold">View FPS</span>
                  <select
                    value={cvSettings.preview_fps || 18}
                    onChange={(e) =>
                      handleUpdateCvSetting({ preview_fps: Number(e.target.value) })
                    }
                    className="mt-1 w-full rounded-xl border border-slate-200 bg-slate-50 px-2 py-1.5"
                  >
                    {[12, 15, 18, 24].map((v) => (
                      <option key={v} value={v}>
                        {v}
                      </option>
                    ))}
                  </select>
                </div>
              </div>
            </div>
          )}
        </aside>

        <main className="lg:col-span-8 overflow-y-auto p-6 bg-white">
          <form onSubmit={handleSaveCamera} className="space-y-4 max-w-4xl">
            <div className="flex items-center justify-between border-b border-slate-100 pb-3">
              <div className="flex items-center gap-2.5">
                <CustomIcon name={dutyIconFor(form.duty)} className="h-6 w-6" />
                <h2 className="text-base font-bold text-slate-900">
                  {editingId ? `Edit Channel (${editingId})` : "New Camera Channel"}
                </h2>
              </div>
              <label className="flex items-center gap-2 text-xs font-semibold text-slate-700 cursor-pointer">
                <input
                  type="checkbox"
                  checked={form.enabled}
                  onChange={(e) => setForm({ ...form, enabled: e.target.checked })}
                  className="h-4 w-4 rounded accent-blue-600"
                />
                Active on Dashboard
              </label>
            </div>

            <div className="grid gap-4 sm:grid-cols-2">
              <div>
                <label className="block text-xs font-bold text-slate-700">Camera Name</label>
                <input
                  type="text"
                  value={form.name}
                  onChange={(e) => setForm({ ...form, name: e.target.value })}
                  placeholder="Outside Gate, Inside Corridor, Main Hall..."
                  className="mt-1 w-full rounded-xl border border-slate-200 bg-slate-50/70 px-3.5 py-2 text-sm text-slate-900 focus:border-blue-500 focus:bg-white focus:outline-none"
                />
              </div>

              <div>
                <label className="block text-xs font-bold text-slate-700">
                  Gate / Zone Capacity Threshold
                </label>
                <input
                  type="number"
                  min={1}
                  value={form.gateCapacity}
                  onChange={(e) => setForm({ ...form, gateCapacity: Number(e.target.value) })}
                  className="mt-1 w-full rounded-xl border border-slate-200 bg-slate-50/70 px-3.5 py-2 font-mono text-sm text-slate-900 focus:border-blue-500 focus:bg-white focus:outline-none"
                />
              </div>
            </div>

            <div>
              <label className="block text-xs font-bold text-slate-700">
                Stream URL / Source (DroidCam HTTP, RTSP, local .mp4, or webcam index)
              </label>
              <div className="mt-1 flex flex-wrap gap-2">
                <input
                  type="text"
                  value={form.source}
                  onChange={(e) => setForm({ ...form, source: e.target.value })}
                  placeholder="http://192.168.1.16:4747/video or http://127.0.0.1:4747/video or 0"
                  className="flex-1 min-w-[220px] rounded-xl border border-slate-200 bg-slate-50/70 px-3.5 py-2 font-mono text-xs text-slate-900 focus:border-blue-500 focus:bg-white focus:outline-none"
                />
                <button
                  type="button"
                  onClick={handleScanCameras}
                  disabled={scanningSources}
                  className="inline-flex items-center gap-1.5 rounded-xl border border-blue-200 bg-blue-50 px-3 py-2 text-xs font-bold text-blue-700 hover:bg-blue-100 disabled:opacity-60"
                >
                  {scanningSources ? "Scanning..." : "Scan Cameras / DroidCam"}
                </button>
                <button
                  type="button"
                  onClick={handleBrowseVideo}
                  className="inline-flex items-center gap-1.5 rounded-xl border border-slate-200 bg-slate-50 px-3.5 py-2 text-xs font-semibold text-slate-700 hover:bg-slate-100"
                >
                  Browse .mp4
                </button>
              </div>
              <div className="mt-2 flex flex-wrap gap-1.5">
                {[
                  { label: "Webcam 0", val: "0" },
                  { label: "DroidCam Wi-Fi", val: "http://192.168.1.16:4747/video" },
                  { label: "DroidCam USB (ADB 4747)", val: "http://127.0.0.1:4747/video" },
                  { label: "RTSP", val: "rtsp://admin:password@192.168.1.50:554/stream1" }
                ].map((c) => (
                  <button
                    key={c.label}
                    type="button"
                    onClick={() => setForm({ ...form, source: c.val })}
                    className="rounded-full border border-slate-200 bg-slate-50 px-2.5 py-0.5 text-[11px] font-semibold text-slate-600 hover:border-blue-300 hover:text-blue-700"
                  >
                    {c.label}
                  </button>
                ))}
                {scannedSources.map((srcItem) => (
                  <button
                    key={srcItem.source}
                    type="button"
                    onClick={() => setForm({ ...form, source: srcItem.source })}
                    className="rounded-full border border-emerald-300 bg-emerald-50 px-2.5 py-0.5 text-[11px] font-bold text-emerald-700 hover:bg-emerald-100"
                  >
                    {srcItem.label}
                  </button>
                ))}
              </div>
            </div>

            <div className="grid gap-4 sm:grid-cols-2">
              <div>
                <label className="block text-xs font-bold text-slate-700">Posting / Location</label>
                <input
                  type="text"
                  value={form.posting}
                  onChange={(e) => setForm({ ...form, posting: e.target.value })}
                  placeholder="Entry Cam, Hall Cam, Exit Cam..."
                  className="mt-1 w-full rounded-xl border border-slate-200 bg-slate-50/70 px-3.5 py-2 text-sm text-slate-900 focus:border-blue-500 focus:bg-white focus:outline-none"
                />
                <div className="mt-2 flex flex-wrap gap-1.5">
                  {POSTING_PRESETS.map((p) => (
                    <button
                      key={p}
                      type="button"
                      onClick={() => setForm({ ...form, posting: p })}
                      className={`rounded-full border px-2.5 py-0.5 text-[11px] font-semibold transition ${
                        form.posting === p
                          ? "border-orange-300 bg-orange-50 text-orange-700"
                          : "border-slate-200 bg-slate-50 text-slate-600"
                      }`}
                    >
                      {p}
                    </button>
                  ))}
                </div>
              </div>

              <div>
                <label className="block text-xs font-bold text-slate-700">Assigned Duty</label>
                <select
                  value={form.duty}
                  onChange={(e) => setForm({ ...form, duty: e.target.value })}
                  className="mt-1 w-full rounded-xl border border-slate-200 bg-slate-50/70 px-3.5 py-2 text-sm text-slate-900 focus:border-blue-500 focus:bg-white focus:outline-none"
                >
                  {DUTY_OPTIONS.map((opt) => (
                    <option key={opt.value} value={opt.value}>
                      {opt.label}
                    </option>
                  ))}
                </select>
                <p className="mt-1.5 text-[11px] text-slate-500">
                  {DUTY_OPTIONS.find((d) => d.value === form.duty)?.description}
                </p>
              </div>
            </div>

            <div className="grid gap-5 lg:grid-cols-12 rounded-2xl border border-slate-200 bg-slate-50/70 p-4">
              <div className="lg:col-span-7">
                <LineCalibrationCanvas
                  duty={form.duty}
                  lineConfig={form.lineConfig}
                  roiConfig={form.roiConfig}
                  snapshotUrl={snapshotUrl}
                  loadingSnapshot={loadingSnap}
                  onRefreshSnapshot={handleGrabPreview}
                  onChangeLineConfig={(lc) => setForm({ ...form, lineConfig: lc })}
                />
              </div>

              <div className="lg:col-span-5 flex flex-col justify-between space-y-3">
                {isLineDuty ? (
                  <>
                    <div>
                      <label className="block text-[11px] font-bold text-slate-600">
                        Orientation
                      </label>
                      <div className="mt-1 grid grid-cols-2 rounded-xl border border-slate-200 bg-white p-1 text-xs">
                        {["horizontal", "vertical"].map((orient) => (
                          <button
                            key={orient}
                            type="button"
                            onClick={() =>
                              setForm({
                                ...form,
                                lineConfig: { ...form.lineConfig, orientation: orient }
                              })
                            }
                            className={`rounded-lg py-1.5 capitalize font-bold transition ${
                              form.lineConfig.orientation === orient
                                ? "bg-blue-600 text-white shadow-sm"
                                : "text-slate-600"
                            }`}
                          >
                            {orient}
                          </button>
                        ))}
                      </div>
                    </div>

                    <div>
                      <label className="block text-[11px] font-bold text-slate-600">
                        {form.duty === "count_exit" ? "Exit Direction" : "Entry Direction"}
                      </label>
                      <button
                        type="button"
                        onClick={() =>
                          setForm({
                            ...form,
                            lineConfig: {
                              ...form.lineConfig,
                              direction:
                                form.lineConfig.direction === "forward" ? "reverse" : "forward"
                            }
                          })
                        }
                        className="mt-1 flex w-full items-center justify-center gap-1.5 rounded-xl border border-blue-200 bg-white px-3 py-2 text-xs font-bold text-blue-700 hover:bg-blue-50 shadow-sm"
                      >
                        ⇄{" "}
                        {isHoriz
                          ? form.lineConfig.direction === "forward"
                            ? "Top -> Bottom"
                            : "Bottom -> Top"
                          : form.lineConfig.direction === "forward"
                          ? "Left -> Right"
                          : "Right -> Left"}
                      </button>
                    </div>

                    <div>
                      <div className="flex justify-between text-[11px] font-bold text-blue-700">
                        <span>Line 1 (L1)</span>
                        <span className="font-mono">
                          {Math.round(form.lineConfig.line_outer * 100)}%
                        </span>
                      </div>
                      <input
                        type="range"
                        min={5}
                        max={95}
                        value={Math.round(form.lineConfig.line_outer * 100)}
                        onChange={(e) =>
                          setForm({
                            ...form,
                            lineConfig: {
                              ...form.lineConfig,
                              line_outer: Number(e.target.value) / 100
                            }
                          })
                        }
                        className="w-full accent-blue-600"
                      />
                    </div>

                    <div>
                      <div className="flex justify-between text-[11px] font-bold text-orange-600">
                        <span>Line 2 (L2)</span>
                        <span className="font-mono">
                          {Math.round(form.lineConfig.line_inner * 100)}%
                        </span>
                      </div>
                      <input
                        type="range"
                        min={5}
                        max={95}
                        value={Math.round(form.lineConfig.line_inner * 100)}
                        onChange={(e) =>
                          setForm({
                            ...form,
                            lineConfig: {
                              ...form.lineConfig,
                              line_inner: Number(e.target.value) / 100
                            }
                          })
                        }
                        className="w-full accent-orange-500"
                      />
                    </div>
                  </>
                ) : (
                  <div className="space-y-3">
                    <label className="flex items-center justify-between text-xs font-bold text-slate-700 cursor-pointer">
                      <span>Enable ROI Zone</span>
                      <input
                        type="checkbox"
                        checked={form.roiConfig.enabled}
                        onChange={(e) =>
                          setForm({
                            ...form,
                            roiConfig: { ...form.roiConfig, enabled: e.target.checked }
                          })
                        }
                        className="h-4 w-4 rounded accent-orange-500"
                      />
                    </label>
                    {form.roiConfig.enabled &&
                      [
                        { key: "x1", label: "Left X1" },
                        { key: "x2", label: "Right X2" },
                        { key: "y1", label: "Top Y1" },
                        { key: "y2", label: "Bottom Y2" }
                      ].map((f) => (
                        <div key={f.key}>
                          <div className="flex justify-between text-[11px] font-semibold text-slate-600">
                            <span>{f.label}</span>
                            <span className="font-mono">
                              {Math.round(form.roiConfig[f.key] * 100)}%
                            </span>
                          </div>
                          <input
                            type="range"
                            min={0}
                            max={100}
                            value={Math.round(form.roiConfig[f.key] * 100)}
                            onChange={(e) =>
                              setForm({
                                ...form,
                                roiConfig: {
                                  ...form.roiConfig,
                                  [f.key]: Number(e.target.value) / 100
                                }
                              })
                            }
                            className="w-full accent-orange-500"
                          />
                        </div>
                      ))}
                  </div>
                )}
              </div>
            </div>

            {errorMsg && (
              <div className="rounded-xl border border-red-200 bg-red-50 px-3.5 py-2.5 text-xs font-semibold text-red-700">
                {errorMsg}
              </div>
            )}
            {statusMsg && (
              <div className="rounded-xl border border-emerald-200 bg-emerald-50 px-3.5 py-2.5 text-xs font-semibold text-emerald-700">
                {statusMsg}
              </div>
            )}

            <div className="flex justify-end gap-2.5 pt-2">
              {editingId && (
                <button
                  type="button"
                  onClick={startNewCamera}
                  className="rounded-xl border border-slate-200 bg-white px-4 py-2 text-xs font-bold text-slate-700 hover:bg-slate-50"
                >
                  Clear Selection
                </button>
              )}
              <button
                type="submit"
                disabled={saving || !temple.templeId}
                className="inline-flex items-center gap-2 rounded-xl bg-blue-600 px-5 py-2 text-xs font-bold text-white hover:bg-blue-700 disabled:opacity-50 transition shadow-sm"
              >
                <CustomIcon name="cctv" className="h-4 w-4" />
                {saving ? "Saving..." : editingId ? "Update Camera" : "Save Camera"}
              </button>
            </div>
          </form>
        </main>
      </div>
    </div>
  );
}
