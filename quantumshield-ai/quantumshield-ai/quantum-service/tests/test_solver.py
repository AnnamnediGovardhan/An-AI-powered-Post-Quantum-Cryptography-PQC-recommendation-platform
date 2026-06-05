from app.models import SolveRequest, AlgorithmFeature
from app.solver import solve

def _features():
    return [
        AlgorithmFeature(code="ML-KEM",  securityLevel=3, publicKeyBytes=1184, artifactBytes=1088, opsPerSecond=9500, longTermValidity=7),
        AlgorithmFeature(code="SLH-DSA", securityLevel=1, publicKeyBytes=32,   artifactBytes=17088, opsPerSecond=60,   longTermValidity=10),
    ]

def test_longevity_weight_favours_hash_based():
    req = SolveRequest(algorithms=_features(),
                       weights={"security":0.0,"speed":0.0,"size":0.0,"longevity":1.0},
                       qaoaReps=2)
    res = solve(req)
    assert res.recommended == "SLH-DSA"
    assert 0.0 <= res.approximationRatio <= 1.0001
    assert res.ranking[0].rank == 1

def test_speed_weight_favours_kem():
    req = SolveRequest(algorithms=_features(),
                       weights={"security":0.0,"speed":1.0,"size":0.0,"longevity":0.0},
                       qaoaReps=2)
    res = solve(req)
    assert res.recommended == "ML-KEM"
