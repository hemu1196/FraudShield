# FraudShield REST API Documentation

## Overview

The FraudShield backend exposes a comprehensive, RESTful OpenAPI-compliant API under `/api/v1`. All endpoints (except public authentication) require a valid JWT Bearer token in the `Authorization` header:

```http
Authorization: Bearer <jwt_access_token>
```

Base URL: `http://localhost:8080/api/v1`  
Interactive Swagger UI: `http://localhost:8080/swagger-ui.html`  
OpenAPI JSON Spec: `http://localhost:8080/v3/api-docs`

---

## 1. Authentication Endpoints

### 1.1 Login & Obtain JWT Token
- **Endpoint**: `POST /auth/login`
- **Access**: Public
- **Request Body**:
```json
{
  "username": "analyst@fraudshield.internal",
  "password": "Password123!"
}
```
- **Response**: `200 OK`
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "analyst@fraudshield.internal",
  "email": "analyst@fraudshield.internal",
  "role": "ROLE_ANALYST",
  "expiresAt": 1733089200000
}
```

### 1.2 User Registration
- **Endpoint**: `POST /auth/register`
- **Access**: `ROLE_ADMIN`
- **Request Body**:
```json
{
  "username": "new_analyst",
  "email": "analyst2@fraudshield.internal",
  "password": "SecurePassword123!",
  "role": "ROLE_ANALYST"
}
```

---

## 2. Transaction Ingestion & Querying

### 2.1 Ingest Financial Transaction
- **Endpoint**: `POST /transactions`
- **Access**: Authenticated (`ROLE_ANALYST`, `ROLE_INVESTIGATOR`, `ROLE_ADMIN`)
- **Request Body**:
```json
{
  "transactionId": "TXN_78341920",
  "sourceAccountId": "ACC_10001",
  "destinationAccountId": "ACC_20002",
  "amount": 4999.00,
  "currency": "USD",
  "timestamp": "2026-11-30T10:15:30Z",
  "channel": "ONLINE",
  "merchantCategoryCode": "5732",
  "terminalId": "TERM_ONLINE_01",
  "ipAddress": "198.51.100.42",
  "deviceId": "DEV_FINGERPRINT_A9",
  "latitude": 40.7128,
  "longitude": -74.0060
}
```
- **Response**: `200 OK`
```json
{
  "transactionId": "TXN_78341920",
  "status": "APPROVED",
  "riskScore": 18.5,
  "riskClassification": "LOW",
  "evaluatedRulesCount": 9,
  "triggeredRules": [],
  "processingLatencyNanos": 312000,
  "evaluatedAt": "2026-11-30T10:15:30.312Z"
}
```

### 2.2 Search Transactions (Paginated & Filtered)
- **Endpoint**: `GET /transactions`
- **Query Parameters**:
  - `page`: Page index (default: `0`)
  - `size`: Page size (default: `20`)
  - `status`: `APPROVED`, `FLAGGED`, `BLOCKED`, `PENDING`
  - `accountId`: Filter by account ID
  - `minAmount`: Minimum amount filter
  - `maxAmount`: Maximum amount filter
  - `fromTimestamp`: ISO-8601 start time
  - `toTimestamp`: ISO-8601 end time

### 2.3 Get Transaction Details
- **Endpoint**: `GET /transactions/{transactionId}`
- **Response**: `200 OK` with full transaction details, payload, location, device hash, and audit log.

---

## 3. Fraud Alerts & Triage

### 3.1 List Priority Alerts
- **Endpoint**: `GET /alerts`
- **Query Parameters**:
  - `severity`: `LOW`, `MEDIUM`, `HIGH`, `CRITICAL`
  - `status`: `NEW`, `IN_REVIEW`, `RESOLVED`, `FALSE_POSITIVE`
  - `assignedTo`: Username of assigned analyst
- **Response**: `200 OK` (ordered by `AlertPriorityQueue` risk priority score descending).

### 3.2 Update Alert Status & Triage
- **Endpoint**: `PUT /alerts/{alertId}/status`
- **Access**: `ROLE_ANALYST`, `ROLE_INVESTIGATOR`
- **Request Body**:
```json
{
  "status": "IN_REVIEW",
  "assignedTo": "analyst@fraudshield.internal",
  "comment": "Initiated customer outreach via registered telephone."
}
```

---

## 4. Fraud Investigation Cases

### 4.1 Create Investigation Dossier
- **Endpoint**: `POST /investigations`
- **Request Body**:
```json
{
  "title": "Suspected Card Testing Attack on BIN 411111",
  "primaryAccountId": "ACC_10001",
  "associatedAlertIds": ["ALT_001", "ALT_002"],
  "priority": "HIGH",
  "description": "Customer account experienced 12 micro-authorizations within 45 seconds followed by large cash withdrawal."
}
```

### 4.2 Freeze Account
- **Endpoint**: `POST /investigations/{caseId}/freeze-account`
- **Access**: `ROLE_INVESTIGATOR`, `ROLE_ADMIN`
- **Request Body**:
```json
{
  "accountId": "ACC_10001",
  "reason": "Confirmed unauthorized account takeover pattern"
}
```

---

## 5. Network Graph Analytics

### 5.1 Query Account Transaction Neighborhood
- **Endpoint**: `GET /graph/subgraph/{accountId}?depth=2`
- **Response**: `200 OK` formatted for Cytoscape.js:
```json
{
  "nodes": [
    {"id": "ACC_10001", "label": "ACC_10001", "type": "ACCOUNT", "riskScore": 85},
    {"id": "ACC_20002", "label": "ACC_20002", "type": "MULE", "riskScore": 72}
  ],
  "edges": [
    {"id": "e1", "source": "ACC_10001", "target": "ACC_20002", "amount": 4900.0, "timestamp": "2026-11-30T10:00:00Z"}
  ]
}
```

### 5.2 Detect Directed Transfer Cycles
- **Endpoint**: `GET /graph/cycles?windowHours=24&minAmount=1000`
- **Response**: `200 OK` list of detected closed loops ($A \to B \to C \to A$) with path length and cycle completion duration.

---

## 6. Rule Management & Strategy Tuning

### 6.1 List Active Detection Rules
- **Endpoint**: `GET /rules`
- **Response**: List of configured strategies with active toggle, threshold values, and assigned risk weights.

### 6.2 Update Rule Thresholds & Enablement
- **Endpoint**: `PUT /rules/{ruleId}`
- **Access**: `ROLE_ADMIN`
- **Request Body**:
```json
{
  "enabled": true,
  "weight": 35.0,
  "parameters": {
    "velocityLimit30s": "3",
    "velocityLimit60s": "5",
    "maxTravelSpeedKmH": "800.0"
  }
}
```

---

## 7. Synthetic Transaction Simulator

### 7.1 Start Transaction Simulation
- **Endpoint**: `POST /simulator/start`
- **Access**: `ROLE_ADMIN`
- **Request Body**:
```json
{
  "transactionsPerSecond": 50,
  "fraudPercentage": 15,
  "scenarios": ["VELOCITY_BURST", "IMPOSSIBLE_TRAVEL", "CARD_TESTING", "CIRCULAR_LAUNDERING"]
}
```

### 7.2 Stop Simulation
- **Endpoint**: `POST /simulator/stop`
- **Access**: `ROLE_ADMIN`

---

## 8. Algorithm Interactive Lab

### 8.1 Evaluate Algorithm in Isolation
- **Endpoint**: `POST /algorithm-lab/execute`
- **Request Body**:
```json
{
  "algorithm": "IMPOSSIBLE_TRAVEL",
  "payload": {
    "loc1": {"lat": 40.7128, "lon": -74.0060, "time": "2026-11-30T10:00:00Z"},
    "loc2": {"lat": 51.5074, "lon": -0.1278, "time": "2026-11-30T10:30:00Z"}
  }
}
```
- **Response**:
```json
{
  "triggered": true,
  "distanceKm": 5570.2,
  "elapsedHours": 0.5,
  "impliedSpeedKmH": 11140.4,
  "complexity": "O(1) Time, O(1) Auxiliary Space",
  "executionLatencyNanos": 4500
}
```
