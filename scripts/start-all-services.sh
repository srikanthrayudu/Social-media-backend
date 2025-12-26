#!/bin/bash

# Social Media Backend - Local Startup Script
# This script starts all infrastructure and microservices in the correct order
# Similar to docker-compose up, but for native local deployment

set -e  # Exit on error

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
MAGENTA='\033[0;35m'
NC='\033[0m' # No Color

# Configuration
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
LOG_DIR="$SCRIPT_DIR/logs"
STARTUP_TIMEOUT=60  # seconds to wait for each service

# Create logs directory
mkdir -p "$LOG_DIR"

# Cleanup function - only for interrupts, not normal exit
cleanup_on_error() {
    echo ""
    echo -e "${YELLOW}Interrupted! Cleaning up background processes...${NC}"
    # Kill only build process if still running
    if [ ! -z "$BUILD_PID" ] && kill -0 "$BUILD_PID" 2>/dev/null; then
        kill "$BUILD_PID" 2>/dev/null || true
    fi
}

trap cleanup_on_error INT TERM

# Helper function to print section headers
print_header() {
    echo ""
    echo -e "${CYAN}╔══════════════════════════════════════════════════════════════╗${NC}"
    echo -e "${CYAN}║  $1${NC}"
    echo -e "${CYAN}╚══════════════════════════════════════════════════════════════╝${NC}"
    echo ""
}

# Helper function to check if a service is running
check_service() {
    local service_name=$1
    local command=$2

    echo -n "  Checking $service_name... "
    if eval "$command" &>/dev/null; then
        echo -e "${GREEN}✓ Running${NC}"
        return 0
    else
        echo -e "${RED}✗ Not running${NC}"
        return 1
    fi
}

# Helper function to wait for a port to be available
wait_for_port() {
    local port=$1
    local service=$2
    local max_wait=$3
    local waited=0

    echo -n "  Waiting for $service on port $port... "
    while ! nc -z localhost $port 2>/dev/null; do
        if [ $waited -ge $max_wait ]; then
            echo -e "${RED}✗ Timeout${NC}"
            return 1
        fi
        sleep 1
        ((waited++))
    done
    echo -e "${GREEN}✓ Ready (${waited}s)${NC}"
    return 0
}

# Helper function to wait for HTTP endpoint
wait_for_http() {
    local url=$1
    local service=$2
    local max_wait=$3
    local waited=0

    echo -n "  Waiting for $service at $url... "
    while ! curl -s "$url" > /dev/null 2>&1; do
        if [ $waited -ge $max_wait ]; then
            echo -e "${RED}✗ Timeout${NC}"
            return 1
        fi
        sleep 1
        ((waited++))
    done
    echo -e "${GREEN}✓ Ready (${waited}s)${NC}"
    return 0
}

# ═══════════════════════════════════════════════════════════════
# STEP 1: START INFRASTRUCTURE SERVICES
# ═══════════════════════════════════════════════════════════════

print_header "STEP 1: Starting Infrastructure Services"

echo -e "${BLUE}1.1 PostgreSQL${NC}"
if ! check_service "PostgreSQL" "sudo systemctl is-active postgresql@16-main"; then
    echo "  Starting PostgreSQL..."
    sudo systemctl start postgresql 2>/dev/null || sudo pg_ctlcluster 16 main start
    sleep 2
    if check_service "PostgreSQL" "sudo systemctl is-active postgresql@16-main"; then
        echo -e "  ${GREEN}✓ PostgreSQL started${NC}"
    else
        echo -e "  ${YELLOW}⚠ Starting manually...${NC}"
        sudo -u postgres /usr/lib/postgresql/16/bin/postgres \
            -D /var/lib/postgresql/16/main \
            -c config_file=/etc/postgresql/16/main/postgresql.conf \
            > "$LOG_DIR/postgresql.log" 2>&1 &
        sleep 3
    fi
fi
wait_for_port 5432 "PostgreSQL" 10 || { echo -e "${RED}Failed to start PostgreSQL${NC}"; exit 1; }

# Create databases if they don't exist
echo "  Creating databases..."
for db in authdb userdb mediadb; do
    if ! sudo -u postgres psql -lqt | cut -d \| -f 1 | grep -qw "$db"; then
        sudo -u postgres psql -c "CREATE DATABASE $db;" > /dev/null 2>&1
        echo -e "    ${GREEN}✓ Created $db${NC}"
    else
        echo -e "    ${GREEN}✓ $db exists${NC}"
    fi
done

echo ""
echo -e "${BLUE}1.2 MongoDB${NC}"
if ! check_service "MongoDB" "systemctl is-active mongod"; then
    echo "  Starting MongoDB..."
    sudo systemctl start mongod
    sleep 2
fi
wait_for_port 27017 "MongoDB" 10 || { echo -e "${RED}Failed to start MongoDB${NC}"; exit 1; }

# Create MongoDB databases
echo "  Creating MongoDB databases..."
mongosh --quiet mongodb://admin:admin123@localhost:27017/?authSource=admin --eval "
    use commentdb; db.createCollection('comments');
    use messaging; db.createCollection('messages');
    use socialgraphdb; db.createCollection('relationships');
" > /dev/null 2>&1
echo -e "    ${GREEN}✓ MongoDB databases ready${NC}"

echo ""
echo -e "${BLUE}1.3 Redis${NC}"
if ! check_service "Redis" "systemctl is-active redis || systemctl is-active redis-server"; then
    echo "  Starting Redis..."
    sudo systemctl start redis 2>/dev/null || sudo systemctl start redis-server 2>/dev/null
    sleep 1
fi
wait_for_port 6379 "Redis" 10 || { echo -e "${YELLOW}Redis not available (optional)${NC}"; }

echo ""
echo -e "${BLUE}1.4 RabbitMQ${NC}"
if ! check_service "RabbitMQ" "systemctl is-active rabbitmq-server"; then
    echo "  Starting RabbitMQ..."
    sudo systemctl start rabbitmq-server
    sleep 3
fi
wait_for_port 5672 "RabbitMQ" 15 || { echo -e "${YELLOW}RabbitMQ not available (needed for media-service)${NC}"; }

echo ""
echo -e "${BLUE}1.5 MinIO${NC}"
if ! curl -s http://localhost:9000/minio/health/live > /dev/null 2>&1; then
    echo "  Starting MinIO..."
    if systemctl list-unit-files | grep -q minio; then
        sudo systemctl start minio
    else
        echo -e "  ${YELLOW}⚠ MinIO not configured as service (needed for media-service)${NC}"
    fi
    sleep 2
fi
if curl -s http://localhost:9000/minio/health/live > /dev/null 2>&1; then
    echo -e "  ${GREEN}✓ MinIO running${NC}"
else
    echo -e "  ${YELLOW}⚠ MinIO not available (needed for media-service)${NC}"
fi

# ═══════════════════════════════════════════════════════════════
# STEP 2: BUILD ALL SERVICES
# ═══════════════════════════════════════════════════════════════

print_header "STEP 2: Building All Services"

echo -e "${BLUE}Building microservices (skipping tests)...${NC}"
mvn clean install -DskipTests > "$LOG_DIR/build.log" 2>&1 &
BUILD_PID=$!

# Show progress
echo -n "  Building"
while kill -0 $BUILD_PID 2>/dev/null; do
    echo -n "."
    sleep 2
done
wait $BUILD_PID
BUILD_EXIT=$?

if [ $BUILD_EXIT -eq 0 ]; then
    echo -e " ${GREEN}✓ Build successful${NC}"
else
    echo -e " ${RED}✗ Build failed${NC}"
    echo "Check logs at: $LOG_DIR/build.log"
    exit 1
fi

# ═══════════════════════════════════════════════════════════════
# STEP 3: START MICROSERVICES IN ORDER
# ═══════════════════════════════════════════════════════════════

print_header "STEP 3: Starting Microservices"

# Service startup function
start_service() {
    local service_name=$1
    local service_port=$2
    local service_dir="$SCRIPT_DIR/$service_name"
    local log_file="$LOG_DIR/${service_name}.log"

    echo -e "${BLUE}Starting ${service_name}...${NC}"

    # Start service in background
    cd "$service_dir"
    mvn spring-boot:run > "$log_file" 2>&1 &
    local pid=$!
    echo "$pid" > "$LOG_DIR/${service_name}.pid"

    # Wait for service to be ready
    wait_for_http "http://localhost:${service_port}/actuator/health" "$service_name" $STARTUP_TIMEOUT

    if [ $? -eq 0 ]; then
        echo -e "  ${GREEN}✓ ${service_name} started successfully on port ${service_port}${NC}"
        echo -e "    PID: $pid, Log: $log_file"
        cd "$SCRIPT_DIR"
        return 0
    else
        echo -e "  ${RED}✗ ${service_name} failed to start${NC}"
        echo -e "    Check logs: tail -f $log_file"
        cd "$SCRIPT_DIR"
        return 1
    fi
}

# Start services in dependency order
echo ""
echo -e "${MAGENTA}3.1 Core Services${NC}"

start_service "auth-service" 8084 || { echo -e "${RED}Critical: auth-service failed${NC}"; exit 1; }
sleep 2

start_service "user-service" 8081 || { echo -e "${RED}Critical: user-service failed${NC}"; exit 1; }
sleep 2

echo ""
echo -e "${MAGENTA}3.2 Media & Storage Services${NC}"

start_service "media-service" 8082 || { echo -e "${YELLOW}Warning: media-service failed${NC}"; }
sleep 2

echo ""
echo -e "${MAGENTA}3.3 Content Services${NC}"

start_service "comment-service" 8085 || { echo -e "${YELLOW}Warning: comment-service failed${NC}"; }
sleep 1

start_service "feed-service" 8083 || { echo -e "${YELLOW}Warning: feed-service failed${NC}"; }
sleep 1

echo ""
echo -e "${MAGENTA}3.4 Social Services${NC}"

start_service "social-graph-service" 8086 || { echo -e "${YELLOW}Warning: social-graph-service failed${NC}"; }
sleep 1

start_service "messaging-service" 8087 || { echo -e "${YELLOW}Warning: messaging-service failed${NC}"; }
sleep 1

echo ""
echo -e "${MAGENTA}3.5 API Gateway${NC}"

start_service "api-gateway" 8080 || { echo -e "${YELLOW}Warning: api-gateway failed${NC}"; }

# ═══════════════════════════════════════════════════════════════
# STEP 4: VERIFY ALL SERVICES
# ═══════════════════════════════════════════════════════════════

print_header "STEP 4: Service Status Summary"

echo -e "${BLUE}Checking all services...${NC}"
echo ""

check_service_status() {
    local name=$1
    local port=$2

    if curl -s "http://localhost:${port}/actuator/health" | grep -q "UP"; then
        echo -e "  ${GREEN}✓${NC} $name (port $port) - UP"
        return 0
    else
        echo -e "  ${RED}✗${NC} $name (port $port) - DOWN"
        return 1
    fi
}

SERVICES_UP=0
SERVICES_DOWN=0

# Disable exit on error for status checks
set +e

check_service_status "auth-service" 8084 && ((SERVICES_UP++)) || ((SERVICES_DOWN++))
check_service_status "user-service" 8081 && ((SERVICES_UP++)) || ((SERVICES_DOWN++))
check_service_status "media-service" 8082 && ((SERVICES_UP++)) || ((SERVICES_DOWN++))
check_service_status "feed-service" 8083 && ((SERVICES_UP++)) || ((SERVICES_DOWN++))
check_service_status "comment-service" 8085 && ((SERVICES_UP++)) || ((SERVICES_DOWN++))
check_service_status "social-graph-service" 8086 && ((SERVICES_UP++)) || ((SERVICES_DOWN++))
check_service_status "messaging-service" 8087 && ((SERVICES_UP++)) || ((SERVICES_DOWN++))
check_service_status "api-gateway" 8080 && ((SERVICES_UP++)) || ((SERVICES_DOWN++))

# Re-enable exit on error
set -e

# ═══════════════════════════════════════════════════════════════
# FINAL SUMMARY
# ═══════════════════════════════════════════════════════════════

print_header "STARTUP COMPLETE"

echo -e "${GREEN}Services UP: $SERVICES_UP${NC}"
echo -e "${RED}Services DOWN: $SERVICES_DOWN${NC}"
echo ""

if [ $SERVICES_DOWN -eq 0 ]; then
    echo -e "${GREEN}✅ All services started successfully!${NC}"
else
    echo -e "${YELLOW}⚠️  Some services failed to start. Check logs in: $LOG_DIR${NC}"
fi

echo ""
echo -e "${CYAN}═══════════════════════════════════════════════════════════════${NC}"
echo -e "${CYAN}Access Points:${NC}"
echo -e "${CYAN}═══════════════════════════════════════════════════════════════${NC}"
echo ""
echo "  API Gateway:       http://localhost:8080"
echo "  Auth Service:      http://localhost:8084"
echo "  User Service:      http://localhost:8081"
echo "  Media Service:     http://localhost:8082"
echo "  Feed Service:      http://localhost:8083"
echo "  Comment Service:   http://localhost:8085"
echo "  Social Graph:      http://localhost:8086"
echo "  Messaging Service: http://localhost:8087"
echo ""
echo "  RabbitMQ UI:       http://localhost:15672 (guest/guest)"
echo "  MinIO Console:     http://localhost:9001 (minioadmin/minioadmin)"
echo ""
echo -e "${CYAN}═══════════════════════════════════════════════════════════════${NC}"
echo -e "${CYAN}Management Commands:${NC}"
echo -e "${CYAN}═══════════════════════════════════════════════════════════════${NC}"
echo ""
echo "  View logs:         tail -f $LOG_DIR/<service-name>.log"
echo "  Stop all:          ./stop-all-services.sh"
echo "  Service PIDs:      cat $LOG_DIR/*.pid"
echo ""
echo -e "${GREEN}All services are running in background!${NC}"
echo -e "${YELLOW}To stop all services, run: ./stop-all-services.sh${NC}"
echo ""

# Exit successfully - services will keep running in background
exit 0

