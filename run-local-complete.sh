#!/bin/bash

################################################################################
# Run Complete Social Media Backend Locally
#
# This script starts all infrastructure services and application services
# natively on your laptop (no Docker/Podman required).
#
# Prerequisites:
#   - PostgreSQL installed and configured
#   - MongoDB installed and configured
#   - Redis installed and configured
#   - RabbitMQ installed and configured
#   - MinIO installed and configured
#   - Java 17+ and Maven installed
#   - Python 3.8+ installed (for ML service)
#
# Usage:
#   ./run-local-complete.sh              # Start infrastructure and services
#   ./run-local-complete.sh --infra-only # Start infrastructure only
#   ./run-local-complete.sh --services   # Start services only (assume infra running)
#   ./run-local-complete.sh --stop       # Stop all services
#   ./run-local-complete.sh --status     # Check status of all services
################################################################################

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$SCRIPT_DIR"
LOG_DIR="$PROJECT_ROOT/logs/local"

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
MAGENTA='\033[0;35m'
BOLD='\033[1m'
NC='\033[0m'

################################################################################
# Print Functions
################################################################################

print_header() {
    echo -e "${BLUE}${BOLD}"
    echo "╔═══════════════════════════════════════════════════════════════╗"
    echo "║    Social Media Backend - Complete Local Environment        ║"
    echo "╚═══════════════════════════════════════════════════════════════╝"
    echo -e "${NC}"
}

print_section() {
    echo -e "${CYAN}${BOLD}"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo "  $1"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo -e "${NC}"
}

print_success() {
    echo -e "${GREEN}✓ $1${NC}"
}

print_error() {
    echo -e "${RED}✗ $1${NC}"
}

print_warning() {
    echo -e "${YELLOW}⚠ $1${NC}"
}

print_info() {
    echo -e "${BLUE}ℹ $1${NC}"
}

################################################################################
# Infrastructure Configuration
################################################################################

# PostgreSQL (single server, multiple databases)
POSTGRES_PORT=5432
POSTGRES_USER="postgres"
POSTGRES_PASSWORD="postgres"

# MongoDB
MONGO_PORT=27017
MONGO_USER="admin"
MONGO_PASSWORD="admin123"

# Redis
REDIS_PORT=6379

# RabbitMQ
RABBITMQ_PORT=5672
RABBITMQ_MGMT_PORT=15672
RABBITMQ_USER="guest"
RABBITMQ_PASSWORD="guest"

# MinIO
MINIO_PORT=9000
MINIO_CONSOLE_PORT=9001
MINIO_ROOT_USER="minioadmin"
MINIO_ROOT_PASSWORD="minioadmin"
MINIO_DATA_DIR="$PROJECT_ROOT/data/minio"

# Service Ports
declare -A SERVICE_PORTS=(
    ["auth-service"]=8084
    ["user-service"]=8081
    ["media-service"]=8082
    ["feed-service"]=8083
    ["comment-service"]=8085
    ["social-graph-service"]=8086
    ["messaging-service"]=8087
    ["api-gateway"]=8080
    ["ml-model"]=5000
)

# Service start order (respecting dependencies from docker-compose.yml)
# auth-service: depends on infra only
# user-service: depends on auth-service
# ml-model: depends on infra only (no service dependencies)
# media-service: depends on user-service + minio
# feed-service: depends on user-service + media-service + ml-model (start ASAP after media)
# comment-service, social-graph-service, messaging-service: depend on user-service only
# api-gateway: depends on ALL services
SERVICE_ORDER=(
    "auth-service"
    "user-service"
    "ml-model"
    "media-service"
    "feed-service"
    "comment-service"
    "social-graph-service"
    "messaging-service"
    "api-gateway"
)

################################################################################
# Check if infrastructure is installed
################################################################################

check_installations() {
    print_section "Checking Installations"

    local all_installed=true

    # Check PostgreSQL
    if command -v psql &> /dev/null; then
        print_success "PostgreSQL installed: $(psql --version | head -n1)"
    else
        print_error "PostgreSQL not installed"
        all_installed=false
    fi

    # Check MongoDB
    if command -v mongosh &> /dev/null || command -v mongo &> /dev/null; then
        if command -v mongosh &> /dev/null; then
            print_success "MongoDB Shell installed: $(mongosh --version | head -n1)"
        else
            print_success "MongoDB Shell installed (legacy mongo)"
        fi
    else
        print_error "MongoDB Shell (mongosh) not installed"
        all_installed=false
    fi

    # Check Redis
    if command -v redis-server &> /dev/null; then
        print_success "Redis installed: $(redis-server --version | head -n1)"
    else
        print_error "Redis not installed"
        all_installed=false
    fi

    # Check RabbitMQ
    if command -v rabbitmq-server &> /dev/null; then
        print_success "RabbitMQ installed"
    else
        print_error "RabbitMQ not installed"
        all_installed=false
    fi

    # Check MinIO
    if command -v minio &> /dev/null; then
        print_success "MinIO installed: $(minio --version | head -n1)"
    else
        print_warning "MinIO not installed (optional, will skip)"
    fi

    # Check Java
    if command -v java &> /dev/null; then
        print_success "Java installed: $(java -version 2>&1 | head -n1)"
    else
        print_error "Java not installed"
        all_installed=false
    fi

    # Check Maven
    if command -v mvn &> /dev/null; then
        print_success "Maven installed: $(mvn -version | head -n1)"
    else
        print_error "Maven not installed"
        all_installed=false
    fi

    # Check Python
    if command -v python3 &> /dev/null; then
        print_success "Python installed: $(python3 --version)"
    else
        print_error "Python3 not installed"
        all_installed=false
    fi

    echo ""

    if [ "$all_installed" = false ]; then
        print_error "Some required software is not installed. Please install missing components."
        exit 1
    fi
}

################################################################################
# Check if port is in use
################################################################################

check_port() {
    local port=$1
    if lsof -Pi :$port -sTCP:LISTEN -t >/dev/null 2>&1 ; then
        return 0  # Port is in use
    else
        return 1  # Port is free
    fi
}

################################################################################
# Start Infrastructure Services
################################################################################

start_postgresql() {
    print_info "Starting PostgreSQL server..."

    # Check if PostgreSQL is running
    if sudo systemctl is-active --quiet postgresql; then
        print_success "PostgreSQL is already running on port $POSTGRES_PORT"
    else
        sudo systemctl start postgresql
        sleep 2
        print_success "PostgreSQL started on port $POSTGRES_PORT"
    fi

    # Create databases if they don't exist
    sudo -u postgres psql -tc "SELECT 1 FROM pg_database WHERE datname = 'authdb'" | grep -q 1 || \
        sudo -u postgres psql -c "CREATE DATABASE authdb;"

    sudo -u postgres psql -tc "SELECT 1 FROM pg_database WHERE datname = 'userdb'" | grep -q 1 || \
        sudo -u postgres psql -c "CREATE DATABASE userdb;"

    sudo -u postgres psql -tc "SELECT 1 FROM pg_database WHERE datname = 'mediadb'" | grep -q 1 || \
        sudo -u postgres psql -c "CREATE DATABASE mediadb;"

    print_success "PostgreSQL databases ready: authdb, userdb, mediadb (all on port $POSTGRES_PORT)"
}

start_mongodb() {
    print_info "Starting MongoDB..."

    if sudo systemctl is-active --quiet mongod; then
        print_success "MongoDB is already running"
    else
        sudo systemctl start mongod
        sleep 3
        print_success "MongoDB started"
    fi

    # Create admin user if not exists (ignore if already exists)
    mongosh --quiet --eval "
        try {
            db.getSiblingDB('admin').createUser({
                user: '$MONGO_USER',
                pwd: '$MONGO_PASSWORD',
                roles: [{role: 'root', db: 'admin'}]
            });
        } catch(e) {
            if (e.code !== 51003) { throw e; }
        }
    " 2>/dev/null || true

    print_success "MongoDB ready on port $MONGO_PORT"
}

start_redis() {
    print_info "Starting Redis..."

    # Check if Redis process is running
    if pgrep -x "redis-server" > /dev/null; then
        if redis-cli -p $REDIS_PORT ping >/dev/null 2>&1; then
            print_success "Redis is already running on port $REDIS_PORT"
            return
        else
            print_warning "Redis process found but not responding, restarting..."
            pkill -x redis-server 2>/dev/null || true
            sleep 1
        fi
    fi

    # Start Redis in daemon mode
    redis-server --daemonize yes --port $REDIS_PORT --dir /tmp --save ""
    sleep 2

    # Verify Redis is running
    if redis-cli -p $REDIS_PORT ping >/dev/null 2>&1; then
        print_success "Redis started on port $REDIS_PORT"
    else
        print_error "Redis failed to start"
        return 1
    fi
}

start_rabbitmq() {
    print_info "Starting RabbitMQ..."

    if sudo systemctl is-active --quiet rabbitmq-server; then
        print_success "RabbitMQ is already running"
    else
        sudo systemctl start rabbitmq-server
        sleep 5
        print_success "RabbitMQ started on port $RABBITMQ_PORT (management: $RABBITMQ_MGMT_PORT)"
    fi

    # Ensure management plugin is enabled
    sudo rabbitmq-plugins enable rabbitmq_management 2>/dev/null || true
}

start_minio() {
    if ! command -v minio &> /dev/null; then
        print_warning "MinIO not installed, skipping..."
        return
    fi

    print_info "Starting MinIO..."

    # Check if MinIO process is already running
    if pgrep -f "minio server" > /dev/null; then
        if curl -sf http://localhost:$MINIO_PORT/minio/health/live >/dev/null 2>&1; then
            print_success "MinIO is already running on port $MINIO_PORT"
            return
        else
            print_warning "MinIO process found but not responding, restarting..."
            pkill -f "minio server" 2>/dev/null || true
            sleep 2
        fi
    fi

    # Ensure directories exist
    mkdir -p "$MINIO_DATA_DIR"
    mkdir -p "$LOG_DIR"

    # Start MinIO in background
    MINIO_ROOT_USER=$MINIO_ROOT_USER MINIO_ROOT_PASSWORD=$MINIO_ROOT_PASSWORD \
        nohup minio server "$MINIO_DATA_DIR" \
        --address ":$MINIO_PORT" \
        --console-address ":$MINIO_CONSOLE_PORT" \
        > "$LOG_DIR/minio.log" 2>&1 &

    local minio_pid=$!
    echo $minio_pid > "$LOG_DIR/minio.pid"

    sleep 3

    # Verify MinIO is running
    if curl -sf http://localhost:$MINIO_PORT/minio/health/live >/dev/null 2>&1; then
        print_success "MinIO started on port $MINIO_PORT (console: $MINIO_CONSOLE_PORT, PID: $minio_pid)"
    else
        print_error "MinIO failed to start (check $LOG_DIR/minio.log)"
        return 1
    fi
}

start_all_infrastructure() {
    print_section "Starting Infrastructure Services"
    echo ""

    echo -e "${CYAN}[1/5] PostgreSQL${NC}"
    start_postgresql
    echo ""

    echo -e "${CYAN}[2/5] MongoDB${NC}"
    start_mongodb
    echo ""

    echo -e "${CYAN}[3/5] Redis${NC}"
    start_redis
    echo ""

    echo -e "${CYAN}[4/5] RabbitMQ${NC}"
    start_rabbitmq
    echo ""

    echo -e "${CYAN}[5/5] MinIO${NC}"
    start_minio
    echo ""

    echo -e "${GREEN}${BOLD}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo -e "${GREEN}${BOLD}✓ All infrastructure services started successfully!${NC}"
    echo -e "${GREEN}${BOLD}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo ""
}

################################################################################
# Check infrastructure health
################################################################################

check_infrastructure_health() {
    print_section "Checking Infrastructure Health"

    local all_healthy=true

    # PostgreSQL
    if pg_isready -h localhost -p $POSTGRES_PORT >/dev/null 2>&1; then
        print_success "PostgreSQL - healthy on port $POSTGRES_PORT (authdb, userdb, mediadb)"
    else
        print_error "PostgreSQL - not responding on port $POSTGRES_PORT"
        all_healthy=false
    fi

    # MongoDB
    if mongosh --quiet --eval "db.adminCommand('ping')" >/dev/null 2>&1; then
        print_success "MongoDB - healthy on port $MONGO_PORT"
    else
        print_error "MongoDB - not responding on port $MONGO_PORT"
        all_healthy=false
    fi

    # Redis
    if redis-cli -p $REDIS_PORT ping >/dev/null 2>&1; then
        print_success "Redis - healthy on port $REDIS_PORT"
    else
        print_error "Redis - not responding on port $REDIS_PORT"
        print_warning "Attempting to restart Redis..."
        start_redis
        if redis-cli -p $REDIS_PORT ping >/dev/null 2>&1; then
            print_success "Redis - restarted successfully"
        else
            all_healthy=false
        fi
    fi

    # RabbitMQ
    if sudo rabbitmqctl status >/dev/null 2>&1; then
        print_success "RabbitMQ - healthy on port $RABBITMQ_PORT"
    else
        print_error "RabbitMQ - not responding"
        all_healthy=false
    fi

    # MinIO
    if command -v minio &> /dev/null; then
        if curl -sf http://localhost:$MINIO_PORT/minio/health/live >/dev/null 2>&1; then
            print_success "MinIO - healthy on port $MINIO_PORT"
        else
            print_warning "MinIO - not responding, attempting to restart..."
            start_minio
            if curl -sf http://localhost:$MINIO_PORT/minio/health/live >/dev/null 2>&1; then
                print_success "MinIO - restarted successfully"
            else
                print_warning "MinIO - failed to restart (optional service)"
            fi
        fi
    fi

    echo ""

    if [ "$all_healthy" = false ]; then
        print_error "Some infrastructure services are not healthy!"
        exit 1
    fi
}

################################################################################
# Build Services
################################################################################

build_services() {
    print_section "Building Services"
    echo ""

    print_info "Building all Java services with Maven..."
    echo "This may take a few minutes on first run..."
    echo ""

    cd "$PROJECT_ROOT"

    # Show build progress
    echo -e "${YELLOW}Running: mvn clean install -DskipTests${NC}"
    echo ""

    # Build with output but filter to show important lines
    if mvn clean install -DskipTests 2>&1 | tee "$LOG_DIR/build.log" | grep -E "Building|BUILD SUCCESS|BUILD FAILURE|ERROR"; then
        echo ""
        echo -e "${GREEN}${BOLD}✓ All Java services built successfully${NC}"
        echo -e "${BLUE}Full build log: $LOG_DIR/build.log${NC}"
    else
        echo ""
        echo -e "${RED}${BOLD}✗ Build failed${NC}"
        echo -e "${YELLOW}Last 30 lines of build log:${NC}"
        tail -n 30 "$LOG_DIR/build.log"
        echo ""
        echo -e "${RED}Full build log: $LOG_DIR/build.log${NC}"
        exit 1
    fi
    echo ""

    # Setup ML model virtual environment and dependencies
    if [ -d "$PROJECT_ROOT/ml-model" ]; then
        print_info "Setting up ML model Python environment..."
        cd "$PROJECT_ROOT/ml-model"

        # Create virtual environment if it doesn't exist
        if [ ! -d "venv" ]; then
            print_info "Creating Python virtual environment for ML model..."
            python3 -m venv venv
            print_success "Virtual environment created"
        fi

        # Activate virtual environment and install dependencies
        if [ -f "$PROJECT_ROOT/ml-model/requirements.txt" ]; then
            print_info "Installing Python dependencies in virtual environment..."

            # Activate venv and install
            source venv/bin/activate

            if pip install -r requirements.txt 2>&1 | tee "$LOG_DIR/ml-model-install.log" | grep -E "Successfully installed|Requirement already satisfied" > /dev/null; then
                print_success "ML model dependencies installed in venv"
            else
                print_warning "Some issues with ML model dependencies (check $LOG_DIR/ml-model-install.log)"
            fi

            deactivate
        fi
    fi

    echo ""
}

################################################################################
# Wait for service health
################################################################################

wait_for_service_health() {
    local service=$1
    local port=$2
    local max_wait=120  # 2 minutes
    local waited=0

    echo -e "${BLUE}⏳ Waiting for health check...${NC}"
    printf "   "

    while [ $waited -lt $max_wait ]; do
        if [ "$service" = "ml-model" ]; then
            # Python service - check /health endpoint
            if curl -sf http://localhost:$port/health >/dev/null 2>&1; then
                echo ""
                echo -e "${GREEN}   ✓ Health check passed after ${waited}s${NC}"
                return 0
            fi
        else
            # Spring Boot service - check /actuator/health endpoint
            if curl -sf http://localhost:$port/actuator/health >/dev/null 2>&1; then
                echo ""
                echo -e "${GREEN}   ✓ Health check passed after ${waited}s${NC}"
                return 0
            fi
        fi

        # Show a dot every 2 seconds
        printf "."

        sleep 2
        waited=$((waited + 2))

        # Show progress message every 20 seconds
        if [ $((waited % 20)) -eq 0 ]; then
            echo ""
            echo -e "${YELLOW}   Still waiting... (${waited}s/${max_wait}s)${NC}"
            printf "   "
        fi
    done

    echo ""
    echo -e "${RED}   ✗ Health check timed out after ${max_wait}s${NC}"
    return 1
}

################################################################################
# Start Application Services
################################################################################

start_service() {
    local service=$1
    local port=${SERVICE_PORTS[$service]}

    mkdir -p "$LOG_DIR"

    # Check if port is already in use
    if check_port $port; then
        print_warning "$service already running on port $port"
        echo ""
        return
    fi

    echo -e "${CYAN}${BOLD}"
    echo "┌─────────────────────────────────────────────────────────────┐"
    echo "│  Starting: $service (Port: $port)"
    echo "└─────────────────────────────────────────────────────────────┘"
    echo -e "${NC}"

    if [ "$service" = "ml-model" ]; then
        # Start Python ML service in virtual environment
        cd "$PROJECT_ROOT/ml-model"

        # Check if venv exists
        if [ ! -d "venv" ]; then
            echo -e "${RED}Virtual environment not found! Run build first.${NC}"
            return 1
        fi

        echo "Command: source venv/bin/activate && python main.py"
        echo "Log: $LOG_DIR/ml-model.log"
        echo ""

        # Start in background using virtual environment
        # We use bash -c to ensure activation works in the subprocess
        bash -c "cd $PROJECT_ROOT/ml-model && source venv/bin/activate && python main.py" \
            > "$LOG_DIR/ml-model.log" 2>&1 &
        local pid=$!
        echo $pid >> "$LOG_DIR/pids.txt"

        echo -e "${YELLOW}Process started (PID: $pid) using virtual environment${NC}"
    else
        # Start Java Spring Boot service
        cd "$PROJECT_ROOT/$service"
        echo "Command: mvn spring-boot:run -Dspring-boot.run.profiles=local"
        echo "Log: $LOG_DIR/$service.log"
        echo ""

        # Start in background
        mvn spring-boot:run -Dspring-boot.run.profiles=local \
            > "$LOG_DIR/$service.log" 2>&1 &
        local pid=$!
        echo $pid >> "$LOG_DIR/pids.txt"

        echo -e "${YELLOW}Process started (PID: $pid)${NC}"
    fi

    echo ""

    # Wait for service to be healthy with visual feedback
    if wait_for_service_health "$service" "$port"; then
        echo ""
        echo -e "${GREEN}${BOLD}✓✓✓ $service is HEALTHY and RUNNING on port $port ✓✓✓${NC}"
        echo ""
        echo -e "${GREEN}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
        echo ""
    else
        echo ""
        echo -e "${RED}${BOLD}✗✗✗ $service FAILED to start on port $port ✗✗✗${NC}"
        echo ""
        echo -e "${YELLOW}Last 20 lines of log:${NC}"
        tail -n 20 "$LOG_DIR/$service.log" 2>/dev/null || echo "No log available"
        echo ""
        echo -e "${RED}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
        echo ""
        print_info "Full logs at: $LOG_DIR/$service.log"

        read -p "Continue with remaining services? (y/n) " -n 1 -r
        echo
        if [[ ! $REPLY =~ ^[Yy]$ ]]; then
            print_error "Startup aborted by user"
            exit 1
        fi
        echo ""
    fi
}

start_all_services() {
    print_section "Starting Application Services"

    # Clear previous PIDs
    > "$LOG_DIR/pids.txt"

    # Track service status
    declare -A service_status
    declare -A service_time

    # Start services in dependency order
    # Each service waits for health check before the next one starts
    for service in "${SERVICE_ORDER[@]}"; do
        local start_time=$(date +%s)
        start_service "$service"
        local end_time=$(date +%s)
        local duration=$((end_time - start_time))

        local port=${SERVICE_PORTS[$service]}
        if check_port $port; then
            service_status[$service]="✓ SUCCESS"
            service_time[$service]="${duration}s"
        else
            service_status[$service]="✗ FAILED"
            service_time[$service]="${duration}s"
        fi
    done

    echo ""
    print_section "Service Startup Summary"
    echo ""
    echo -e "${BOLD}Service Status Report:${NC}"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    printf "%-30s %-15s %-10s %-10s\n" "SERVICE" "STATUS" "TIME" "PORT"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

    for service in "${SERVICE_ORDER[@]}"; do
        local port=${SERVICE_PORTS[$service]}
        local status="${service_status[$service]}"
        local time="${service_time[$service]}"

        if [[ $status == *"SUCCESS"* ]]; then
            printf "%-30s ${GREEN}%-15s${NC} %-10s %-10s\n" "$service" "$status" "$time" "$port"
        else
            printf "%-30s ${RED}%-15s${NC} %-10s %-10s\n" "$service" "$status" "$time" "$port"
        fi
    done

    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo ""

    # Count successes and failures
    local success_count=0
    local fail_count=0
    for service in "${SERVICE_ORDER[@]}"; do
        if [[ ${service_status[$service]} == *"SUCCESS"* ]]; then
            success_count=$((success_count + 1))
        else
            fail_count=$((fail_count + 1))
        fi
    done

    if [ $fail_count -eq 0 ]; then
        echo -e "${GREEN}${BOLD}🎉 All ${success_count} services started successfully!${NC}"
    else
        echo -e "${YELLOW}${BOLD}⚠ ${success_count} services started, ${fail_count} failed${NC}"
        echo -e "${YELLOW}Check logs in: $LOG_DIR${NC}"
    fi
    echo ""
}

################################################################################
# Stop Services
################################################################################

stop_application_services() {
    print_section "Stopping Application Services"

    local stopped_count=0

    # Stop services from PID file
    if [ -f "$LOG_DIR/pids.txt" ]; then
        print_info "Stopping tracked services from PIDs file..."
        while read pid; do
            if ps -p $pid > /dev/null 2>&1; then
                kill $pid 2>/dev/null || true
                stopped_count=$((stopped_count + 1))
            fi
        done < "$LOG_DIR/pids.txt"
        rm -f "$LOG_DIR/pids.txt"
    fi

    # Kill all Spring Boot Maven processes
    print_info "Stopping all Spring Boot services..."
    if pkill -f "spring-boot:run" 2>/dev/null; then
        print_success "Spring Boot services stopped"
        stopped_count=$((stopped_count + 1))
    fi

    # Stop ML model Python service (both venv and non-venv)
    print_info "Stopping ML model service..."
    local ml_stopped=false

    # Try to kill by pattern (works for both venv and non-venv)
    if pkill -f "ml-model.*main.py" 2>/dev/null; then
        ml_stopped=true
    fi

    # Also try to kill any Python process in ml-model directory
    if pkill -f "python.*main.py" 2>/dev/null; then
        ml_stopped=true
    fi

    if [ "$ml_stopped" = true ]; then
        print_success "ML model stopped"
        stopped_count=$((stopped_count + 1))
    fi

    # Verify all application ports are free
    echo ""
    print_info "Verifying application service ports..."
    local all_stopped=true
    for service in "${SERVICE_ORDER[@]}"; do
        local port=${SERVICE_PORTS[$service]}
        if check_port $port; then
            print_warning "$service still running on port $port"
            all_stopped=false
        else
            echo -e "${GREEN}  ✓${NC} Port $port free ($service)"
        fi
    done

    echo ""
    if [ "$all_stopped" = true ]; then
        echo -e "${GREEN}${BOLD}✓ All application services stopped successfully!${NC}"
    else
        echo -e "${YELLOW}${BOLD}⚠ Some services may still be running${NC}"
        print_info "You can manually kill processes on specific ports with:"
        echo "  kill -9 \$(lsof -t -i:{port})"
    fi

    echo ""
    print_info "Infrastructure services are still running:"
    echo "  ✓ PostgreSQL (port 5432)"
    echo "  ✓ MongoDB (port 27017)"
    echo "  ✓ Redis (port 6379)"
    echo "  ✓ RabbitMQ (ports 5672, 15672)"
    echo "  ✓ MinIO (ports 9000, 9001)"
    echo ""
}

stop_all_services() {
    print_section "Stopping All Services (Applications + Infrastructure)"

    # Stop application services first
    echo ""
    print_info "Step 1: Stopping application services..."

    # Stop services from PID file
    if [ -f "$LOG_DIR/pids.txt" ]; then
        while read pid; do
            if ps -p $pid > /dev/null 2>&1; then
                kill $pid 2>/dev/null || true
            fi
        done < "$LOG_DIR/pids.txt"
        rm -f "$LOG_DIR/pids.txt"
    fi

    # Kill all Spring Boot and ML model processes
    pkill -f "spring-boot:run" 2>/dev/null || true
    pkill -f "ml-model.*main.py" 2>/dev/null || true
    pkill -f "python.*main.py" 2>/dev/null || true
    print_success "Application services stopped"

    # Stop infrastructure services
    echo ""
    print_info "Step 2: Stopping infrastructure services..."

    # Stop MinIO
    if pkill -f "minio server" 2>/dev/null; then
        print_success "MinIO stopped"
    else
        print_info "MinIO was not running"
    fi

    # Stop Redis
    if redis-cli -p $REDIS_PORT shutdown 2>/dev/null; then
        print_success "Redis stopped"
    else
        print_info "Redis was not running"
    fi

    # Stop systemd services
    echo ""
    print_info "To stop PostgreSQL, MongoDB, and RabbitMQ (systemd services), run:"
    echo "  sudo systemctl stop postgresql"
    echo "  sudo systemctl stop mongod"
    echo "  sudo systemctl stop rabbitmq-server"

    echo ""
    print_success "All services stopped (except systemd services)"
    echo ""
}

################################################################################
# Show Status
################################################################################

show_status() {
    print_section "Service Status"

    echo -e "${BOLD}Infrastructure Services:${NC}"

    # PostgreSQL
    if sudo systemctl is-active --quiet postgresql; then
        echo -e "  PostgreSQL:  ${GREEN}●${NC} Running"
    else
        echo -e "  PostgreSQL:  ${RED}●${NC} Stopped"
    fi

    # MongoDB
    if sudo systemctl is-active --quiet mongod; then
        echo -e "  MongoDB:     ${GREEN}●${NC} Running on port $MONGO_PORT"
    else
        echo -e "  MongoDB:     ${RED}●${NC} Stopped"
    fi

    # Redis
    if redis-cli -p $REDIS_PORT ping >/dev/null 2>&1; then
        echo -e "  Redis:       ${GREEN}●${NC} Running on port $REDIS_PORT"
    else
        echo -e "  Redis:       ${RED}●${NC} Stopped"
    fi

    # RabbitMQ
    if sudo systemctl is-active --quiet rabbitmq-server; then
        echo -e "  RabbitMQ:    ${GREEN}●${NC} Running on port $RABBITMQ_PORT"
    else
        echo -e "  RabbitMQ:    ${RED}●${NC} Stopped"
    fi

    # MinIO
    if curl -sf http://localhost:$MINIO_PORT/minio/health/live >/dev/null 2>&1; then
        echo -e "  MinIO:       ${GREEN}●${NC} Running on port $MINIO_PORT"
    else
        echo -e "  MinIO:       ${YELLOW}●${NC} Stopped (optional)"
    fi

    echo ""
    echo -e "${BOLD}Application Services:${NC}"

    for service in "${SERVICE_ORDER[@]}"; do
        local port=${SERVICE_PORTS[$service]}
        if check_port $port; then
            echo -e "  $service: ${GREEN}●${NC} Running on port $port"
        else
            echo -e "  $service: ${RED}●${NC} Stopped"
        fi
    done

    echo ""
}

################################################################################
# Show URLs
################################################################################

show_urls() {
    print_section "Service URLs"

    echo -e "${BOLD}Application Endpoints:${NC}"
    echo "  API Gateway:         http://localhost:8080"
    echo "  Auth Service:        http://localhost:8084"
    echo "  User Service:        http://localhost:8081"
    echo "  Media Service:       http://localhost:8082"
    echo "  Feed Service:        http://localhost:8083"
    echo "  Comment Service:     http://localhost:8085"
    echo "  Social Graph:        http://localhost:8086"
    echo "  Messaging Service:   http://localhost:8087"
    echo "  ML Model:            http://localhost:5000"
    echo ""
    echo -e "${BOLD}Infrastructure Dashboards:${NC}"
    echo "  RabbitMQ Management: http://localhost:15672 (guest/guest)"
    echo "  MinIO Console:       http://localhost:9001 (minioadmin/minioadmin)"
    echo ""
    echo -e "${BOLD}Logs:${NC}"
    echo "  Log directory:       $LOG_DIR"
    echo "  View all logs:       tail -f $LOG_DIR/*.log"
    echo ""
}

################################################################################
# Main
################################################################################

main() {
    case "${1:-start}" in
        start|--start)
            print_header
            check_installations
            start_all_infrastructure
            check_infrastructure_health
            build_services
            start_all_services
            show_urls
            show_status
            ;;

        infra|--infra-only|--infrastructure)
            print_header
            check_installations
            start_all_infrastructure
            check_infrastructure_health
            print_success "Infrastructure services started!"
            echo ""
            ;;

        services|--services|--services-only)
            print_header
            check_infrastructure_health
            build_services
            start_all_services
            show_urls
            show_status
            ;;

        stop|--stop)
            print_header
            stop_all_services
            ;;

        stop-services|--stop-services)
            print_header
            stop_application_services
            ;;

        status|--status)
            print_header
            show_status
            show_urls
            ;;

        restart|--restart)
            print_header
            stop_all_services
            sleep 2
            check_installations
            start_all_infrastructure
            check_infrastructure_health
            build_services
            start_all_services
            show_urls
            show_status
            ;;

        build|--build)
            print_header
            build_services
            ;;

        help|--help|-h)
            print_header
            echo "Usage: $0 [command]"
            echo ""
            echo "Commands:"
            echo "  start             Start infrastructure and all services (default)"
            echo "  infra             Start infrastructure services only"
            echo "  services          Start application services only"
            echo "  stop              Stop ALL services (infrastructure + applications)"
            echo "  stop-services     Stop application services only"
            echo "                    (keeps PostgreSQL, MongoDB, Redis, RabbitMQ, MinIO running)"
            echo "  restart           Restart all services"
            echo "  status            Show status of all services"
            echo "  build             Build all services"
            echo "  help              Show this help"
            echo ""
            echo "Examples:"
            echo "  $0                # Start everything"
            echo "  $0 infra          # Start only infrastructure"
            echo "  $0 services       # Start only application services"
            echo "  $0 stop-services  # Stop apps, keep infrastructure (including MinIO) running"
            echo "  $0 status         # Check what's running"
            echo "  $0 stop           # Stop everything (apps + infrastructure)"
            echo ""
            echo "Infrastructure includes: PostgreSQL, MongoDB, Redis, RabbitMQ, MinIO"
            echo "Applications include: auth, user, media, feed, comment, social-graph, messaging, api-gateway, ml-model"
            echo ""
            ;;

        *)
            print_error "Unknown command: $1"
            echo "Run '$0 --help' for usage"
            exit 1
            ;;
    esac
}

main "$@"

