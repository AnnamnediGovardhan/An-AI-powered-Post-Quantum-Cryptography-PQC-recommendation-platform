"""
Multi-criteria scoring.

Converts raw algorithm parameters into normalized [0, 1] per-criterion scores,
so the QUBO objective is a transparent weighted sum. Higher = better.

  security  : higher NIST security level is better          (benefit)
  speed     : higher ops/second is better                   (benefit)
  size      : smaller public key + artifact is better       (cost -> inverted)
  longevity : higher long-term validity score is better     (benefit)

NOTE: replace the raw inputs with measured liboqs benchmarks for production.
"""
from __future__ import annotations

from typing import Dict, List, Tuple
from .models import AlgorithmFeature

CRITERIA = ("security", "speed", "size", "longevity")


def _normalize(values: List[float], benefit: bool) -> List[float]:
    lo, hi = min(values), max(values)
    if hi == lo:
        return [1.0 for _ in values]
    if benefit:
        return [(v - lo) / (hi - lo) for v in values]
    return [(hi - v) / (hi - lo) for v in values]  # cost: smaller is better


def per_criterion_scores(algos: List[AlgorithmFeature]) -> Dict[str, List[float]]:
    sizes = [a.publicKeyBytes + a.artifactBytes for a in algos]
    return {
        "security":  _normalize([a.securityLevel for a in algos], benefit=True),
        "speed":     _normalize([a.opsPerSecond for a in algos], benefit=True),
        "size":      _normalize(sizes, benefit=False),
        "longevity": _normalize([a.longTermValidity for a in algos], benefit=True),
    }


def weighted_scores(
    algos: List[AlgorithmFeature], weights: Dict[str, float]
) -> Tuple[List[float], Dict[str, List[float]]]:
    """Return (overall_score_per_algo, per_criterion_scores)."""
    pcs = per_criterion_scores(algos)
    w = {c: float(weights.get(c, 0.0)) for c in CRITERIA}
    overall = []
    for i in range(len(algos)):
        overall.append(sum(w[c] * pcs[c][i] for c in CRITERIA))
    return overall, pcs
