import {
  Radar, RadarChart, PolarGrid, PolarAngleAxis, ResponsiveContainer, Legend, Tooltip,
} from "recharts";
import type { Algorithm } from "../types";

const PALETTE = ["#22d3ee", "#8b5cf6", "#a3e635", "#f59e0b"];

// Normalize each metric to 0..100 for visual comparison.
function buildData(algos: Algorithm[]) {
  if (algos.length === 0) return [];
  const maxOps = Math.max(...algos.map((a) => a.opsPerSecond));
  const maxSize = Math.max(...algos.map((a) => a.publicKeyBytes + a.artifactBytes));
  const axes = ["Security", "Speed", "Compactness", "Longevity"];
  return axes.map((axis) => {
    const row: Record<string, number | string> = { axis };
    algos.forEach((a) => {
      const size = a.publicKeyBytes + a.artifactBytes;
      const v =
        axis === "Security" ? (a.securityLevel / 5) * 100 :
        axis === "Speed" ? (a.opsPerSecond / maxOps) * 100 :
        axis === "Compactness" ? (1 - size / maxSize) * 100 :
        (a.longTermValidity / 10) * 100;
      row[a.code] = Math.round(v);
    });
    return row;
  });
}

export function AlgorithmComparison({ algos }: { algos: Algorithm[] }) {
  const data = buildData(algos);
  return (
    <div className="surface glow p-5 rise" style={{ height: 360 }}>
      <div className="mono text-[11px] uppercase tracking-widest mb-3" style={{ color: "var(--text-dim)" }}>
        Algorithm Profile Comparison
      </div>
      <ResponsiveContainer width="100%" height="88%">
        <RadarChart data={data} outerRadius="72%">
          <PolarGrid stroke="var(--border)" />
          <PolarAngleAxis dataKey="axis" tick={{ fill: "var(--text-dim)", fontSize: 11 }} />
          {algos.map((a, i) => (
            <Radar key={a.code} name={a.code} dataKey={a.code}
              stroke={PALETTE[i % PALETTE.length]} fill={PALETTE[i % PALETTE.length]} fillOpacity={0.12} />
          ))}
          <Legend wrapperStyle={{ fontSize: 12 }} />
          <Tooltip contentStyle={{ background: "var(--surface)", border: "1px solid var(--border)", borderRadius: 10 }} />
        </RadarChart>
      </ResponsiveContainer>
    </div>
  );
}
