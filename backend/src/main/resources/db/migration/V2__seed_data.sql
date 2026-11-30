-- Seed Roles
INSERT INTO roles (id, name, description) VALUES
(1, 'ROLE_ADMIN', 'System Administrator with full configuration and user management rights'),
(2, 'ROLE_FRAUD_ANALYST', 'Security analyst conducting transaction triage, alert resolution and graph exploration'),
(3, 'ROLE_AUDITOR', 'Read-only access for compliance reporting and audit verification')
ON CONFLICT (id) DO NOTHING;

-- Seed Users
INSERT INTO users (id, username, email, password_hash, full_name, role_id, enabled) VALUES
(1, 'admin', 'admin@fraudshield.internal', '$2a$10$e8w8GfZ9Z8T5X1hR8sX7zeO6fD3G4L1p2A8s7d6f5g4h3j2k1l', 'Lead Administrator', 1, TRUE),
(2, 'analyst', 'analyst@fraudshield.internal', '$2a$10$e8w8GfZ9Z8T5X1hR8sX7zeO6fD3G4L1p2A8s7d6f5g4h3j2k1l', 'Primary Security Analyst', 2, TRUE),
(3, 'auditor', 'auditor@fraudshield.internal', '$2a$10$e8w8GfZ9Z8T5X1hR8sX7zeO6fD3G4L1p2A8s7d6f5g4h3j2k1l', 'Internal Compliance Auditor', 3, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Seed Fraud Detection Rules
INSERT INTO fraud_rules (rule_id, name, description, default_weight, current_weight, enabled) VALUES
('RULE-001', 'Duplicate Transaction Rule', 'Detects technical replay attacks and rapid duplicate payment attempts.', 85, 85, TRUE),
('RULE-002', 'Transaction Velocity Rule', 'Identifies unusually high transaction rates within 30s, 60s, 5m, or 1h windows.', 65, 65, TRUE),
('RULE-003', 'Unusual Spending Rule', 'Flags transactions that deviate significantly from historical spending baseline (Welford Z-score).', 55, 55, TRUE),
('RULE-004', 'Impossible Travel Rule', 'Calculates great-circle distance and implied velocity between consecutive locations.', 75, 75, TRUE),
('RULE-005', 'Unknown Device Rule', 'Checks customer device registry for unrecognized hardware fingerprints.', 35, 35, TRUE),
('RULE-006', 'Circular Transaction Rule', 'Detects directed graph cycles indicative of circular layering or volume manipulation.', 70, 70, TRUE),
('RULE-007', 'Card Testing Rule', 'Identifies repeated payment failures and micro-payment probing patterns.', 80, 80, TRUE),
('RULE-008', 'Syndicate Cluster Risk Rule', 'Discovers connected account components exceeding normal single-user entity boundaries.', 50, 50, TRUE),
('RULE-009', 'High Risk Merchant Category Rule', 'Flags transactions involving known high-risk or sanctioned merchant categories.', 40, 40, TRUE)
ON CONFLICT (rule_id) DO NOTHING;

-- Seed Initial Rule Configuration Version
INSERT INTO fraud_rule_versions (id, version_label, configuration_json, applied_by) VALUES
(1, 'v1.0.0-initial', '{"weights":{"RULE-001":85,"RULE-002":65,"RULE-003":55,"RULE-004":75,"RULE-005":35,"RULE-006":70,"RULE-007":80,"RULE-008":50,"RULE-009":40}}', 'system')
ON CONFLICT (id) DO NOTHING;

-- Seed Demonstration Customers & Accounts
INSERT INTO customers (id, first_name, last_name, email, phone, kyc_status) VALUES
('CUST-1001', 'John', 'Doe', 'johndoe@example.com', '+1-555-0101', 'VERIFIED'),
('CUST-1002', 'Jane', 'Smith', 'janesmith@example.com', '+1-555-0102', 'VERIFIED'),
('CUST-1003', 'Robert', 'Taylor', 'roberttaylor@example.com', '+1-555-0103', 'VERIFIED'),
('CUST-1004', 'Emily', 'Brown', 'emilybrown@example.com', '+1-555-0104', 'VERIFIED'),
('CUST-MULE-1', 'Alex', 'Vance', 'alexv@example.org', '+1-555-0999', 'SUSPENDED')
ON CONFLICT (id) DO NOTHING;

INSERT INTO accounts (id, customer_id, account_number, account_type, balance, currency, status, risk_score) VALUES
('ACC-1001', 'CUST-1001', 'CHK-9041284711', 'CHECKING', 14500.0000, 'USD', 'ACTIVE', 5.00),
('ACC-1002', 'CUST-1002', 'CHK-9041284712', 'CHECKING', 8200.5000, 'USD', 'ACTIVE', 12.00),
('ACC-1003', 'CUST-1003', 'CHK-9041284713', 'CHECKING', 3400.0000, 'USD', 'ACTIVE', 8.00),
('ACC-1004', 'CUST-1004', 'SAV-9041284714', 'SAVINGS', 45000.0000, 'USD', 'ACTIVE', 2.00),
('ACC-MULE-1', 'CUST-MULE-1', 'CHK-6661284799', 'CHECKING', 120.0000, 'USD', 'MONITORED', 82.50)
ON CONFLICT (id) DO NOTHING;

-- Seed Merchants
INSERT INTO merchants (id, name, category, risk_level, country_code) VALUES
('MERCH-001', 'Metro Grocery Store', 'GROCERY', 'LOW', 'US'),
('MERCH-002', 'Tech Hardware Depot', 'ELECTRONICS', 'LOW', 'US'),
('MERCH-003', 'Central Fuel Station', 'AUTOMOTIVE', 'LOW', 'US'),
('MERCH-DARK-01', 'Anon P2P Crypto Exchange', 'CRYPTO_MIXER', 'HIGH', 'XX'),
('MERCH-GAMBLE-01', 'Offshore Gaming Portal', 'UNREGULATED_GAMBLING', 'HIGH', 'CY')
ON CONFLICT (id) DO NOTHING;

-- Seed Devices
INSERT INTO devices (id, fingerprint_hash, device_type, os, browser) VALUES
('DEV-IOS-1001', 'fp_8f4a9b2c1d0e', 'MOBILE', 'iOS 18.2', 'Mobile Safari'),
('DEV-MAC-1001', 'fp_3e2a1b9c7d4f', 'DESKTOP', 'macOS 15.1', 'Chrome 131'),
('DEV-TOR-MULE', 'fp_9999ffff0000', 'DESKTOP', 'Linux', 'Tor Browser')
ON CONFLICT (id) DO NOTHING;

INSERT INTO customer_devices (customer_id, device_id, is_trusted) VALUES
('CUST-1001', 'DEV-IOS-1001', TRUE),
('CUST-1001', 'DEV-MAC-1001', TRUE),
('CUST-MULE-1', 'DEV-TOR-MULE', FALSE)
ON CONFLICT (customer_id, device_id) DO NOTHING;
