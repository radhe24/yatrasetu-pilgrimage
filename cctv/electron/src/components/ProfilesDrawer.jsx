import React, { useState } from "react";
import { Download, FolderOpen, Play, Save, Trash2, Upload, X } from "lucide-react";

export default function ProfilesDrawer({
  isOpen,
  profiles,
  onClose,
  onSaveProfile,
  onLoadProfile,
  onDeleteProfile,
  onExportJson,
  onImportJson
}) {
  const [name, setName] = useState("");
  const [description, setDescription] = useState("");
  const [autoStart, setAutoStart] = useState(false);
  const [busy, setBusy] = useState(false);

  if (!isOpen) return null;

  const handleSave = async (e) => {
    e.preventDefault();
    if (!name.trim()) return;
    setBusy(true);
    try {
      await onSaveProfile(name.trim(), description.trim());
      setName("");
      setDescription("");
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex justify-end bg-slate-950/75 backdrop-blur-sm">
      <div className="flex h-full w-full max-w-md flex-col border-l border-slate-800 bg-slate-900 shadow-2xl">
        {/* Header */}
        <div className="flex items-center justify-between border-b border-slate-800 px-5 py-4">
          <div className="flex items-center gap-2">
            <FolderOpen className="h-5 w-5 text-amber-400" />
            <div>
              <h2 className="text-base font-semibold text-slate-100">Camera Profiles</h2>
              <p className="text-xs text-slate-400">
                Save &amp; reload 2-cam or 3-cam temple JSON presets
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

        <div className="flex-1 space-y-5 overflow-y-auto p-5">
          {/* Save Current Setup */}
          <form
            onSubmit={handleSave}
            className="space-y-3 rounded-xl border border-slate-800 bg-slate-950/70 p-4"
          >
            <div className="text-xs font-semibold uppercase tracking-wider text-slate-300">
              Save Current Camera Setup
            </div>
            <input
              type="text"
              value={name}
              onChange={(e) => setName(e.target.value)}
              placeholder="Profile name (e.g., Weekend 3-Cam Setup)"
              className="w-full rounded-lg border border-slate-700 bg-slate-900 px-3 py-2 text-xs text-slate-100 placeholder:text-slate-600 focus:border-amber-500 focus:outline-none"
            />
            <input
              type="text"
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              placeholder="Optional notes (e.g., Main gate + hall + exit)"
              className="w-full rounded-lg border border-slate-700 bg-slate-900 px-3 py-2 text-xs text-slate-100 placeholder:text-slate-600 focus:border-amber-500 focus:outline-none"
            />
            <button
              type="submit"
              disabled={busy || !name.trim()}
              className="flex w-full items-center justify-center gap-1.5 rounded-lg bg-amber-500 px-3 py-2 text-xs font-semibold text-slate-950 hover:bg-amber-400 disabled:opacity-50 transition"
            >
              <Save className="h-3.5 w-3.5" />
              Save Profile to Disk
            </button>
          </form>

          {/* Import / Export JSON */}
          <div className="grid grid-cols-2 gap-2.5">
            <button
              type="button"
              onClick={() => onImportJson(autoStart)}
              className="flex items-center justify-center gap-1.5 rounded-xl border border-slate-700 bg-slate-800 px-3 py-2 text-xs font-medium text-slate-200 hover:bg-slate-700 transition"
            >
              <Upload className="h-3.5 w-3.5 text-sky-400" />
              Import JSON...
            </button>
            <button
              type="button"
              onClick={onExportJson}
              className="flex items-center justify-center gap-1.5 rounded-xl border border-slate-700 bg-slate-800 px-3 py-2 text-xs font-medium text-slate-200 hover:bg-slate-700 transition"
            >
              <Download className="h-3.5 w-3.5 text-emerald-400" />
              Export JSON...
            </button>
          </div>

          <label className="flex items-center gap-2 rounded-lg border border-slate-800 bg-slate-950/60 px-3 py-2 text-xs text-slate-300 cursor-pointer">
            <input
              type="checkbox"
              checked={autoStart}
              onChange={(e) => setAutoStart(e.target.checked)}
              className="h-4 w-4 accent-amber-500"
            />
            Auto-start all cameras immediately when loading a profile
          </label>

          {/* Saved Profiles List */}
          <div className="space-y-2.5">
            <div className="text-xs font-semibold uppercase tracking-wider text-slate-400">
              Saved Presets ({profiles.length})
            </div>
            {profiles.length === 0 ? (
              <p className="rounded-xl border border-dashed border-slate-800 p-4 text-center text-xs text-slate-500">
                No saved profiles found in profiles/
              </p>
            ) : (
              profiles.map((p) => (
                <div
                  key={p.filename}
                  className="rounded-xl border border-slate-800 bg-slate-950/75 p-3.5"
                >
                  <div className="flex items-start justify-between gap-2">
                    <div className="min-w-0">
                      <div className="truncate text-sm font-semibold text-slate-100">{p.name}</div>
                      <div className="mt-0.5 text-[11px] text-slate-400">
                        {p.camera_count} camera{p.camera_count === 1 ? "" : "s"} •{" "}
                        <span className="font-mono text-slate-500">{p.filename}</span>
                      </div>
                      {p.description && (
                        <p className="mt-1 text-xs text-slate-400">{p.description}</p>
                      )}
                    </div>
                  </div>
                  <div className="mt-3 flex items-center justify-end gap-2">
                    <button
                      type="button"
                      onClick={() => onDeleteProfile(p.filename)}
                      className="inline-flex items-center gap-1 rounded-lg border border-slate-800 bg-slate-900 px-2.5 py-1 text-xs text-slate-400 hover:border-rose-500/40 hover:text-rose-300 transition"
                    >
                      <Trash2 className="h-3 w-3" />
                      Delete
                    </button>
                    <button
                      type="button"
                      onClick={() => onLoadProfile(p.filename, autoStart)}
                      className="inline-flex items-center gap-1 rounded-lg bg-emerald-500/90 px-3 py-1 text-xs font-semibold text-slate-950 hover:bg-emerald-400 transition"
                    >
                      <Play className="h-3 w-3 fill-current" />
                      Load Preset
                    </button>
                  </div>
                </div>
              ))
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
