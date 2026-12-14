import React, { useRef, useState } from "react";
import { RefreshCw } from "lucide-react";

export default function LineCalibrationCanvas({
  duty,
  lineConfig,
  roiConfig,
  snapshotUrl,
  onChangeLineConfig,
  onRefreshSnapshot,
  loadingSnapshot
}) {
  const containerRef = useRef(null);
  const [dragging, setDragging] = useState(null);

  const isPresent = duty === "count_present";
  const isHoriz = lineConfig.orientation === "horizontal";
  const isForward = lineConfig.direction === "forward";

  const low = Math.min(lineConfig.line_outer, lineConfig.line_inner);
  const high = Math.max(lineConfig.line_outer, lineConfig.line_inner);

  const handlePointerMove = (e) => {
    if (!dragging || !containerRef.current || isPresent) return;
    const rect = containerRef.current.getBoundingClientRect();
    const raw = isHoriz
      ? (e.clientY - rect.top) / Math.max(1, rect.height)
      : (e.clientX - rect.left) / Math.max(1, rect.width);
    const clamped = Math.round(Math.max(0.04, Math.min(0.96, raw)) * 100) / 100;
    onChangeLineConfig({
      ...lineConfig,
      [dragging === "outer" ? "line_outer" : "line_inner"]: clamped
    });
  };

  return (
    <div className="space-y-2.5">
      <div className="flex items-center justify-between text-xs">
        <span className="font-bold text-slate-700 text-xs">
          {isPresent ? "Zone / View Preview" : "Threshold Calibration (Drag L1 / L2)"}
        </span>
        <button
          type="button"
          onClick={onRefreshSnapshot}
          disabled={loadingSnapshot}
          className="inline-flex items-center gap-1.5 rounded-xl border border-blue-200 bg-white px-3 py-1 text-[11px] font-bold text-blue-700 hover:bg-blue-50 disabled:opacity-50 transition shadow-sm"
        >
          <RefreshCw className={`h-3 w-3 ${loadingSnapshot ? "animate-spin" : ""}`} />
          {snapshotUrl ? "Refresh Frame" : "Grab Frame"}
        </button>
      </div>

      <div
        ref={containerRef}
        onPointerMove={handlePointerMove}
        onPointerUp={() => setDragging(null)}
        onPointerLeave={() => setDragging(null)}
        className={`relative aspect-video w-full select-none overflow-hidden rounded-2xl border border-slate-200 shadow-inner ${
          snapshotUrl ? "bg-slate-950" : "bg-white"
        }`}
      >
        {snapshotUrl ? (
          <img
            src={snapshotUrl}
            alt="Calibration Preview"
            draggable={false}
            className="h-full w-full object-contain pointer-events-none"
          />
        ) : (
          <div
            className="h-full w-full"
            style={{
              backgroundImage:
                "linear-gradient(to right, #e2e8f0 1px, transparent 1px), linear-gradient(to bottom, #e2e8f0 1px, transparent 1px)",
              backgroundSize: "24px 24px"
            }}
          />
        )}

        {!isPresent ? (
          <>
            {isHoriz ? (
              <div
                className="pointer-events-none absolute left-0 right-0 bg-orange-500/15"
                style={{
                  top: `${low * 100}%`,
                  height: `${Math.max(1, (high - low) * 100)}%`
                }}
              />
            ) : (
              <div
                className="pointer-events-none absolute top-0 bottom-0 bg-orange-500/15"
                style={{
                  left: `${low * 100}%`,
                  width: `${Math.max(1, (high - low) * 100)}%`
                }}
              />
            )}

            {isHoriz ? (
              <div
                onPointerDown={() => setDragging("outer")}
                className="group absolute left-0 right-0 -translate-y-1/2 cursor-ns-resize py-2"
                style={{ top: `${lineConfig.line_outer * 100}%` }}
              >
                <div className="h-0.5 w-full bg-blue-600" />
                <span className="absolute left-2.5 -top-3 rounded-full bg-blue-600 px-2 py-0.5 text-[10px] font-bold text-white shadow-sm">
                  L1 ({Math.round(lineConfig.line_outer * 100)}%)
                </span>
              </div>
            ) : (
              <div
                onPointerDown={() => setDragging("outer")}
                className="group absolute top-0 bottom-0 -translate-x-1/2 cursor-ew-resize px-2"
                style={{ left: `${lineConfig.line_outer * 100}%` }}
              >
                <div className="h-full w-0.5 bg-blue-600" />
                <span className="absolute top-2.5 left-2 rounded-full bg-blue-600 px-2 py-0.5 text-[10px] font-bold text-white whitespace-nowrap shadow-sm">
                  L1 ({Math.round(lineConfig.line_outer * 100)}%)
                </span>
              </div>
            )}

            {isHoriz ? (
              <div
                onPointerDown={() => setDragging("inner")}
                className="group absolute left-0 right-0 -translate-y-1/2 cursor-ns-resize py-2"
                style={{ top: `${lineConfig.line_inner * 100}%` }}
              >
                <div className="h-0.5 w-full bg-orange-500" />
                <span className="absolute right-2.5 -top-3 rounded-full bg-orange-500 px-2 py-0.5 text-[10px] font-bold text-white shadow-sm">
                  L2 ({Math.round(lineConfig.line_inner * 100)}%)
                </span>
              </div>
            ) : (
              <div
                onPointerDown={() => setDragging("inner")}
                className="group absolute top-0 bottom-0 -translate-x-1/2 cursor-ew-resize px-2"
                style={{ left: `${lineConfig.line_inner * 100}%` }}
              >
                <div className="h-full w-0.5 bg-orange-500" />
                <span className="absolute bottom-2.5 left-2 rounded-full bg-orange-500 px-2 py-0.5 text-[10px] font-bold text-white whitespace-nowrap shadow-sm">
                  L2 ({Math.round(lineConfig.line_inner * 100)}%)
                </span>
              </div>
            )}

            <div className="pointer-events-none absolute bottom-2.5 right-2.5 rounded-full border border-blue-200 bg-white/95 px-3 py-1 text-[11px] font-bold text-blue-700 shadow-sm">
              {duty === "count_exit" ? "EXIT: " : "ENTRY: "}
              {isHoriz
                ? isForward
                  ? "Top -> Bottom"
                  : "Bottom -> Top"
                : isForward
                ? "Left -> Right"
                : "Right -> Left"}
            </div>
          </>
        ) : (
          roiConfig.enabled && (
            <div
              className="pointer-events-none absolute rounded-lg border-2 border-orange-500 bg-orange-500/15"
              style={{
                left: `${roiConfig.x1 * 100}%`,
                top: `${roiConfig.y1 * 100}%`,
                width: `${Math.max(2, (roiConfig.x2 - roiConfig.x1) * 100)}%`,
                height: `${Math.max(2, (roiConfig.y2 - roiConfig.y1) * 100)}%`
              }}
            >
              <span className="inline-block rounded-br-lg bg-orange-500 px-2 py-0.5 text-[10px] font-bold text-white">
                MONITORED ZONE
              </span>
            </div>
          )
        )}
      </div>
    </div>
  );
}
