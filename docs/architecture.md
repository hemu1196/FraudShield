# FraudShield Architecture & System Design

## 1. High-Level Architecture Overview

FraudShield is an enterprise-grade, real-time financial transaction monitoring and fraud detection engine. It processes live transaction streams with sub-millisecond evaluation latencies, using custom Java data structures, statistical profiling, and graph analytics before persisting state and alerting fraud operations.

```mermaid
flowchart TD
    subgraph Ingestion["1. Ingestion Layer"]
        CLI[Transaction Simulator / External POS / Mobile App] -->|HTTP REST POST /api/v1/transactions| IngestionController[Spring Boot Transaction Controller]
        IngestionController -->|Validate DTO & Authenticate| PreFilter[Rate Limiter & Format Validator]
    end

    subgraph Streaming["2. Event Streaming & Decoupling"]
        PreFilter -->|Publish Transaction Event| KafkaTopic["Kafka: transactions-incoming (Partition Key: accountId)"]
        KafkaTopic -->|Consumer Group: fraud-detection-workers| KafkaConsumerService[Concurrent Kafka Consumer]
    end

    subgraph CoreEngine["3. In-Memory Java DSA Detection Engine"]
        KafkaConsumerService --> Pipeline[Fraud Rule Evaluation Pipeline]
        
        subgraph Algorithms["12 Specialized DSA Evaluators"]
            A1["Dual-Index Hash Map (Duplicate Detection)"]
            A2["ArrayDeque Sliding Windows (Velocity Engine)"]
            A3["Welford's Algorithm (Running Z-Score Anomaly)"]
            A4["Haversine Formula (Impossible Travel Speed)"]
            A5["Hash-Set Fingerprint Baseline (Device Registry)"]
            A6["Adjacency-List Graph (Account Flow Graph)"]
            A7["3-Color DFS Back-Edge (Cycle Detection)"]
            A8["Disjoint Set Union (Syndicate Clustering)"]
            A9["Rolling Sliding Window (Card Testing Probing)"]
            A10["PriorityQueue (Alert Risk Prioritization)"]
            A11["Bounded Min-Heap (Top-K Risky Accounts)"]
            A12["Binary Search (Sorted In-Memory Queries)"]
        end

        Pipeline --> Algorithms
        Algorithms --> RiskAggregator["Risk Scoring Engine (Exponential Dampening Delta=0.65)"]
    end

    subgraph Persistence["4. Persistence & Multi-Tier Caching"]
        RiskAggregator --> CacheCheck{Redis Available?}
        CacheCheck -->|Yes| RedisCache[Redis L2 Cache: Customer Profiles & Velocity]
        CacheCheck -->|Fallback| LocalL1[ConcurrentHashMap L1 Cache]
        
        RiskAggregator -->|Batch / Async Write| Postgres[(PostgreSQL 16 Relational Store)]
        Postgres --- Flyway[Flyway Migrations]
    end

    subgraph Notification["5. Real-Time Alerting & UI"]
        RiskAggregator -->|Risk Score >= 70 or CRITICAL| AlertQueue[Alert Priority Queue]
        AlertQueue --> SSE[Server-Sent Events / SSE Emitter]
        SSE --> ReactFrontend["React + TypeScript + Vite Dashboard"]
        Postgres --> REST[REST API /api/v1/...]
        REST --> ReactFrontend
    end
```

---

## 2. Key Architectural Design Patterns

FraudShield leverages proven Object-Oriented and Distributed Systems design patterns to maintain strict separation of concerns, testability, and horizontal scalability:

### 1. Strategy Pattern (`FraudRuleStrategy`)
- **Location**: `com.fraudshield.engine.rule`
- **Purpose**: Each fraud detection algorithm is encapsulated in an isolated rule implementation implementing `FraudRuleStrategy`.
- **Benefit**: New rules can be plugged in or dynamic weights updated at runtime without modifying the central evaluation loop. Rules are independently testable in pure Java unit tests without Spring or database context.

### 2. Builder Pattern (`Transaction.builder()`, `FraudAssessmentResult.builder()`)
- **Location**: `com.fraudshield.engine.model`
- **Purpose**: Transactions and assessment reports contain numerous immutable fields (geographic coordinates, terminal IDs, merchant category codes, device hashes, multi-factor tokens).
- **Benefit**: Ensures object immutability and thread safety across concurrent Kafka consumer worker threads.

### 3. Factory Pattern (`TransactionScenarioGenerator`)
- **Location**: `com.fraudshield.simulator`
- **Purpose**: Generates realistic synthetic transaction streams reflecting specific attack vectors:
  - Velocity Floods
  - Sudden Geo-Displacement (Impossible Travel)
  - Card Testing Micro-Authorizations
  - Layered Money Laundering Circular Transfers ($A \to B \to C \to A$)
- **Benefit**: Provides repeatable, deterministic testing fixtures for benchmarking and visual demonstration.

### 4. Priority Queue / Heap-Based Ordering (`AlertPriorityQueue`, `TopKRiskyAccountsHeap`)
- **Location**: `com.fraudshield.engine.algorithm`
- **Purpose**: High-severity fraud alerts are dynamically prioritized over routine transactions, and top-risk accounts are tracked without $O(N \log N)$ full-table sorts.
- **Benefit**: Ensures fraud operations triage the most financially threatening cases immediately.

### 5. Repository Pattern (`Spring Data JPA`)
- **Location**: `com.fraudshield.repository`
- **Purpose**: Decouples business services from relational SQL queries, schema structure, and JDBC details.
- **Benefit**: Enables transparent switching between PostgreSQL 16 (production) and H2 in-memory PostgreSQL mode (local dev & automated CI tests).

### 6. Layered Defense & Fallback Pattern (`CacheService`)
- **Location**: `com.fraudshield.service.CacheService`
- **Purpose**: Graceful degradation when external infrastructure (Redis) is offline.
- **Benefit**: If Redis connection fails, the system automatically falls back to an internal thread-safe `ConcurrentHashMap` with TTL pruning, preventing transaction pipeline stalls.

---

## 3. Real-Time Event Processing & Concurrency Model

```mermaid
sequenceDiagram
    autonumber
    actor Client as POS / Payment Terminal
    participant Controller as TransactionController
    participant Kafka as Kafka (transactions-incoming)
    participant Engine as FraudDetectionEngine
    participant Rules as Strategy Rules
    participant Scoring as RiskScoringEngine
    participant DB as PostgreSQL 16
    participant AlertSvc as RealtimeNotificationService
    participant Analyst as Analyst Web Console

    Client->>Controller: POST /api/v1/transactions
    Controller->>Kafka: Publish event (key: accountId)
    Controller-->>Client: 202 ACCEPTED (TxId, PENDING)
    Kafka->>Engine: Poll batch (Consumer Group)
    
    activate Engine
    Engine->>Rules: Parallel rule evaluations
    Rules->>Rules: Velocity (Deque), Haversine, Welford Z-score, Graph DFS
    Rules-->>Scoring: Return List<RuleHit>
    Scoring->>Scoring: Sub-additive aggregation (delta=0.65)
    
    alt Risk Score >= 70 (HIGH/CRITICAL)
        Scoring->>DB: Persist Transaction (FLAGGED/BLOCKED)
        Scoring->>DB: Create Security Alert & Investigation Dossier
        Scoring->>AlertSvc: Broadcast Alert Event
        AlertSvc-->>Analyst: Server-Sent Event (SSE Push)
    else Risk Score < 70 (LOW/MEDIUM)
        Scoring->>DB: Persist Transaction (APPROVED)
    end
    deactivate Engine
```

### Partitioning Strategy
- **Kafka Partition Key**: `accountId`
- **Guarantee**: All transactions originating from or targeting a specific account are guaranteed to land on the same Kafka partition.
- **Concurrency Benefit**: Ensures strict chronological order per account without requiring distributed locks across multiple worker nodes. Sliding window velocity calculations and running spending baselines can be updated safely without cross-node synchronization bottlenecks.

### Anti-Double-Counting Sub-Additive Risk Formula
When multiple rules trigger simultaneously (e.g., Velocity Spike + Impossible Travel + Unknown Device), standard additive summation yields unrealistic scores ($> 100$) and linear bias. FraudShield implements a sub-additive exponential dampening model:

$$S_{\text{aggregate}} = 100 \times \left(1 - \prod_{i=1}^{k} \left(1 - \delta \cdot \frac{w_i}{100}\right)\right)$$

Where:
- $w_i \in [0, 100]$: Base weight of triggered rule $i$.
- $\delta = 0.65$: Correlation discount factor penalizing correlated redundant rule triggers.
- Result: Asymptotic bound strictly inside $[0, 100]$.

---

## 4. Graph Analytics Engine Design

Financial crime syndicates often split funds across multiple mule accounts before pooling them into an exit account (money laundering / layering). FraudShield implements an in-memory directed graph engine:

```mermaid
graph LR
    subgraph Cycle["Directed Cycle (A -> B -> C -> A)"]
        AccA((Account A)) -->|"$9,500 (10:00)"| AccB((Account B))
        AccB -->|"$9,200 (10:15)"| AccC((Account C))
        AccC -->|"$8,900 (10:30)"| AccA
    end

    subgraph Syndicate["Syndicate Cluster (DSU)"]
        Mule1((Mule 1)) --- SharedIP[Shared IP / Device]
        Mule2((Mule 2)) --- SharedIP
        SharedIP --- Master((Syndicate Master))
    end
```

### Cycle Detection Algorithm
- **Class**: `GraphCycleDetector.java`
- **Method**: 3-Color Depth-First Search (`WHITE` = unvisited, `GRAY` = currently on DFS call stack, `BLACK` = fully explored).
- **Temporal Filter**: A cycle is only considered suspicious if completed within a configurable rolling window ($\Delta t \le 24$ hours) and transfer amounts match within $\ge 70\%$ tolerance (accounting for laundering commission cuts).
- **Complexity**: $O(V + E)$ time, $O(V)$ auxiliary recursion stack space.

### Syndicate Clustering Algorithm
- **Class**: `DisjointSetUnion.java`
- **Method**: Union-Find with Path Compression and Union by Rank.
- **Complexity**: Nearly linear $O(\alpha(V))$ amortized time where $\alpha$ is the Inverse Ackermann function.

---

## 5. Security & Multi-Tenant RBAC

FraudShield secures all endpoints via stateless JWT (JSON Web Tokens) using an HMAC-SHA256 signature scheme:
- `ROLE_ANALYST`: Can view dashboards, triage alerts, search transactions, inspect graph topologies, and run algorithm lab tests.
- `ROLE_INVESTIGATOR`: Can transition alert states, freeze accounts, add formal investigation notes, and export compliance audit dossiers.
- `ROLE_ADMIN`: Can activate/deactivate fraud detection rules, adjust threshold parameters, trigger simulator scenarios, and inspect system audit trails.

All sensitive actions (rule toggling, threshold changes, account freezes) append an immutable audit record in `fs_audit_logs`.
