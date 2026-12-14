const { app, BrowserWindow, Menu, dialog, ipcMain } = require("electron");
const { spawn, execSync } = require("child_process");
const fs = require("fs");
const http = require("http");
const path = require("path");

const BACKEND_HOST = "127.0.0.1";
const BACKEND_PORT = Number(process.env.TEMPLE_BACKEND_PORT || 8765);
const HTTP_URL = `http://${BACKEND_HOST}:${BACKEND_PORT}`;
const WS_URL = `ws://${BACKEND_HOST}:${BACKEND_PORT}/ws/stream`;

let mainWindow = null;
let cameraConfigWindow = null;
let backendProcess = null;
let backendManaged = false;
const backendLogs = [];

let activeTemple = {
  templeId: "",
  templeName: "Select Temple"
};

function pushLog(stream, chunk) {
  const lines = String(chunk)
    .split(/\r?\n/)
    .map((l) => l.trimEnd())
    .filter(Boolean);
  for (const line of lines) {
    const entry = `[${new Date().toLocaleTimeString()}] [${stream}] ${line}`;
    backendLogs.push(entry);
    if (backendLogs.length > 150) {
      backendLogs.shift();
    }
    if (mainWindow && !mainWindow.isDestroyed()) {
      mainWindow.webContents.send("backend:log", entry);
    }
  }
}

function checkBackendHealth() {
  return new Promise((resolve) => {
    const req = http.get(`${HTTP_URL}/api/health`, { timeout: 1200 }, (res) => {
      res.resume();
      resolve(res.statusCode === 200);
    });
    req.on("error", () => resolve(false));
    req.on("timeout", () => {
      req.destroy();
      resolve(false);
    });
  });
}

async function ensureBackendRunning() {
  const alreadyAlive = await checkBackendHealth();
  if (alreadyAlive) {
    pushLog("system", `Connected to existing Python CV worker at ${HTTP_URL}`);
    return;
  }
  if (backendProcess) return;

  const rootDir = path.resolve(__dirname, "..");
  const scriptPath = path.join(rootDir, "python", "backend.py");
  const pythonBin = process.env.PYTHON_EXECUTABLE || "python";

  pushLog("system", `Launching Python CV worker: ${pythonBin} "${scriptPath}"`);
  backendManaged = true;
  backendProcess = spawn(
    pythonBin,
    [scriptPath, "--host", BACKEND_HOST, "--port", String(BACKEND_PORT)],
    {
      cwd: rootDir,
      windowsHide: true,
      env: {
        ...process.env,
        PYTHONUNBUFFERED: "1",
        YOLO_CONFIG_DIR: path.join(rootDir, ".ultralytics")
      }
    }
  );

  backendProcess.stdout.on("data", (d) => pushLog("stdout", d));
  backendProcess.stderr.on("data", (d) => pushLog("stderr", d));
  backendProcess.on("exit", (code, signal) => {
    pushLog("system", `Python CV worker exited (code=${code}, signal=${signal})`);
    backendProcess = null;
  });
  backendProcess.on("error", (err) => {
    pushLog("error", `Failed to start Python CV worker: ${err.message}`);
    backendProcess = null;
  });
}

function stopManagedBackend() {
  if (!backendManaged || !backendProcess) return;
  const pid = backendProcess.pid;
  try {
    if (process.platform === "win32" && pid) {
      execSync(`taskkill /pid ${pid} /T /F`, { stdio: "ignore" });
    } else {
      backendProcess.kill("SIGTERM");
    }
  } catch {
    // Already exited
  } finally {
    backendProcess = null;
  }
}

function openCameraConfigWindow() {
  if (!activeTemple.templeId) {
    if (mainWindow && !mainWindow.isDestroyed()) {
      dialog.showMessageBox(mainWindow, {
        type: "info",
        title: "Temple Sign-In Required",
        message: "Please sign in to a temple console before configuring its cameras."
      });
    }
    return;
  }
  if (cameraConfigWindow && !cameraConfigWindow.isDestroyed()) {
    cameraConfigWindow.focus();
    cameraConfigWindow.webContents.send("temple:active-changed", activeTemple);
    return;
  }

  cameraConfigWindow = new BrowserWindow({
    width: 1160,
    height: 820,
    minWidth: 920,
    minHeight: 620,
    backgroundColor: "#f8fafc",
    title: `Configure Cameras — ${activeTemple.templeName || activeTemple.templeId || "Temple"}`,
    autoHideMenuBar: true,
    webPreferences: {
      preload: path.join(__dirname, "preload.js"),
      contextIsolation: true,
      nodeIntegration: false
    }
  });

  const query = {
    mode: "camera-config",
    templeId: activeTemple.templeId || "",
    templeName: activeTemple.templeName || ""
  };

  const devUrl = process.env.VITE_DEV_SERVER_URL;
  if (devUrl) {
    const params = new URLSearchParams(query).toString();
    cameraConfigWindow.loadURL(`${devUrl}?${params}`);
  } else {
    cameraConfigWindow.loadFile(path.join(__dirname, "dist", "index.html"), { query });
  }

  cameraConfigWindow.on("closed", () => {
    cameraConfigWindow = null;
  });
}

function buildAppMenu() {
  const template = [
    {
      label: "File",
      submenu: [
        { role: "reload" },
        { type: "separator" },
        { role: "quit" }
      ]
    },
    {
      label: "Tools",
      submenu: [
        {
          label: "Configure Cameras...",
          accelerator: "CmdOrCtrl+K",
          click: () => openCameraConfigWindow()
        },
        {
          label: "Switch Temple / Sign Out...",
          accelerator: "CmdOrCtrl+T",
          click: () => {
            if (mainWindow && !mainWindow.isDestroyed()) {
              mainWindow.focus();
              mainWindow.webContents.send("menu:switch-temple-logout");
            }
          }
        },
        {
          label: "Reset Current Temple Counters",
          click: () => {
            if (mainWindow && !mainWindow.isDestroyed()) {
              mainWindow.focus();
              mainWindow.webContents.send("menu:reset-counters");
            }
          }
        },
        { type: "separator" },
        {
          label: "Toggle DevTools",
          accelerator: "F12",
          click: () => {
            const focused = BrowserWindow.getFocusedWindow() || mainWindow;
            if (focused && !focused.isDestroyed()) {
              focused.webContents.toggleDevTools();
            }
          }
        }
      ]
    }
  ];
  const menu = Menu.buildFromTemplate(template);
  Menu.setApplicationMenu(menu);
}

function createMainWindow() {
  mainWindow = new BrowserWindow({
    width: 1480,
    height: 940,
    minWidth: 1120,
    minHeight: 720,
    backgroundColor: "#f8fafc",
    title: "YatraSetu Temple Control — Multi-Temple Crowd & Ticketing Platform",
    autoHideMenuBar: false,
    webPreferences: {
      preload: path.join(__dirname, "preload.js"),
      contextIsolation: true,
      nodeIntegration: false
    }
  });

  const devUrl = process.env.VITE_DEV_SERVER_URL;
  if (devUrl) {
    mainWindow.loadURL(devUrl);
  } else {
    mainWindow.loadFile(path.join(__dirname, "dist", "index.html"));
  }

  mainWindow.on("closed", () => {
    mainWindow = null;
    if (cameraConfigWindow && !cameraConfigWindow.isDestroyed()) {
      cameraConfigWindow.close();
    }
  });
}

ipcMain.handle("app:getBackendConfig", () => ({
  httpUrl: HTTP_URL,
  wsUrl: WS_URL
}));

ipcMain.handle("app:getBackendLogs", () => [...backendLogs]);

ipcMain.handle("app:restartBackend", async () => {
  stopManagedBackend();
  await ensureBackendRunning();
  return { restarted: true };
});

ipcMain.handle("temple:getActive", () => activeTemple);

ipcMain.handle("temple:setActive", (_event, info) => {
  activeTemple = {
    templeId: String(info?.templeId || ""),
    templeName: String(info?.templeName || "Temple")
  };
  if (!activeTemple.templeId) {
    if (cameraConfigWindow && !cameraConfigWindow.isDestroyed()) {
      cameraConfigWindow.close();
    }
    return activeTemple;
  }
  if (cameraConfigWindow && !cameraConfigWindow.isDestroyed()) {
    cameraConfigWindow.setTitle(`Configure Cameras — ${activeTemple.templeName || activeTemple.templeId}`);
    cameraConfigWindow.webContents.send("temple:active-changed", activeTemple);
  }
  return activeTemple;
});

ipcMain.handle("temple:openCameraConfig", (_event, info) => {
  if (info?.templeId) {
    activeTemple = {
      templeId: String(info.templeId),
      templeName: String(info.templeName || info.templeId)
    };
  }
  openCameraConfigWindow();
  return { opened: true };
});

ipcMain.handle("temple:notifyCamerasUpdated", (_event, templeId) => {
  if (mainWindow && !mainWindow.isDestroyed()) {
    mainWindow.webContents.send("temple:cameras-updated", templeId);
  }
  return { ok: true };
});

ipcMain.handle("dialog:selectVideoFile", async (event) => {
  const win = BrowserWindow.fromWebContents(event.sender) || mainWindow;
  const result = await dialog.showOpenDialog(win, {
    title: "Select Video File Source",
    properties: ["openFile"],
    filters: [
      { name: "Video Files", extensions: ["mp4", "avi", "mkv", "mov", "webm", "m4v"] },
      { name: "All Files", extensions: ["*"] }
    ]
  });
  if (result.canceled || !result.filePaths.length) return null;
  return result.filePaths[0];
});

ipcMain.handle("dialog:saveProfileJson", async (event, defaultName, data) => {
  const win = BrowserWindow.fromWebContents(event.sender) || mainWindow;
  const defaultDir = path.resolve(__dirname, "..", "profiles");
  const safeName = String(defaultName || "temple_profile")
    .toLowerCase()
    .replace(/[^a-z0-9_-]+/g, "_");
  const result = await dialog.showSaveDialog(win, {
    title: "Export Camera Profile JSON",
    defaultPath: path.join(defaultDir, `${safeName}.json`),
    filters: [{ name: "JSON Profile", extensions: ["json"] }]
  });
  if (result.canceled || !result.filePath) return { saved: false };
  fs.writeFileSync(result.filePath, JSON.stringify(data, null, 2), "utf-8");
  return { saved: true, path: result.filePath };
});

ipcMain.handle("dialog:openProfileJson", async (event) => {
  const win = BrowserWindow.fromWebContents(event.sender) || mainWindow;
  const defaultDir = path.resolve(__dirname, "..", "profiles");
  const result = await dialog.showOpenDialog(win, {
    title: "Import Camera Profile JSON",
    defaultPath: fs.existsSync(defaultDir) ? defaultDir : undefined,
    properties: ["openFile"],
    filters: [{ name: "JSON Profile", extensions: ["json"] }]
  });
  if (result.canceled || !result.filePaths.length) return null;
  const raw = fs.readFileSync(result.filePaths[0], "utf-8");
  return {
    path: result.filePaths[0],
    data: JSON.parse(raw)
  };
});

app.whenReady().then(async () => {
  buildAppMenu();
  await ensureBackendRunning();
  createMainWindow();

  app.on("activate", () => {
    if (BrowserWindow.getAllWindows().length === 0) {
      createMainWindow();
    }
  });
});

app.on("before-quit", () => {
  stopManagedBackend();
});

app.on("window-all-closed", () => {
  if (process.platform !== "darwin") {
    app.quit();
  }
});
