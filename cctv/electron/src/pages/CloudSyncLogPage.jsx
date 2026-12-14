import React from "react";
import { Cloud, Cpu, Database, RefreshCw, Terminal } from "lucide-react";

export default function CloudSyncLogPage({
  temple,
  wsConnected,
  firestoreConnected,
  autoCloudSync,
  onToggleAutoSync,
  onForceSyncNow,
  lastSyncTime,
  syncWriteCount,
  lastSyncedPayload,
  cvSettings,
  models,
  openvinoAvailable,
  onUpdateCvSettings,
  eventLogs
}) {
  return (
    <div className="space-y-5">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h2 className="text-base font-bold text-slate-900">
            Cloud Sync &amp; Telemetry Diagnostics — {temple.name}
          </h2>
          <p className="text-xs font-mono text-slate-500">
            temples/{temple.id}/crowd_telemetry/live_status
          </p>
        </div>

        <div className="flex items-center gap-2.5">
          <label className="flex items-center gap-2 rounded-xl border border-slate-200 bg-white px-3.5 py-2 text-xs font-semibold text-slate-700 cursor-pointer shadow-sm">
            <input
              type="checkbox"
              checked={autoCloudSync}
              onChange={(e) => onToggleAutoSync(e.target.checked)}
              className="h-4 w-4 rounded accent-blue-600"
            />
            Throttled Sync (1.5s)
          </label>
          <button
            type="button"
            onClick={onForceSyncNow}
            className="inline-flex items-center gap-1.5 rounded-xl bg-blue-600 px-4 py-2 text-xs font-bold text-white hover:bg-blue-700 shadow-sm transition"
          >
            <RefreshCw className="h-3.5 w-3.5" />
            Sync Now
          </button>
        </div>
      </div>

      {/* Status Cards */}
      <div className="grid gap-3.5 sm:grid-cols-2 xl:grid-cols-4">
        <div className="rounded-2xl border border-slate-200/90 bg-white p-4 shadow-[0_2px_10px_rgba(15,23,42,0.03)]">
          <div className="flex items-center justify-between text-xs font-semibold text-slate-500">
            <span>Cloud Firestore</span>
            <Database className="h-4 w-4 text-orange-500" />
          </div>
          <div className="mt-1.5 text-lg font-bold text-emerald-600">
            {firestoreConnected ? "Connected" : "Initializing..."}
          </div>
          <div className="text-[11px] font-mono text-slate-400">piligrimage-b1e49</div>
        </div>

        <div className="rounded-2xl border border-slate-200/90 bg-white p-4 shadow-[0_2px_10px_rgba(15,23,42,0.03)]">
          <div className="flex items-center justify-between text-xs font-semibold text-slate-500">
            <span>Python CV Worker</span>
            <Cpu className="h-4 w-4 text-blue-600" />
          </div>
          <div className={`mt-1.5 text-lg font-bold ${wsConnected ? "text-blue-600" : "text-red-600"}`}>
            {wsConnected ? "Online" : "Reconnecting"}
          </div>
          <div className="text-[11px] font-mono text-slate-400">
            {cvSettings?.model_name} • {openvinoAvailable ? "OpenVINO" : "PyTorch"}
          </div>
        </div>

        <div className="rounded-2xl border border-slate-200/90 bg-white p-4 shadow-[0_2px_10px_rgba(15,23,42,0.03)]">
          <div className="flex items-center justify-between text-xs font-semibold text-slate-500">
            <span>Active Temple ID</span>
            <Cloud className="h-4 w-4 text-orange-500" />
          </div>
          <div className="mt-1.5 font-mono text-base font-bold text-orange-600 truncate">
            {temple.id}
          </div>
          <div className="text-[11px] text-slate-400 truncate">{temple.name}</div>
        </div>

        <div className="rounded-2xl border border-slate-200/90 bg-white p-4 shadow-[0_2px_10px_rgba(15,23,42,0.03)]">
          <div className="flex items-center justify-between text-xs font-semibold text-slate-500">
            <span>Firestore Writes</span>
            <RefreshCw className="h-4 w-4 text-emerald-600" />
          </div>
          <div className="mt-1.5 text-lg font-bold text-slate-900 tabular-nums">
            {syncWriteCount}
          </div>
          <div className="text-[11px] text-slate-400">
            Last: {lastSyncTime ? new Date(lastSyncTime).toLocaleTimeString() : "Pending"}
          </div>
        </div>
      </div>

      <div className="grid gap-5 lg:grid-cols-12">
        <div className="lg:col-span-5 rounded-2xl border border-slate-200/90 bg-white p-5 space-y-3.5 shadow-[0_2px_10px_rgba(15,23,42,0.03)]">
          <h3 className="text-xs font-bold uppercase tracking-wider text-slate-800 border-b border-slate-100 pb-2.5">
            CV Engine Performance Profile
          </h3>
          {cvSettings && (
            <div className="space-y-3 text-xs">
              <div>
                <label className="text-[11px] font-bold text-slate-600">YOLO Weights / Runtime</label>
                <select
                  value={cvSettings.model_name}
                  onChange={(e) => onUpdateCvSettings({ model_name: e.target.value })}
                  className="mt-1 w-full rounded-xl border border-slate-200 bg-slate-50/70 px-3 py-2 text-xs text-slate-900 focus:border-blue-500 focus:bg-white focus:outline-none"
                >
                  {models.map((m) => (
                    <option key={m.name} value={m.name}>
                      {m.name} ({m.kind} • {m.size_mb} MB)
                    </option>
                  ))}
                </select>
              </div>
              <div className="grid grid-cols-3 gap-2.5">
                <div>
                  <label className="text-[11px] font-bold text-slate-600">imgsz</label>
                  <select
                    value={cvSettings.imgsz}
                    onChange={(e) => onUpdateCvSettings({ imgsz: Number(e.target.value) })}
                    className="mt-1 w-full rounded-xl border border-slate-200 bg-slate-50/70 px-2.5 py-1.5 text-xs"
                  >
                    {[320, 416, 480, 640].map((v) => (
                      <option key={v} value={v}>
                        {v}px
                      </option>
                    ))}
                  </select>
                </div>
                <div>
                  <label className="text-[11px] font-bold text-slate-600">Stride</label>
                  <select
                    value={cvSettings.frame_stride}
                    onChange={(e) => onUpdateCvSettings({ frame_stride: Number(e.target.value) })}
                    className="mt-1 w-full rounded-xl border border-slate-200 bg-slate-50/70 px-2.5 py-1.5 text-xs"
                  >
                    {[1, 2, 3, 4, 5].map((v) => (
                      <option key={v} value={v}>
                        {v}x
                      </option>
                    ))}
                  </select>
                </div>
                <div>
                  <label className="text-[11px] font-bold text-slate-600">Stream FPS</label>
                  <select
                    value={cvSettings.preview_fps || 18}
                    onChange={(e) => onUpdateCvSettings({ preview_fps: Number(e.target.value) })}
                    className="mt-1 w-full rounded-xl border border-slate-200 bg-slate-50/70 px-2.5 py-1.5 text-xs"
                  >
                    {[12, 15, 18, 24].map((v) => (
                      <option key={v} value={v}>
                        {v} FPS
                      </option>
                    ))}
                  </select>
                </div>
              </div>
            </div>
          )}

          <div>
            <div className="text-[11px] font-bold uppercase tracking-wider text-slate-500 mb-1.5">
              Last Synced live_status Payload
            </div>
            <pre className="max-h-56 overflow-auto rounded-xl border border-slate-200 bg-slate-50 p-3 font-mono text-[11px] text-blue-800">
              {lastSyncedPayload
                ? JSON.stringify(lastSyncedPayload, null, 2)
                : "Awaiting first sync..."}
            </pre>
          </div>
        </div>

        <div className="lg:col-span-7 rounded-2xl border border-slate-200/90 bg-white p-5 flex flex-col shadow-[0_2px_10px_rgba(15,23,42,0.03)]">
          <div className="flex items-center gap-2 text-xs font-bold uppercase tracking-wider text-slate-800 border-b border-slate-100 pb-2.5 mb-3">
            <Terminal className="h-4 w-4 text-blue-600" />
            System &amp; Sync Event Log ({eventLogs.length})
          </div>
          <div className="flex-1 max-h-[380px] overflow-y-auto rounded-xl border border-slate-200 bg-slate-50 p-3.5 font-mono text-[11px] space-y-1.5">
            {eventLogs.length === 0 ? (
              <div className="text-slate-400">No events logged yet.</div>
            ) : (
              eventLogs.map((entry, idx) => (
                <div key={idx} className="text-slate-700 leading-relaxed">
                  <span className="text-slate-400">[{entry.time}]</span>{" "}
                  <span className="font-bold text-orange-600">{entry.templeId || "-"}</span>{" "}
                  <span>{entry.message}</span>
                </div>
              ))
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
