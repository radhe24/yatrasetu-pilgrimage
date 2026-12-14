import React, { useState } from "react";
import { Building2, Check, MapPin, Plus, Users, X } from "lucide-react";

export default function TempleSelectorModal({
  isOpen,
  temples,
  activeTempleId,
  onSelectTemple,
  onCreateTemple,
  onClose
}) {
  const [creating, setCreating] = useState(false);
  const [name, setName] = useState("");
  const [code, setCode] = useState("");
  const [location, setLocation] = useState("");
  const [maxCapacity, setMaxCapacity] = useState("500");
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  if (!isOpen) return null;

  const handleCreate = async (e) => {
    e.preventDefault();
    if (!name.trim()) {
      setError("Temple name is required.");
      return;
    }
    setSaving(true);
    setError("");
    try {
      await onCreateTemple({
        name: name.trim(),
        code: code.trim(),
        location: location.trim(),
        maxCapacity: Number(maxCapacity) || 500
      });
      setName("");
      setCode("");
      setLocation("");
      setMaxCapacity("500");
      setCreating(false);
      onClose();
    } catch (err) {
      setError(err.message || "Failed to create temple.");
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4">
      <div className="flex max-h-[88vh] w-full max-w-2xl flex-col overflow-hidden rounded border border-slate-300 bg-white shadow-xl">
        <div className="flex items-center justify-between border-b border-slate-200 bg-blue-700 px-4 py-3 text-white">
          <div className="flex items-center gap-2.5">
            <Building2 className="h-4 w-4 text-orange-300" />
            <div>
              <h2 className="text-sm font-bold">Temple Scope Directory</h2>
              <p className="text-[11px] text-blue-100">
                Firestore Isolation Path: temples/{"{templeId}"}/...
              </p>
            </div>
          </div>
          <button
            type="button"
            onClick={onClose}
            className="rounded p-1 text-blue-100 hover:bg-blue-800 hover:text-white"
          >
            <X className="h-4 w-4" />
          </button>
        </div>

        <div className="flex-1 overflow-y-auto p-4 space-y-4 bg-slate-50">
          <div className="flex items-center justify-between">
            <span className="text-[11px] font-bold uppercase tracking-wider text-slate-600">
              Configured Temples ({temples.length})
            </span>
            <button
              type="button"
              onClick={() => {
                setCreating((v) => !v);
                setError("");
              }}
              className="inline-flex items-center gap-1 rounded bg-orange-600 px-3 py-1.5 text-xs font-bold text-white hover:bg-orange-700"
            >
              <Plus className="h-3.5 w-3.5" />
              {creating ? "Back to Directory" : "Register Temple"}
            </button>
          </div>

          {creating ? (
            <form
              onSubmit={handleCreate}
              className="space-y-3 rounded border border-slate-300 bg-white p-4"
            >
              <div>
                <label className="block text-xs font-bold text-slate-700">Temple Name</label>
                <input
                  type="text"
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                  placeholder="e.g., Sri Padmavathi Ammavari Temple"
                  className="mt-1 w-full rounded border border-slate-300 bg-white px-3 py-1.5 text-sm text-slate-900 focus:border-blue-600 focus:outline-none"
                />
              </div>
              <div className="grid gap-3 sm:grid-cols-3">
                <div>
                  <label className="block text-xs font-bold text-slate-700">Code</label>
                  <input
                    type="text"
                    value={code}
                    onChange={(e) => setCode(e.target.value)}
                    placeholder="TPTM"
                    maxLength={8}
                    className="mt-1 w-full rounded border border-slate-300 bg-white px-3 py-1.5 font-mono text-xs uppercase text-slate-900 focus:border-blue-600 focus:outline-none"
                  />
                </div>
                <div>
                  <label className="block text-xs font-bold text-slate-700">Location</label>
                  <input
                    type="text"
                    value={location}
                    onChange={(e) => setLocation(e.target.value)}
                    placeholder="Tiruchanur, AP"
                    className="mt-1 w-full rounded border border-slate-300 bg-white px-3 py-1.5 text-xs text-slate-900 focus:border-blue-600 focus:outline-none"
                  />
                </div>
                <div>
                  <label className="block text-xs font-bold text-slate-700">Max Capacity</label>
                  <input
                    type="number"
                    min={10}
                    value={maxCapacity}
                    onChange={(e) => setMaxCapacity(e.target.value)}
                    className="mt-1 w-full rounded border border-slate-300 bg-white px-3 py-1.5 font-mono text-xs text-slate-900 focus:border-blue-600 focus:outline-none"
                  />
                </div>
              </div>
              {error && (
                <div className="rounded border border-red-300 bg-red-50 px-3 py-2 text-xs text-red-800">
                  {error}
                </div>
              )}
              <div className="flex justify-end gap-2 pt-1">
                <button
                  type="button"
                  onClick={() => setCreating(false)}
                  className="rounded border border-slate-300 bg-white px-3 py-1.5 text-xs font-semibold text-slate-700 hover:bg-slate-50"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={saving}
                  className="rounded bg-blue-700 px-4 py-1.5 text-xs font-bold text-white hover:bg-blue-800 disabled:opacity-50"
                >
                  {saving ? "Creating..." : "Create & Activate"}
                </button>
              </div>
            </form>
          ) : (
            <div className="grid gap-2 sm:grid-cols-2">
              {temples.map((t) => {
                const selected = t.id === activeTempleId;
                return (
                  <button
                    key={t.id}
                    type="button"
                    onClick={() => {
                      onSelectTemple(t.id);
                      onClose();
                    }}
                    className={`flex flex-col justify-between rounded border p-3 text-left transition ${
                      selected
                        ? "border-blue-700 bg-blue-50"
                        : "border-slate-300 bg-white hover:border-blue-400"
                    }`}
                  >
                    <div className="flex items-start justify-between gap-2">
                      <div className="min-w-0">
                        <div className="flex items-center gap-1.5">
                          <span className="rounded border border-orange-300 bg-orange-50 px-1.5 py-0.5 font-mono text-[10px] font-bold text-orange-800">
                            {t.code}
                          </span>
                          <span className="truncate text-[13px] font-bold text-slate-900">
                            {t.name}
                          </span>
                        </div>
                        <div className="mt-1 flex items-center gap-1 text-xs text-slate-500">
                          <MapPin className="h-3 w-3 shrink-0" />
                          <span className="truncate">{t.location}</span>
                        </div>
                      </div>
                      {selected && <Check className="h-4 w-4 text-blue-700 shrink-0" />}
                    </div>

                    <div className="mt-2.5 flex items-center justify-between text-[11px] text-slate-500 border-t border-slate-200 pt-1.5">
                      <span className="font-mono">{t.id}</span>
                      <span className="inline-flex items-center gap-1 font-semibold text-slate-700">
                        <Users className="h-3 w-3 text-blue-700" />
                        Cap {t.maxCapacity}
                      </span>
                    </div>
                  </button>
                );
              })}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
