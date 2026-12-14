import React from "react";
import { Camera, FolderOpen, Plus } from "lucide-react";
import CameraCard from "./CameraCard";

export default function CameraGrid({
  cameras,
  gridCols,
  registerFrameListener,
  onStart,
  onStop,
  onEdit,
  onDelete,
  onAddCamera,
  onOpenProfiles
}) {
  if (!cameras.length) {
    return (
      <div className="mx-auto mt-10 max-w-2xl rounded-2xl border border-dashed border-slate-800 bg-slate-900/40 p-10 text-center">
        <div className="mx-auto flex h-14 w-14 items-center justify-center rounded-2xl border border-slate-800 bg-slate-900 text-amber-400">
          <Camera className="h-7 w-7" />
        </div>
        <h2 className="mt-4 text-lg font-semibold text-slate-100">
          No Camera Feeds Configured
        </h2>
        <p className="mt-1.5 text-sm text-slate-400">
          Add an IP/DroidCam stream, RTSP feed, webcam index, or local test video—or load one
          of the built-in 2-camera or 3-camera temple presets.
        </p>
        <div className="mt-6 flex flex-wrap items-center justify-center gap-3">
          <button
            type="button"
            onClick={onAddCamera}
            className="inline-flex items-center gap-2 rounded-xl bg-amber-500 px-4 py-2 text-sm font-semibold text-slate-950 hover:bg-amber-400 transition"
          >
            <Plus className="h-4 w-4 stroke-[2.5]" />
            Add First Camera
          </button>
          <button
            type="button"
            onClick={onOpenProfiles}
            className="inline-flex items-center gap-2 rounded-xl border border-slate-700 bg-slate-900 px-4 py-2 text-sm font-medium text-slate-200 hover:bg-slate-800 transition"
          >
            <FolderOpen className="h-4 w-4 text-amber-400" />
            Load Temple Preset
          </button>
        </div>
      </div>
    );
  }

  let gridClass = "grid-cols-1 md:grid-cols-2";
  if (gridCols === 3) {
    gridClass = "grid-cols-1 md:grid-cols-2 2xl:grid-cols-3";
  } else if (gridCols === "auto") {
    if (cameras.length === 1) {
      gridClass = "grid-cols-1 max-w-4xl mx-auto";
    } else if (cameras.length <= 4) {
      gridClass = "grid-cols-1 lg:grid-cols-2";
    } else {
      gridClass = "grid-cols-1 md:grid-cols-2 2xl:grid-cols-3";
    }
  }

  return (
    <div className={`grid gap-4 ${gridClass}`}>
      {cameras.map((cam) => (
        <CameraCard
          key={cam.config.id}
          camera={cam}
          registerFrameListener={registerFrameListener}
          onStart={onStart}
          onStop={onStop}
          onEdit={onEdit}
          onDelete={onDelete}
        />
      ))}
    </div>
  );
}
