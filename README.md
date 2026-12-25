# FraudShield — Transaction Fraud Detection & Risk Analytics

A full-stack financial fraud monitoring platform built with Java 21, Spring Boot 3.3.5, custom Data Structures & Algorithms, Apache Kafka, Redis, PostgreSQL 16, and a React/TypeScript/Cytoscape.js analyst console.

**Links:** [Live Frontend (demo fallbacks)](https://fraudshield-topaz.vercel.app/) · [Source Code](https://github.com/hemu1196/FraudShield) · [Architecture Docs](docs/architecture.md) · [Algorithms Spec](docs/algorithms.md) · [API Reference](docs/api-documentation.md)

---

## Overview

FraudShield replaces opaque rule wrappers with deterministic, explainable fraud evaluators implemented in Java. Incoming transactions are scored across velocity, spending anomalies, impossible travel, device novelty, card-testing bursts, and directed fund-transfer networks. Flagged events are prioritized in a risk queue, persisted to PostgreSQL, and streamed to an analyst dashboard via Server-Sent Events (SSE). It runs either as a Docker Compose stack or in a zero-Docker developer mode using H2 and in-memory fallbacks.

## Features

**Implemented**
- **12+ custom DSA fraud evaluators** in `backend/src/main/java/com/fraudshield/engine/`.
- **Exponential correlation dampening** ($\delta = 0.65$) to combine signals without naive additive overflow past 100.
- **In-process evaluation pipeline** wired to REST ingestion controllers. *Note:* `KafkaProducerService.java` is currently an unused broker-integration scaffold (no active `@KafkaListener` consumer exists yet).
- **Multi-tier caching** (`CacheService.java`) using Redis 7 with an automatic TTL-expiring `ConcurrentHashMap` local fallback and warning logs on Redis errors.
- **Analyst console** (React 18, TypeScript, Recharts, Cytoscape.js) featuring executive overview, live transaction stream, alert triage queue, investigation dossiers, network graph explorer, interactive algorithm lab, transaction simulator, rule configuration, and audit logs.
- **Docker Compose stack** and **local `dev` profile** (H2 PostgreSQL compatibility mode + in-memory fallbacks).
- **JWT authentication** (`jjwt 0.12.6`) with role-based demo accounts.

**Planned**
- Wire `KafkaProducerService` into the ingestion pipeline alongside a `@KafkaListener` consumer using `processed_events` for idempotency.
- Persistent WebSocket/SSE horizontal fan-out across multiple backend replicas.
- Automated OpenAPI contract verification tests against the React client.

## Technology Stack

| Layer | Technology | Purpose |
|---|---|---|
| Core Engine | Java 21 LTS | Custom DSA fraud detectors and risk aggregation |
| Backend API | Spring Boot 3.3.5, Spring Security, Spring Data JPA, Actuator, Springdoc OpenAPI 2.6 | REST API, JWT auth, Swagger UI, health checks |
| Streaming *(Scaffolded)* | Apache Kafka (`KafkaProducerService.java`) | Broker producer scaffold; not yet wired into active pipeline |
| Caching | Redis 7, TTL-expiring `ConcurrentHashMap` | Multi-tier L2/L1 caching with local fallback |
| Database | PostgreSQL 16, Flyway, H2 (`dev` profile) | Relational persistence and schema migrations |
| Frontend | React 18, TypeScript, Vite, Tailwind CSS, Recharts, Cytoscape.js | Analyst dashboard, charts, transfer graphs, SSE alerts |
| Infrastructure | Docker, Docker Compose, Nginx | Containerized local stack |

## System Architecture

```mermaid
flowchart TD
    subgraph Ingestion["1. Ingestion Layer"]
        Sim["Simulator / REST Client"] -->|"POST /api/v1/transactions"| API["Spring Boot Controllers"]
        API --> PreFilter["Validation & Rate Limiting"]
    end

    subgraph Engine["2. Java DSA Detection Engine (In-Process)"]
        PreFilter --> Pipeline["Rule Evaluation Pipeline"]
        Pipeline --> Algos["12+ Evaluators (Sliding Window, Welford, Haversine, DFS, DSU, Heaps)"]
        Algos --> Agg["Risk Aggregator (delta = 0.65)"]
    end

    subgraph Broker["Optional Future Broker Scaffold"]
        Kafka["KafkaProducerService (unwired)"]
    end

    subgraph Storage["4. Persistence & Caching"]
        Agg --> Cache["Redis L2 / ConcurrentHashMap L1"]
        Agg --> DB[("PostgreSQL 16 (or H2 dev)")]
    end

    subgraph UI["5. Alerting & Analyst UI"]
        Agg -->|"Risk >= 70"| Queue["Alert Priority Queue"]
        Queue --> SSE["SSE Emitter"]
        SSE --> Web["React 18 + Cytoscape.js"]
        DB --> API
        API --> Web
    end
```

## Core Fraud Detection Algorithms

| # | Algorithm | Data Structure | Time Complexity | Fraud Vector |
|---|---|---|---|---|
| 1 | Duplicate Detection | Dual-index `ConcurrentHashMap` | `O(1)` | Replay attacks & double-spend |
| 2 | Velocity Engine | `ArrayDeque` sliding window | Amortized `O(1)` | Burst cash-out / bot rushes |
| 3 | Unusual Spending | Welford's online variance / Z-score | `O(1)` | Sudden high-value outliers |
| 4 | Impossible Travel | Haversine great-circle distance | `O(1)` | Simultaneous cross-region card use |
| 5 | Unknown Device | Fingerprint `HashSet` registry | `O(1)` | Unrecognized hardware / hijack |
| 6 | Account Fund Graph | Directed adjacency-list graph | `O(V + E)` | Layered money-mule networks |
| 7 | Circular Transfers | 3-color DFS back-edge detection | `O(V + E)` | Circular laundering loops |
| 8 | Syndicate Clustering | Disjoint Set Union (rank + compression) | `O(α(N))` | Shared-entity fraud rings |
| 9 | Card Testing | Rolling failure deque | `O(1)` | Micro-charge card probing |
| 10 | Alert Prioritization | Max-`PriorityQueue` | `O(log A)` | Risk-ordered analyst triage |
| 11 | Top-K Risky Accounts | Bounded min-heap | `O(log K)` | Streaming high-risk leaderboard |
| 12 | Historical Range Search | Binary search on sorted array | `O(log N)` | Timestamp-range audit lookups |

## Screenshot

![FraudShield login and analyst entry screen](docs/screenshots/fraudshield-live.png)
*Live frontend deployed on Vercel (`fraudshield-topaz.vercel.app/login`). Additional captures recommended: Cytoscape fund-transfer graph view, alert triage queue, and interactive algorithm lab.*

## Getting Started

### Prerequisites
- Docker & Docker Compose *(Option A)*
- Java 21+ and Node.js 20+ *(Option B — local dev mode)*

### Option A: Docker Compose
```bash
git clone https://github.com/hemu1196/FraudShield.git
cd FraudShield
cp .env.example .env
# Replace JWT_SECRET in .env with your own generated 256-bit key before any shared deployment.
docker compose up --build -d
```
- Frontend console: `http://localhost:3000`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Health check: `http://localhost:8080/actuator/health`

### Option B: Local Developer Mode (No Docker)
```bash
# Terminal 1 — Backend (dev profile: H2 + in-memory fallbacks)
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# Terminal 2 — Frontend
cd frontend
npm install
npm run dev
```
Open `http://localhost:5173`.

### Demo Accounts (Seeded for Local / Demo Exploration)
| Role | Email | Password |
|---|---|---|
| Fraud Analyst | `analyst@fraudshield.internal` | `Password123!` |
| Lead Investigator | `investigator@fraudshield.internal` | `Password123!` |
| System Admin | `admin@fraudshield.internal` | `AdminSecure123!` |

## Testing & Verification

Five JUnit/benchmark test files are included under `backend/src/test/java/com/fraudshield/engine/`:
- `algorithm/AlgorithmTests.java`
- `algorithm/AlgorithmBenchmarkTest.java`
- `graph/GraphAlgorithmTests.java`
- `scoring/RiskScoringEngineTest.java`
- `EngineBenchmarkRunnerTest.java`

Run with the Maven wrapper:
```bash
cd backend
./mvnw test
```
*Note: `./mvnw test` was not re-executed in the documentation audit environment because Maven is not pre-installed globally there.*

## Benchmarks & Limitations

- The repository's existing benchmark notes record `EngineBenchmarkRunnerTest` processing **100,000 synthetic transactions in 0.551 s** (avg 5.51 µs/txn; p50 3.25 µs, p95 7.50 µs, p99 14.20 µs) in-memory on the original development machine (hardware/JVM flags unspecified). Treat these as historical synthetic engine runs, not end-to-end HTTP/Kafka throughput.
- `.env.example` ships with placeholder credentials and a sample `JWT_SECRET` for local testing; **replace all secrets before any non-local deployment**.
- `KafkaProducerService.java` is scaffolded only; no `@KafkaListener` consumer runs in the active backend yet.
- The Vercel live frontend (`fraudshield-topaz.vercel.app/`) uses demo fallbacks when no live backend API is attached.

## Documentation Index

- [Architecture & Design Patterns](docs/architecture.md)
- [12 Core Algorithms Specification](docs/algorithms.md)
- [REST API Reference](docs/api-documentation.md)
- [Database Schema Design](docs/database-design.md)
- [Deployment & Troubleshooting](docs/deployment.md)
- [Testing Guide](docs/testing.md)
- [System Design & DSA Interview Q&A](docs/interview-preparation.md)

## Author

**Hemachandra Pinjala** ([@hemu1196](https://github.com/hemu1196))

## License

Licensed under the MIT License. See [LICENSE](LICENSE).
