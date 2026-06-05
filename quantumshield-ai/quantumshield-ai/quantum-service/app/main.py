"""QuantumShield quantum optimization microservice (FastAPI)."""
from fastapi import FastAPI
from .models import SolveRequest, SolveResponse
from .solver import solve

app = FastAPI(
    title="QuantumShield Quantum Service",
    version="1.0.0",
    description="QAOA/QUBO-based PQC algorithm recommendation engine.",
)


@app.get("/health")
def health():
    return {"status": "UP"}


@app.post("/solve", response_model=SolveResponse)
def solve_endpoint(req: SolveRequest) -> SolveResponse:
    return solve(req)
