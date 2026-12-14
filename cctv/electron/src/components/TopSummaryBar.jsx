import React, { useEffect, useState } from "react";
import {
  AlertTriangle,
  ArrowDownRight,
  ArrowUpRight,
  FolderOpen,
  Plus,
  RotateCcw,
  Settings,
  ShieldAlert,
  ShieldCheck,
  Users,
  Eye
} from "lucide-react";

export default function TopSummaryBar({
  summary,
  settings,
  wsConnected,
  onAddCamera,
  onResetCounters,
  onOpenProfiles,
  onOpenSettings,
  onUpdateCapacity,
  gridCols,
  onChangeGridCols
}) {
  const [capacityDraft, setCapacityDraft] = useState(String(settings?.max_capacity ?? 100));

  useEffect(() => {
    setCapacityDraft(String(settings?.max_capacity ?? 100));
  }, [settings?.max_capacity]);

  const commitCapacity = () => {
    const parsed = parseInt(capacityDraft, 10);
    if (!Number.isNaN(parsed) && parsed > 0 && parsed !== settings?.max_capacity) {
      onUpdateCapacity(parsed);
    } else {
      setCapacityDraft(String(settings?.max_capacity ?? 100));
    }
  };

  const alertLevel = summary?.alert_level || "normal";
  const pct = Math.min(100, Math.max(0, summary?.occupancy_pct ?? 0));
  const rawPct = summary?.occupancy_pct ?? 0;

  const barColor =
    alertLevel === "critical"
      ? "bg-rose-500 shadow-[0_0_16px_rgba(244,63,94,0.65)]"
      : alertLevel === "warning"
      ? "bg-amber-400 shadow-[0_0_12px_rgba(251,191,36,0.45)]"
      : "bg-emerald-500";

  const alertPill =
    alertLevel === "critical"
      ? "bg-rose-500/20 text-rose-300 border-rose-500/50 animate-pulse"
      : alertLevel === "warning"
      ? "bg-amber-500/20 text-amber-300 border-amber-500/40"
      : "bg-emerald-500/15 text-emerald-300 border-emerald-500/30";

  return (
    <header className="sticky top-0 z-30 border-b border-slate-800/90 bg-slate-950/95 backdrop-blur-md">
      {/* Top Toolbar */}
      <div className="mx-auto flex max-w-[1800px] flex-wrap items-center justify-between gap-3 px-4 py-3">
        <div className="flex items-center gap-3">
          <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-gradient-to-br from-amber-500/25 to-orange-600/20 border border-amber-500/30 text-amber-400">
            <ShieldAlert className="h-5 w-5" />
          </div>
          <div>
            <div className="flex items-center gap-2.5">
              <h1 className="text-base font-semibold tracking-tight text-slate-100">
                Temple Crowd Sentinel
              </h1>
              <span
                className={`inline-flex items-center gap-1.5 rounded-full border px-2.5 py-0.5 text-[11px] font-medium ${
                  wsConnected
                    ? "border-emerald-500/30 bg-emerald-500/10 text-emerald-300"
                    : "border-rose-500/40 bg-rose-500/15 text-rose-300"
                }`}
              >
                <span
                  className={`h-1.5 w-1.5 rounded-full ${
                    wsConnected ? "bg-emerald-400 animate-pulse" : "bg-rose-400"
                  }`}
                />
                {wsConnected ? "CV Engine Connected" : "Connecting CV Engine..."}
              </span>
              <span className="hidden sm:inline-flex items-center rounded-md bg-slate-900 border border-slate-800 px-2 py-0.5 text-[11px] text-slate-400 font-mono">
                {settings?.model_name || "yolo26n.pt"} • {settings?.imgsz || 480}px • stride{" "}
                {settings?.frame_stride || 2}
              </span>
            </div>
            <p className="text-xs text-slate-400">
              Multi-Camera Gate & Hall Occupancy Control Room • {summary?.active_cameras ?? 0}/
              {summary?.total_cameras ?? 0} Feeds Active
            </p>
          </div>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          {/* Grid density toggle */}
          <div className="hidden lg:flex items-center rounded-lg border border-slate-800 bg-slate-900 p-0.5 text-xs">
            {[
              { id: "auto", label: "Auto" },
              { id: 2, label: "2-Col" },
              { id: 3, label: "3-Col" }
            ].map((opt) => (
              <button
                key={opt.id}
                type="button"
                onClick={() => onChangeGridCols(opt.id)}
                className={`rounded-md px-2.5 py-1 font-medium transition ${
                  gridCols === opt.id
                    ? "bg-slate-800 text-slate-100"
                    : "text-slate-400 hover:text-slate-200"
                }`}
              >
                {opt.label}
              </button>
            ))}
          </div>

          <button
            type="button"
            onClick={onOpenProfiles}
            className="inline-flex items-center gap-1.5 rounded-lg border border-slate-700/80 bg-slate-900 px-3 py-1.5 text-xs font-medium text-slate-200 hover:bg-slate-800 transition"
          >
            <FolderOpen className="h-3.5 w-3.5 text-amber-400" />
            Profiles
          </button>

          <button
            type="button"
            onClick={onOpenSettings}
            className="inline-flex items-center gap-1.5 rounded-lg border border-slate-700/80 bg-slate-900 px-3 py-1.5 text-xs font-medium text-slate-200 hover:bg-slate-800 transition"
          >
            <Settings className="h-3.5 w-3.5 text-slate-400" />
            CV Settings
          </button>

          <button
            type="button"
            onClick={onResetCounters}
            className="inline-flex items-center gap-1.5 rounded-lg border border-slate-700/80 bg-slate-900 px-3 py-1.5 text-xs font-medium text-slate-200 hover:border-rose-500/40 hover:bg-rose-500/10 hover:text-rose-200 transition"
          >
            <RotateCcw className="h-3.5 w-3.5" />
            Reset Counters
          </button>

          <button
            type="button"
            onClick={onAddCamera}
            className="inline-flex items-center gap-1.5 rounded-lg bg-amber-500 px-3.5 py-1.5 text-xs font-semibold text-slate-950 hover:bg-amber-400 transition shadow-sm"
          >
            <Plus className="h-4 w-4 stroke-[2.5]" />
            Add Camera
          </button>
        </div>
      </div>

      {/* Overcrowding Alert Banner */}
      {alertLevel === "critical" && (
        <div className="border-t border-rose-500/40 bg-rose-950/70 px-4 py-2">
          <div className="mx-auto flex max-w-[1800px] items-center justify-between gap-3 text-xs text-rose-200">
            <div className="flex items-center gap-2 font-semibold">
              <AlertTriangle className="h-4 w-4 text-rose-400 shrink-0 animate-bounce" />
              <span>
                CRITICAL OVERCROWDING ALERT: Effective occupancy ({summary.effective_occupancy}/
                {summary.max_capacity}, {rawPct}%) exceeds {settings?.critical_pct ?? 90}% safety
                threshold. Pause entry gates &amp; divert queue immediately.
              </span>
            </div>
          </div>
        </div>
      )}

      {/* KPI Metrics & Capacity Strip */}
      <div className="mx-auto grid max-w-[1800px] grid-cols-2 gap-2.5 px-4 pb-3 md:grid-cols-4 xl:grid-cols-12">
        {/* Total Entries */}
        <div className="xl:col-span-2 rounded-xl border border-slate-800/80 bg-slate-900/75 px-3.5 py-2.5">
          <div className="flex items-center justify-between text-[11px] font-medium uppercase tracking-wider text-slate-400">
            <span>Total Entries</span>
            <ArrowDownRight className="h-3.5 w-3.5 text-emerald-400" />
          </div>
          <div className="mt-1 text-2xl font-bold text-emerald-400 tabular-nums">
            {summary?.total_entries ?? 0}
          </div>
        </div>

        {/* Total Exits */}
        <div className="xl:col-span-2 rounded-xl border border-slate-800/80 bg-slate-900/75 px-3.5 py-2.5">
          <div className="flex items-center justify-between text-[11px] font-medium uppercase tracking-wider text-slate-400">
            <span>Total Exits</span>
            <ArrowUpRight className="h-3.5 w-3.5 text-sky-400" />
          </div>
          <div className="mt-1 text-2xl font-bold text-sky-400 tabular-nums">
            {summary?.total_exits ?? 0}
          </div>
        </div>

        {/* Calculated Inside */}
        <div className="xl:col-span-2 rounded-xl border border-slate-800/80 bg-slate-900/75 px-3.5 py-2.5">
          <div className="flex items-center justify-between text-[11px] font-medium uppercase tracking-wider text-slate-400">
            <span>Calculated Inside</span>
            <Users className="h-3.5 w-3.5 text-amber-400" />
          </div>
          <div className="mt-1 flex items-baseline gap-2">
            <span className="text-2xl font-bold text-amber-300 tabular-nums">
              {summary?.calculated_inside ?? 0}
            </span>
            <span className="text-[10px] text-slate-500">max(0, in - out)</span>
          </div>
        </div>

        {/* Live Present Count */}
        <div className="xl:col-span-2 rounded-xl border border-slate-800/80 bg-slate-900/75 px-3.5 py-2.5">
          <div className="flex items-center justify-between text-[11px] font-medium uppercase tracking-wider text-slate-400">
            <span>Live Present</span>
            <Eye className="h-3.5 w-3.5 text-violet-400" />
          </div>
          <div className="mt-1 flex items-baseline gap-2">
            <span className="text-2xl font-bold text-violet-300 tabular-nums">
              {summary?.live_present_count ?? 0}
            </span>
            <span className="text-[10px] text-slate-500 truncate">
              {summary?.has_present_cameras ? "Count Present cams" : "No Present cam"}
            </span>
          </div>
        </div>

        {/* Effective Occupancy & Capacity Bar */}
        <div className="col-span-2 md:col-span-4 xl:col-span-4 rounded-xl border border-slate-800/80 bg-slate-900/85 px-4 py-2.5">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <div className="flex items-center gap-2">
              <span className="text-[11px] font-medium uppercase tracking-wider text-slate-400">
                Effective Occupancy
              </span>
              <span
                className={`inline-flex items-center gap-1 rounded-full border px-2 py-0.5 text-[11px] font-semibold ${alertPill}`}
              >
                {alertLevel === "normal" ? (
                  <ShieldCheck className="h-3 w-3" />
                ) : (
                  <AlertTriangle className="h-3 w-3" />
                )}
                {summary?.alert_label || "Normal"}
              </span>
            </div>

            <div className="flex items-center gap-1.5 text-xs">
              <span className="text-slate-400">Max Cap:</span>
              <input
                type="number"
                min={1}
                max={100000}
                value={capacityDraft}
                onChange={(e) => setCapacityDraft(e.target.value)}
                onBlur={commitCapacity}
                onKeyDown={(e) => {
                  if (e.key === "Enter") {
                    e.currentTarget.blur();
                  }
                }}
                aria-label="Max Capacity"
                className="w-16 rounded-md border border-slate-700 bg-slate-950 px-2 py-0.5 text-right font-mono text-xs font-semibold text-slate-100 focus:border-amber-500 focus:outline-none"
              />
            </div>
          </div>

          <div className="mt-2 flex items-center gap-3">
            <div className="h-2.5 flex-1 overflow-hidden rounded-full bg-slate-800">
              <div
                className={`h-full rounded-full transition-all duration-300 ${barColor}`}
                style={{ width: `${pct}%` }}
              />
            </div>
            <div className="text-xs font-semibold tabular-nums text-slate-200 whitespace-nowrap">
              {summary?.effective_occupancy ?? 0} / {summary?.max_capacity ?? 100}{" "}
              <span className="text-slate-400">({rawPct}%)</span>
            </div>
          </div>
        </div>
      </div>
    </header>
  );
}
