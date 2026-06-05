import { ReactNode } from "react";
import { NavLink } from "react-router-dom";
import { useTheme } from "../theme/ThemeProvider";
import { useAuth } from "../api/auth";

export function ThemeToggle() {
  const { theme, toggle } = useTheme();
  return (
    <button
      onClick={toggle}
      className="mono text-xs px-3 py-1.5 rounded-lg border"
      style={{ borderColor: "var(--border)", color: "var(--text-dim)" }}
      aria-label="Toggle theme"
    >
      {theme === "dark" ? "◐ LIGHT" : "◑ DARK"}
    </button>
  );
}

export function StatCard({ label, value, sub }: { label: string; value: string; sub?: string }) {
  return (
    <div className="surface glow p-5 rise">
      <div className="mono text-[11px] uppercase tracking-widest" style={{ color: "var(--text-dim)" }}>
        {label}
      </div>
      <div className="font-display text-3xl mt-2" style={{ color: "var(--text)" }}>{value}</div>
      {sub && <div className="text-sm mt-1" style={{ color: "var(--text-dim)" }}>{sub}</div>}
    </div>
  );
}

const NAV = [
  { to: "/", label: "Dashboard" },
  { to: "/", label: "Algorithms" },
  { to: "/", label: "Profiles" },
  { to: "/", label: "Compliance" },
  { to: "/", label: "Threat Intel" },
];

export function Layout({ children }: { children: ReactNode }) {
  const { user, logout } = useAuth();
  return (
    <div className="min-h-screen flex">
      <aside className="w-60 shrink-0 p-5 hidden md:flex flex-col gap-1"
        style={{ borderRight: "1px solid var(--border)", background: "var(--surface)" }}>
        <div className="flex items-center gap-2 mb-8">
          <div className="w-7 h-7 rounded-md" style={{ background: "linear-gradient(135deg,var(--accent),var(--accent-2))" }} />
          <span className="font-display font-extrabold text-lg">QuantumShield</span>
        </div>
        {NAV.map((n, i) => (
          <NavLink key={i} to={n.to}
            className="px-3 py-2 rounded-lg text-sm transition-colors"
            style={({ isActive }) => ({
              color: isActive && i === 0 ? "var(--accent)" : "var(--text-dim)",
              background: isActive && i === 0 ? "var(--surface-2)" : "transparent",
            })}>
            {n.label}
          </NavLink>
        ))}
        <div className="mt-auto pt-4 text-xs mono" style={{ color: "var(--text-dim)" }}>
          {user?.username} · {user?.roles?.[0]?.replace("ROLE_", "")}
        </div>
      </aside>

      <div className="flex-1 flex flex-col">
        <header className="flex items-center justify-between px-6 py-4"
          style={{ borderBottom: "1px solid var(--border)", background: "var(--surface)" }}>
          <div className="mono text-xs uppercase tracking-widest" style={{ color: "var(--text-dim)" }}>
            Post-Quantum Readiness Console
          </div>
          <div className="flex items-center gap-3">
            <ThemeToggle />
            <button onClick={logout} className="mono text-xs px-3 py-1.5 rounded-lg border"
              style={{ borderColor: "var(--border)", color: "var(--text-dim)" }}>
              SIGN OUT
            </button>
          </div>
        </header>
        <main className="p-6 flex-1">{children}</main>
      </div>
    </div>
  );
}
