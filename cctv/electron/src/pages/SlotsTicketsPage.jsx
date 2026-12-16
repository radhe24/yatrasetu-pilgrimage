import React, { useMemo, useState } from "react";
import { CustomIcon } from "../components/AppIcons";
import {
  issueTicket,
  saveTimeSlot,
  seedStarterTimeSlots,
  transitionTicketStatus
} from "../firebase/templeService";

export default function SlotsTicketsPage({ temple, slots, tickets }) {
  const [slotForm, setSlotForm] = useState({
    id: null,
    label: "",
    startTime: "08:00",
    endTime: "10:00",
    capacity: 200,
    status: "Open"
  });
  const [ticketForm, setTicketForm] = useState({
    pilgrimName: "",
    phone: "",
    partySize: 1,
    slotId: ""
  });
  const [slotFilter, setSlotFilter] = useState("all");
  const [statusFilter, setStatusFilter] = useState("all");
  const [searchText, setSearchText] = useState("");
  const [busy, setBusy] = useState(false);
  const [feedback, setFeedback] = useState({ msg: "", error: false });

  const activeSlotId = ticketForm.slotId || slots[0]?.id || "";

  const filteredTickets = useMemo(() => {
    const q = searchText.trim().toLowerCase();
    return tickets.filter((t) => {
      if (slotFilter !== "all" && t.slotId !== slotFilter) return false;
      if (statusFilter !== "all" && t.status !== statusFilter) return false;
      if (q) {
        const hay = `${t.ticketCode || ""} ${t.pilgrimName || ""} ${t.phone || ""} ${t.source || ""}`.toLowerCase();
        if (!hay.includes(q)) return false;
      }
      return true;
    });
  }, [tickets, slotFilter, statusFilter, searchText]);

  const totalBookedAcrossSlots = useMemo(
    () => slots.reduce((acc, s) => acc + Number(s.bookedCount || 0), 0),
    [slots]
  );
  const mobileTicketsCount = useMemo(
    () => tickets.filter((t) => String(t.source || "").toLowerCase().includes("mobile")).length,
    [tickets]
  );

  const handleSaveSlot = async (e) => {
    e.preventDefault();
    if (!slotForm.label.trim()) return;
    setBusy(true);
    setFeedback({ msg: "", error: false });
    try {
      await saveTimeSlot(temple.id, slotForm, slotForm.id);
      setSlotForm({ id: null, label: "", startTime: "08:00", endTime: "10:00", capacity: 200, status: "Open" });
      setFeedback({ msg: "Time slot saved.", error: false });
    } catch (err) {
      setFeedback({ msg: err.message, error: true });
    } finally {
      setBusy(false);
    }
  };

  const handleSeedSlots = async () => {
    setBusy(true);
    try {
      await seedStarterTimeSlots(temple.id, temple.maxCapacity);
      setFeedback({ msg: "Starter darshan slots created.", error: false });
    } catch (err) {
      setFeedback({ msg: err.message, error: true });
    } finally {
      setBusy(false);
    }
  };

  const handleIssueTicket = async (e) => {
    e.preventDefault();
    if (!ticketForm.pilgrimName.trim() || !activeSlotId) {
      setFeedback({ msg: "Pilgrim name and time slot are required.", error: true });
      return;
    }
    setBusy(true);
    setFeedback({ msg: "", error: false });
    try {
      const slotObj = slots.find((s) => s.id === activeSlotId);
      const res = await issueTicket(temple.id, {
        ...ticketForm,
        slotId: activeSlotId,
        slotLabel: slotObj?.label || activeSlotId
      });
      setTicketForm((f) => ({ ...f, pilgrimName: "", phone: "", partySize: 1 }));
      setFeedback({ msg: `Issued ticket ${res.ticketCode}`, error: false });
    } catch (err) {
      setFeedback({ msg: err.message, error: true });
    } finally {
      setBusy(false);
    }
  };

  const handleTransition = async (ticket, nextStatus) => {
    try {
      await transitionTicketStatus(temple.id, ticket, nextStatus);
    } catch (err) {
      setFeedback({ msg: err.message, error: true });
    }
  };

  return (
    <div className="space-y-5">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="flex items-center gap-3">
          <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-orange-50 border border-orange-100 p-1.5">
            <CustomIcon name="ticket" className="h-7 w-7" />
          </div>
          <div>
            <h2 className="text-base font-bold text-slate-900">
              Time Slots &amp; Ticketing — {temple.name}
            </h2>
            <p className="text-xs font-mono text-slate-500">
              temples/{temple.id}/time_slots &amp; tickets
            </p>
          </div>
        </div>
        {slots.length === 0 && (
          <button
            type="button"
            onClick={handleSeedSlots}
            disabled={busy}
            className="rounded-xl bg-orange-500 px-3.5 py-2 text-xs font-bold text-white hover:bg-orange-600 shadow-sm transition"
          >
            Initialize Starter Slots
          </button>
        )}
      </div>

      {feedback.msg && (
        <div
          className={`rounded-xl border px-3.5 py-2.5 text-xs font-semibold ${
            feedback.error
              ? "border-red-200 bg-red-50 text-red-700"
              : "border-emerald-200 bg-emerald-50 text-emerald-700"
          }`}
        >
          {feedback.msg}
        </div>
      )}

      <div className="grid gap-5 lg:grid-cols-12">
        <div className="lg:col-span-8 space-y-3">
          <div className="flex flex-wrap items-center justify-between gap-2 px-0.5">
            <h3 className="text-xs font-bold uppercase tracking-wider text-slate-500">
              Configured Time Slots ({slots.length}) · Total Booked: {totalBookedAcrossSlots}
            </h3>
            <span className="rounded-full border border-emerald-200 bg-emerald-50 px-2.5 py-0.5 text-[11px] font-bold text-emerald-700">
              Mobile App Tickets: {mobileTicketsCount}
            </span>
          </div>
          <div className="grid gap-3.5 sm:grid-cols-2 xl:grid-cols-3">
            {slots.map((slot) => {
              const cap = Math.max(1, Number(slot.capacity || 1));
              const booked = Number(slot.bookedCount || 0);
              const checked = Number(slot.checkedInCount || 0);
              const pct = Math.min(100, Math.round((booked / cap) * 100));
              return (
                <div
                  key={slot.id}
                  className="rounded-2xl border border-slate-200/90 bg-white p-4 flex flex-col justify-between space-y-3 shadow-[0_2px_10px_rgba(15,23,42,0.03)]"
                >
                  <div>
                    <div className="flex items-start justify-between gap-2">
                      <span className="text-sm font-bold text-slate-900">{slot.label}</span>
                      <span
                        className={`rounded-full border px-2 py-0.5 text-[10px] font-bold uppercase ${
                          slot.status === "Full" || slot.status === "Closed"
                            ? "border-red-200 bg-red-50 text-red-700"
                            : slot.status === "Filling Fast"
                            ? "border-orange-200 bg-orange-50 text-orange-700"
                            : "border-emerald-200 bg-emerald-50 text-emerald-700"
                        }`}
                      >
                        {slot.status || "Open"}
                      </span>
                    </div>
                    <div className="mt-1.5 flex items-center gap-2 text-xs text-slate-500 font-mono">
                      <CustomIcon name="tasbih" className="h-4 w-4" />
                      {slot.startTime} – {slot.endTime}
                    </div>
                  </div>

                  <div className="space-y-1.5">
                    <div className="flex justify-between text-xs tabular-nums">
                      <span className="text-slate-600">Booked: {booked}/{cap}</span>
                      <span className="font-bold text-blue-700">Checked-In: {checked}</span>
                    </div>
                    <div className="h-2 w-full overflow-hidden rounded-full bg-slate-100">
                      <div
                        className="h-full rounded-full bg-orange-500 transition-all duration-300"
                        style={{ width: `${pct}%` }}
                      />
                    </div>
                  </div>

                  <button
                    type="button"
                    onClick={() =>
                      setSlotForm({
                        id: slot.id,
                        label: slot.label,
                        startTime: slot.startTime,
                        endTime: slot.endTime,
                        capacity: slot.capacity,
                        status: slot.status || "Open"
                      })
                    }
                    className="w-full rounded-xl border border-slate-200 bg-slate-50 py-1.5 text-xs font-bold text-slate-700 hover:border-blue-300 hover:bg-blue-50 hover:text-blue-700 transition"
                  >
                    Edit Slot
                  </button>
                </div>
              );
            })}
          </div>
        </div>

        <form
          onSubmit={handleSaveSlot}
          className="lg:col-span-4 rounded-2xl border border-slate-200/90 bg-white p-5 space-y-3.5 h-fit shadow-[0_2px_10px_rgba(15,23,42,0.03)]"
        >
          <div className="flex items-center gap-2 text-xs font-bold uppercase tracking-wider text-slate-800 border-b border-slate-100 pb-2.5">
            <CustomIcon name="tasbih" className="h-5 w-5" />
            {slotForm.id ? "Update Time Slot" : "Add Time Slot"}
          </div>
          <input
            type="text"
            value={slotForm.label}
            onChange={(e) => setSlotForm({ ...slotForm, label: e.target.value })}
            placeholder="Slot Label (e.g., Special Entry 11 AM)"
            className="w-full rounded-xl border border-slate-200 bg-slate-50/70 px-3.5 py-2 text-xs text-slate-900 focus:border-blue-500 focus:bg-white focus:outline-none"
          />
          <div className="grid grid-cols-2 gap-2.5">
            <div>
              <label className="text-[11px] font-bold text-slate-600">Start</label>
              <input
                type="time"
                value={slotForm.startTime}
                onChange={(e) => setSlotForm({ ...slotForm, startTime: e.target.value })}
                className="mt-1 w-full rounded-xl border border-slate-200 bg-slate-50/70 px-3 py-1.5 text-xs focus:border-blue-500 focus:bg-white focus:outline-none"
              />
            </div>
            <div>
              <label className="text-[11px] font-bold text-slate-600">End</label>
              <input
                type="time"
                value={slotForm.endTime}
                onChange={(e) => setSlotForm({ ...slotForm, endTime: e.target.value })}
                className="mt-1 w-full rounded-xl border border-slate-200 bg-slate-50/70 px-3 py-1.5 text-xs focus:border-blue-500 focus:bg-white focus:outline-none"
              />
            </div>
          </div>
          <div className="grid grid-cols-2 gap-2.5">
            <div>
              <label className="text-[11px] font-bold text-slate-600">Capacity</label>
              <input
                type="number"
                min={1}
                value={slotForm.capacity}
                onChange={(e) => setSlotForm({ ...slotForm, capacity: Number(e.target.value) })}
                className="mt-1 w-full rounded-xl border border-slate-200 bg-slate-50/70 px-3 py-1.5 font-mono text-xs focus:border-blue-500 focus:bg-white focus:outline-none"
              />
            </div>
            <div>
              <label className="text-[11px] font-bold text-slate-600">Status</label>
              <select
                value={slotForm.status}
                onChange={(e) => setSlotForm({ ...slotForm, status: e.target.value })}
                className="mt-1 w-full rounded-xl border border-slate-200 bg-slate-50/70 px-2.5 py-1.5 text-xs focus:border-blue-500 focus:bg-white focus:outline-none"
              >
                {["Open", "Filling Fast", "Full", "Closed"].map((s) => (
                  <option key={s} value={s}>
                    {s}
                  </option>
                ))}
              </select>
            </div>
          </div>
          <div className="flex gap-2">
            {slotForm.id && (
              <button
                type="button"
                onClick={() =>
                  setSlotForm({ id: null, label: "", startTime: "08:00", endTime: "10:00", capacity: 200, status: "Open" })
                }
                className="rounded-xl border border-slate-200 px-3 py-2 text-xs font-semibold text-slate-700"
              >
                Cancel
              </button>
            )}
            <button
              type="submit"
              disabled={busy || !slotForm.label.trim()}
              className="flex-1 rounded-xl bg-orange-500 py-2 text-xs font-bold text-white hover:bg-orange-600 disabled:opacity-50 shadow-sm transition"
            >
              {slotForm.id ? "Update Slot" : "Save Time Slot"}
            </button>
          </div>
        </form>
      </div>

      <div className="grid gap-5 lg:grid-cols-12">
        <form
          onSubmit={handleIssueTicket}
          className="lg:col-span-4 rounded-2xl border border-slate-200/90 bg-white p-5 space-y-3.5 h-fit shadow-[0_2px_10px_rgba(15,23,42,0.03)]"
        >
          <div className="flex items-center gap-2 text-xs font-bold uppercase tracking-wider text-slate-800 border-b border-slate-100 pb-2.5">
            <CustomIcon name="prayingHands" className="h-4 w-4" />
            Issue Pilgrim Ticket
          </div>

          <div>
            <label className="text-[11px] font-bold text-slate-600">Time Slot</label>
            <select
              value={activeSlotId}
              onChange={(e) => setTicketForm({ ...ticketForm, slotId: e.target.value })}
              className="mt-1 w-full rounded-xl border border-slate-200 bg-slate-50/70 px-3 py-2 text-xs focus:border-blue-500 focus:bg-white focus:outline-none"
            >
              {slots.length === 0 ? (
                <option value="">No slots available</option>
              ) : (
                slots.map((s) => (
                  <option key={s.id} value={s.id}>
                    {s.label} ({s.startTime}-{s.endTime}) • {s.bookedCount || 0}/{s.capacity}
                  </option>
                ))
              )}
            </select>
          </div>

          <div>
            <label className="text-[11px] font-bold text-slate-600">Primary Pilgrim Name</label>
            <input
              type="text"
              value={ticketForm.pilgrimName}
              onChange={(e) => setTicketForm({ ...ticketForm, pilgrimName: e.target.value })}
              placeholder="e.g., Ramesh Sharma"
              className="mt-1 w-full rounded-xl border border-slate-200 bg-slate-50/70 px-3.5 py-2 text-xs focus:border-blue-500 focus:bg-white focus:outline-none"
            />
          </div>

          <div className="grid grid-cols-2 gap-2.5">
            <div>
              <label className="text-[11px] font-bold text-slate-600">Phone</label>
              <input
                type="text"
                value={ticketForm.phone}
                onChange={(e) => setTicketForm({ ...ticketForm, phone: e.target.value })}
                placeholder="+91..."
                className="mt-1 w-full rounded-xl border border-slate-200 bg-slate-50/70 px-3 py-2 text-xs focus:border-blue-500 focus:bg-white focus:outline-none"
              />
            </div>
            <div>
              <label className="text-[11px] font-bold text-slate-600">Party Size</label>
              <input
                type="number"
                min={1}
                max={20}
                value={ticketForm.partySize}
                onChange={(e) => setTicketForm({ ...ticketForm, partySize: Number(e.target.value) })}
                className="mt-1 w-full rounded-xl border border-slate-200 bg-slate-50/70 px-3 py-2 font-mono text-xs focus:border-blue-500 focus:bg-white focus:outline-none"
              />
            </div>
          </div>

          <button
            type="submit"
            disabled={busy || !slots.length || !ticketForm.pilgrimName.trim()}
            className="flex w-full items-center justify-center gap-2 rounded-xl bg-blue-600 py-2.5 text-xs font-bold text-white hover:bg-blue-700 disabled:opacity-50 shadow-sm transition"
          >
            <CustomIcon name="ticket" className="h-4 w-4" />
            Issue Ticket
          </button>
        </form>

        <div className="lg:col-span-8 rounded-2xl border border-slate-200/90 bg-white p-5 space-y-3.5 shadow-[0_2px_10px_rgba(15,23,42,0.03)]">
          <div className="flex flex-wrap items-center justify-between gap-2.5 border-b border-slate-100 pb-3">
            <h3 className="text-xs font-bold uppercase tracking-wider text-slate-800">
              Ticket Ledger ({filteredTickets.length}/{tickets.length})
            </h3>
            <div className="flex flex-wrap items-center gap-2">
              <input
                type="text"
                value={searchText}
                onChange={(e) => setSearchText(e.target.value)}
                placeholder="Search code or name..."
                className="rounded-xl border border-slate-200 bg-slate-50 px-3 py-1.5 text-xs focus:border-blue-500 focus:bg-white focus:outline-none"
              />
              <select
                value={slotFilter}
                onChange={(e) => setSlotFilter(e.target.value)}
                className="rounded-xl border border-slate-200 bg-slate-50 px-3 py-1.5 text-xs"
              >
                <option value="all">All Slots</option>
                {slots.map((s) => (
                  <option key={s.id} value={s.id}>
                    {s.label}
                  </option>
                ))}
              </select>
              <select
                value={statusFilter}
                onChange={(e) => setStatusFilter(e.target.value)}
                className="rounded-xl border border-slate-200 bg-slate-50 px-3 py-1.5 text-xs"
              >
                <option value="all">All Status</option>
                <option value="Booked">Booked</option>
                <option value="Checked-In">Checked-In</option>
                <option value="Exited">Exited</option>
              </select>
            </div>
          </div>

          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead>
                <tr className="border-b border-slate-200 text-[11px] font-bold uppercase text-slate-500">
                  <th className="py-2.5 px-2.5">Code</th>
                  <th className="py-2.5 px-2.5">Pilgrim</th>
                  <th className="py-2.5 px-2.5">Slot</th>
                  <th className="py-2.5 px-2.5">Count</th>
                  <th className="py-2.5 px-2.5">Status</th>
                  <th className="py-2.5 px-2.5 text-right">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {filteredTickets.length === 0 ? (
                  <tr>
                    <td colSpan={6} className="py-8 text-center text-slate-400">
                      No tickets matching filter.
                    </td>
                  </tr>
                ) : (
                  filteredTickets.map((t) => (
                    <tr key={t.id} className="hover:bg-blue-50/30 transition">
                      <td className="py-2.5 px-2.5 font-mono font-bold text-blue-700">
                        {t.ticketCode}
                      </td>
                      <td className="py-2.5 px-2.5">
                        <div className="flex items-center gap-1.5">
                          <span className="font-semibold text-slate-900">{t.pilgrimName}</span>
                          {String(t.source || "").toLowerCase().includes("mobile") && (
                            <span className="rounded-full border border-indigo-200 bg-indigo-50 px-2 py-0.5 text-[9px] font-bold uppercase text-indigo-700">
                              Mobile App
                            </span>
                          )}
                        </div>
                        {t.phone && <div className="text-[10px] text-slate-500">{t.phone}</div>}
                      </td>
                      <td className="py-2.5 px-2.5 text-slate-600">{t.slotLabel}</td>
                      <td className="py-2.5 px-2.5 font-mono">{t.partySize || 1}</td>
                      <td className="py-2.5 px-2.5">
                        <span
                          className={`rounded-full border px-2.5 py-0.5 text-[10px] font-bold uppercase ${
                            t.status === "Checked-In"
                              ? "border-emerald-200 bg-emerald-50 text-emerald-700"
                              : t.status === "Exited"
                              ? "border-slate-200 bg-slate-100 text-slate-600"
                              : "border-blue-200 bg-blue-50 text-blue-700"
                          }`}
                        >
                          {t.status}
                        </span>
                      </td>
                      <td className="py-2.5 px-2.5 text-right space-x-1.5 whitespace-nowrap">
                        {t.status === "Booked" && (
                          <button
                            type="button"
                            onClick={() => handleTransition(t, "Checked-In")}
                            className="inline-flex items-center gap-1 rounded-xl bg-emerald-600 px-3 py-1 text-[11px] font-bold text-white hover:bg-emerald-700"
                          >
                            ✓ Check In
                          </button>
                        )}
                        {t.status === "Checked-In" && (
                          <button
                            type="button"
                            onClick={() => handleTransition(t, "Exited")}
                            className="inline-flex items-center gap-1 rounded-xl border border-blue-200 bg-blue-50 px-3 py-1 text-[11px] font-bold text-blue-700 hover:bg-blue-100"
                          >
                            Check Out
                          </button>
                        )}
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  );
}
