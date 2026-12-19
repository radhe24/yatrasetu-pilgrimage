import React, { useEffect, useState } from "react";
import { ArrowLeftRight, FolderSearch, X } from "lucide-react";
import { DEFAULT_CAMERA_FORM, DUTY_OPTIONS, POSTING_PRESETS } from "../utils/constants";
import LineCalibrationCanvas from "./LineCalibrationCanvas";

export default function CameraFormModal({
  isOpen,
  initialCamera,
  httpUrl,
  onClose,
  onSave
}) {
  const [form, setForm] = useState(DEFAULT_CAMERA_FORM);
  const [snapshotUrl, setSnapshotUrl] = useState(null);
  const [loadingSnap, setLoadingSnap] = useState(false);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    if (!isOpen) return;
    setError("");
    if (initialCamera) {
      setForm({
        name: initialCamera.config.name,
        source: initialCamera.config.source,
        posting: initialCamera.config.posting,
        duty: initialCamera.config.duty,
        enabled: initialCamera.config.enabled,
        line_config: { ...initialCamera.config.line_config },
        roi_config: { ...initialCamera.config.roi_config }
      });
      fetchExistingSnapshot(initialCamera.config.id);
    } else {
      setForm({
        ...DEFAULT_CAMERA_FORM,
        line_config: { ...(DEFAULT_CAMERA_FORM.line_config || DEFAULT_CAMERA_FORM.lineConfig) },
        roi_config: { ...(DEFAULT_CAMERA_FORM.roi_config || DEFAULT_CAMERA_FORM.roiConfig) }
      });
      setSnapshotUrl(null);
    }
    return () => {
      if (snapshotUrl) URL.revokeObjectURL(snapshotUrl);
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [isOpen, initialCamera]);

  const fetchExistingSnapshot = async (camId) => {
    setLoadingSnap(true);
    try {
      const res = await fetch(`${httpUrl}/api/cameras/${camId}/snapshot`);
      if (res.ok) {
        const blob = await res.blob();
        setSnapshotUrl((prev) => {
          if (prev) URL.revokeObjectURL(prev);
          return URL.createObjectURL(blob);
        });
      }
    } catch {
      // Optional preview
    } finally {
      setLoadingSnap(false);
    }
  };

  const probeSourceSnapshot = async () => {
    if (!form.source.trim()) return;
    setLoadingSnap(true);
    setError("");
    try {
      const res = await fetch(`${httpUrl}/api/cameras/probe-snapshot`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ source: form.source.trim() })
      });
      if (!res.ok) {
        let detail = "Could not capture preview frame from that source. You can still save and configure lines.";
        try {
          const errBody = await res.json();
          if (errBody?.detail) detail = errBody.detail;
        } catch {
          // ignore
        }
        setError(detail);
        return;
      }
      const blob = await res.blob();
      setSnapshotUrl((prev) => {
        if (prev) URL.revokeObjectURL(prev);
        return URL.createObjectURL(blob);
      });
    } catch (err) {
      setError(`Snapshot error: ${err.message}`);
    } finally {
      setLoadingSnap(false);
    }
  };

  const handleBrowseVideo = async () => {
    if (!window.templeAPI?.selectVideoFile) return;
    const picked = await window.templeAPI.selectVideoFile();
    if (picked) {
      setForm((f) => ({ ...f, source: picked }));
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!form.name.trim()) {
      setError("Please enter a Camera Name.");
      return;
    }
    if (!form.source.trim()) {
      setError("Please enter a Stream Source / URL or webcam index.");
      return;
    }
    setSaving(true);
    setError("");
    try {
      await onSave(
        {
          ...form,
          name: form.name.trim(),
          source: form.source.trim(),
          posting: form.posting.trim() || "Custom"
        },
        initialCamera?.config?.id || null
      );
      onClose();
    } catch (err) {
      setError(err.message || "Failed to save camera");
    } finally {
      setSaving(false);
    }
  };

  if (!isOpen) return null;

  const safeLineConfig = form.line_config || DEFAULT_CAMERA_FORM.lineConfig;
  const isLineDuty = form.duty !== "count_present";
  const isHoriz = safeLineConfig.orientation === "horizontal";

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/80 backdrop-blur-sm p-4">
      <div className="flex max-h-[92vh] w-full max-w-4xl flex-col overflow-hidden rounded-2xl border border-slate-800 bg-slate-900 shadow-2xl">
        {/* Modal Header */}
        <div className="flex items-center justify-between border-b border-slate-800 px-5 py-3.5">
          <div>
            <h2 className="text-base font-semibold text-slate-100">
              {initialCamera ? `Edit Camera — ${initialCamera.config.name}` : "Add New Camera Feed"}
            </h2>
            <p className="text-xs text-slate-400">
              Configure stream source, temple posting, counting duty, and threshold calibration.
            </p>
          </div>
          <button
            type="button"
            onClick={onClose}
            className="rounded-lg p-1.5 text-slate-400 hover:bg-slate-800 hover:text-slate-100 transition"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        {/* Form Body */}
        <form onSubmit={handleSubmit} className="grid gap-5 overflow-y-auto p-5 lg:grid-cols-12">
          {/* Left Column: Fields */}
          <div className="space-y-4 lg:col-span-6">
            <div>
              <label className="block text-xs font-medium text-slate-300">Camera Name</label>
              <input
                type="text"
                value={form.name}
                onChange={(e) => setForm({ ...form, name: e.target.value })}
                placeholder="e.g., Outside Gate, Main Hall, South Exit"
                className="mt-1 w-full rounded-xl border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-slate-100 placeholder:text-slate-600 focus:border-amber-500 focus:outline-none"
              />
            </div>

            <div>
              <label className="block text-xs font-medium text-slate-300">
                Stream Source / URL / File / Webcam Index
              </label>
              <div className="mt-1 flex gap-2">
                <input
                  type="text"
                  value={form.source}
                  onChange={(e) => setForm({ ...form, source: e.target.value })}
                  placeholder="http://192.168.1.16:4747/video or rtsp://... or 0"
                  className="flex-1 rounded-xl border border-slate-700 bg-slate-950 px-3 py-2 font-mono text-xs text-slate-100 placeholder:text-slate-600 focus:border-amber-500 focus:outline-none"
                />
                <button
                  type="button"
                  onClick={handleBrowseVideo}
                  className="inline-flex items-center gap-1.5 rounded-xl border border-slate-700 bg-slate-800 px-3 py-2 text-xs font-medium text-slate-200 hover:bg-slate-700 transition shrink-0"
                >
                  <FolderSearch className="h-3.5 w-3.5 text-amber-400" />
                  Browse
                </button>
              </div>
              <div className="mt-1.5 flex flex-wrap gap-1.5">
                {[
                  { label: "Webcam 0", val: "0" },
                  { label: "DroidCam Wi-Fi", val: "http://192.168.1.16:4747/video" },
                  { label: "DroidCam USB (ADB 4747)", val: "http://127.0.0.1:4747/video" },
                  { label: "RTSP Template", val: "rtsp://admin:password@192.168.1.50:554/stream1" }
                ].map((chip) => (
                  <button
                    key={chip.label}
                    type="button"
                    onClick={() => setForm({ ...form, source: chip.val })}
                    className="rounded-md border border-slate-800 bg-slate-950 px-2 py-0.5 text-[11px] text-slate-400 hover:border-slate-700 hover:text-slate-200 transition"
                  >
                    {chip.label}
                  </button>
                ))}
              </div>
            </div>

            <div>
              <label className="block text-xs font-medium text-slate-300">
                Posting / Location
              </label>
              <input
                type="text"
                value={form.posting}
                onChange={(e) => setForm({ ...form, posting: e.target.value })}
                placeholder="Entry Cam, Hall Cam, Exit Cam, Queue Cam..."
                className="mt-1 w-full rounded-xl border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-slate-100 focus:border-amber-500 focus:outline-none"
              />
              <div className="mt-1.5 flex flex-wrap gap-1.5">
                {POSTING_PRESETS.map((preset) => (
                  <button
                    key={preset}
                    type="button"
                    onClick={() => setForm({ ...form, posting: preset })}
                    className={`rounded-md border px-2 py-0.5 text-[11px] transition ${
                      form.posting === preset
                        ? "border-amber-500/50 bg-amber-500/15 text-amber-300"
                        : "border-slate-800 bg-slate-950 text-slate-400 hover:text-slate-200"
                    }`}
                  >
                    {preset}
                  </button>
                ))}
              </div>
            </div>

            <div>
              <label className="block text-xs font-medium text-slate-300">Assigned Duty</label>
              <select
                value={form.duty}
                onChange={(e) => setForm({ ...form, duty: e.target.value })}
                className="mt-1 w-full rounded-xl border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-slate-100 focus:border-amber-500 focus:outline-none"
              >
                {DUTY_OPTIONS.map((opt) => (
                  <option key={opt.value} value={opt.value}>
                    {opt.label}
                  </option>
                ))}
              </select>
              <p className="mt-1 text-[11px] text-slate-400">
                {DUTY_OPTIONS.find((d) => d.value === form.duty)?.description}
              </p>
            </div>

            <label className="flex items-center gap-2.5 rounded-xl border border-slate-800 bg-slate-950/70 px-3 py-2.5 text-xs text-slate-200 cursor-pointer">
              <input
                type="checkbox"
                checked={form.enabled}
                onChange={(e) => setForm({ ...form, enabled: e.target.checked })}
                className="h-4 w-4 rounded border-slate-600 bg-slate-900 accent-amber-500"
              />
              Start stream &amp; inference immediately upon saving
            </label>
          </div>

          {/* Right Column: Calibration Preview & Line / ROI Controls */}
          <div className="space-y-4 lg:col-span-6">
            <LineCalibrationCanvas
              duty={form.duty}
              lineConfig={form.line_config}
              roiConfig={form.roi_config}
              snapshotUrl={snapshotUrl}
              loadingSnapshot={loadingSnap}
              onRefreshSnapshot={probeSourceSnapshot}
              onChangeLineConfig={(lc) => setForm({ ...form, line_config: lc })}
            />

            {isLineDuty ? (
              <div className="space-y-3 rounded-xl border border-slate-800 bg-slate-950/70 p-3.5">
                <div className="grid grid-cols-2 gap-3">
                  <div>
                    <label className="block text-[11px] font-medium text-slate-400">
                      Line Orientation
                    </label>
                    <div className="mt-1 grid grid-cols-2 rounded-lg border border-slate-800 bg-slate-900 p-0.5 text-xs">
                      {["horizontal", "vertical"].map((orient) => (
                        <button
                          key={orient}
                          type="button"
                          onClick={() =>
                            setForm({
                              ...form,
                              line_config: { ...form.line_config, orientation: orient }
                            })
                          }
                          className={`rounded-md py-1 capitalize font-medium transition ${
                            form.line_config.orientation === orient
                              ? "bg-amber-500 text-slate-950"
                              : "text-slate-400 hover:text-slate-200"
                          }`}
                        >
                          {orient}
                        </button>
                      ))}
                    </div>
                  </div>

                  <div>
                    <label className="block text-[11px] font-medium text-slate-400">
                      {form.duty === "count_exit" ? "Exit Direction" : "Entry Direction"}
                    </label>
                    <button
                      type="button"
                      onClick={() =>
                        setForm({
                          ...form,
                          line_config: {
                            ...form.line_config,
                            direction:
                              form.line_config.direction === "forward" ? "reverse" : "forward"
                          }
                        })
                      }
                      className="mt-1 flex w-full items-center justify-center gap-1.5 rounded-lg border border-slate-700 bg-slate-900 px-2.5 py-1.5 text-xs font-medium text-emerald-300 hover:bg-slate-800 transition"
                    >
                      <ArrowLeftRight className="h-3.5 w-3.5" />
                      {isHoriz
                        ? form.line_config.direction === "forward"
                          ? "Top → Bottom"
                          : "Bottom → Top"
                        : form.line_config.direction === "forward"
                        ? "Left → Right"
                        : "Right → Left"}
                    </button>
                  </div>
                </div>

                <div className="grid grid-cols-2 gap-3">
                  <div>
                    <div className="flex justify-between text-[11px] text-cyan-300">
                      <span>Line 1 (L1)</span>
                      <span className="font-mono">{Math.round(form.line_config.line_outer * 100)}%</span>
                    </div>
                    <input
                      type="range"
                      min={5}
                      max={95}
                      value={Math.round(form.line_config.line_outer * 100)}
                      onChange={(e) =>
                        setForm({
                          ...form,
                          line_config: {
                            ...form.line_config,
                            line_outer: Number(e.target.value) / 100
                          }
                        })
                      }
                      className="mt-1 w-full accent-cyan-400"
                    />
                  </div>
                  <div>
                    <div className="flex justify-between text-[11px] text-amber-300">
                      <span>Line 2 (L2)</span>
                      <span className="font-mono">{Math.round(form.line_config.line_inner * 100)}%</span>
                    </div>
                    <input
                      type="range"
                      min={5}
                      max={95}
                      value={Math.round(form.line_config.line_inner * 100)}
                      onChange={(e) =>
                        setForm({
                          ...form,
                          line_config: {
                            ...form.line_config,
                            line_inner: Number(e.target.value) / 100
                          }
                        })
                      }
                      className="mt-1 w-full accent-amber-400"
                    />
                  </div>
                </div>
                <p className="text-[11px] text-slate-500">
                  Tip: Keep a 15–25% gap between L1 &amp; L2 so visitors lingering near the doorway do not double-count.
                </p>
              </div>
            ) : (
              <div className="space-y-3 rounded-xl border border-slate-800 bg-slate-950/70 p-3.5">
                <label className="flex items-center justify-between text-xs font-medium text-slate-200 cursor-pointer">
                  <span>Restrict Counting to Specific ROI Zone</span>
                  <input
                    type="checkbox"
                    checked={form.roi_config.enabled}
                    onChange={(e) =>
                      setForm({
                        ...form,
                        roi_config: { ...form.roi_config, enabled: e.target.checked }
                      })
                    }
                    className="h-4 w-4 accent-amber-500"
                  />
                </label>

                {form.roi_config.enabled && (
                  <div className="grid grid-cols-2 gap-3 text-[11px] text-slate-300">
                    {[
                      { key: "x1", label: "Left X1" },
                      { key: "x2", label: "Right X2" },
                      { key: "y1", label: "Top Y1" },
                      { key: "y2", label: "Bottom Y2" }
                    ].map((field) => (
                      <div key={field.key}>
                        <div className="flex justify-between">
                          <span>{field.label}</span>
                          <span className="font-mono">
                            {Math.round(form.roi_config[field.key] * 100)}%
                          </span>
                        </div>
                        <input
                          type="range"
                          min={0}
                          max={100}
                          value={Math.round(form.roi_config[field.key] * 100)}
                          onChange={(e) => {
                            const val = Number(e.target.value) / 100;
                            setForm({
                              ...form,
                              roi_config: { ...form.roi_config, [field.key]: val }
                            });
                          }}
                          className="mt-1 w-full accent-amber-400"
                        />
                      </div>
                    ))}
                  </div>
                )}
              </div>
            )}

            {error && (
              <div className="rounded-xl border border-rose-500/40 bg-rose-950/60 px-3 py-2 text-xs text-rose-200">
                {error}
              </div>
            )}
          </div>

          {/* Modal Footer */}
          <div className="lg:col-span-12 flex items-center justify-end gap-2.5 border-t border-slate-800 pt-3">
            <button
              type="button"
              onClick={onClose}
              className="rounded-xl border border-slate-700 bg-slate-800 px-4 py-2 text-xs font-medium text-slate-200 hover:bg-slate-700 transition"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={saving}
              className="rounded-xl bg-amber-500 px-5 py-2 text-xs font-semibold text-slate-950 hover:bg-amber-400 disabled:opacity-60 transition"
            >
              {saving ? "Saving..." : initialCamera ? "Save Changes" : "Add Camera"}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
