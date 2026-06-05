# QuantumShield AI

An AI-powered **Post-Quantum Cryptography (PQC) recommendation platform**. It scores the
NIST PQC algorithm catalog against an organization's priorities (security, speed, size,
longevity) and recommends the best fit using a **QAOA/QUBO** optimization service, with
explainable per-criterion contributions and an auditable recommendation history.

> **Scope note (read this first).** This repository is a *production-architected foundation*,
> not a finished commercial product. The core vertical slice is **fully wired and runnable**:
> JWT auth + RBAC → industry profiles → QAOA recommendation → persistence → dashboard.
> Several listed features are deliberately scaffolded behind clean extension points
> (see [What's implemented vs scaffolded](#whats-implemented-vs-scaffolded)). Every file is
> written to compile and run, but the end-to-end stack was assembled offline and has **not**
> been executed in CI here — run `docker compose up` to bring it live.

---

## Architecture

```
┌────────────┐      REST/JSON      ┌──────────────┐     WebClient      ┌──────────────────┐
│  Frontend  │  ───────────────▶   │   Backend    │  ───────────────▶  │ Quantum Service  │
│ React + TS │   JWT (Bearer)      │ Spring Boot  │   POST /solve      │ FastAPI + Qiskit │
│  Tailwind  │  ◀───────────────   │   Java 21    │  ◀───────────────  │   QAOA / QUBO    │
└────────────┘                     └──────┬───────┘                    └──────────────────┘
                                          │ JPA / Flyway
                                          ▼
                                   ┌──────────────┐
                                   │  PostgreSQL  │
                                   └──────────────┘
```

| Layer            | Stack                                                        | Port |
|------------------|--------------------------------------------------------------|------|
| Frontend         | React 18, TypeScript, Vite, Tailwind, Recharts               | 5173 (dev) / 3000 (docker) |
| Backend          | Java 21, Spring Boot 3.5, Spring Security (JWT), JPA, Flyway | 8080 |
| Quantum Service  | Python 3.11, FastAPI, Qiskit (QAOA + QUBO)                   | 8000 |
| Database         | PostgreSQL 16                                                 | 5432 |

### The recommendation flow (the integrating spine)

1. Frontend calls `POST /api/v1/recommendations/profiles/{id}` with a JWT.
2. `RecommendationService` loads the algorithm catalog + the profile's priority weights and
   builds a `SolveRequest`.
3. `QuantumServiceClient` (WebClient) calls the Python service `POST /solve`.
4. The solver normalizes features (MCDM), builds a **QUBO** for single-best-algorithm
   selection, runs **QAOA** on the Aer simulator (graceful **EXACT** fallback if Qiskit is
   unavailable), and returns the recommendation + ranking + approximation ratio + explanation.
5. The result is persisted as a `Recommendation` (JSONB columns) and returned to the client.

---

## Quick start (Docker Compose)

```bash
docker compose up --build
```

Then open:

- **Frontend** → http://localhost:3000
- **Backend API docs (Swagger)** → http://localhost:8080/swagger-ui.html
- **Quantum service docs** → http://localhost:8000/docs

**Default login:** `admin` / `Admin@12345`
(The seeded BCrypt hash is for local dev only — see [Security notes](#security-notes).)

See **[DEPLOYMENT.md](./DEPLOYMENT.md)** for local-without-Docker and Kubernetes instructions.

---

## Repository layout

```
quantumshield-ai/
├── backend/            Spring Boot 3.5 (Java 21) — auth, RBAC, REST APIs, JPA, Flyway
│   └── src/main/java/com/quantumshield/
│       ├── config/         SecurityConfig, AppConfig (WebClient), OpenApiConfig
│       ├── security/       JwtService, JwtAuthenticationFilter, AppUserDetails(+Service)
│       ├── domain/         User, Role, Algorithm, IndustryProfile, Recommendation
│       ├── repository/     Spring Data JPA repositories
│       ├── dto/            request/response records
│       ├── service/        Auth, Algorithm, IndustryProfile, Recommendation
│       ├── controller/     /auth, /algorithms, /profiles, /recommendations
│       ├── client/         QuantumServiceClient + wire models
│       └── exception/      GlobalExceptionHandler + ApiError
│   └── src/main/resources/db/migration/   V1 schema, V2 seed (NIST catalog)
├── quantum-service/    FastAPI + Qiskit — QAOA/QUBO solver
│   └── app/            main.py, models.py, scoring.py, solver.py
├── frontend/           React + TS + Tailwind + Vite
│   └── src/            api/, components/, pages/, theme/, types/
├── k8s/                Namespace, Postgres (StatefulSet), Deployments, Ingress
├── .github/workflows/  CI: backend verify, pytest, frontend build, docker matrix
└── docker-compose.yml
```

---

## NIST PQC catalog (seeded)

| Code     | Algorithm            | Standard          | Status |
|----------|----------------------|-------------------|--------|
| ML-KEM   | Kyber (ML-KEM-768)   | FIPS 203          | FINAL  |
| ML-DSA   | Dilithium (ML-DSA-65)| FIPS 204          | FINAL  |
| SLH-DSA  | SPHINCS+ (128f)      | FIPS 205          | FINAL  |
| FN-DSA   | Falcon (512)         | FIPS 206 (draft)  | DRAFT  |

> **Accuracy note:** FIPS 203/204/205 were finalized in Aug 2024. **Falcon (FN-DSA) is not
> yet a finalized standard** — it is tracked as draft FIPS 206. The catalog reflects this
> honestly via the `standard_status` column. Replace the size/throughput proxies in
> `V2__seed_data.sql` with measured **liboqs** benchmarks for production accuracy.

---

## What's implemented vs scaffolded

**Fully implemented (runnable):**
- JWT authentication + registration, BCrypt, stateless filter chain
- Role-based access control (`ROLE_ADMIN` / `ROLE_ANALYST` / `ROLE_VIEWER`) with `@PreAuthorize`
- Industry profile management (with weight-sum validation)
- Algorithm catalog API + comparison radar chart
- QAOA/QUBO recommendation end-to-end, with explainability + approximation ratio
- Recommendation history (persisted, paginated)
- Flyway schema + seed, global exception handling, OpenAPI/Swagger
- Dark/light theming, responsive dashboard
- Unit test (weight validation) + web-layer test (auth controller) + quantum solver tests
- Dockerfiles, docker-compose, K8s manifests, GitHub Actions CI

**Scaffolded extension points (clean interfaces, documented, not fully built):**
- **AI risk analysis** — add a `RiskService` consuming the same feature vectors; surface in a `RiskPanel`.
- **Migration roadmap generation** — phase planner over current vs target algorithms per profile.
- **Compliance assistant / NIST dashboard** — map profiles to control frameworks; the catalog `standard_status` is the seed.
- **Real-time threat intelligence** — scheduled ingester + `threat_events` table; nav slot already present.
- **RecommendationPanel UI** — the backend endpoint is live; the Dashboard marks where to mount it.

### How to extend (the pattern)
Each feature follows the same vertical slice: `Flyway migration → entity → repository → DTO
records → service → controller (with @PreAuthorize) → React page/component`. Copy the
`IndustryProfile` slice as a template — it is the smallest complete example.

---

## Security notes
- The seeded admin BCrypt hash and the dev `JWT_SECRET` in `application.yml` / compose are
  **for local development only**. Override `JWT_SECRET` (Base64-encoded 256-bit) and rotate
  the admin password before any real deployment. If the seeded hash does not match
  `Admin@12345` in your environment, register a fresh admin via `POST /api/v1/auth/register`
  or regenerate the hash with BCrypt strength 10.
- CORS is restricted to the dev frontend origins in `SecurityConfig` — widen/lock down per environment.

## License
Provided as a reference implementation / starting point. Add your own license before distribution.
