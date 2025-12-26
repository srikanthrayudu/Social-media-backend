#!/bin/bash

# Simple script to start all services locally
# This will start each service in the background with logging

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
cd "$SCRIPT_DIR"

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
RED='\033[0;31m'
NC='\033[0m'

LOG_DIR="$SCRIPT_DIR/logs/local"
mkdir -p "$LOG_DIR"

# Load environment variables
if [ -f "$PROJECT_ROOT/.env.local" ]; then
    echo -e "${CYAN}Loading environment variables from .env.local...${NC}"
    set -a  # automatically export all variables
    source "$PROJECT_ROOT/.env.local"
    set +a
else
    echo -e "${YELLOW}Warning: .env.local not found, using defaults${NC}"
    export AUTH_JWT_SECRET="MySecureJwtKey2025-ChangeMeInProduction-64CharSecret12345"
    export SPRING_PROFILES_ACTIVE="default"
fi

# Services to run
SERVICES=(
    "auth-service:8084"
    "user-service:8081"
    "media-service:8082"
    "feed-service:8083"
    "comment-service:8085"
    "social-graph-service:8086"
    "messaging-service:8087"
    "api-gateway:8080"
)

# PIDs file
PIDS_FILE="$SCRIPT_DIR/.local-services-pids"

# Function to stop all services
stop_services() {
    echo ""
    echo -e "${YELLOW}Stopping all services...${NC}"

    if [ -f "$PIDS_FILE" ]; then
        while read pid; do
            if ps -p $pid > /dev/null 2>&1; then
                echo "Stopping PID $pid"
                kill $pid 2>/dev/null || true
            fi
        done < "$PIDS_FILE"
        rm "$PIDS_FILE"
    fi

    echo -e "${GREEN}✅ All services stopped${NC}"
}

# Trap Ctrl+C
trap stop_services EXIT INT TERM

# Start infrastructure if not running
if ! nc -z localhost 5432 2>/dev/null; then
    echo -e "${YELLOW}Starting infrastructure...${NC}"
    ./run-local-dev.sh start-infra
    sleep 5
fi

# Clean old PIDs
rm -f "$PIDS_FILE"

# Start each service
echo -e "${GREEN}Starting all services locally...${NC}"
echo ""

for service_port in "${SERVICES[@]}"; do
    service="${service_port%:*}"
    port="${service_port#*:}"

    echo -e "${CYAN}Starting $service on port $port...${NC}"

    cd "$PROJECT_ROOT/$service"

    # Start service in background
    nohup ./mvnw spring-boot:run > "$LOG_DIR/$service.log" 2>&1 &
    echo $! >> "$PIDS_FILE"

    echo "  Log: $LOG_DIR/$service.log"
    echo ""

    sleep 2
done

# Start ML model
echo -e "${CYAN}Starting ml-model on port 5000...${NC}"
cd "$PROJECT_ROOT/ml-model"
nohup python main.py > "$LOG_DIR/ml-model.log" 2>&1 &
echo $! >> "$PIDS_FILE"
echo "  Log: $LOG_DIR/ml-model.log"
echo ""

echo -e "${GREEN}╔══════════════════════════════════════════════════════════════════╗${NC}"
echo -e "${GREEN}║                  All Services Started!                           ║${NC}"
echo -e "${GREEN}╚══════════════════════════════════════════════════════════════════╝${NC}"
echo ""
echo -e "${YELLOW}Logs are in: $LOG_DIR/${NC}"
echo ""
echo -e "${CYAN}To view logs:${NC}"
echo "  tail -f $LOG_DIR/auth-service.log"
echo "  tail -f $LOG_DIR/user-service.log"
echo ""
echo -e "${CYAN}To check service health:${NC}"
echo "  curl http://localhost:8084/actuator/health  # auth-service"
echo "  curl http://localhost:8081/actuator/health  # user-service"
echo "  curl http://localhost:8080/actuator/health  # api-gateway"
echo ""
echo -e "${YELLOW}Press Ctrl+C to stop all services${NC}"
echo ""

# Wait for user to stop
wait

