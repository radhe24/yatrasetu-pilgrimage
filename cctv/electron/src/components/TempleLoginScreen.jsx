import React, { useEffect, useState } from "react";
import { Building2, Eye, EyeOff, KeyRound, Lock, PlusCircle, ShieldCheck } from "lucide-react";

export default function TempleLoginScreen({
  temples,
  firestoreConnected,
  wsConnected,
  onSignIn,
  onRegisterTemple
}) {
  const [mode, setMode] = useState("login");
  const [selectedTempleId, setSelectedTempleId] = useState("");
  const [username, setUsername] = useState("admin");
  const [password, setPassword] = useState("");
  const [showPass, setShowPass] = useState(false);
  const [rememberMe, setRememberMe] = useState(true);

  const [regForm, setRegForm] = useState({
    name: "",
    code: "",
    location: "",
    maxCapacity: "500",
    username: "admin",
    password: "",
    confirmPassword: ""
  });

  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    if (!selectedTempleId && temples.length > 0) {
      setSelectedTempleId(temples[0].id);
    }
  }, [temples, selectedTempleId]);

  const selectedTemple = temples.find((t) => t.id === selectedTempleId) || null;

  const handleLogin = async (e) => {
    e.preventDefault();
    if (!selectedTempleId) {
      setError("Please select a temple.");
      return;
    }
    setBusy(true);
    setError("");
    try {
      await onSignIn({
        templeId: selectedTempleId,
        username: username.trim(),
        password,
        rememberMe
      });
    } catch (err) {
      setError(err.message || "Authentication failed.");
    } finally {
      setBusy(false);
    }
  };

  const handleRegister = async (e) => {
    e.preventDefault();
    if (!regForm.name.trim()) {
      setError("Temple name is required.");
      return;
    }
    if (!regForm.username.trim() || regForm.password.length < 4) {
      setError("Operator username and password (min 4 chars) are required.");
      return;
    }
    if (regForm.password !== regForm.confirmPassword) {
      setError("Passwords do not match.");
      return;
    }
    setBusy(true);
    setError("");
    try {
      await onRegisterTemple({
        name: regForm.name.trim(),
        code: regForm.code.trim(),
        location: regForm.location.trim(),
        maxCapacity: Number(regForm.maxCapacity) || 500,
        username: regForm.username.trim(),
        password: regForm.password,
        rememberMe
      });
    } catch (err) {
      setError(err.message || "Registration failed.");
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="min-h-screen bg-[#f5f7fb] text-slate-900 flex flex-col">
      {/* Subtle Top Signature Accent Line */}
      <div className="h-1 w-full bg-gradient-to-r from-blue-700 via-blue-600 to-orange-500" />

      {/* Header */}
      <header className="border-b border-slate-200/80 bg-white px-6 py-3.5 flex flex-wrap items-center justify-between gap-3">
        <div className="flex items-center gap-3">
          <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-blue-50 border border-blue-100 text-blue-700">
            <Building2 className="h-5 w-5" />
          </div>
          <div>
            <div className="text-sm font-bold tracking-tight text-slate-900">
              YatraSetu VMS
            </div>
            <div className="text-[11px] font-semibold text-orange-600">
              Temple Crowd, Ticketing &amp; Surveillance Control
            </div>
          </div>
        </div>

        <div className="flex items-center gap-2.5 rounded-full border border-slate-200 bg-slate-50 px-3.5 py-1.5 text-[11px] font-semibold">
          <span className="flex items-center gap-1.5 text-slate-700">
            <span
              className={`h-2 w-2 rounded-full ${
                firestoreConnected ? "bg-emerald-500" : "bg-slate-400"
              }`}
            />
            Firestore: {firestoreConnected ? "Connected" : "Connecting..."}
          </span>
          <span className="text-slate-300">•</span>
          <span className="flex items-center gap-1.5 text-slate-700">
            <span
              className={`h-2 w-2 rounded-full ${wsConnected ? "bg-blue-600" : "bg-slate-400"}`}
            />
            CV Worker: {wsConnected ? "Ready" : "Starting..."}
          </span>
        </div>
      </header>

      {/* Centered Pleasant Rounded Card */}
      <div className="flex-1 flex items-center justify-center p-6">
        <div className="w-full max-w-lg rounded-2xl border border-slate-200/90 bg-white shadow-[0_12px_40px_rgba(15,23,42,0.07)] overflow-hidden">
          {/* Pill Tab Switcher */}
          <div className="p-2 bg-slate-50/90 border-b border-slate-100">
            <div className="grid grid-cols-2 gap-1.5 rounded-xl bg-slate-100 p-1">
              <button
                type="button"
                onClick={() => {
                  setMode("login");
                  setError("");
                }}
                className={`flex items-center justify-center gap-2 rounded-lg py-2 text-xs font-bold transition ${
                  mode === "login"
                    ? "bg-white text-blue-700 shadow-sm"
                    : "text-slate-600 hover:text-slate-900"
                }`}
              >
                <Lock className="h-3.5 w-3.5" />
                Temple Sign In
              </button>
              <button
                type="button"
                onClick={() => {
                  setMode("register");
                  setError("");
                }}
                className={`flex items-center justify-center gap-2 rounded-lg py-2 text-xs font-bold transition ${
                  mode === "register"
                    ? "bg-white text-orange-600 shadow-sm"
                    : "text-slate-600 hover:text-slate-900"
                }`}
              >
                <PlusCircle className="h-3.5 w-3.5" />
                Register Temple
              </button>
            </div>
          </div>

          {mode === "login" ? (
            <form onSubmit={handleLogin} className="p-6 space-y-4">
              <div>
                <h1 className="text-lg font-bold text-slate-900">
                  Operator Console Sign In
                </h1>
                <p className="mt-0.5 text-xs text-slate-500">
                  Sign in with your temple credentials to load that temple&apos;s live feeds, slots, and alerts.
                </p>
              </div>

              <div>
                <label className="block text-xs font-bold text-slate-700">Select Temple</label>
                <select
                  value={selectedTempleId}
                  onChange={(e) => {
                    setSelectedTempleId(e.target.value);
                    setError("");
                  }}
                  className="mt-1.5 w-full rounded-xl border border-slate-200 bg-slate-50/60 px-3.5 py-2.5 text-sm text-slate-900 focus:border-blue-500 focus:bg-white focus:outline-none transition"
                >
                  {temples.length === 0 ? (
                    <option value="">Loading temples from Firestore...</option>
                  ) : (
                    temples.map((t) => (
                      <option key={t.id} value={t.id}>
                        [{t.code}] {t.name} — {t.location} ({t.id})
                      </option>
                    ))
                  )}
                </select>
                {selectedTemple && (
                  <div className="mt-1.5 flex items-center justify-between text-[11px] font-mono text-blue-700 px-1">
                    <span>temples/{selectedTemple.id}</span>
                    <span>Capacity: {selectedTemple.maxCapacity}</span>
                  </div>
                )}
              </div>

              <div>
                <label className="block text-xs font-bold text-slate-700">Operator Username</label>
                <input
                  type="text"
                  value={username}
                  onChange={(e) => setUsername(e.target.value)}
                  placeholder="admin"
                  className="mt-1.5 w-full rounded-xl border border-slate-200 bg-slate-50/60 px-3.5 py-2.5 text-sm text-slate-900 focus:border-blue-500 focus:bg-white focus:outline-none transition"
                />
              </div>

              <div>
                <label className="block text-xs font-bold text-slate-700">Password</label>
                <div className="relative mt-1.5">
                  <input
                    type={showPass ? "text" : "password"}
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    placeholder="Enter temple password"
                    className="w-full rounded-xl border border-slate-200 bg-slate-50/60 px-3.5 py-2.5 pr-10 text-sm text-slate-900 focus:border-blue-500 focus:bg-white focus:outline-none transition"
                  />
                  <button
                    type="button"
                    onClick={() => setShowPass((v) => !v)}
                    className="absolute right-3 top-3 text-slate-400 hover:text-slate-700"
                    title={showPass ? "Hide password" : "Show password"}
                  >
                    {showPass ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
                  </button>
                </div>
              </div>

              <label className="flex items-center gap-2 text-xs text-slate-600 cursor-pointer select-none">
                <input
                  type="checkbox"
                  checked={rememberMe}
                  onChange={(e) => setRememberMe(e.target.checked)}
                  className="h-4 w-4 rounded accent-blue-600"
                />
                Keep temple session signed in on this workstation
              </label>

              {selectedTempleId && (
                <div className="rounded-xl border border-blue-100 bg-blue-50/70 px-3.5 py-2.5 text-[11px] text-blue-900 flex items-start gap-2.5">
                  <KeyRound className="h-4 w-4 text-blue-600 shrink-0 mt-0.5" />
                  <div>
                    <span className="font-bold">Seeded temple initial login:</span> username{" "}
                    <span className="font-mono font-bold">admin</span>, password{" "}
                    <span className="font-mono font-bold">{selectedTempleId}@123</span>. You can customize this anytime inside Credentials.
                  </div>
                </div>
              )}

              {error && (
                <div className="rounded-xl border border-red-200 bg-red-50 px-3.5 py-2.5 text-xs font-semibold text-red-700">
                  {error}
                </div>
              )}

              <button
                type="submit"
                disabled={busy || !selectedTempleId}
                className="flex w-full items-center justify-center gap-2 rounded-xl bg-blue-600 py-2.5 text-xs font-bold text-white hover:bg-blue-700 disabled:opacity-50 transition shadow-sm"
              >
                <ShieldCheck className="h-4 w-4" />
                {busy ? "Signing In..." : "Sign In & Load Temple Console"}
              </button>
            </form>
          ) : (
            <form onSubmit={handleRegister} className="p-6 space-y-3.5">
              <div>
                <h1 className="text-lg font-bold text-slate-900">
                  Register Isolated Temple Account
                </h1>
                <p className="mt-0.5 text-xs text-slate-500">
                  Creates dedicated temple storage, starter slots, live telemetry, and operator credentials.
                </p>
              </div>

              <div>
                <label className="block text-xs font-bold text-slate-700">Temple Name</label>
                <input
                  type="text"
                  value={regForm.name}
                  onChange={(e) => setRegForm({ ...regForm, name: e.target.value })}
                  placeholder="e.g., Sri Padmavathi Temple"
                  className="mt-1 w-full rounded-xl border border-slate-200 bg-slate-50/60 px-3.5 py-2 text-sm focus:border-blue-500 focus:bg-white focus:outline-none"
                />
              </div>

              <div className="grid grid-cols-3 gap-2.5">
                <div>
                  <label className="block text-xs font-bold text-slate-700">Code</label>
                  <input
                    type="text"
                    maxLength={8}
                    value={regForm.code}
                    onChange={(e) => setRegForm({ ...regForm, code: e.target.value })}
                    placeholder="TPTM"
                    className="mt-1 w-full rounded-xl border border-slate-200 bg-slate-50/60 px-3 py-2 font-mono text-xs uppercase focus:border-blue-500 focus:bg-white focus:outline-none"
                  />
                </div>
                <div>
                  <label className="block text-xs font-bold text-slate-700">Location</label>
                  <input
                    type="text"
                    value={regForm.location}
                    onChange={(e) => setRegForm({ ...regForm, location: e.target.value })}
                    placeholder="Tirupati, AP"
                    className="mt-1 w-full rounded-xl border border-slate-200 bg-slate-50/60 px-3 py-2 text-xs focus:border-blue-500 focus:bg-white focus:outline-none"
                  />
                </div>
                <div>
                  <label className="block text-xs font-bold text-slate-700">Max Cap</label>
                  <input
                    type="number"
                    min={10}
                    value={regForm.maxCapacity}
                    onChange={(e) => setRegForm({ ...regForm, maxCapacity: e.target.value })}
                    className="mt-1 w-full rounded-xl border border-slate-200 bg-slate-50/60 px-3 py-2 font-mono text-xs focus:border-blue-500 focus:bg-white focus:outline-none"
                  />
                </div>
              </div>

              <div className="border-t border-slate-100 pt-3 grid gap-2.5 sm:grid-cols-3">
                <div>
                  <label className="block text-xs font-bold text-slate-700">Username</label>
                  <input
                    type="text"
                    value={regForm.username}
                    onChange={(e) => setRegForm({ ...regForm, username: e.target.value })}
                    className="mt-1 w-full rounded-xl border border-slate-200 bg-slate-50/60 px-3 py-2 text-xs focus:border-blue-500 focus:bg-white focus:outline-none"
                  />
                </div>
                <div>
                  <label className="block text-xs font-bold text-slate-700">Password</label>
                  <input
                    type="password"
                    value={regForm.password}
                    onChange={(e) => setRegForm({ ...regForm, password: e.target.value })}
                    placeholder="Min 4 chars"
                    className="mt-1 w-full rounded-xl border border-slate-200 bg-slate-50/60 px-3 py-2 text-xs focus:border-blue-500 focus:bg-white focus:outline-none"
                  />
                </div>
                <div>
                  <label className="block text-xs font-bold text-slate-700">Confirm</label>
                  <input
                    type="password"
                    value={regForm.confirmPassword}
                    onChange={(e) => setRegForm({ ...regForm, confirmPassword: e.target.value })}
                    placeholder="Repeat"
                    className="mt-1 w-full rounded-xl border border-slate-200 bg-slate-50/60 px-3 py-2 text-xs focus:border-blue-500 focus:bg-white focus:outline-none"
                  />
                </div>
              </div>

              {error && (
                <div className="rounded-xl border border-red-200 bg-red-50 px-3.5 py-2.5 text-xs font-semibold text-red-700">
                  {error}
                </div>
              )}

              <button
                type="submit"
                disabled={busy}
                className="flex w-full items-center justify-center gap-2 rounded-xl bg-orange-500 py-2.5 text-xs font-bold text-white hover:bg-orange-600 disabled:opacity-50 transition shadow-sm"
              >
                {busy ? "Creating Temple Account..." : "Register Temple & Sign In"}
              </button>
            </form>
          )}
        </div>
      </div>
    </div>
  );
}
