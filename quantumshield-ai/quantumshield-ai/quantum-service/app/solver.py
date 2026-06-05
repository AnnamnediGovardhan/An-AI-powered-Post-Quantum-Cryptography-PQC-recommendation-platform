"""
QUBO construction + QAOA optimization for single-best-algorithm selection.

Model
-----
Binary x_i = 1 iff algorithm i is recommended.
Objective: maximize sum_i score_i * x_i
Constraint: exactly one algorithm chosen ->  (sum_i x_i - 1)^2 penalty.
QUBO (minimize):  H = -sum_i score_i x_i + lambda * (sum_i x_i - 1)^2

The exact optimum (argmax score, respecting the one-hot constraint) is trivial
to compute for this size and is used as the ground truth for the approximation
ratio. QAOA is exercised on the same Hamiltonian to demonstrate the hybrid
pipeline; if Qiskit is unavailable the service degrades gracefully to EXACT.
"""
from __future__ import annotations

from typing import Dict, List
from .models import (AlgorithmFeature, SolveRequest, SolveResponse,
                     RankedItem, Contribution)
from .scoring import weighted_scores, CRITERIA


def _penalty(scores: List[float]) -> float:
    # must exceed the maximum achievable objective gain
    return max(1.0, 2.0 * sum(abs(s) for s in scores))


def _qaoa_select(scores: List[float], reps: int) -> int | None:
    """Return index chosen by QAOA, or None if Qiskit isn't available/usable."""
    try:
        from qiskit_aer.primitives import Sampler
        from qiskit_algorithms import QAOA
        from qiskit_algorithms.optimizers import COBYLA
        from qiskit_optimization import QuadraticProgram
        from qiskit_optimization.algorithms import MinimumEigenOptimizer
    except Exception:
        return None

    n = len(scores)
    lam = _penalty(scores)
    qp = QuadraticProgram("pqc_select")
    for i in range(n):
        qp.binary_var(name=f"x_{i}")
    qp.minimize(linear={f"x_{i}": -scores[i] for i in range(n)})
    qp.linear_constraint(
        linear={f"x_{i}": 1 for i in range(n)}, sense="==", rhs=1, name="one_hot"
    )
    try:
        qaoa = QAOA(sampler=Sampler(), optimizer=COBYLA(maxiter=150), reps=reps)
        result = MinimumEigenOptimizer(qaoa).solve(qp)
        x = list(result.x)
        return max(range(n), key=lambda i: x[i])
    except Exception:
        return None


def solve(req: SolveRequest) -> SolveResponse:
    algos: List[AlgorithmFeature] = req.algorithms
    overall, pcs = weighted_scores(algos, req.weights)

    # Exact ground truth
    exact_idx = max(range(len(algos)), key=lambda i: overall[i])
    exact_best = overall[exact_idx]

    # QAOA attempt
    chosen = _qaoa_select(overall, req.qaoaReps)
    if chosen is None:
        chosen, solver = exact_idx, "EXACT"
    else:
        solver = "QAOA"

    approx_ratio = (overall[chosen] / exact_best) if exact_best > 0 else 1.0

    # Ranking (descending score)
    order = sorted(range(len(algos)), key=lambda i: overall[i], reverse=True)
    ranking = [
        RankedItem(code=algos[i].code, score=round(overall[i], 4), rank=r + 1)
        for r, i in enumerate(order)
    ]

    # Explanation: weighted contribution of each criterion to the recommended algo
    w: Dict[str, float] = {c: float(req.weights.get(c, 0.0)) for c in CRITERIA}
    explanation = [
        Contribution(
            criterion=c,
            weight=round(w[c], 3),
            contribution=round(w[c] * pcs[c][chosen], 4),
        )
        for c in CRITERIA
    ]

    return SolveResponse(
        recommended=algos[chosen].code,
        solver=solver,
        approximationRatio=round(approx_ratio, 4),
        ranking=ranking,
        explanation=explanation,
    )
