export const POSTING_PRESETS = [
  "Entry Cam",
  "Hall Cam",
  "Exit Cam",
  "Queue Cam",
  "Sanctum Gate",
  "Corridor Cam"
];

export const DUTY_OPTIONS = [
  {
    value: "count_entry",
    label: "Count Entry",
    shortLabel: "ENTRY",
    description: "Tracks people crossing into the temple and increments Total Entries.",
    badgeClass: "bg-emerald-50 text-emerald-700 border-emerald-200"
  },
  {
    value: "count_exit",
    label: "Count Exit",
    shortLabel: "EXIT",
    description: "Tracks people crossing out of the temple and increments Total Exits.",
    badgeClass: "bg-blue-50 text-blue-700 border-blue-200"
  },
  {
    value: "bidirectional",
    label: "Bidirectional Entry/Exit",
    shortLabel: "BI-DIR",
    description: "Tracks both entries & exits through one doorway using a two-line band.",
    badgeClass: "bg-orange-50 text-orange-700 border-orange-200"
  },
  {
    value: "count_present",
    label: "Count Present",
    shortLabel: "PRESENT",
    description: "Counts people currently visible in the camera view or ROI zone.",
    badgeClass: "bg-blue-50/70 text-blue-800 border-blue-200"
  }
];

export const DUTY_MAP = Object.fromEntries(DUTY_OPTIONS.map((d) => [d.value, d]));

export const ALERT_INSTRUCTION_PRESETS = [
  "Hold outer queue at Main Gate",
  "Open North Exit for rapid dispersal",
  "Divert incoming pilgrims to Queue Corridor",
  "Pause darshan entry until hall clears below 75%",
  "Deploy extra security volunteers at Sanctum Gate"
];

export const DEFAULT_CAMERA_FORM = {
  name: "",
  source: "0",
  posting: "Entry Cam",
  duty: "bidirectional",
  enabled: true,
  gateCapacity: 50,
  lineConfig: {
    orientation: "horizontal",
    line_outer: 0.38,
    line_inner: 0.62,
    direction: "forward"
  },
  roiConfig: {
    enabled: false,
    x1: 0.1,
    y1: 0.1,
    x2: 0.9,
    y2: 0.9
  }
};

export function parseBinaryFramePacket(arrayBuffer) {
  const view = new DataView(arrayBuffer);
  if (arrayBuffer.byteLength < 6) return null;
  const headerLen = view.getUint32(0, false);
  if (headerLen <= 0 || 4 + headerLen > arrayBuffer.byteLength) return null;
  const headerBytes = new Uint8Array(arrayBuffer, 4, headerLen);
  const headerJson = JSON.parse(new TextDecoder().decode(headerBytes));
  const jpegBytes = arrayBuffer.slice(4 + headerLen);
  return {
    meta: headerJson,
    blob: new Blob([jpegBytes], { type: "image/jpeg" })
  };
}
