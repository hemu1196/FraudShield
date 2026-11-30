-- ============================================================================
-- FRAUDSHIELD POSTGRESQL RELATIONAL DATABASE SCHEMA (V1)
-- Normalized enterprise schema supporting real-time transaction monitoring,
-- explainable fraud scoring, graph intelligence, and investigation auditing.
-- ============================================================================

-- 1. Roles & Users (RBAC)
CREATE TABLE IF NOT EXISTS roles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    role_id BIGINT NOT NULL REFERENCES roles(id),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);

-- 2. Customers & Accounts
CREATE TABLE IF NOT EXISTS customers (
    id VARCHAR(64) PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(150),
    phone VARCHAR(50),
    kyc_status VARCHAR(50) NOT NULL DEFAULT 'VERIFIED',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS accounts (
    id VARCHAR(64) PRIMARY KEY,
    customer_id VARCHAR(64) NOT NULL REFERENCES customers(id),
    account_number VARCHAR(64) NOT NULL UNIQUE,
    account_type VARCHAR(50) NOT NULL DEFAULT 'CHECKING',
    balance NUMERIC(18, 4) NOT NULL DEFAULT 0.0000,
    currency VARCHAR(10) NOT NULL DEFAULT 'USD',
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    risk_score NUMERIC(5, 2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_accounts_customer_id ON accounts(customer_id);

-- 3. Merchants
CREATE TABLE IF NOT EXISTS merchants (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    category VARCHAR(80) NOT NULL DEFAULT 'GENERAL',
    risk_level VARCHAR(50) NOT NULL DEFAULT 'LOW',
    country_code VARCHAR(10) NOT NULL DEFAULT 'US',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 4. Devices & Customer-Device Associations
CREATE TABLE IF NOT EXISTS devices (
    id VARCHAR(100) PRIMARY KEY,
    fingerprint_hash VARCHAR(255),
    device_type VARCHAR(50),
    os VARCHAR(50),
    browser VARCHAR(50),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS customer_devices (
    id BIGSERIAL PRIMARY KEY,
    customer_id VARCHAR(64) NOT NULL REFERENCES customers(id),
    device_id VARCHAR(100) NOT NULL REFERENCES devices(id),
    first_seen TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_seen TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usage_count BIGINT NOT NULL DEFAULT 1,
    is_trusted BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_customer_device UNIQUE (customer_id, device_id)
);

-- 5. Customer Spending Profiles (Welford Algorithmic State)
CREATE TABLE IF NOT EXISTS customer_profiles (
    customer_id VARCHAR(64) PRIMARY KEY REFERENCES customers(id),
    transaction_count BIGINT NOT NULL DEFAULT 0,
    running_mean NUMERIC(18, 4) NOT NULL DEFAULT 0.0000,
    running_m2 NUMERIC(24, 6) NOT NULL DEFAULT 0.000000,
    min_amount NUMERIC(18, 4) NOT NULL DEFAULT 0.0000,
    max_amount NUMERIC(18, 4) NOT NULL DEFAULT 0.0000,
    last_tx_latitude DOUBLE PRECISION,
    last_tx_longitude DOUBLE PRECISION,
    last_tx_city VARCHAR(100),
    last_tx_country VARCHAR(10),
    last_tx_timestamp TIMESTAMP WITH TIME ZONE,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 6. Transactions
CREATE TABLE IF NOT EXISTS transactions (
    id VARCHAR(64) PRIMARY KEY,
    sender_account_id VARCHAR(64) NOT NULL REFERENCES accounts(id),
    receiver_account_id VARCHAR(64) NOT NULL,
    customer_id VARCHAR(64) NOT NULL REFERENCES customers(id),
    merchant_id VARCHAR(64),
    amount NUMERIC(18, 4) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'USD',
    channel VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL,
    payment_method VARCHAR(50) NOT NULL DEFAULT 'CARD',
    device_id VARCHAR(100),
    ip_address VARCHAR(45),
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    city VARCHAR(100),
    country_code VARCHAR(10),
    business_payment_key VARCHAR(255) NOT NULL,
    timestamp TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_tx_sender_timestamp ON transactions(sender_account_id, timestamp DESC);
CREATE INDEX IF NOT EXISTS idx_tx_receiver_timestamp ON transactions(receiver_account_id, timestamp DESC);
CREATE INDEX IF NOT EXISTS idx_tx_timestamp ON transactions(timestamp DESC);
CREATE INDEX IF NOT EXISTS idx_tx_biz_key ON transactions(business_payment_key);

-- 7. Fraud Results & Rule Hits
CREATE TABLE IF NOT EXISTS fraud_results (
    transaction_id VARCHAR(64) PRIMARY KEY REFERENCES transactions(id),
    risk_score INT NOT NULL,
    risk_classification VARCHAR(50) NOT NULL,
    simulated_decision VARCHAR(50) NOT NULL,
    detection_latency_ms DOUBLE PRECISION NOT NULL,
    rule_config_version VARCHAR(50) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_fraud_score ON fraud_results(risk_score DESC);
CREATE INDEX IF NOT EXISTS idx_fraud_classification ON fraud_results(risk_classification);

CREATE TABLE IF NOT EXISTS fraud_rule_hits (
    id BIGSERIAL PRIMARY KEY,
    transaction_id VARCHAR(64) NOT NULL REFERENCES transactions(id),
    rule_id VARCHAR(50) NOT NULL,
    rule_name VARCHAR(150) NOT NULL,
    score_contribution INT NOT NULL,
    explanation TEXT NOT NULL,
    evidence_json TEXT,
    execution_time_nanos BIGINT NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_rule_hits_tx ON fraud_rule_hits(transaction_id);
CREATE INDEX IF NOT EXISTS idx_rule_hits_rule ON fraud_rule_hits(rule_id);

-- 8. Fraud Rules Configuration & Versions
CREATE TABLE IF NOT EXISTS fraud_rules (
    rule_id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    default_weight INT NOT NULL DEFAULT 50,
    current_weight INT NOT NULL DEFAULT 50,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS fraud_rule_versions (
    id BIGSERIAL PRIMARY KEY,
    version_label VARCHAR(50) NOT NULL,
    configuration_json TEXT NOT NULL,
    applied_by VARCHAR(100) NOT NULL,
    applied_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 9. Fraud Alerts (Investigation Queue)
CREATE TABLE IF NOT EXISTS fraud_alerts (
    id VARCHAR(64) PRIMARY KEY,
    transaction_id VARCHAR(64) NOT NULL REFERENCES transactions(id),
    risk_score INT NOT NULL,
    severity VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'OPEN',
    assigned_to VARCHAR(100) REFERENCES users(username),
    trigger_summary VARCHAR(255) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP WITH TIME ZONE
);

CREATE INDEX IF NOT EXISTS idx_alerts_status_score ON fraud_alerts(status, risk_score DESC);

-- 10. Investigation Cases & Notes
CREATE TABLE IF NOT EXISTS investigation_cases (
    id VARCHAR(64) PRIMARY KEY,
    alert_id VARCHAR(64) NOT NULL REFERENCES fraud_alerts(id),
    case_number VARCHAR(50) NOT NULL UNIQUE,
    assigned_analyst VARCHAR(100) REFERENCES users(username),
    status VARCHAR(50) NOT NULL DEFAULT 'IN_PROGRESS',
    resolution VARCHAR(50),
    resolution_reason TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS investigation_notes (
    id BIGSERIAL PRIMARY KEY,
    case_id VARCHAR(64) NOT NULL REFERENCES investigation_cases(id),
    author_username VARCHAR(100) NOT NULL REFERENCES users(username),
    note_text TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 11. Blacklisted Entities
CREATE TABLE IF NOT EXISTS blacklisted_entities (
    id BIGSERIAL PRIMARY KEY,
    entity_type VARCHAR(50) NOT NULL, -- ACCOUNT, DEVICE, IP, MERCHANT
    entity_value VARCHAR(255) NOT NULL,
    reason VARCHAR(255) NOT NULL,
    created_by VARCHAR(100) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_entity_type_value UNIQUE (entity_type, entity_value)
);

-- 12. Idempotency & Transactional Outbox
CREATE TABLE IF NOT EXISTS processed_events (
    event_id VARCHAR(100) PRIMARY KEY,
    event_type VARCHAR(100) NOT NULL,
    processed_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS outbox_events (
    id BIGSERIAL PRIMARY KEY,
    aggregate_type VARCHAR(100) NOT NULL,
    aggregate_id VARCHAR(100) NOT NULL,
    event_type VARCHAR(100) NOT NULL,
    payload TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    published BOOLEAN NOT NULL DEFAULT FALSE
);

-- 13. Simulation Runs
CREATE TABLE IF NOT EXISTS simulation_runs (
    id VARCHAR(64) PRIMARY KEY,
    status VARCHAR(50) NOT NULL DEFAULT 'RUNNING',
    total_transactions INT NOT NULL DEFAULT 0,
    fraud_transactions INT NOT NULL DEFAULT 0,
    tps_target INT NOT NULL DEFAULT 50,
    scenario_name VARCHAR(100),
    started_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP WITH TIME ZONE
);

-- 14. Audit Logs
CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(100) NOT NULL,
    action VARCHAR(100) NOT NULL,
    resource_type VARCHAR(100) NOT NULL,
    resource_id VARCHAR(100),
    details TEXT,
    ip_address VARCHAR(45),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_audit_created ON audit_logs(created_at DESC);
