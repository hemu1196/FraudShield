#!/usr/bin/env bash
# FraudShield Local Development Startup Script
set -e

DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" >/dev/null 2>&1 && pwd )"
ROOT="$(dirname "$DIR")"

echo "=== Starting FraudShield Backend (Spring Boot 3.3 / Java 21) ==="
cd "$ROOT/backend"
./mvnw spring-boot:run > "$ROOT/backend.log" 2>&1 &
BACKEND_PID=$!
echo "Backend started with PID $BACKEND_PID. Logs at backend.log"

echo "=== Starting FraudShield Frontend (Vite / React 18) ==="
cd "$ROOT/frontend"
npm run dev -- --host > "$ROOT/frontend.log" 2>&1 &
FRONTEND_PID=$!
echo "Frontend started with PID $FRONTEND_PID. Logs at frontend.log"

echo "=========================================================="
echo " FraudShield is running!"
echo " Web UI:     http://localhost:3000"
echo " Swagger UI: http://localhost:8080/swagger-ui.html"
echo " REST API:   http://localhost:8080/api/v1"
echo " Actuator:   http://localhost:8080/actuator/health"
echo "=========================================================="
