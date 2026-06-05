import { useEffect, useState } from "react";
import { api } from "../api/client";
import { Layout, StatCard } from "../components/Layout";
import { AlgorithmComparison } from "../components/AlgorithmComparison";
import type { Algorithm, Recommendation } from "../types";

export function Dashboard() {
  const [algos, setAlgos] = useState<Algorithm[]>([]);
  const [rec, setRec] = useState<Recommendation | null>(null);
  const [err, setErr] = useState<string | null>(null);

  useEffect(() => {
    api.get<Algorithm[]>("/algorithms").then(setAlgos).catch((e) => setErr(e.message));
  }, []);

  const finalCount = algos.filter((a) => a.standardStatus === "FINAL").length;

  return (
    <Layout>
      <h1 className="font-display text-2xl font-bold mb-1">Quantum Readiness Overview</h1>
      <p className="text-sm mb-6" style={{ color: "var(--text-dim)" }}>
        NIST FIPS 203/204/205 are finalized; FN-DSA (FIPS 206) is tracked as draft.
      </p>

      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4 mb-6">
        <StatCard label="Algorithms" value={String(algos.length)} sub="in catalog" />
        <StatCard label="Finalized" value={String(finalCount)} sub="NIST standards" />
        <StatCard label="Solver" value={rec ? rec.solver : "—"} sub="last run" />
        <StatCard label="Approx. Ratio" value={rec ? rec.approximationRatio.toFixed(3) : "—"} sub="QAOA vs exact" />
      </div>

      {err && <div className="surface p-4 mb-6 text-sm" style={{ color: "#f87171" }}>{err}</div>}

      <div className="grid lg:grid-cols-2 gap-6">
        <AlgorithmComparison algos={algos} />

        <div className="surface glow p-5 rise">
          <div className="mono text-[11px] uppercase tracking-widest mb-3" style={{ color: "var(--text-dim)" }}>
            NIST Catalog
          </div>
          <div className="space-y-2">
            {algos.map((a) => (
              <div key={a.id} className="flex items-center justify-between py-2"
                style={{ borderBottom: "1px solid var(--border)" }}>
                <div>
                  <div className="font-display font-semibold text-sm">{a.displayName}</div>
                  <div className="mono text-xs" style={{ color: "var(--text-dim)" }}>
                    {a.nistStandard} · {a.mathBasis} · L{a.securityLevel}
                  </div>
                </div>
                <span className="mono text-[10px] px-2 py-1 rounded"
                  style={{
                    color: a.standardStatus === "FINAL" ? "var(--accent)" : "#f59e0b",
                    border: `1px solid ${a.standardStatus === "FINAL" ? "var(--accent)" : "#f59e0b"}`,
                  }}>
                  {a.standardStatus}
                </span>
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* RecommendationPanel would call POST /recommendations/profiles/{id};
          wired here once a profile is selected. See README extension notes. */}
    </Layout>
  );
}
