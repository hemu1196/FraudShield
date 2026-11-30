# FraudShield Deployment & Operations Guide

## 1. Prerequisites & System Requirements

FraudShield can be executed in two modes:
1. **Developer Mode (Zero-Dependency)**: Runs with embedded H2 (PostgreSQL compatibility mode) and in-memory Redis/Kafka fallbacks. Requires only Java 21+ and Node.js 18+.
2. **Production Containerized Mode**: Runs with dedicated PostgreSQL 16, Redis 7, and Apache Kafka cluster managed via Docker Compose.

### Minimum System Specifications
- **Operating System**: macOS 13+, Ubuntu 22.04 LTS+, or Windows 11 with WSL2
- **Memory**: 4 GB RAM minimum (8 GB recommended for Docker Compose stack)
- **Disk Space**: 5 GB free disk space
- **Tools**:
  - Docker & Docker Compose v2.20+
  - OpenJDK / Temurin 21 LTS (or 25 LTS)
  - Node.js 20+ and npm 10+
  - Standalone Apache Maven 3.9+ (or use included `mvnw`)

---

## 2. Fast Launch: Docker Compose

The complete multi-container architecture (Postgres, Redis, Kafka, Backend, Frontend) can be launched with a single command:

```bash
cd /Users/hemachandra/FraudShield
docker compose up --build -d
```

### Checking Container Health
```bash
docker compose ps
```

Expected output:
```text
NAME                     IMAGE                  STATUS                  PORTS
fraudshield-postgres     postgres:16-alpine     Up (healthy)            0.0.0.0:5432->5432/tcp
fraudshield-redis        redis:7-alpine         Up (healthy)            0.0.0.0:6379->6379/tcp
fraudshield-zookeeper    confluentinc/cp-zookeeper:7.5.0 Up             0.0.0.0:2181->2181/tcp
fraudshield-kafka        confluentinc/cp-kafka:7.5.0     Up (healthy)   0.0.0.0:9092->9092/tcp
fraudshield-backend      fraudshield-backend    Up (healthy)            0.0.0.0:8080->8080/tcp
fraudshield-frontend     fraudshield-frontend   Up                      0.0.0.0:3000->80/tcp
```

### Accessing Services
- **React Frontend Dashboard**: [http://localhost:3000](http://localhost:3000)
- **Spring Boot Backend REST API**: [http://localhost:8080](http://localhost:8080)
- **Swagger UI API Documentation**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **Spring Actuator Health Endpoint**: [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health)

### Default Demonstration Credentials
| Role | Username | Password |
|---|---|---|
| **Fraud Analyst** | `analyst@fraudshield.internal` | `Password123!` |
| **Lead Investigator** | `investigator@fraudshield.internal` | `Password123!` |
| **System Administrator** | `admin@fraudshield.internal` | `AdminSecure123!` |

---

## 3. Local Developer Launch (Without Docker)

If Docker is not currently running, you can run the backend and frontend directly:

### Step 1: Start Backend
```bash
cd /Users/hemachandra/FraudShield/backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```
*Note: The `dev` profile uses an in-memory database and in-memory message bus, initializing full seed accounts, rules, and mock data automatically.*

### Step 2: Start Frontend
```bash
cd /Users/hemachandra/FraudShield/frontend
npm run dev
```
The Vite development server will open on `http://localhost:5173`.

---

## 4. Environment Variables Configuration

Copy `.env.example` to `.env` to configure deployment properties:

```bash
cp .env.example .env
```

| Variable | Default Value | Description |
|---|---|---|
| `POSTGRES_DB` | `fraudshield` | PostgreSQL database name |
| `POSTGRES_USER` | `fraudshield` | PostgreSQL database username |
| `POSTGRES_PASSWORD` | `fraudshield_secret_pass` | PostgreSQL master password |
| `SPRING_PROFILES_ACTIVE` | `docker` | Active Spring profile (`dev` or `docker`) |
| `JWT_SECRET` | *(64-char hex)* | HMAC-SHA256 signature key |
| `JWT_EXPIRATION_MS` | `86400000` | Token expiration duration (24h) |
| `KAFKA_BOOTSTRAP_SERVERS` | `kafka:29092` | Kafka cluster broker address |
| `REDIS_HOST` | `redis` | Redis host |
| `REDIS_PORT` | `6379` | Redis port |

---

## 5. Troubleshooting & Operational Commands

### View Service Logs
```bash
# Backend Spring Boot logs
docker compose logs -f backend

# Kafka consumer lag & logs
docker compose logs -f kafka

# PostgreSQL queries & migrations
docker compose logs -f postgres
```

### Inspect Database Schema
```bash
docker compose exec postgres psql -U fraudshield -d fraudshield -c "\dt"
```

### Stopping the Services
```bash
docker compose down
```
To also purge persistent database and Kafka volumes:
```bash
docker compose down -v
```
