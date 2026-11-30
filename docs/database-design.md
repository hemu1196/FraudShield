# FraudShield — Database Design & Relational Entity Specification

## Overview
FraudShield employs a normalized relational architecture designed for PostgreSQL 16 (with Flyway migration management). Financial values are preserved with high precision (`NUMERIC(18, 4)` and `BigDecimal`) to eliminate floating-point rounding errors. Timezones are strictly enforced via `TIMESTAMP WITH TIME ZONE` (`Instant` in Java).

---

## Entity-Relationship Diagram

```mermaid
erDiagram
    ROLES ||--o{ USERS : assigns
    CUSTOMERS ||--o{ ACCOUNTS : owns
    CUSTOMERS ||--o{ CUSTOMER_DEVICES : links
    DEVICES ||--o{ CUSTOMER_DEVICES : registered_to
    CUSTOMERS ||--o| CUSTOMER_PROFILES : maintains
    ACCOUNTS ||--o{ TRANSACTIONS : initiates
    MERCHANTS ||--o{ TRANSACTIONS : receives
    TRANSACTIONS ||--o| FRAUD_RESULTS : scores
    TRANSACTIONS ||--o{ FRAUD_RULE_HITS : triggers
    TRANSACTIONS ||--o| FRAUD_ALERTS : raises
    FRAUD_ALERTS ||--o| INVESTIGATION_CASES : creates
    INVESTIGATION_CASES ||--o{ INVESTIGATION_NOTES : documents
    USERS ||--o{ INVESTIGATION_CASES : investigates
    USERS ||--o{ AUDIT_LOGS : records

    USERS {
        bigint id PK
        string username UK
        string email UK
        string password_hash
        string full_name
        bigint role_id FK
        boolean enabled
        timestamp created_at
    }

    CUSTOMERS {
        string id PK
        string first_name
        string last_name
        string email
        string phone
        string kyc_status
        timestamp created_at
    }

    ACCOUNTS {
        string id PK
        string customer_id FK
        string account_number UK
        string account_type
        numeric balance
        string currency
        string status
        numeric risk_score
    }

    TRANSACTIONS {
        string id PK
        string sender_account_id FK
        string receiver_account_id
        string customer_id FK
        string merchant_id
        numeric amount
        string currency
        string channel
        string status
        string payment_method
        string device_id
        string ip_address
        double latitude
        double longitude
        string business_payment_key
        timestamp timestamp
    }

    FRAUD_RESULTS {
        string transaction_id PK, FK
        int risk_score
        string risk_classification
        string simulated_decision
        double detection_latency_ms
        string rule_config_version
    }

    FRAUD_RULE_HITS {
        bigint id PK
        string transaction_id FK
        string rule_id
        string rule_name
        int score_contribution
        text explanation
        text evidence_json
        bigint execution_time_nanos
    }

    FRAUD_ALERTS {
        string id PK
        string transaction_id FK
        int risk_score
        string severity
        string status
        string assigned_to FK
        string trigger_summary
        timestamp created_at
    }

    INVESTIGATION_CASES {
        string id PK
        string alert_id FK
        string case_number UK
        string assigned_analyst FK
        string status
        string resolution
        text resolution_reason
    }
```

---

## Indexing Strategy

1. `transactions(sender_account_id, timestamp DESC)`: Supports $\mathcal{O}(1)$ index-assisted sliding-window retrieval for account velocity.
2. `transactions(business_payment_key)`: Provides fast B-tree lookup for business payment deduplication.
3. `fraud_results(risk_score DESC)`: Accelerates real-time dashboard top-risk queries.
4. `fraud_alerts(status, risk_score DESC)`: Optimizes triage queue queries for fraud analysts.
5. `audit_logs(created_at DESC)`: Empowers compliance queries with temporal sorting.
