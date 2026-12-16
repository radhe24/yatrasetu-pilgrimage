import React, { useMemo, useState } from "react";
import { CustomIcon } from "../components/AppIcons";
import {
  dispatchSecurityAlert,
  updateSecurityAlertStatus
} from "../firebase/templeService";
import { ALERT_INSTRUCTION_PRESETS, POSTING_PRESETS } from "../utils/constants";

export default function SecurityAlertsPage({
  temple,
  summary,
  cameras,
  alerts
}) {
  const gateStats = summary?.gate_stats || [];
  const locationOptions = useMemo(() => {
    const set = new Set(POSTING_PRESETS);
    for (const c of cameras) {
      if (c.config?.posting) set.add(c.config.posting);
    }
    return Array.from(set);
  }, [cameras]);

  const [severity, setSeverity] = useState("Warning");
  const [location, setLocation] = useState(locationOptions[0] || "Entry Cam");
  const [customLocation, setCustomLocation] = useState("");
  const [instruction, setInstruction] = useState(ALERT_INSTRUCTION_PRESETS[0]);
  const [statusFilter, setStatusFilter] = useState("all");
  const [sending, setSending] = useState(false);

  const filteredAlerts = useMemo(() => {
    if (statusFilter === "all") return alerts;
    return alerts.filter((a) => a.status === statusFilter);
  }, [alerts, statusFilter]);

  const handleDispatch = async (e) => {
    e.preventDefault();
    const targetLoc = customLocation.trim() || location;
    if (!targetLoc || !instruction.trim()) return;
    setSending(true);
    try {
      const matchedGate = gateStats.find((g) => g.posting === targetLoc);
      await dispatchSecurityAlert(temple.id, {
        severity,
        location: targetLoc,
        currentCount: matchedGate?.gate_load ?? summary?.effective_occupancy ?? 0,
        threshold: matchedGate?.gate_capacity ?? temple.maxCapacity,
        instruction: instruction.trim(),
        source: "manual"
      });
      setCustomLocation("");
    } finally {
      setSending(false);
    }
  };

  const handleStatusChange = async (alert, nextStatus) => {
    await updateSecurityAlertStatus(temple.id, alert.id, nextStatus);
  };

  return (
    <div className="space-y-5">
      <div className="flex items-center gap-3">
        <div className="flex h-11 w-11 items-center justify-center rounded-2xl border border-orange-200/80 bg-white shadow-sm">
          <CustomIcon name="securityGuard" className="h-7 w-7" />
        </div>
        <div>
          <h2 className="text-base font-bold text-slate-900">
            Security Alerts &amp; Gate Dispatch — {temple.name}
          </h2>
          <p className="text-xs font-mono text-slate-500">
            temples/{temple.id}/security_alerts
          </p>
        </div>
      </div>

      <div className="grid gap-5 lg:grid-cols-12">
        <form
          onSubmit={handleDispatch}
          className="lg:col-span-5 rounded-2xl border border-slate-200/90 bg-white p-5 space-y-3.5 shadow-[0_2px_10px_rgba(15,23,42,0.03)]"
        >
          <div className="flex items-center gap-2 text-xs font-bold uppercase tracking-wider text-slate-800 border-b border-slate-100 pb-2.5">
            <CustomIcon name="securityGuard" className="h-5 w-5" />
            Manual Gate Alert Dispatch
          </div>

          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="text-[11px] font-bold text-slate-600">Severity</label>
              <div className="mt-1 grid grid-cols-2 gap-1.5 rounded-xl bg-slate-100 p-1">
                {["Warning", "Critical"].map((sev) => (
                  <button
                    key={sev}
                    type="button"
                    onClick={() => setSeverity(sev)}
                    className={`rounded-lg py-1.5 text-xs font-bold transition ${
                      severity === sev
                        ? sev === "Critical"
                          ? "bg-red-600 text-white shadow-sm"
                          : "bg-orange-500 text-white shadow-sm"
                        : "text-slate-600"
                    }`}
                  >
                    {sev}
                  </button>
                ))}
              </div>
            </div>

            <div>
              <label className="text-[11px] font-bold text-slate-600">Target Posting</label>
              <select
                value={location}
                onChange={(e) => setLocation(e.target.value)}
                className="mt-1 w-full rounded-xl border border-slate-200 bg-slate-50/70 px-3 py-2 text-xs focus:border-blue-500 focus:bg-white focus:outline-none"
              >
                {locationOptions.map((loc) => (
                  <option key={loc} value={loc}>
                    {loc}
                  </option>
                ))}
              </select>
            </div>
          </div>

          <div>
            <label className="text-[11px] font-bold text-slate-600">Custom Gate / Zone (optional)</label>
            <input
              type="text"
              value={customLocation}
              onChange={(e) => setCustomLocation(e.target.value)}
              placeholder="Override posting..."
              className="mt-1 w-full rounded-xl border border-slate-200 bg-slate-50/70 px-3.5 py-2 text-xs focus:border-blue-500 focus:bg-white focus:outline-none"
            />
          </div>

          <div>
            <label className="text-[11px] font-bold text-slate-600">Action Directive</label>
            <textarea
              rows={2}
              value={instruction}
              onChange={(e) => setInstruction(e.target.value)}
              className="mt-1 w-full rounded-xl border border-slate-200 bg-slate-50/70 px-3.5 py-2 text-xs focus:border-blue-500 focus:bg-white focus:outline-none"
            />
            <div className="mt-2 flex flex-wrap gap-1.5">
              {ALERT_INSTRUCTION_PRESETS.map((preset) => (
                <button
                  key={preset}
                  type="button"
                  onClick={() => setInstruction(preset)}
                  className="rounded-full border border-slate-200 bg-slate-50 px-2.5 py-0.5 text-[10px] font-semibold text-slate-600 hover:border-blue-300 hover:text-blue-700"
                >
                  {preset}
                </button>
              ))}
            </div>
          </div>

          <button
            type="submit"
            disabled={sending}
            className="flex w-full items-center justify-center gap-2 rounded-xl bg-orange-500 py-2.5 text-xs font-bold text-white hover:bg-orange-600 disabled:opacity-50 shadow-sm transition"
          >
            <span className="flex h-5 w-5 items-center justify-center rounded-md bg-white/95">
              <CustomIcon name="securityGuard" className="h-3.5 w-3.5" />
            </span>
            {sending ? "Dispatching..." : "Dispatch Security Alert"}
          </button>
        </form>

        <div className="lg:col-span-7 rounded-2xl border border-slate-200/90 bg-white p-5 space-y-3.5 shadow-[0_2px_10px_rgba(15,23,42,0.03)]">
          <div className="flex items-center gap-2 text-xs font-bold uppercase tracking-wider text-slate-800 border-b border-slate-100 pb-2.5">
            <CustomIcon name="hall" className="h-4 w-4" />
            Gate Threshold Monitor
          </div>
          {gateStats.length === 0 ? (
            <p className="text-xs text-slate-500 py-4">
              Activate cameras for {temple.name} to track gate capacities in real time.
            </p>
          ) : (
            <div className="grid gap-3.5 sm:grid-cols-2">
              {gateStats.map((g) => (
                <div
                  key={g.posting}
                  className={`rounded-xl border p-3.5 ${
                    g.alert_level === "critical"
                      ? "border-red-200 bg-red-50/70"
                      : g.alert_level === "warning"
                      ? "border-orange-200 bg-orange-50/70"
                      : "border-slate-200 bg-slate-50/70"
                  }`}
                >
                  <div className="flex items-center justify-between">
                    <span className="text-xs font-bold text-slate-900">{g.posting}</span>
                    <span
                      className={`rounded-full border px-2 py-0.5 text-[10px] font-bold uppercase ${
                        g.alert_level === "critical"
                          ? "border-red-200 bg-white text-red-700"
                          : g.alert_level === "warning"
                          ? "border-orange-200 bg-white text-orange-700"
                          : "border-emerald-200 bg-white text-emerald-700"
                      }`}
                    >
                      {g.alert_level}
                    </span>
                  </div>
                  <div className="mt-1.5 text-lg font-bold tabular-nums text-slate-900">
                    {g.gate_load}{" "}
                    <span className="text-xs font-normal text-slate-500">
                      / {g.gate_capacity} ({g.pct}%)
                    </span>
                  </div>
                  <div className="mt-1 text-[11px] font-mono text-slate-500">
                    {g.active_count}/{g.camera_count} active • IN {g.entries} • OUT {g.exits}
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>

      {/* Alert Ledger */}
      <div className="rounded-2xl border border-slate-200/90 bg-white p-5 space-y-3.5 shadow-[0_2px_10px_rgba(15,23,42,0.03)]">
        <div className="flex flex-wrap items-center justify-between gap-2 border-b border-slate-100 pb-3">
          <h3 className="text-xs font-bold uppercase tracking-wider text-slate-800">
            Security Alert Ledger ({filteredAlerts.length})
          </h3>
          <div className="flex items-center gap-1.5">
            {["all", "Active", "Acknowledged", "Resolved"].map((st) => (
              <button
                key={st}
                type="button"
                onClick={() => setStatusFilter(st)}
                className={`rounded-full border px-3 py-1 text-xs font-bold transition ${
                  statusFilter === st
                    ? "border-blue-600 bg-blue-600 text-white"
                    : "border-slate-200 bg-slate-50 text-slate-600 hover:bg-slate-100"
                }`}
              >
                {st === "all" ? "All" : st}
              </button>
            ))}
          </div>
        </div>

        <div className="space-y-2.5">
          {filteredAlerts.length === 0 ? (
            <p className="py-6 text-center text-xs text-slate-400">
              No security alerts recorded for {temple.id}.
            </p>
          ) : (
            filteredAlerts.map((a) => (
              <div
                key={a.id}
                className={`flex flex-wrap items-center justify-between gap-3 rounded-xl border p-3.5 ${
                  a.status === "Active" && a.severity === "Critical"
                    ? "border-red-200 bg-red-50/60"
                    : a.status === "Active"
                    ? "border-orange-200 bg-orange-50/60"
                    : "border-slate-200 bg-slate-50/60"
                }`}
              >
                <div className="space-y-1">
                  <div className="flex flex-wrap items-center gap-2">
                    <span
                      className={`inline-flex items-center gap-1.5 rounded-full border px-2.5 py-0.5 text-[10px] font-bold uppercase ${
                        a.severity === "Critical"
                          ? "border-red-200 bg-red-100 text-red-700"
                          : "border-orange-200 bg-orange-100 text-orange-700"
                      }`}
                    >
                      <CustomIcon name="securityGuard" className="h-3.5 w-3.5" />
                      {a.severity}
                    </span>
                    <span className="text-sm font-bold text-slate-900">{a.location}</span>
                    <span className="rounded-full border border-slate-200 bg-white px-2 py-0.5 text-[10px] font-semibold text-slate-500">
                      {a.source === "auto" ? "Auto" : "Manual"}
                    </span>
                    <span
                      className={`rounded-full border px-2 py-0.5 text-[10px] font-bold uppercase ${
                        a.status === "Resolved"
                          ? "border-emerald-200 bg-emerald-50 text-emerald-700"
                          : a.status === "Acknowledged"
                          ? "border-blue-200 bg-blue-50 text-blue-700"
                          : "border-red-200 bg-white text-red-600"
                      }`}
                    >
                      {a.status}
                    </span>
                  </div>
                  <p className="text-xs text-slate-700">{a.instruction}</p>
                  <p className="text-[11px] text-slate-500 font-mono">
                    Load {a.currentCount}/{a.threshold} •{" "}
                    {a.createdAtMs ? new Date(a.createdAtMs).toLocaleString() : "Now"}
                  </p>
                </div>

                <div className="flex items-center gap-2">
                  {a.status === "Active" && (
                    <button
                      type="button"
                      onClick={() => handleStatusChange(a, "Acknowledged")}
                      className="rounded-xl border border-blue-200 bg-white px-3 py-1.5 text-xs font-bold text-blue-700 hover:bg-blue-50"
                    >
                      Acknowledge
                    </button>
                  )}
                  {a.status !== "Resolved" && (
                    <button
                      type="button"
                      onClick={() => handleStatusChange(a, "Resolved")}
                      className="inline-flex items-center gap-1 rounded-xl bg-emerald-600 px-3 py-1.5 text-xs font-bold text-white hover:bg-emerald-700"
                    >
                      <span>&#10003;</span>
                      Resolve
                    </button>
                  )}
                </div>
              </div>
            ))
          )}
        </div>
      </div>
    </div>
  );
}
