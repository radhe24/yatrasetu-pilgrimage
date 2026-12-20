import React, { useEffect, useRef, useState } from "react";
import { CustomIcon } from "./AppIcons";
import { DUTY_MAP } from "../utils/constants";

export default function CameraCard({
  camera,
  registerFrameListener,
  onToggleEnabled,
  onOpenCameraConfig
}) {
  const { config, status, status_message, last_error, fps, infer_fps, inference_ms, metrics } = camera;
  const canvasRef = useRef(null);
  const decodingRef = useRef(false);
  const [hasFrame, setHasFrame] = useState(false);

  useEffect(() => {
    let active = true;
    const unregister = registerFrameListener(config.id, async (blob) => {
      if (!active || decodingRef.current) return;
      const canvas = canvasRef.current;
      if (!canvas) return;
      decodingRef.current = true;
      try {
        const bitmap = await createImageBitmap(blob);
        if (!active) {
          bitmap.close();
          return;
        }
        if (canvas.width !== bitmap.width || canvas.height !== bitmap.height) {
          canvas.width = bitmap.width;
          canvas.height = bitmap.height;
        }
        const ctx = canvas.getContext("2d");
        ctx.drawImage(bitmap, 0, 0);
        bitmap.close();
        setHasFrame((prev) => (prev ? prev : true));
      } catch {
        // Ignore transient decode abort
      } finally {
        decodingRef.current = false;
      }
    });
    return () => {
      active = false;
      unregister();
    };
  }, [config.id, registerFrameListener]);

  useEffect(() => {
    if (status === "stopped") {
      setHasFrame(false);
      const canvas = canvasRef.current;
      if (canvas) {
        const ctx = canvas.getContext("2d");
        ctx?.clearRect(0, 0, canvas.width, canvas.height);
      }
    }
  }, [status]);

  const dutyInfo = DUTY_MAP[config.duty] || DUTY_MAP.bidirectional;
  const isRunning = status === "live" || status === "connecting" || status === "reconnecting";

  const dutyIconName =
    config.duty === "count_entry"
      ? "entry"
      : config.duty === "count_exit"
      ? "exit"
      : config.duty === "count_present"
      ? "hall"
      : "cctv";

  const isSimulated =
    status === "live" && String(status_message || "").toLowerCase().includes("simulated");

  const statusBadge =
    isSimulated
      ? { text: "SIMULATED LIVE", cls: "border-amber-200 bg-amber-50 text-amber-800", dot: "bg-amber-500" }
      : status === "live"
      ? { text: "LIVE", cls: "border-emerald-200 bg-emerald-50 text-emerald-700", dot: "bg-emerald-500" }
      : status === "reconnecting"
      ? { text: "OFFLINE / RECONNECTING", cls: "border-red-200 bg-red-50 text-red-700", dot: "bg-red-500" }
      : status === "connecting"
      ? { text: "CONNECTING", cls: "border-blue-200 bg-blue-50 text-blue-700", dot: "bg-blue-600" }
      : { text: "STOPPED", cls: "border-slate-200 bg-slate-100 text-slate-600", dot: "bg-slate-400" };

  return (
    <article className="flex flex-col overflow-hidden rounded-2xl border border-slate-200/90 bg-white shadow-[0_2px_12px_rgba(15,23,42,0.04)] transition hover:border-blue-300">
      {/* Header */}
      <div className="flex flex-wrap items-center justify-between gap-2 border-b border-slate-100 bg-white px-4 py-3">
        <div className="flex items-center gap-2.5 min-w-0 flex-1">
          <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-blue-50/70 border border-blue-100 p-1.5 shrink-0">
            <CustomIcon name={dutyIconName} className="h-6 w-6" />
          </div>
          <div className="min-w-0 flex-1">
            <div className="flex flex-wrap items-center gap-1.5">
              <h3 className="truncate text-sm font-bold text-slate-900">{config.name}</h3>
              <span className="rounded-full border border-orange-200 bg-orange-50 px-2.5 py-0.5 text-[10px] font-bold uppercase text-orange-700">
                {config.posting}
              </span>
              <span
                className={`rounded-full border px-2.5 py-0.5 text-[10px] font-bold uppercase ${dutyInfo.badgeClass}`}
              >
                {dutyInfo.shortLabel}
              </span>
            </div>
            <p className="mt-0.5 truncate font-mono text-[11px] text-slate-400" title={config.source}>
              {isSimulated ? `${status_message} • ` : ""}{config.source} • Gate Cap {config.gate_capacity ?? 50}
            </p>
          </div>
        </div>

        <span
          className={`inline-flex items-center gap-1.5 rounded-full border px-2.5 py-1 text-[10px] font-bold tracking-wide ${statusBadge.cls}`}
        >
          <span className={`h-1.5 w-1.5 rounded-full ${statusBadge.dot}`} />
          {statusBadge.text}
        </span>
      </div>

      {/* Video Viewport */}
      <div
        className={`relative aspect-video w-full flex items-center justify-center overflow-hidden ${
          hasFrame ? "bg-slate-950" : "bg-slate-50"
        }`}
      >
        <canvas
          ref={canvasRef}
          className={`h-full w-full object-contain ${hasFrame ? "block" : "hidden"}`}
        />

        {!hasFrame && status === "stopped" && (
          <div className="flex flex-col items-center gap-3 px-6 text-center">
            <div className="flex h-14 w-14 items-center justify-center rounded-2xl bg-white border border-slate-200 shadow-sm p-2">
              <CustomIcon name={config.duty === "count_present" ? "hall" : "cctv"} className="h-9 w-9 opacity-85" />
            </div>
            <div>
              <p className="text-xs font-bold text-slate-700 uppercase tracking-wide">
                Channel Paused
              </p>
              <p className="mt-0.5 text-xs text-slate-500">
                {config.duty === "count_present"
                  ? "Presence verification zone"
                  : `${config.line_config.orientation} threshold (${Math.round(
                      config.line_config.line_outer * 100
                    )}% - ${Math.round(config.line_config.line_inner * 100)}%)`}
              </p>
            </div>
            <button
              type="button"
              onClick={() => onToggleEnabled(config.id, true)}
              className="inline-flex items-center gap-1.5 rounded-xl bg-blue-600 px-4 py-2 text-xs font-bold text-white hover:bg-blue-700 transition shadow-sm"
            >
              ▶ Start Feed
            </button>
          </div>
        )}

        {!hasFrame && status === "connecting" && (
          <div className="flex flex-col items-center gap-2.5 text-center px-6">
            <div className="h-7 w-7 animate-spin rounded-full border-2 border-slate-200 border-t-blue-600" />
            <p className="text-xs font-semibold text-slate-600">
              Connecting stream &amp; initializing YOLO...
            </p>
          </div>
        )}

        {status === "reconnecting" && (
          <div className="absolute inset-0 flex flex-col items-center justify-center bg-white/90 backdrop-blur-[2px] px-5 text-center">
            <div className="flex items-center gap-3 rounded-2xl border border-red-200 bg-red-50 px-4 py-3 text-red-900 shadow-sm">
              <CustomIcon name="cctv" className="h-7 w-7" />
              <div className="text-left">
                <div className="text-xs font-bold uppercase tracking-wide">
                  Reconnecting / Stream Offline
                </div>
                <div className="text-[11px] text-red-700">
                  {last_error || status_message || "Retrying stream connection..."}
                </div>
              </div>
            </div>
          </div>
        )}
      </div>

      {/* Footer */}
      <div className="flex flex-wrap items-center justify-between gap-2 border-t border-slate-100 bg-slate-50/70 px-4 py-2.5">
        <div className="flex items-center gap-2 text-xs tabular-nums">
          {config.duty === "count_present" ? (
            <div className="inline-flex items-center gap-1.5 rounded-xl border border-blue-200 bg-white px-2.5 py-1 text-xs shadow-sm">
              <CustomIcon name="people" className="h-4 w-4" />
              <span className="text-slate-500 font-semibold">PRESENT</span>
              <span className="font-bold text-blue-700">{metrics?.present ?? 0}</span>
            </div>
          ) : (
            <div className="flex items-center gap-2">
              {(config.duty === "count_entry" || config.duty === "bidirectional") && (
                <div className="inline-flex items-center gap-1.5 rounded-xl border border-emerald-200 bg-white px-2.5 py-1 text-xs shadow-sm">
                  <CustomIcon name="entry" className="h-3.5 w-3.5" />
                  <span className="text-slate-500 font-semibold">IN</span>
                  <span className="font-bold text-emerald-700">{metrics?.entries ?? 0}</span>
                </div>
              )}
              {(config.duty === "count_exit" || config.duty === "bidirectional") && (
                <div className="inline-flex items-center gap-1.5 rounded-xl border border-blue-200 bg-white px-2.5 py-1 text-xs shadow-sm">
                  <CustomIcon name="exit" className="h-3.5 w-3.5" />
                  <span className="text-slate-500 font-semibold">OUT</span>
                  <span className="font-bold text-blue-700">{metrics?.exits ?? 0}</span>
                </div>
              )}
            </div>
          )}

          {status === "live" && (
            <span className="hidden sm:inline-flex items-center gap-1.5 rounded-full bg-white border border-slate-200 px-2.5 py-0.5 font-mono text-[10px] text-slate-600">
              <span className="h-1.5 w-1.5 rounded-full bg-emerald-500" />
              {fps} FPS • AI {infer_fps ?? fps}Hz ({inference_ms}ms)
            </span>
          )}
        </div>

        <div className="flex items-center gap-2">
          {isRunning ? (
            <button
              type="button"
              onClick={() => onToggleEnabled(config.id, false)}
              className="inline-flex items-center gap-1.5 rounded-xl border border-slate-200 bg-white px-3 py-1.5 text-xs font-bold text-slate-700 hover:bg-slate-100 transition"
            >
              ■ Pause
            </button>
          ) : (
            <button
              type="button"
              onClick={() => onToggleEnabled(config.id, true)}
              className="inline-flex items-center gap-1.5 rounded-xl bg-blue-600 px-3 py-1.5 text-xs font-bold text-white hover:bg-blue-700 transition shadow-sm"
            >
              ▶ Start
            </button>
          )}

          <button
            type="button"
            onClick={onOpenCameraConfig}
            className="inline-flex items-center gap-1.5 rounded-xl border border-orange-200 bg-orange-50 px-3 py-1.5 text-xs font-bold text-orange-700 hover:bg-orange-100 transition"
          >
            <CustomIcon name="cctv" className="h-3.5 w-3.5" />
            Configure
          </button>
        </div>
      </div>
    </article>
  );
}
