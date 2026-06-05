# Deployment Guide — QuantumShield AI

This guide covers three paths: **Docker Compose** (recommended for local/demo),
**run-each-service locally** (for active development), and **Kubernetes** (for clusters).

---

## Prerequisites

| Tool            | Version | Needed for                |
|-----------------|---------|---------------------------|
| Docker + Compose| latest  | Compose path              |
| JDK             | 21      | Local backend             |
| Maven           | 3.9+    | Local backend             |
| Node            | 20+     | Local frontend            |
| Python          | 3.11    | Local quantum service     |
| PostgreSQL      | 16      | Local backend (or use Docker) |
| kubectl + cluster | —     | Kubernetes path           |

---

## 1. Docker Compose (recommended)

```bash
docker compose up --build
```

Startup order is enforced via healthchecks: **postgres → quantum-service → backend → frontend**.
Flyway runs `V1__init_schema.sql` and `V2__seed_data.sql` automatically on backend start.

| Service          | URL                                   |
|------------------|---------------------------------------|
| Frontend         | http://localhost:3000                 |
| Backend API      | http://localhost:8080/api/v1          |
| Swagger UI       | http://localhost:8080/swagger-ui.html |
| Quantum service  | http://localhost:8000/docs            |

**Smoke test:**
```bash
# 1) Log in (default seeded admin)
curl -s http://localhost:8080/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"Admin@12345"}'
# -> copy the accessToken from the response

TOKEN=<paste-accessToken>

# 2) List the NIST algorithm catalog
curl -s http://localhost:8080/api/v1/algorithms -H "Authorization: Bearer $TOKEN"

# 3) Create an industry profile (weights must sum to ~1.0)
curl -s -X POST http://localhost:8080/api/v1/profiles \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"name":"Gov Archive","sector":"Government","weightSecurity":0.3,"weightSpeed":0.0,"weightSize":0.1,"weightLongevity":0.6,"regulatoryNotes":"long retention"}'
# -> note the returned profile id

# 4) Run a QAOA recommendation for that profile
curl -s -X POST "http://localhost:8080/api/v1/recommendations/profiles/1?qaoaReps=3" \
  -H "Authorization: Bearer $TOKEN"
# -> expect recommended algorithm + ranking + approximationRatio + per-criterion explanation
```

**Tear down:** `docker compose down` (add `-v` to wipe the Postgres volume).

---

## 2. Run each service locally (development)

**Database** (quickest via Docker):
```bash
docker run --name qs-pg -e POSTGRES_DB=quantumshield \
  -e POSTGRES_USER=quantumshield -e POSTGRES_PASSWORD=quantumshield \
  -p 5432:5432 -d postgres:16-alpine
```

**Quantum service:**
```bash
cd quantum-service
python -m venv .venv && source .venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --reload --port 8000
```

**Backend:**
```bash
cd backend
mvn spring-boot:run
# reads application.yml; override via env: DB_URL, DB_USER, DB_PASSWORD,
# QUANTUM_SERVICE_URL, JWT_SECRET
```

**Frontend:**
```bash
cd frontend
npm install
npm run dev        # http://localhost:5173 (Vite proxies /api -> :8080)
```

---

## 3. Kubernetes

Manifests live in `k8s/`. Build and push images first (the CI `docker` job does this to
GHCR automatically on `main`; replace `your-org` / image refs to match your registry).

```bash
# Build & push (example with GHCR)
for svc in backend quantum-service frontend; do
  docker build -t ghcr.io/your-org/quantumshield-$svc:latest ./$svc
  docker push ghcr.io/your-org/quantumshield-$svc:latest
done

# Apply in dependency order
kubectl apply -f k8s/namespace.yaml
kubectl apply -f k8s/postgres.yaml
kubectl apply -f k8s/quantum-service.yaml
kubectl apply -f k8s/backend.yaml
kubectl apply -f k8s/frontend.yaml
kubectl apply -f k8s/ingress.yaml

# Watch rollout
kubectl -n quantumshield get pods -w
```

Add `quantumshield.local` to your hosts file pointing at the ingress controller's external
IP, then browse to `http://quantumshield.local`.

### Production checklist before going live
- [ ] Replace `JWT_SECRET` (Base64 256-bit) in `backend-secrets` — never use the dev value.
- [ ] Rotate the seeded admin password; consider removing the seed user entirely.
- [ ] Point Postgres at managed storage / set real resource requests + limits.
- [ ] Replace algorithm size/throughput proxies with measured liboqs benchmarks.
- [ ] Lock CORS origins in `SecurityConfig` to your real frontend domain.
- [ ] Add TLS at the ingress (cert-manager) and enable HSTS.
- [ ] Wire Prometheus to `/actuator/prometheus`; add liveness/readiness alerting.

---

## CI/CD

`.github/workflows/ci.yml` runs on every push/PR to `main`:

1. **backend** — `mvn verify` (compiles + runs unit/web tests)
2. **quantum-service** — `pytest`
3. **frontend** — type-check + `vite build`
4. **docker** (main only) — builds and pushes all three images to GHCR via a matrix

Branch protection on `main` should require jobs 1–3 to pass before merge.

---

## Troubleshooting

| Symptom                                   | Likely cause / fix                                                            |
|-------------------------------------------|-------------------------------------------------------------------------------|
| Backend exits on boot, Flyway error       | Schema drift — drop the DB/volume and let migrations re-run from clean.        |
| `401` on every call                       | Missing/expired `Authorization: Bearer <token>`; tokens default to 30 min.    |
| `403` on create profile/recommendation    | Logged-in user lacks `ROLE_ADMIN`/`ROLE_ANALYST`.                             |
| Recommendation returns `solver: "EXACT"`  | Expected fallback when Qiskit can't run QAOA; install the qiskit-* extras.     |
| `502` from `/recommendations`             | Backend can't reach the quantum service — check `QUANTUM_SERVICE_URL`.         |
| Login fails with the seeded admin         | Re-register an admin via `/api/v1/auth/register` or regenerate the BCrypt hash.|
