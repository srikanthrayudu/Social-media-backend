#!/bin/bash

# Social Media Backend - Simple Startup Script
# Starts all infrastructure and microservices without complex monitoring

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
NC='\033[0m'

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
LOG_DIR="$SCRIPT_DIR/logs"

mkdir -p "$LOG_DIR"

echo -e "${CYAN}╔══════════════════════════════════════════════════════════════╗${NC}"
echo -e "${CYAN}║  Starting Social Media Backend                               ║${NC}"
echo -e "${CYAN}╚══════════════════════════════════════════════════════════════╝${NC}"
echo ""

# ═══════════════════════════════════════════════════════════════
# STEP 1: Start Infrastructure
# ═══════════════════════════════════════════════════════════════

echo -e "${BLUE}Step 1: Starting Infrastructure...${NC}"
echo ""

# PostgreSQL
echo -n "  PostgreSQL... "
if ! sudo systemctl is-active --quiet postgresql@16-main 2>/dev/null; then
    sudo -u postgres /usr/lib/postgresql/16/bin/postgres \
        -D /var/lib/postgresql/16/main \
        -c config_file=/etc/postgresql/16/main/postgresql.conf \
        > "$LOG_DIR/postgresql.log" 2>&1 &
    sleep 3
fi
if nc -z localhost 5432 2>/dev/null; then
    echo -e "${GREEN}✓${NC}"
else
    echo -e "${RED}✗ Failed to start${NC}"
    exit 1
fi

# MongoDB
echo -n "  MongoDB... "
sudo systemctl start mongod 2>/dev/null
sleep 1
nc -z localhost 27017 2>/dev/null && echo -e "${GREEN}✓${NC}" || echo -e "${YELLOW}⚠${NC}"

# Redis
echo -n "  Redis... "
sudo systemctl start redis 2>/dev/null || sudo systemctl start redis-server 2>/dev/null
sleep 1
nc -z localhost 6379 2>/dev/null && echo -e "${GREEN}✓${NC}" || echo -e "${YELLOW}⚠${NC}"

# RabbitMQ
echo -n "  RabbitMQ... "
sudo systemctl start rabbitmq-server 2>/dev/null
sleep 2
nc -z localhost 5672 2>/dev/null && echo -e "${GREEN}✓${NC}" || echo -e "${YELLOW}⚠${NC}"

# MinIO
echo -n "  MinIO... "
sudo systemctl start minio 2>/dev/null
sleep 1
curl -s http://localhost:9000/minio/health/live >/dev/null 2>&1 && echo -e "${GREEN}✓${NC}" || echo -e "${YELLOW}⚠${NC}"

# ═══════════════════════════════════════════════════════════════
# STEP 2: Build Services
# ═══════════════════════════════════════════════════════════════

echo ""
echo -e "${BLUE}Step 2: Building Services...${NC}"
echo ""
echo -n "  Building (this may take 1-2 minutes)... "
mvn clean install -DskipTests > "$LOG_DIR/build.log" 2>&1
if [ $? -eq 0 ]; then
    echo -e "${GREEN}✓${NC}"
else
    echo -e "${RED}✗ Failed (check $LOG_DIR/build.log)${NC}"
    exit 1
fi

# ═══════════════════════════════════════════════════════════════
# STEP 3: Start Services
# ═══════════════════════════════════════════════════════════════

echo ""
echo -e "${BLUE}Step 3: Starting Microservices...${NC}"
echo ""

start_service() {
    local name=$1
    local port=$2
    local dir="$SCRIPT_DIR/$name"

    echo -n "  Starting $name on port $port... "

    cd "$dir"
    nohup mvn spring-boot:run > "$LOG_DIR/${name}.log" 2>&1 &
    local pid=$!
    echo "$pid" > "$LOG_DIR/${name}.pid"

    # Wait for service to be ready (max 60 seconds)
    local count=0
    while [ $count -lt 60 ]; do
        if curl -s "http://localhost:${port}/actuator/health" 2>&1 | grep -q "UP"; then
            echo -e "${GREEN}✓ (PID: $pid)${NC}"
            cd "$SCRIPT_DIR"
            return 0
        fi
        sleep 1
        ((count++))
    done

    echo -e "${RED}✗ Timeout${NC}"
    cd "$SCRIPT_DIR"
    return 1
}

# Start services in order
start_service "auth-service" 8084
start_service "user-service" 8081
start_service "media-service" 8082
start_service "comment-service" 8085
start_service "feed-service" 8083
start_service "social-graph-service" 8086
start_service "messaging-service" 8087
start_service "api-gateway" 8080

# ═══════════════════════════════════════════════════════════════
# Summary
# ═══════════════════════════════════════════════════════════════

echo ""
echo -e "${CYAN}╔══════════════════════════════════════════════════════════════╗${NC}"
echo -e "${CYAN}║  All Services Started                                        ║${NC}"
echo -e "${CYAN}╚══════════════════════════════════════════════════════════════╝${NC}"
echo ""
echo -e "${GREEN}✅ Services are running in background${NC}"
echo ""
echo "Access points:"
echo "  API Gateway:  http://localhost:8080"
echo "  Auth Service: http://localhost:8084"
echo "  User Service: http://localhost:8081"
echo ""
echo "View logs:"
echo "  tail -f logs/auth-service.log"
echo "  tail -f logs/user-service.log"
echo "  tail -f logs/api-gateway.log"
echo ""
echo "Stop all services:"
echo "  ./stop-all-services.sh"
echo ""

