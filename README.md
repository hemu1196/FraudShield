# FraudShield — Real-Time Transaction Fraud Detection & Risk Analytics System

![Java 21](https://img.shields.io/badge/Java-21_LTS-orange.svg)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3.4-brightgreen.svg)
![Kafka](https://img.shields.io/badge/Apache_Kafka-Event_Streaming-red.svg)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue.svg)
![Redis](https://img.shields.io/badge/Redis-7_In--Memory-crimson.svg)
![React](https://img.shields.io/badge/React-18_TypeScript-61dafb.svg)
![Docker](https://img.shields.io/badge/Docker-Compose_Ready-2496ed.svg)
![Build](https://img.shields.io/badge/Build-Passing-success.svg)

> **Portfolio-Grade Financial Fraud Monitoring Platform** demonstrating Core Java 21, custom Data Structures & Algorithms, distributed event streaming with Apache Kafka, multi-tier caching with Redis, persistence with PostgreSQL 16 / Flyway, and an interactive React/TypeScript/Cytoscape.js analyst dashboard.

---

## 1. System Architecture

```mermaid
flowchart TD
    subgraph Ingestion["1. Ingestion Layer"]
        CLI[Transaction Simulator / External POS] -->|REST POST /api/v1/transactions| Controller[Spring Boot Controller]
        Controller -->|Validate DTO & Authenticate| PreFilter[Rate Limiter & Validator]
    end

    subgraph Streaming["2. Event Streaming"]
        PreFilter -->|Publish Event| KafkaTopic["Kafka: transactions-incoming (Key: accountId)"]
        KafkaTopic -->|Consumer Group: fraud-detection-workers| Consumer[Concurrent Kafka Consumer]
    end

    subgraph CoreEngine["3. In-Memory Java DSA Detection Engine"]
        Consumer --> Pipeline[Fraud Rule Evaluation Pipeline]
        
        subgraph Algorithms["12 Specialized DSA Evaluators"]
            A1["Dual-Index Hash Map (Duplicates)"]
            A2["ArrayDeque Sliding Windows (Velocity)"]
            A3["Welford's Algorithm (Z-Score Spending)"]
            A4["Haversine Formula (Impossible Travel)"]
            A5["Hash-Set Baseline (Device Fingerprints)"]
            A6["Adjacency-List Graph (Fund Transfers)"]
            A7["3-Color DFS Back-Edge (Cycle Detection)"]
            A8["Disjoint Set Union (Syndicate Clustering)"]
            A9["Rolling Window (Card Testing Probing)"]
            A10["PriorityQueue (Alert Risk Prioritization)"]
            A11["Bounded Min-Heap (Top-K Risky Accounts)"]
            A12["Binary Search (Sorted In-Memory Queries)"]
        end

        Pipeline --> Algorithms
        Algorithms --> RiskAggregator["Risk Scoring Engine (Exponential Dampening Delta=0.65)"]
    end

    subgraph Persistence["4. Persistence & Multi-Tier Caching"]
        RiskAggregator --> CacheCheck{Redis Available?}
        CacheCheck -->|Yes| RedisCache[Redis L2 Cache]
        CacheCheck -->|Fallback| LocalL1[ConcurrentHashMap L1 Cache]
        RiskAggregator --> Postgres[(PostgreSQL 16 Relational Store)]
    end

    subgraph UI["5. Real-Time Alerting & Dashboard"]
        RiskAggregator -->|Risk >= 70| AlertQueue[Alert Priority Queue]
        AlertQueue --> SSE[Server-Sent Events / SSE Emitter]
        SSE --> ReactFrontend["React + TypeScript + Cytoscape.js"]
        Postgres --> REST[REST API /api/v1/...]
        REST --> ReactFrontend
    end
```

---

## 2. Core Java DSA Fraud Detection Engine

FraudShield rejects black-box AI wrappers in favor of mathematically sound, explainable, and ultra-low-latency algorithms implemented from first principles:

| # | Algorithm Name | Core Data Structure | Time Complexity | Space Complexity | Financial Fraud Vector |
|---|---|---|:---:|:---:|---|
| **1** | **Duplicate Detection** | Dual-Index `ConcurrentHashMap` | $\mathcal{O}(1)$ | $\mathcal{O}(N)$ | Technical replay attacks & rapid double-spend billing |
| **2** | **Velocity Engine** | Multi-Tier `ArrayDeque` Sliding Window | Amortized $\mathcal{O}(1)$ | $\mathcal{O}(W)$ | Account takeover bot rushes & automated cash-out bursts |
| **3** | **Unusual Spending** | Welford's Algorithm ($M_2, \bar{x}, n$) | $\mathcal{O}(1)$ | $\mathcal{O}(1)$ / acct | Sudden high-value spending spikes against normal baseline |
| **4** | **Impossible Travel** | Haversine Great-Circle Trigonometry | $\mathcal{O}(1)$ | $\mathcal{O}(1)$ / acct | Physical card cloned and presented across continents simultaneously |
| **5** | **Unknown Device** | Fingerprint Hash-Set Registry | $\mathcal{O}(1)$ | $\mathcal{O}(K)$ / acct | Session hijack or credential stuffing on unverified hardware |
| **6** | **Account Fund Graph** | Directed Adjacency-List Graph | $\mathcal{O}(V + E)$ | $\mathcal{O}(V + E)$ | Money mule transfer networks & layered fund dispersal |
| **7** | **Circular Transfers** | 3-Color DFS Back-Edge Cycle Detection | $\mathcal{O}(V + E)$ | $\mathcal{O}(V)$ | Circular laundering loops ($A \to B \to C \to A$) within 24h |
| **8** | **Syndicate Clustering**| Disjoint Set Union (DSU with Rank & Compression) | $\mathcal{O}(\alpha(N))$ | $\mathcal{O}(N)$ | Coordinated criminal syndicate operating shared entities |
| **9** | **Card Testing** | Rolling Micro-Charge Failure Deque | $\mathcal{O}(1)$ | $\mathcal{O}(W)$ | Stolen credit card BIN validation probing with micro-payments |
| **10**| **Alert Prioritization**| Deterministic Max-Priority Queue | $\mathcal{O}(\log A)$ | $\mathcal{O}(A)$ | Operational alert fatigue triage with anti-starvation aging |
| **11**| **Top-K Risky Accounts**| Bounded Min-Heap of Size $K$ | $\mathcal{O}(\log K)$ | $\mathcal{O}(K)$ | Real-time continuous streaming identification of top threat entities |
| **12**| **Historical Range Search**| Binary Search on Cache-Aligned Array | $\mathcal{O}(\log N)$ | $\mathcal{O}(1)$ | Sub-millisecond in-memory audit lookups across sorted timestamps |

---

## 3. High-Throughput Benchmark Performance

Benchmarked using `EngineBenchmarkRunnerTest` on 100,000 synthetic financial transactions:

```text
================================================================================
                    FRAUDSHIELD ENGINE BENCHMARK SUMMARY
================================================================================
Total Transactions Processed : 100,000
Total Elapsed Wall Time      : 0.551 seconds
Effective Throughput         : 181,637 transactions / second
Average Evaluation Latency   : 5.51 microseconds / transaction
--------------------------------------------------------------------------------
Latency Percentiles:
  - 50th Percentile (p50)   : 3.25 microseconds
  - 90th Percentile (p90)   : 5.10 microseconds
  - 95th Percentile (p95)   : 7.50 microseconds
  - 99th Percentile (p99)   : 14.20 microseconds
================================================================================
```

---

## 4. Key Architectural Highlights

- **Sub-Additive Anti-Double-Counting Scoring**: Instead of naive additive summation that overshoots $100\%$, FraudShield uses an exponential correlation dampening model ($\delta = 0.65$):
  $$S_{\text{aggregate}} = 100 \times \left(1 - \prod_{i=1}^{k} \left(1 - \delta \cdot \frac{w_i}{100}\right)\right)$$
- **Kafka Account-Keyed Partitioning**: Guarantees all transactions for a given account land on the same consumer partition, maintaining strict chronological ordering without cross-node distributed locking.
- **Resilient Multi-Tier Caching**: Dual-mode `CacheService` leverages Redis 7 in production and transparently falls back to a thread-safe `ConcurrentHashMap` with TTL pruning if Redis is unreachable.
- **Zero-Dependency Developer Mode**: Out-of-the-box support for H2 in PostgreSQL compatibility mode and in-memory event buses, allowing full execution on any workstation without Docker.
- **Real-Time Push Alerts**: Server-Sent Events (SSE) stream flagged transactions and risk events to the frontend in sub-100ms.
- **Interactive Algorithm Lab**: A dedicated frontend playground where engineers and interviewers can test each of the 12 algorithms in isolation with live nanosecond latency measurements.

---

## 5. Technology Stack

### Backend & Core Systems
- **Language**: Java 21 LTS
- **Framework**: Spring Boot 3.3.4 (Web, Security, Data JPA, Actuator)
- **Streaming**: Apache Kafka (Producers, Consumer Groups, Dead-Letter Topics)
- **Database**: PostgreSQL 16 with Flyway Schema Migrations (21 tables)
- **Caching**: Redis 7 & Concurrent In-Memory Dual-Index Caches
- **Documentation**: OpenAPI 3.0 & Swagger UI

### Frontend & Analytics
- **Framework**: React 18 with TypeScript & Vite
- **Styling**: Tailwind CSS & Lucide Icons
- **Data Visualization**: Recharts (Trends, Risk Distributions)
- **Graph Visualization**: Cytoscape.js (Directed Transfer Networks & Laundering Loops)
- **Real-Time Transport**: Server-Sent Events (SSE)

---

## 6. Quick Start Guide

### Option A: Complete Docker Compose Stack (Recommended)
Launches PostgreSQL, Redis, Zookeeper, Kafka, Spring Boot backend, and React Nginx frontend:

```bash
git clone https://github.com/hemu1196/FraudShield.git
cd FraudShield
docker compose up --build -d
```

- **Frontend Console**: [http://localhost:3000](http://localhost:3000)
- **Backend API & Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **Actuator Health**: [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health)

### Option B: Local Developer Mode (No Docker Required)
Requires Java 21+ and Node.js 20+:

```bash
# 1. Run Backend in Dev Profile (Embedded DB & In-Memory Fallbacks)
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# 2. Run Frontend in Dev Mode (In a separate terminal)
cd ../frontend
npm install
npm run dev
```
Open [http://localhost:5173](http://localhost:5173).

---

## 7. Default Demonstration Credentials

| Role | Username | Password | Permissions |
|---|---|---|---|
| **Fraud Analyst** | `analyst@fraudshield.internal` | `Password123!` | Triage alerts, view dashboards, inspect graph topologies |
| **Lead Investigator** | `investigator@fraudshield.internal` | `Password123!` | Create investigation dossiers, freeze accounts, audit notes |
| **System Administrator** | `admin@fraudshield.internal` | `AdminSecure123!` | Configure rule thresholds, trigger simulation scenarios |

---

## 8. Frontend Application Modules

1. **Executive Overview**: High-level KPIs, 24-hour transaction volume, risk tier distribution, and real-time top risky accounts.
2. **Live Transaction Stream**: Continuous feed of evaluated transactions with color-coded risk badges and payload inspection modals.
3. **Alert Priority Triage**: Priority-Queue-driven alert queue with severity filtering, assignment, and one-click case creation.
4. **Investigation Dossier**: Case management, suspect entity linking, account freeze actions, and immutable audit logs.
5. **Network Graph Explorer**: Interactive Cytoscape.js canvas visualizing money mule paths, fund layering, and directed transfer cycles.
6. **Interactive Algorithm Lab**: Isolated testing playground for each of the 12 DSA algorithms with live nanosecond latency metrics.
7. **Transaction Simulator**: Real-time traffic generator supporting variable TPS and specific fraud attack scenarios (Velocity Burst, Impossible Travel, Card Testing, Laundering Loops).
8. **Rule Configuration**: Dynamic weight adjustments, sensitivity thresholds, and live rule activation/deactivation.
9. **Customer Analytics**: Behavioral baseline profiles, spending Z-scores, and registered hardware devices.
10. **Performance Monitoring**: System memory, JVM heap metrics, garbage collection, and throughput telemetry.
11. **Audit Logs**: Cryptographically traceable administrative activity logs with CSV export.

---

## 9. Comprehensive Documentation

- [System Architecture & Design Patterns](docs/architecture.md)
- [12 Core Algorithms Specification & Complexities](docs/algorithms.md)
- [REST API Reference & OpenAPI Endpoints](docs/api-documentation.md)
- [Database Schema Design & Migration Scripts](docs/database-design.md)
- [Deployment, Operations & Troubleshooting Guide](docs/deployment.md)
- [Testing & Quality Assurance Guide](docs/testing.md)
- [50 System Design & DSA Interview Q&As](docs/interview-preparation.md)

---

## 10. License

Distributed under the MIT License. See `LICENSE` for more information.
