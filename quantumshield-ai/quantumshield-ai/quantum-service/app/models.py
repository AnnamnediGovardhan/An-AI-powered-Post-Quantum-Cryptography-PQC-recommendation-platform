"""Wire contracts for the QuantumShield quantum optimization service."""
from __future__ import annotations

from typing import Dict, List
from pydantic import BaseModel, Field


class AlgorithmFeature(BaseModel):
    code: str
    securityLevel: int
    publicKeyBytes: int
    artifactBytes: int
    opsPerSecond: int
    longTermValidity: int


class SolveRequest(BaseModel):
    algorithms: List[AlgorithmFeature] = Field(..., min_length=1)
    # weights for: security, speed, size, longevity  (each 0..1, ~sum to 1)
    weights: Dict[str, float]
    qaoaReps: int = Field(default=3, ge=1, le=10)


class RankedItem(BaseModel):
    code: str
    score: float
    rank: int


class Contribution(BaseModel):
    criterion: str
    weight: float
    contribution: float


class SolveResponse(BaseModel):
    recommended: str
    solver: str                # QAOA | EXACT (fallback)
    approximationRatio: float
    ranking: List[RankedItem]
    explanation: List[Contribution]
