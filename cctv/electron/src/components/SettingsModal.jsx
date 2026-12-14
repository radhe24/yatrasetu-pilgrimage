import React, { useEffect, useState } from "react";
import { Cpu, RefreshCw, Sparkles, Terminal, X, Zap } from "lucide-react";

export default function SettingsModal({
  isOpen,
  settings,
  models,
  openvinoAvailable,
  onClose,
  onSaveSettings,
  onExportOpenVino
}) {
  const [form, setForm] = useState(settings);
  const [exporting, setExporting] = useState(false);
  const [saving, setSaving] = useState(false);
  const [showLogs, setShowLogs] = useState(false);
  const [logs, setLogs] = useState([]);
  const [msg, setMsg] = useState("");

  useEffect(() => {
    if (!isOpen) return;
    setForm(settings);
    setMsg("");
  }, [isOpen, settings]);

  useEffect(() => {
    if (!isOpen || !showLogs || !window.templeAPI?.getBackendLogs) return;
    window.templeAPI.getBackendLogs().then(setLogs);
    const unsub = window.templeAPI.onBackendLog((line) => {
      setLogs((prev) => [...prev.slice(-140), line]);
    });
    return unsub;
  }, [isOpen, showLogs]);

  if (!isOpen) return null;

  const selectedModelMeta = models.find((m) => m.name === form.model_name);
  const ptModels = models.filter((m) => m.kind === "pytorch");

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    setMsg("");
    try {
      await onSaveSettings(form);
      onClose();
    } finally {
      setSaving(false);
    }
  };

  const handleExport = async () => {
    const pt = ptModels[0]?.name || "yolo26n.pt";
    setExporting(true);
    setMsg("");
    try {
      const res = await onExportOpenVino(pt, form.imgsz);
      setForm((f) => ({ ...f, model_name: res.exported.name }));
      setMsg(`Exported ${res.exported.name} (${res.exported.size_mb} MB) and selected it.`);
    } catch (err) {
      setMsg(`Export failed: ${err.message}`);
    } finally {
      setExporting(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/80 backdrop-blur-sm p-4">
      <div className="flex max-h-[92vh] w-full max-w-2xl flex-col overflow-hidden rounded-2xl border border-slate-800 bg-slate-900 shadow-2xl">
        <div className="flex items-center justify-between border-b border-slate-800 px-5 py-3.5">
          <div className="flex items-center gap-2">
            <Cpu className="h-5 w-5 text-amber-400" />
            <div>
              <h2 className="text-base font-semibold text-slate-100">
                CV Performance &amp; Alert Settings
              </h2>
              <p className="text-xs text-slate-400">
                Tune YOLO model, CPU frame stride, input resolution, and capacity thresholds.
              </p>
            </div>
          </div>
          <button
            type="button"
            onClick={onClose}
            className="rounded-lg p-1.5 text-slate-400 hover:bg-slate-800 hover:text-slate-100 transition"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        <form onSubmit={handleSave} className="space-y-5 overflow-y-auto p-5">
          {/* Model Selection & OpenVINO Export */}
          <div className="space-y-3 rounded-xl border border-slate-800 bg-slate-950/70 p-4">
            <div className="flex items-center justify-between">
              <span className="text-xs font-semibold uppercase tracking-wider text-slate-300">
                YOLO Inference Model
              </span>
              <span
                className={`rounded-full px-2 py-0.5 text-[10px] font-semibold ${
                  openvinoAvailable
                    ? "bg-emerald-500/15 text-emerald-300 border border-emerald-500/30"
                    : "bg-slate-800 text-slate-400"
                }`}
              >
                {openvinoAvailable ? "OpenVINO Runtime Ready" : "PyTorch CPU Only"}
              </span>
            </div>

            <div className="flex flex-wrap gap-2">
              <select
                value={form.model_name}
                onChange={(e) => setForm({ ...form, model_name: e.target.value })}
                className="flex-1 min-w-[220px] rounded-xl border border-slate-700 bg-slate-900 px-3 py-2 text-xs text-slate-100 focus:border-amber-500 focus:outline-none"
              >
                {models.map((m) => (
                  <option key={m.name} value={m.name}>
                    {m.name} ({m.kind === "openvino" ? "OpenVINO Fast CPU" : "PyTorch"} •{" "}
                    {m.size_mb} MB)
                  </option>
                ))}
              </select>

              {openvinoAvailable && (
                <button
                  type="button"
                  onClick={handleExport}
                  disabled={exporting}
                  className="inline-flex items-center gap-1.5 rounded-xl border border-amber-500/40 bg-amber-500/15 px-3 py-2 text-xs font-semibold text-amber-300 hover:bg-amber-500/25 disabled:opacity-50 transition"
                >
                  <Zap className="h-3.5 w-3.5" />
                  {exporting ? "Exporting..." : `Export OpenVINO (${form.imgsz}px)`}
                </button>
              )}
            </div>

            {selectedModelMeta?.kind === "openvino" && (
              <p className="text-[11px] text-emerald-300/90 flex items-center gap-1.5">
                <Sparkles className="h-3.5 w-3.5 shrink-0" />
                OpenVINO accelerates CPU inference ~3x vs standard PyTorch for multi-camera laptop execution.
              </p>
            )}
          </div>

          {/* CPU Performance Tuning */}
          <div className="grid gap-4 sm:grid-cols-2">
            <div className="rounded-xl border border-slate-800 bg-slate-950/70 p-3.5">
              <label className="block text-xs font-medium text-slate-300">
                Inference Resolution (imgsz)
              </label>
              <select
                value={form.imgsz}
                onChange={(e) => setForm({ ...form, imgsz: Number(e.target.value) })}
                className="mt-1.5 w-full rounded-lg border border-slate-700 bg-slate-900 px-3 py-1.5 text-xs text-slate-100 focus:border-amber-500 focus:outline-none"
              >
                {[320, 416, 480, 640].map((sz) => (
                  <option key={sz} value={sz}>
                    {sz} × {sz} {sz === 480 ? "(Default Balanced)" : sz === 320 ? "(Fastest CPU)" : ""}
                  </option>
                ))}
              </select>
              <p className="mt-1 text-[11px] text-slate-500">
                Static OpenVINO models use their exported imgsz automatically.
              </p>
            </div>

            <div className="rounded-xl border border-slate-800 bg-slate-950/70 p-3.5">
              <div className="flex justify-between text-xs font-medium text-slate-300">
                <span>Frame Stride (Run YOLO every N frames)</span>
                <span className="font-mono text-amber-300">{form.frame_stride}x</span>
              </div>
              <input
                type="range"
                min={1}
                max={6}
                value={form.frame_stride}
                onChange={(e) => setForm({ ...form, frame_stride: Number(e.target.value) })}
                className="mt-2.5 w-full accent-amber-500"
              />
              <p className="mt-1 text-[11px] text-slate-500">
                Stride 2–3 keeps 2–3 cameras smooth on laptop CPU without video lag.
              </p>
            </div>

            <div className="rounded-xl border border-slate-800 bg-slate-950/70 p-3.5">
              <div className="flex justify-between text-xs font-medium text-slate-300">
                <span>Person Confidence Threshold</span>
                <span className="font-mono text-amber-300">{form.conf}</span>
              </div>
              <input
                type="range"
                min={15}
                max={80}
                step={5}
                value={Math.round(form.conf * 100)}
                onChange={(e) => setForm({ ...form, conf: Number(e.target.value) / 100 })}
                className="mt-2.5 w-full accent-amber-500"
              />
            </div>

            <div className="rounded-xl border border-slate-800 bg-slate-950/70 p-3.5">
              <div className="flex justify-between text-xs font-medium text-slate-300">
                <span>Preview JPEG Quality</span>
                <span className="font-mono text-amber-300">{form.jpeg_quality}%</span>
              </div>
              <input
                type="range"
                min={45}
                max={90}
                step={5}
                value={form.jpeg_quality}
                onChange={(e) => setForm({ ...form, jpeg_quality: Number(e.target.value) })}
                className="mt-2.5 w-full accent-amber-500"
              />
            </div>
          </div>

          {/* Occupancy & Alert Thresholds */}
          <div className="space-y-3 rounded-xl border border-slate-800 bg-slate-950/70 p-4">
            <div className="text-xs font-semibold uppercase tracking-wider text-slate-300">
              Occupancy Formula &amp; Stampede Alert Thresholds
            </div>
            <div className="grid gap-3 sm:grid-cols-3">
              <div>
                <label className="block text-[11px] text-slate-400">Effective Occupancy</label>
                <select
                  value={form.occupancy_mode}
                  onChange={(e) => setForm({ ...form, occupancy_mode: e.target.value })}
                  className="mt-1 w-full rounded-lg border border-slate-700 bg-slate-900 px-2.5 py-1.5 text-xs text-slate-100"
                >
                  <option value="auto">Auto: max(Inside, Present)</option>
                  <option value="calculated">Calculated Inside only</option>
                  <option value="present">Live Present only</option>
                </select>
              </div>
              <div>
                <label className="block text-[11px] text-slate-400">Warning Threshold (%)</label>
                <input
                  type="number"
                  min={10}
                  max={95}
                  value={form.warning_pct}
                  onChange={(e) => setForm({ ...form, warning_pct: Number(e.target.value) })}
                  className="mt-1 w-full rounded-lg border border-slate-700 bg-slate-900 px-2.5 py-1.5 text-xs text-slate-100 font-mono"
                />
              </div>
              <div>
                <label className="block text-[11px] text-slate-400">Critical Threshold (%)</label>
                <input
                  type="number"
                  min={20}
                  max={100}
                  value={form.critical_pct}
                  onChange={(e) => setForm({ ...form, critical_pct: Number(e.target.value) })}
                  className="mt-1 w-full rounded-lg border border-slate-700 bg-slate-900 px-2.5 py-1.5 text-xs text-slate-100 font-mono"
                />
              </div>
            </div>
          </div>

          {/* Diagnostics & Backend Logs */}
          <div className="rounded-xl border border-slate-800 bg-slate-950/70 p-3.5">
            <div className="flex items-center justify-between">
              <button
                type="button"
                onClick={() => setShowLogs((v) => !v)}
                className="inline-flex items-center gap-1.5 text-xs font-medium text-slate-300 hover:text-slate-100"
              >
                <Terminal className="h-3.5 w-3.5 text-slate-400" />
                {showLogs ? "Hide Python CV Engine Logs" : "Show Python CV Engine Logs"}
              </button>
              {window.templeAPI?.restartBackend && (
                <button
                  type="button"
                  onClick={() => window.templeAPI.restartBackend()}
                  className="inline-flex items-center gap-1 rounded-lg border border-slate-700 bg-slate-900 px-2.5 py-1 text-[11px] text-slate-300 hover:bg-slate-800"
                >
                  <RefreshCw className="h-3 w-3" />
                  Restart CV Engine
                </button>
              )}
            </div>
            {showLogs && (
              <pre className="mt-2.5 max-h-40 overflow-y-auto rounded-lg bg-slate-950 p-2.5 font-mono text-[10px] leading-relaxed text-slate-300 border border-slate-800">
                {logs.length ? logs.join("\n") : "No logs captured yet."}
              </pre>
            )}
          </div>

          {msg && (
            <div className="rounded-xl border border-amber-500/40 bg-amber-500/10 px-3 py-2 text-xs text-amber-200">
              {msg}
            </div>
          )}

          <div className="flex justify-end gap-2.5 border-t border-slate-800 pt-3">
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
              className="rounded-xl bg-amber-500 px-5 py-2 text-xs font-semibold text-slate-950 hover:bg-amber-400 transition"
            >
              {saving ? "Applying..." : "Apply Settings"}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
