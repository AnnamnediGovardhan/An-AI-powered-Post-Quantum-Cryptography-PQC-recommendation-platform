import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../api/auth";

export function Login() {
  const { login } = useAuth();
  const nav = useNavigate();
  const [username, setUsername] = useState("admin");
  const [password, setPassword] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  async function submit() {
    setBusy(true); setError(null);
    try {
      await login(username, password);
      nav("/");
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="min-h-screen flex items-center justify-center p-4">
      <div className="surface glow p-8 w-full max-w-md rise">
        <div className="flex items-center gap-2 mb-1">
          <div className="w-8 h-8 rounded-md" style={{ background: "linear-gradient(135deg,var(--accent),var(--accent-2))" }} />
          <span className="font-display font-extrabold text-2xl">QuantumShield</span>
        </div>
        <p className="mono text-xs uppercase tracking-widest mb-7" style={{ color: "var(--text-dim)" }}>
          Post-Quantum Cryptography Platform
        </p>

        <label className="block text-sm mb-1" style={{ color: "var(--text-dim)" }}>Username</label>
        <input value={username} onChange={(e) => setUsername(e.target.value)}
          className="w-full mb-4 px-3 py-2 rounded-lg outline-none"
          style={{ background: "var(--surface-2)", border: "1px solid var(--border)", color: "var(--text)" }} />

        <label className="block text-sm mb-1" style={{ color: "var(--text-dim)" }}>Password</label>
        <input type="password" value={password} onChange={(e) => setPassword(e.target.value)}
          onKeyDown={(e) => e.key === "Enter" && submit()}
          className="w-full mb-6 px-3 py-2 rounded-lg outline-none"
          style={{ background: "var(--surface-2)", border: "1px solid var(--border)", color: "var(--text)" }} />

        {error && <div className="text-sm mb-4" style={{ color: "#f87171" }}>{error}</div>}

        <button onClick={submit} disabled={busy}
          className="w-full py-2.5 rounded-lg font-display font-semibold transition-opacity disabled:opacity-50"
          style={{ background: "linear-gradient(135deg,var(--accent),var(--accent-2))", color: "#06121a" }}>
          {busy ? "Authenticating…" : "Sign in"}
        </button>
      </div>
    </div>
  );
}
