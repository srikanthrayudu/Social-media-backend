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
#   - Neo4j installed and configured (optional, for social-graph-service)
#   - MinIO installed and configured (optional, for media-service)
#   - Java 25+ and Maven installed (preview features enabled)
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
    echo "║  Social Media Backend - Complete Local Environment            ║"
    echo "║  Java 25 / Spring Boot 4.0 / Spring 7 (Preview Features)      ║"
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

# Neo4j (for social-graph-service)
NEO4J_BOLT_PORT=7687
NEO4J_HTTP_PORT=7474
NEO4J_USER="neo4j"
NEO4J_PASSWORD="password"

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
    ["ml-model-v1"]=5000
)

# Service start order (respecting dependencies)
SERVICE_ORDER=(
    "auth-service"
    "user-service"
    "ml-model-v1"
    "media-service"
    "feed-service"
    "comment-service"
    "social-graph-service"
    "messaging-service"
    "api-gateway"
)

################################################################################
# Java 25 Configuration with Preview Features
################################################################################

# JVM options for Java 25 / Spring Boot 4 with virtual threads
JAVA_25_OPTS="--enable-preview -Dspring.threads.virtual.enabled=true"

# Export environment variables for inter-service communication (matches k8s-configmap)
export_service_urls() {
    # User Service URLs
    export USER_SERVICE_URL="http://localhost:8081"
    export SERVICES_USER_SERVICE_URL="http://localhost:8081"
    export FEED_USER_BASE_URL="http://localhost:8081"

    # Feed Service URLs
    export FEED_SERVICE_URL="http://localhost:8083"

    # Media Service URLs
    export MEDIA_SERVICE_URL="http://localhost:8082"
    export FEED_MEDIA_BASE_URL="http://localhost:8082"

    # ML Model Service URLs
    export FEED_ML_BASE_URL="http://localhost:5000"
    export ML_MODEL_URL="http://localhost:5000"

    # Messaging Service URLs
    export MESSAGING_SERVICE_URL="http://localhost:8087"

    # Auth Service URLs
    export AUTH_SERVICE_URL="http://localhost:8084"

    # Comment Service URLs
    export COMMENT_SERVICE_URL="http://localhost:8085"

    # Social Graph Service URLs
    export SOCIAL_GRAPH_SERVICE_URL="http://localhost:8086"

    # Infrastructure URLs
    export REDIS_HOST="localhost"
    export REDIS_PORT="6379"
    export SPRING_REDIS_HOST="localhost"
    export SPRING_REDIS_PORT="6379"
    export SPRING_DATA_REDIS_HOST="localhost"
    export SPRING_DATA_REDIS_PORT="6379"

    export RABBITMQ_HOST="localhost"
    export SPRING_RABBITMQ_HOST="localhost"
    export SPRING_RABBITMQ_PORT="5672"

    export MINIO_ENDPOINT="http://localhost:9000"
    export MEDIA_S3_ENDPOINT="http://localhost:9000"

    export MONGODB_HOST="localhost"
    export MONGODB_PORT="27017"

    # Spring Profile
    export SPRING_PROFILES_ACTIVE="default"

    # Actuator
    export MANAGEMENT_ENDPOINTS_WEB_EXPOSURE_INCLUDE="health,info,metrics,prometheus"
    export MANAGEMENT_ENDPOINT_HEALTH_SHOW_DETAILS="always"
    export MANAGEMENT_ENDPOINT_HEALTH_PROBES_ENABLED="true"
}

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
            print_success "MongoDB Shell installed"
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

    # Check Neo4j (optional - social-graph-service uses in-memory by default)
    if command -v neo4j &> /dev/null; then
        print_success "Neo4j installed (optional, not required)"
    else
        print_info "Neo4j not installed (OK - social-graph-service uses in-memory storage)"
    fi

    # Check MinIO
    if command -v minio &> /dev/null; then
        print_success "MinIO installed"
    else
        print_warning "MinIO not installed (optional, will use simulated S3)"
    fi

    # Check Java
    if command -v java &> /dev/null; then
        local java_version=$(java -version 2>&1 | head -n1 | cut -d'"' -f2 | cut -d'.' -f1)
        if [ "$java_version" -ge 25 ] 2>/dev/null; then
            print_success "Java 25+ installed: $(java -version 2>&1 | head -n1)"
        else
            print_warning "Java version $java_version found, but Java 25+ is recommended for preview features"
        fi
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

    print_success "PostgreSQL databases ready: authdb, userdb, mediadb"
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

    print_success "MongoDB ready on port $MONGO_PORT"
}

start_redis() {
    print_info "Starting Redis..."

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

    redis-server --daemonize yes --port $REDIS_PORT --dir /tmp --save ""
    sleep 2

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
        print_success "RabbitMQ started on port $RABBITMQ_PORT"
    fi

    sudo rabbitmq-plugins enable rabbitmq_management 2>/dev/null || true
}

start_neo4j() {
    # Neo4j is OPTIONAL - social-graph-service uses in-memory storage by default
    # Uncomment below if you want to use Neo4j for persistent graph storage

    print_info "Neo4j: SKIPPED (social-graph-service uses in-memory storage)"
    print_info "  To enable Neo4j, install it and modify this function"
    return 0

    # --- Uncomment below to enable Neo4j ---
    # if ! command -v neo4j &> /dev/null; then
    #     print_warning "Neo4j not installed, social-graph-service will use in-memory storage"
    #     return
    # fi
    #
    # print_info "Starting Neo4j..."
    #
    # if sudo systemctl is-active --quiet neo4j; then
    #     print_success "Neo4j is already running"
    # else
    #     sudo systemctl start neo4j
    #     sleep 5
    #     print_success "Neo4j started on port $NEO4J_BOLT_PORT"
    # fi
}

start_minio() {
    if ! command -v minio &> /dev/null; then
        print_warning "MinIO not installed, media-service will use simulated S3"
        return
    fi

    print_info "Starting MinIO..."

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

    mkdir -p "$MINIO_DATA_DIR"
    mkdir -p "$LOG_DIR"

    MINIO_ROOT_USER=$MINIO_ROOT_USER MINIO_ROOT_PASSWORD=$MINIO_ROOT_PASSWORD \
        nohup minio server "$MINIO_DATA_DIR" \
        --address ":$MINIO_PORT" \
        --console-address ":$MINIO_CONSOLE_PORT" \
        > "$LOG_DIR/minio.log" 2>&1 &

    local minio_pid=$!
    echo $minio_pid > "$LOG_DIR/minio.pid"

    sleep 3

    if curl -sf http://localhost:$MINIO_PORT/minio/health/live >/dev/null 2>&1; then
        print_success "MinIO started on port $MINIO_PORT (console: $MINIO_CONSOLE_PORT)"
    else
        print_error "MinIO failed to start (check $LOG_DIR/minio.log)"
        return 1
    fi
}

start_all_infrastructure() {
    print_section "Starting Infrastructure Services"
    echo ""

    mkdir -p "$LOG_DIR"

    echo -e "${CYAN}[1/6] PostgreSQL${NC}"
    start_postgresql
    echo ""

    echo -e "${CYAN}[2/6] MongoDB${NC}"
    start_mongodb
    echo ""

    echo -e "${CYAN}[3/6] Redis${NC}"
    start_redis
    echo ""

    echo -e "${CYAN}[4/6] RabbitMQ${NC}"
    start_rabbitmq
    echo ""

    echo -e "${CYAN}[5/6] Neo4j${NC}"
    start_neo4j
    echo ""

    echo -e "${CYAN}[6/6] MinIO${NC}"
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
        print_success "PostgreSQL - healthy on port $POSTGRES_PORT"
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
        all_healthy=false
    fi

    # RabbitMQ
    if sudo rabbitmqctl status >/dev/null 2>&1; then
        print_success "RabbitMQ - healthy on port $RABBITMQ_PORT"
    else
        print_error "RabbitMQ - not responding"
        all_healthy=false
    fi

    # Neo4j (optional - not required, using in-memory storage)
    if command -v neo4j &> /dev/null; then
        if curl -sf http://localhost:$NEO4J_HTTP_PORT >/dev/null 2>&1; then
            print_success "Neo4j - healthy on port $NEO4J_BOLT_PORT (optional)"
        else
            print_info "Neo4j - not running (OK - using in-memory storage)"
        fi
    else
        print_info "Neo4j - not installed (OK - using in-memory storage)"
    fi

    # MinIO (optional)
    if command -v minio &> /dev/null; then
        if curl -sf http://localhost:$MINIO_PORT/minio/health/live >/dev/null 2>&1; then
            print_success "MinIO - healthy on port $MINIO_PORT"
        else
            print_warning "MinIO - not responding (will use simulated S3)"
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

    mkdir -p "$LOG_DIR"

    print_info "Building all Java services with Maven (Java 25 with preview features)..."
    echo "This may take a few minutes on first run..."
    echo ""

    cd "$PROJECT_ROOT"

    # Set Maven options for Java 25 preview features
    export MAVEN_OPTS="--enable-preview"

    echo -e "${YELLOW}Running: mvn clean install -DskipTests${NC}"
    echo ""

    if mvn clean install -DskipTests 2>&1 | tee "$LOG_DIR/build.log" | grep -E "Building|BUILD SUCCESS|BUILD FAILURE|ERROR"; then
        echo ""
        echo -e "${GREEN}${BOLD}✓ All Java services built successfully (Java 25 with preview features)${NC}"
    else
        echo ""
        echo -e "${RED}${BOLD}✗ Build failed${NC}"
        echo -e "${RED}Full build log: $LOG_DIR/build.log${NC}"
        exit 1
    fi
    echo ""
}

################################################################################
# Wait for service health
################################################################################

wait_for_service_health() {
    local service=$1
    local port=$2
    local max_wait=120
    local waited=0

    echo -e "${BLUE}⏳ Waiting for health check...${NC}"
    printf "   "

    while [ $waited -lt $max_wait ]; do
        if curl -sf http://localhost:$port/actuator/health >/dev/null 2>&1; then
            echo ""
            echo -e "${GREEN}   ✓ Health check passed after ${waited}s${NC}"
            return 0
        fi

        printf "."
        sleep 2
        waited=$((waited + 2))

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

    cd "$PROJECT_ROOT/$service"
    echo "Log: $LOG_DIR/$service.log"
    echo ""

    # JVM options for Java 25 with preview features and virtual threads
    export JAVA_OPTS="$JAVA_25_OPTS"
    export MAVEN_OPTS="--enable-preview"

    # Use default profile (application.properties) for local development
    mvn spring-boot:run \
        -Dspring-boot.run.jvmArguments="$JAVA_25_OPTS" \
        > "$LOG_DIR/$service.log" 2>&1 &
    local pid=$!
    echo $pid >> "$LOG_DIR/pids.txt"

    echo -e "${YELLOW}Process started (PID: $pid)${NC}"

    echo ""

    if wait_for_service_health "$service" "$port"; then
        echo ""
        echo -e "${GREEN}${BOLD}✓ $service is HEALTHY on port $port${NC}"
        echo ""
    else
        echo ""
        echo -e "${RED}${BOLD}✗ $service FAILED to start${NC}"
        echo ""
        echo -e "${YELLOW}Last 20 lines of log:${NC}"
        tail -n 20 "$LOG_DIR/$service.log" 2>/dev/null || echo "No log available"
        echo ""

        read -p "Continue with remaining services? (y/n) " -n 1 -r
        echo
        if [[ ! $REPLY =~ ^[Yy]$ ]]; then
            print_error "Startup aborted by user"
            exit 1
        fi
    fi
}

start_all_services() {
    print_section "Starting Application Services"

    > "$LOG_DIR/pids.txt"

    # Export service URLs for inter-service communication
    export_service_urls
    print_info "Service URLs exported for inter-service communication"
    echo ""

    for service in "${SERVICE_ORDER[@]}"; do
        start_service "$service"
    done

    echo ""
    print_section "Service Startup Summary"
    echo ""

    for service in "${SERVICE_ORDER[@]}"; do
        local port=${SERVICE_PORTS[$service]}
        if check_port $port; then
            echo -e "  ${GREEN}✓${NC} $service running on port $port"
        else
            echo -e "  ${RED}✗${NC} $service NOT running"
        fi
    done

    echo ""
}

################################################################################
# Stop Services
################################################################################

stop_application_services() {
    print_section "Stopping Application Services"

    if [ -f "$LOG_DIR/pids.txt" ]; then
        while read pid; do
            if ps -p $pid > /dev/null 2>&1; then
                kill $pid 2>/dev/null || true
            fi
        done < "$LOG_DIR/pids.txt"
        rm -f "$LOG_DIR/pids.txt"
    fi

    pkill -f "spring-boot:run" 2>/dev/null || true

    print_success "Application services stopped"
    echo ""
    print_info "Infrastructure services still running (PostgreSQL, MongoDB, Redis, etc.)"
    echo ""
}

stop_all_services() {
    print_section "Stopping All Services"

    # Stop applications
    if [ -f "$LOG_DIR/pids.txt" ]; then
        while read pid; do
            if ps -p $pid > /dev/null 2>&1; then
                kill $pid 2>/dev/null || true
            fi
        done < "$LOG_DIR/pids.txt"
        rm -f "$LOG_DIR/pids.txt"
    fi

    pkill -f "spring-boot:run" 2>/dev/null || true
    print_success "Application services stopped"

    # Stop MinIO
    pkill -f "minio server" 2>/dev/null && print_success "MinIO stopped" || true

    # Stop Redis
    redis-cli -p $REDIS_PORT shutdown 2>/dev/null && print_success "Redis stopped" || true

    echo ""
    print_info "To stop PostgreSQL, MongoDB, Neo4j, and RabbitMQ (systemd services), run:"
    echo "  sudo systemctl stop postgresql mongod neo4j rabbitmq-server"
    echo ""
}

################################################################################
# Show Status
################################################################################

show_status() {
    print_section "Service Status"

    echo -e "${BOLD}Infrastructure Services:${NC}"

    if sudo systemctl is-active --quiet postgresql 2>/dev/null; then
        echo -e "  PostgreSQL:  ${GREEN}●${NC} Running"
    else
        echo -e "  PostgreSQL:  ${RED}●${NC} Stopped"
    fi

    if sudo systemctl is-active --quiet mongod 2>/dev/null; then
        echo -e "  MongoDB:     ${GREEN}●${NC} Running"
    else
        echo -e "  MongoDB:     ${RED}●${NC} Stopped"
    fi

    if redis-cli -p $REDIS_PORT ping >/dev/null 2>&1; then
        echo -e "  Redis:       ${GREEN}●${NC} Running"
    else
        echo -e "  Redis:       ${RED}●${NC} Stopped"
    fi

    if sudo systemctl is-active --quiet rabbitmq-server 2>/dev/null; then
        echo -e "  RabbitMQ:    ${GREEN}●${NC} Running"
    else
        echo -e "  RabbitMQ:    ${RED}●${NC} Stopped"
    fi

    if sudo systemctl is-active --quiet neo4j 2>/dev/null; then
        echo -e "  Neo4j:       ${GREEN}●${NC} Running (optional)"
    else
        echo -e "  Neo4j:       ${BLUE}○${NC} Not used (in-memory storage)"
    fi

    if curl -sf http://localhost:$MINIO_PORT/minio/health/live >/dev/null 2>&1; then
        echo -e "  MinIO:       ${GREEN}●${NC} Running"
    else
        echo -e "  MinIO:       ${YELLOW}●${NC} Stopped"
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
    echo -e "${BOLD}Health Check Endpoints:${NC}"
    echo "  API Gateway:         http://localhost:8080/actuator/health"
    echo "  Auth Service:        http://localhost:8084/actuator/health"
    echo "  User Service:        http://localhost:8081/actuator/health"
    echo "  Media Service:       http://localhost:8082/actuator/health"
    echo "  Feed Service:        http://localhost:8083/actuator/health"
    echo "  Comment Service:     http://localhost:8085/actuator/health"
    echo "  Social Graph:        http://localhost:8086/actuator/health"
    echo "  Messaging Service:   http://localhost:8087/actuator/health"
    echo "  ML Model:            http://localhost:5000/actuator/health"
    echo ""
    echo -e "${BOLD}OpenAPI/Swagger UI (where available):${NC}"
    echo "  API Gateway:         http://localhost:8080/swagger-ui.html"
    echo "  Auth Service:        http://localhost:8084/swagger-ui.html"
    echo "  User Service:        http://localhost:8081/swagger-ui.html"
    echo "  Media Service:       http://localhost:8082/swagger-ui.html"
    echo "  Feed Service:        http://localhost:8083/swagger-ui.html"
    echo "  Comment Service:     http://localhost:8085/swagger-ui.html"
    echo "  Social Graph:        http://localhost:8086/swagger-ui.html"
    echo "  Messaging Service:   http://localhost:8087/swagger-ui.html"
    echo "  ML Model:            http://localhost:5000/swagger-ui.html"
    echo ""
    echo -e "${BOLD}Infrastructure Dashboards:${NC}"
    echo "  RabbitMQ Management: http://localhost:15672 (guest/guest)"
    echo "  Neo4j Browser:       http://localhost:7474 (neo4j/password)"
    echo "  MinIO Console:       http://localhost:9001 (minioadmin/minioadmin)"
    echo ""
    echo -e "${BOLD}Runtime Configuration:${NC}"
    echo "  Java Version:        25 (with --enable-preview)"
    echo "  Spring Boot:         4.0.x"
    echo "  Virtual Threads:     Enabled"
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
            echo "  stop              Stop ALL services (apps + some infrastructure)"
            echo "  stop-services     Stop application services only (keep infra running)"
            echo "  restart           Restart all services"
            echo "  status            Show status of all services"
            echo "  build             Build all services"
            echo "  help              Show this help"
            echo ""
            echo "Java 25 Configuration:"
            echo "  - Preview features enabled (--enable-preview)"
            echo "  - Virtual threads enabled (-Dspring.threads.virtual.enabled=true)"
            echo "  - ZGC garbage collector recommended for production"
            echo ""
            echo "Configuration Profiles:"
            echo "  application.properties        - Pure local (default)"
            echo "  application-container.yml     - Local services + Docker infrastructure"
            echo "  application-docker.yml        - Everything in Docker"
            echo "  application.yml               - Kubernetes production"
            echo ""
            echo "Environment Variables (auto-exported for inter-service communication):"
            echo "  USER_SERVICE_URL, FEED_SERVICE_URL, MEDIA_SERVICE_URL,"
            echo "  ML_MODEL_URL, MESSAGING_SERVICE_URL, AUTH_SERVICE_URL, etc."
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

