import React, { useEffect, useState } from "react";
import { CustomIcon } from "../components/AppIcons";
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

  const totalBooked = slots.reduce((acc, s) => acc + Number(s.bookedCount || 0), 0);
  const totalCheckedIn = slots.reduce((acc, s) => acc + Number(s.checkedInCount || 0), 0);
  const totalSlotCapacity = slots.reduce((acc, s) => acc + Number(s.capacity || 0), 0);
  const totalRemaining = Math.max(0, totalSlotCapacity - totalBooked);
  const activeTicketsInside = tickets.filter((t) => t.status === "Checked-In").length;
  const activeBookedTickets = tickets.filter((t) => t.status !== "Cancelled").length;

  const bookingPct = Math.min(
    100,
    Math.round((totalBooked / Math.max(1, totalSlotCapacity || maxCapacity)) * 1000) / 10
  );
  const alertLevel =
    bookingPct >= 90 ? "critical" : bookingPct >= 75 ? "warning" : "normal";
  const alertLabel =
    alertLevel === "critical" ? "HIGH LOAD" : alertLevel === "warning" ? "BUSY" : "NORMAL";

  const barColor =
    alertLevel === "critical"
      ? "bg-red-600"
      : alertLevel === "warning"
      ? "bg-orange-500"
      : "bg-blue-600";

  return (
    <div className="space-y-5">
      {/* Bookings & Slot Count KPI Summary Cards */}
      <section className="grid grid-cols-2 gap-3.5 lg:grid-cols-5">
        <div className="rounded-2xl border border-slate-200/90 bg-white p-4 shadow-[0_2px_10px_rgba(15,23,42,0.03)]">
          <div className="flex items-center justify-between">
            <span className="text-[11px] font-bold uppercase tracking-wide text-slate-500">
              Total Bookings
            </span>
            <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-orange-50 border border-orange-100 p-1.5">
              <CustomIcon name="ticket" className="h-6 w-6" />
            </div>
          </div>
          <div className="mt-2 text-2xl font-bold text-orange-600 tabular-nums">
            {totalBooked}
          </div>
          <div className="mt-0.5 text-[11px] text-slate-400">
            {activeBookedTickets} issued passes
          </div>
        </div>

        <div className="rounded-2xl border border-slate-200/90 bg-white p-4 shadow-[0_2px_10px_rgba(15,23,42,0.03)]">
          <div className="flex items-center justify-between">
            <span className="text-[11px] font-bold uppercase tracking-wide text-slate-500">
              Checked-In
            </span>
            <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-emerald-50 border border-emerald-100 p-1.5">
              <CustomIcon name="entry" className="h-6 w-6" />
            </div>
          </div>
          <div className="mt-2 text-2xl font-bold text-emerald-600 tabular-nums">
            {totalCheckedIn}
          </div>
          <div className="mt-0.5 text-[11px] text-slate-400">
            {activeTicketsInside} active inside
          </div>
        </div>

        <div className="rounded-2xl border border-slate-200/90 bg-white p-4 shadow-[0_2px_10px_rgba(15,23,42,0.03)]">
          <div className="flex items-center justify-between">
            <span className="text-[11px] font-bold uppercase tracking-wide text-slate-500">
              Available Slots
            </span>
            <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-blue-50 border border-blue-100 p-1.5">
              <CustomIcon name="hall" className="h-6 w-6" />
            </div>
          </div>
          <div className="mt-2 text-2xl font-bold text-blue-600 tabular-nums">
            {totalRemaining}
          </div>
          <div className="mt-0.5 text-[11px] text-slate-400">
            of {totalSlotCapacity || maxCapacity} total capacity
          </div>
        </div>

        <div className="rounded-2xl border border-slate-200/90 bg-white p-4 shadow-[0_2px_10px_rgba(15,23,42,0.03)]">
          <div className="flex items-center justify-between">
            <span className="text-[11px] font-bold uppercase tracking-wide text-slate-500">
              Darshan Slots
            </span>
            <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-violet-50 border border-violet-100 p-1.5">
              <CustomIcon name="people" className="h-6 w-6" />
            </div>
          </div>
          <div className="mt-2 text-2xl font-bold text-slate-900 tabular-nums">
            {slots.length}
          </div>
          <div className="mt-0.5 text-[11px] text-slate-400">
            Configured time windows
          </div>
        </div>

        <div className="rounded-2xl border border-slate-200/90 bg-white p-4 shadow-[0_2px_10px_rgba(15,23,42,0.03)] flex flex-col justify-between">
          <div className="flex items-center justify-between">
            <span className="text-[11px] font-bold uppercase tracking-wide text-slate-500">
              Booking Load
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
              {alertLabel}
            </span>
          </div>

          <div className="mt-2 flex items-center justify-between gap-2">
            <span className="text-xs font-bold text-slate-900 tabular-nums">
              {totalBooked}/{totalSlotCapacity || maxCapacity} ({bookingPct}%)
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
            <div className={`h-full rounded-full transition-all duration-300 ${barColor}`} style={{ width: `${bookingPct}%` }} />
          </div>
        </div>
      </section>

      {/* Slot-Wise Booking Counts */}
      <section className="rounded-2xl border border-slate-200/90 bg-white shadow-[0_2px_10px_rgba(15,23,42,0.03)] overflow-hidden">
        <div className="flex flex-wrap items-center justify-between gap-2 border-b border-slate-100 bg-white px-5 py-3.5">
          <div className="flex items-center gap-3">
            <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-orange-50 border border-orange-100 p-1.5">
              <CustomIcon name="ticket" className="h-6 w-6" />
            </div>
            <div>
              <h2 className="text-sm font-bold text-slate-900">
                Darshan Slot Bookings &amp; Counts — {temple?.name}
              </h2>
              <p className="text-xs text-slate-500">
                Live slot reservations and check-in counts synced from Cloud Firestore
              </p>
            </div>
          </div>
          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={onOpenCameraConfig}
              className="inline-flex items-center gap-2 rounded-xl bg-orange-500 px-3.5 py-2 text-xs font-bold text-white hover:bg-orange-600 shadow-sm transition"
            >
              <CustomIcon name="cctv" className="h-4 w-4" />
              Configure Cameras
            </button>
          </div>
        </div>

        <div className="p-4">
          {slots.length === 0 ? (
            <p className="text-xs text-slate-500 py-1">
              No darshan slots configured for this temple yet. Open Slots &amp; Tickets to add time windows.
            </p>
          ) : (
            <div className="grid gap-3.5 sm:grid-cols-2 xl:grid-cols-4">
              {slots.map((slot) => {
                const cap = Math.max(1, Number(slot.capacity || 100));
                const booked = Number(slot.bookedCount || 0);
                const checkedIn = Number(slot.checkedInCount || 0);
                const sPct = Math.min(100, Math.round((booked / cap) * 100));
                const sColor =
                  sPct >= 90 ? "bg-red-600" : sPct >= 75 ? "bg-orange-500" : "bg-blue-600";
                return (
                  <div
                    key={slot.id || slot.label}
                    className="rounded-xl border border-slate-200 bg-slate-50/70 p-3.5 space-y-2.5"
                  >
                    <div className="flex items-center justify-between gap-2">
                      <span className="text-xs font-bold text-slate-900 truncate">
                        {slot.label}
                      </span>
                      <span className="font-mono text-xs font-bold text-slate-700 tabular-nums">
                        {booked}/{cap} ({sPct}%)
                      </span>
                    </div>
                    <div className="h-2 w-full overflow-hidden rounded-full bg-slate-200/80">
                      <div className={`h-full rounded-full transition-all duration-300 ${sColor}`} style={{ width: `${sPct}%` }} />
                    </div>
                    <div className="flex items-center justify-between text-[11px] text-slate-500">
                      <span>{slot.timing || "Daily"}</span>
                      <span className="font-mono font-semibold text-emerald-700">
                        Checked-In: {checkedIn}
                      </span>
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </div>
      </section>

      {/* Recent Bookings & Issued Passes */}
      <section className="rounded-2xl border border-slate-200/90 bg-white shadow-[0_2px_10px_rgba(15,23,42,0.03)] overflow-hidden">
        <div className="flex items-center justify-between border-b border-slate-100 px-5 py-3.5">
          <div>
            <h2 className="text-sm font-bold text-slate-900">
              Recent Bookings &amp; Passes ({tickets.length})
            </h2>
            <p className="text-xs text-slate-500">
              Real-time booking records synced from the mobile app &amp; ticket desk
            </p>
          </div>
        </div>
        <div className="overflow-x-auto">
          {tickets.length === 0 ? (
            <p className="p-5 text-xs text-slate-500">
              No bookings recorded for this temple yet. Bookings made in the mobile app will appear here automatically.
            </p>
          ) : (
            <table className="w-full text-left text-xs">
              <thead className="bg-slate-50 text-[11px] font-bold uppercase text-slate-500">
                <tr>
                  <th className="px-4 py-2.5">Pass / Ref</th>
                  <th className="px-4 py-2.5">Pilgrim</th>
                  <th className="px-4 py-2.5">Slot</th>
                  <th className="px-4 py-2.5">Devotees</th>
                  <th className="px-4 py-2.5">Status</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {tickets.slice(0, 8).map((t) => (
                  <tr key={t.id} className="hover:bg-slate-50/70">
                    <td className="px-4 py-2.5 font-mono font-semibold text-slate-700">
                      {t.ticketCode || t.id?.slice(0, 8)}
                    </td>
                    <td className="px-4 py-2.5 text-slate-900 font-medium">
                      {t.pilgrimName || "Anonymous Pilgrim"}
                    </td>
                    <td className="px-4 py-2.5 text-slate-600">
                      {t.slotLabel || t.slotTiming || "Standard Darshan"}
                    </td>
                    <td className="px-4 py-2.5 font-mono text-slate-700">
                      {t.devoteeCount || 1}
                    </td>
                    <td className="px-4 py-2.5">
                      <span
                        className={`inline-flex rounded-full px-2.5 py-0.5 text-[11px] font-bold ${
                          t.status === "Checked-In"
                            ? "bg-emerald-50 text-emerald-700"
                            : t.status === "Cancelled"
                            ? "bg-red-50 text-red-700"
                            : "bg-blue-50 text-blue-700"
                        }`}
                      >
                        {t.status || "Booked"}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      </section>

      {/* Camera Feeds Grid */}
      {cameras.length === 0 ? (
        <div className="rounded-2xl border border-dashed border-slate-300 bg-white p-12 text-center shadow-sm">
          <div className="mx-auto flex h-16 w-16 items-center justify-center rounded-2xl bg-blue-50 border border-blue-100 p-2.5">
            <CustomIcon name="cctv" className="h-11 w-11" />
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
            className="mt-4 inline-flex items-center gap-2 rounded-xl bg-blue-600 px-4 py-2 text-xs font-bold text-white hover:bg-blue-700 shadow-sm transition"
          >
            + Configure Cameras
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
