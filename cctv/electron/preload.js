const { contextBridge, ipcRenderer } = require("electron");

function onChannel(channel, callback) {
  const listener = (_event, ...args) => callback(...args);
  ipcRenderer.on(channel, listener);
  return () => ipcRenderer.removeListener(channel, listener);
}

contextBridge.exposeInMainWorld("templeAPI", {
  getBackendConfig: () => ipcRenderer.invoke("app:getBackendConfig"),
  getBackendLogs: () => ipcRenderer.invoke("app:getBackendLogs"),
  restartBackend: () => ipcRenderer.invoke("app:restartBackend"),

  getActiveTemple: () => ipcRenderer.invoke("temple:getActive"),
  setActiveTemple: (info) => ipcRenderer.invoke("temple:setActive", info),
  openCameraConfig: (info) => ipcRenderer.invoke("temple:openCameraConfig", info),
  notifyCamerasUpdated: (templeId) => ipcRenderer.invoke("temple:notifyCamerasUpdated", templeId),

  selectVideoFile: () => ipcRenderer.invoke("dialog:selectVideoFile"),
  saveProfileJson: (defaultName, data) => ipcRenderer.invoke("dialog:saveProfileJson", defaultName, data),
  openProfileJson: () => ipcRenderer.invoke("dialog:openProfileJson"),

  onBackendLog: (cb) => onChannel("backend:log", cb),
  onActiveTempleChanged: (cb) => onChannel("temple:active-changed", cb),
  onCamerasUpdated: (cb) => onChannel("temple:cameras-updated", cb),
  onMenuOpenTempleModal: (cb) => onChannel("menu:open-temple-modal", cb),
  onMenuSwitchTempleLogout: (cb) => onChannel("menu:switch-temple-logout", cb),
  onMenuResetCounters: (cb) => onChannel("menu:reset-counters", cb)
});
