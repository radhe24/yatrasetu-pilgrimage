import React from "react";
import cctvCameraPng from "../assets/icons/cctv-camera.png";
import diyaMp4 from "../assets/icons/diya.mp4";
import entryPng from "../assets/icons/entry.png";
import exitPng from "../assets/icons/exit.png";
import hallPng from "../assets/icons/hall.png";
import padlockPng from "../assets/icons/padlock.png";
import peoplePng from "../assets/icons/people.png";
import prayingHandsPng from "../assets/icons/praying-hands.png";
import securityGuardPng from "../assets/icons/security-guard.png";
import tasbihPng from "../assets/icons/tasbih.png";
import templePng from "../assets/icons/temple.png";
import ticketPng from "../assets/icons/ticket.png";

export const ICONS = {
  cctv: cctvCameraPng,
  entry: entryPng,
  exit: exitPng,
  hall: hallPng,
  padlock: padlockPng,
  people: peoplePng,
  prayingHands: prayingHandsPng,
  securityGuard: securityGuardPng,
  tasbih: tasbihPng,
  temple: templePng,
  ticket: ticketPng
};

export function CustomIcon({ name, alt = "", className = "h-5 w-5" }) {
  const src = ICONS[name] || templePng;
  return (
    <img
      src={src}
      alt={alt || name}
      draggable={false}
      className={`object-contain select-none shrink-0 ${className}`}
    />
  );
}

export function DiyaBadge({ className = "h-9 w-9" }) {
  return (
    <video
      src={diyaMp4}
      autoPlay
      loop
      muted
      playsInline
      aria-label="Sacred Diya"
      className={`object-contain select-none shrink-0 mix-blend-multiply ${className}`}
    />
  );
}
