import React, { useEffect, useState } from "react";
import {
  AlertTriangle,
  ArrowDownRight,
  ArrowUpRight,
  Camera,
  Eye,
  Plus,
  RotateCcw,
  Send,
  ShieldAlert,
  ShieldCheck,
  Sliders,
  Ticket,
  Users
} from "lucide-react";
import CameraCard from "../components/CameraCard";

export default function DashboardPage({
  temple,
  summary,
  liveStatusDoc,
  cameras,
  slots,
  tickets,
  registerFrameListener,
  onToggleCameraEnabled,
  onOpenCameraConfig,
  onResetCounters,
  onUpdateTempleCapacity,
  onQuickDispatchGateAlert
}) {
  const [capDraft, setCapDraft] = useState(String(temple?.maxCapacity ?? 500));

  useEffect(() => {
    setCapDraft(String(temple?.maxCapacity ?? 500));
  }, [temple?.id, temple?.maxCapacity]);

  const commitCapacity = () => {
    const val = parseInt(capDraft, 10);
    if (!Number.isNaN(val) && val > 0 && val !== temple?.maxCapacity) {
      onUpdateTempleCapacity(val);
    } else {
      setCapDraft(String(temple?.maxCapacity ?? 500));
    }
  };

  const totalEntries = summary?.total_entries ?? liveStatusDoc?.totalEntries ?? 0;
  const totalExits = summary?.total_exits ?? liveStatusDoc?.totalExits ?? 0;
  const currentlyInside =
    summary?.calculated_inside ??
    liveStatusDoc?.currentlyInside ??
    Math.max(0, totalEntries - totalExits);
  const livePresent = summary?.live_present_count ?? liveStatusDoc?.livePresent ?? 0;
  const effectiveOccupancy =
    summary?.effective_occupancy ??
    liveStatusDoc?.effectiveOccupancy ??
    Math.max(currentlyInside, livePresent);
  const maxCapacity =
    temple?.maxCapacity ?? summary?.max_capacity ?? liveStatusDoc?.maxCapacity ?? 500;
  const pct = Math.min(
    100,
    Math.round((effectiveOccupancy / Math.max(1, maxCapacity)) * 1000) / 10
  );
  const alertLevel =
    summary?.alert_level ||
    (pct >= 90 ? "critical" : pct >= 75 ? "warning" : "normal");
  const alertLabel =
    alertLevel === "critical" ? "CRITICAL" : alertLevel === "warning" ? "WARNING" : "NORMAL";

  const totalBooked = slots.reduce((acc, s) => acc + Number(s.bookedCount || 0), 0);
  const totalCheckedIn = slots.reduce((acc, s) => acc + Number(s.checkedInCount || 0), 0);
  const activeTicketsInside = tickets.filter((t) => t.status === "Checked-In").length;

  const gateStats = summary?.gate_stats?.length
    ? summary.gate_stats
    : liveStatusDoc?.gateSnapshots || [];

  const barColor =
    alertLevel === "critical"
      ? "bg-red-600"
      : alertLevel === "warning"
      ? "bg-orange-500"
      : "bg-blue-600";

  return (
    <div className="space-y-5">
      {alertLevel === "critical" && (
        <div className="flex flex-wrap items-center justify-between gap-3 rounded-2xl border border-red-200 bg-red-50 px-4 py-3 text-xs text-red-900 shadow-sm">
          <div className="flex items-center gap-2.5 font-bold">
            <AlertTriangle className="h-4 w-4 text-red-600 shrink-0" />
            <span>
              OVER-CAPACITY ALERT ({temple?.name}): {effectiveOccupancy}/{maxCapacity} ({pct}%). Pause outer entry gates immediately.
            </span>
          </div>
          <button
            type="button"
            onClick={() =>
              onQuickDispatchGateAlert({
                severity: "Critical",
                location: "Main Entry Gate",
                currentCount: effectiveOccupancy,
                threshold: maxCapacity,
                instruction: "Hold outer queue immediately — temple capacity threshold exceeded."
              })
            }
            className="inline-flex items-center gap-1.5 rounded-xl bg-red-600 px-3.5 py-1.5 text-xs font-bold text-white hover:bg-red-700 shadow-sm transition"
          >
            <Send className="h-3.5 w-3.5" />
            Dispatch Hold Alert
          </button>
        </div>
      )}

      {/* Pleasant Rounded KPI Summary Cards */}
      <section className="grid grid-cols-2 gap-3.5 lg:grid-cols-6">
        <div className="rounded-2xl border border-slate-200/90 bg-white p-4 shadow-[0_2px_10px_rgba(15,23,42,0.03)]">
          <div className="flex items-center justify-between">
            <span className="text-[11px] font-bold uppercase tracking-wide text-slate-500">
              Total Entries
            </span>
            <span className="flex h-7 w-7 items-center justify-center rounded-xl bg-emerald-50 text-emerald-600">
              <ArrowDownRight className="h-4 w-4" />
            </span>
          </div>
          <div className="mt-2 text-2xl font-bold text-emerald-600 tabular-nums">
            {totalEntries}
          </div>
          <div className="mt-0.5 text-[11px] text-slate-400">Inbound flow</div>
        </div>

        <div className="rounded-2xl border border-slate-200/90 bg-white p-4 shadow-[0_2px_10px_rgba(15,23,42,0.03)]">
          <div className="flex items-center justify-between">
            <span className="text-[11px] font-bold uppercase tracking-wide text-slate-500">
              Total Exits
            </span>
            <span className="flex h-7 w-7 items-center justify-center rounded-xl bg-blue-50 text-blue-600">
              <ArrowUpRight className="h-4 w-4" />
            </span>
          </div>
          <div className="mt-2 text-2xl font-bold text-blue-600 tabular-nums">
            {totalExits}
          </div>
          <div className="mt-0.5 text-[11px] text-slate-400">Outbound flow</div>
        </div>

        <div className="rounded-2xl border border-slate-200/90 bg-white p-4 shadow-[0_2px_10px_rgba(15,23,42,0.03)]">
          <div className="flex items-center justify-between">
            <span className="text-[11px] font-bold uppercase tracking-wide text-slate-500">
              Inside Now
            </span>
            <span className="flex h-7 w-7 items-center justify-center rounded-xl bg-orange-50 text-orange-600">
              <Users className="h-4 w-4" />
            </span>
          </div>
          <div className="mt-2 text-2xl font-bold text-orange-600 tabular-nums">
            {currentlyInside}
          </div>
          <div className="mt-0.5 text-[11px] text-slate-400">max(0, in - out)</div>
        </div>

        <div className="rounded-2xl border border-slate-200/90 bg-white p-4 shadow-[0_2px_10px_rgba(15,23,42,0.03)]">
          <div className="flex items-center justify-between">
            <span className="text-[11px] font-bold uppercase tracking-wide text-slate-500">
              Hall Present
            </span>
            <span className="flex h-7 w-7 items-center justify-center rounded-xl bg-blue-50 text-blue-700">
              <Eye className="h-4 w-4" />
            </span>
          </div>
          <div className="mt-2 text-2xl font-bold text-blue-800 tabular-nums">
            {livePresent}
          </div>
          <div className="mt-0.5 text-[11px] text-slate-400">Present cam zones</div>
        </div>

        <div className="rounded-2xl border border-slate-200/90 bg-white p-4 shadow-[0_2px_10px_rgba(15,23,42,0.03)]">
          <div className="flex items-center justify-between">
            <span className="text-[11px] font-bold uppercase tracking-wide text-slate-500">
              Slot Check-Ins
            </span>
            <span className="flex h-7 w-7 items-center justify-center rounded-xl bg-orange-50 text-orange-600">
              <Ticket className="h-4 w-4" />
            </span>
          </div>
          <div className="mt-2 text-2xl font-bold text-slate-900 tabular-nums">
            {totalCheckedIn}
            <span className="text-sm font-normal text-slate-400">/{totalBooked}</span>
          </div>
          <div className="mt-0.5 text-[11px] text-slate-400">
            {activeTicketsInside} active • {slots.length} slots
          </div>
        </div>

        <div className="rounded-2xl border border-slate-200/90 bg-white p-4 shadow-[0_2px_10px_rgba(15,23,42,0.03)] flex flex-col justify-between">
          <div className="flex items-center justify-between">
            <span className="text-[11px] font-bold uppercase tracking-wide text-slate-500">
              Capacity
            </span>
            <span
              className={`inline-flex items-center gap-1 rounded-full border px-2 py-0.5 text-[10px] font-bold ${
                alertLevel === "critical"
                  ? "border-red-200 bg-red-50 text-red-700"
                  : alertLevel === "warning"
                  ? "border-orange-200 bg-orange-50 text-orange-700"
                  : "border-emerald-200 bg-emerald-50 text-emerald-700"
              }`}
            >
              {alertLevel === "normal" ? (
                <ShieldCheck className="h-3 w-3" />
              ) : (
                <ShieldAlert className="h-3 w-3" />
              )}
              {alertLabel}
            </span>
          </div>

          <div className="mt-2 flex items-center justify-between gap-2">
            <span className="text-xs font-bold text-slate-900 tabular-nums">
              {effectiveOccupancy}/{maxCapacity} ({pct}%)
            </span>
            <input
              type="number"
              min={1}
              value={capDraft}
              onChange={(e) => setCapDraft(e.target.value)}
              onBlur={commitCapacity}
              onKeyDown={(e) => e.key === "Enter" && e.currentTarget.blur()}
              title="Temple Max Capacity"
              className="w-16 rounded-lg border border-slate-200 bg-slate-50 px-2 py-0.5 text-right font-mono text-xs font-bold text-slate-900 focus:border-blue-500 focus:bg-white focus:outline-none"
            />
          </div>

          <div className="mt-2 h-2 w-full overflow-hidden rounded-full bg-slate-100">
            <div className={`h-full rounded-full transition-all duration-300 ${barColor}`} style={{ width: `${pct}%` }} />
          </div>
        </div>
      </section>

      {/* Gate & Location Occupancy Panel */}
      <section className="rounded-2xl border border-slate-200/90 bg-white shadow-[0_2px_10px_rgba(15,23,42,0.03)] overflow-hidden">
        <div className="flex flex-wrap items-center justify-between gap-2 border-b border-slate-100 bg-white px-5 py-3.5">
          <div>
            <h2 className="text-sm font-bold text-slate-900">
              Gate &amp; Zone Occupancy — {temple?.name}
            </h2>
            <p className="text-xs text-slate-500">
              Live load compared against per-gate threshold capacities
            </p>
          </div>
          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={onResetCounters}
              className="inline-flex items-center gap-1.5 rounded-xl border border-slate-200 bg-white px-3 py-1.5 text-xs font-bold text-slate-700 hover:border-red-300 hover:bg-red-50 hover:text-red-700 transition"
            >
              <RotateCcw className="h-3.5 w-3.5" />
              Reset Counters
            </button>
            <button
              type="button"
              onClick={onOpenCameraConfig}
              className="inline-flex items-center gap-1.5 rounded-xl bg-orange-500 px-3.5 py-1.5 text-xs font-bold text-white hover:bg-orange-600 shadow-sm transition"
            >
              <Sliders className="h-3.5 w-3.5" />
              Configure Cameras
            </button>
          </div>
        </div>

        <div className="p-4">
          {gateStats.length === 0 ? (
            <p className="text-xs text-slate-500 py-1">
              No camera postings configured for this temple yet. Click Configure Cameras to assign Entry, Hall, or Exit feeds.
            </p>
          ) : (
            <div className="grid gap-3.5 sm:grid-cols-2 xl:grid-cols-4">
              {gateStats.map((g) => {
                const gPct = Math.min(100, g.pct ?? 0);
                const gColor =
                  g.alert_level === "critical"
                    ? "bg-red-600"
                    : g.alert_level === "warning"
                    ? "bg-orange-500"
                    : "bg-blue-600";
                return (
                  <div
                    key={g.posting}
                    className="rounded-xl border border-slate-200 bg-slate-50/70 p-3.5 space-y-2.5"
                  >
                    <div className="flex items-center justify-between gap-2">
                      <span className="text-xs font-bold text-slate-900 truncate">
                        {g.posting}
                      </span>
                      <span className="font-mono text-xs font-bold text-slate-700 tabular-nums">
                        {g.gate_load}/{g.gate_capacity} ({g.pct}%)
                      </span>
                    </div>
                    <div className="h-2 w-full overflow-hidden rounded-full bg-slate-200/80">
                      <div className={`h-full rounded-full transition-all duration-300 ${gColor}`} style={{ width: `${gPct}%` }} />
                    </div>
                    <div className="flex items-center justify-between text-[11px] text-slate-500">
                      <span className="font-mono">
                        IN {g.entries} • OUT {g.exits} • VIS {g.present}
                      </span>
                      <button
                        type="button"
                        onClick={() =>
                          onQuickDispatchGateAlert({
                            severity: g.alert_level === "critical" ? "Critical" : "Warning",
                            location: g.posting,
                            currentCount: g.gate_load,
                            threshold: g.gate_capacity,
                            instruction: `Manage crowd density at ${g.posting}`
                          })
                        }
                        className="font-bold text-orange-600 hover:text-orange-700"
                      >
                        Dispatch Alert
                      </button>
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </div>
      </section>

      {/* Camera Feeds Grid */}
      {cameras.length === 0 ? (
        <div className="rounded-2xl border border-dashed border-slate-300 bg-white p-12 text-center shadow-sm">
          <div className="mx-auto flex h-12 w-12 items-center justify-center rounded-2xl bg-blue-50 border border-blue-100 text-blue-600">
            <Camera className="h-6 w-6" />
          </div>
          <h3 className="mt-3 text-sm font-bold text-slate-900">
            No Video Channels Assigned to {temple?.name}
          </h3>
          <p className="mt-1 text-xs text-slate-500 font-mono">
            temples/{temple?.id}/cameras
          </p>
          <button
            type="button"
            onClick={onOpenCameraConfig}
            className="mt-4 inline-flex items-center gap-1.5 rounded-xl bg-blue-600 px-4 py-2 text-xs font-bold text-white hover:bg-blue-700 shadow-sm transition"
          >
            <Plus className="h-3.5 w-3.5" />
            Configure Cameras
          </button>
        </div>
      ) : (
        <div
          className={`grid gap-4 ${
            cameras.length === 1
              ? "grid-cols-1 max-w-4xl"
              : cameras.length <= 4
              ? "grid-cols-1 lg:grid-cols-2"
              : "grid-cols-1 md:grid-cols-2 2xl:grid-cols-3"
          }`}
        >
          {cameras.map((cam) => (
            <CameraCard
              key={cam.config.id}
              camera={cam}
              registerFrameListener={registerFrameListener}
              onToggleEnabled={onToggleCameraEnabled}
              onOpenCameraConfig={onOpenCameraConfig}
            />
          ))}
        </div>
      )}
    </div>
  );
}
