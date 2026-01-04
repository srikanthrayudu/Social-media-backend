#!/bin/bash
################################################################################
# Common functions for service runner scripts
# Source this file from individual service scripts
################################################################################

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
BOLD='\033[1m'
NC='\033[0m'

# Java 25 with preview features
JAVA_OPTS="--enable-preview -Dspring.threads.virtual.enabled=true"

print_header() {
    echo -e "${CYAN}${BOLD}"
    echo "╔═══════════════════════════════════════════════════════════════╗"
    printf "║  %-60s ║\n" "$SERVICE_NAME - Local Development Runner"
    printf "║  %-60s ║\n" "Port: $PORT | Java 25 with Preview Features"
    echo "╚═══════════════════════════════════════════════════════════════╝"
    echo -e "${NC}"
}

print_success() { echo -e "${GREEN}✓ $1${NC}"; }
print_error() { echo -e "${RED}✗ $1${NC}"; }
print_info() { echo -e "${BLUE}ℹ $1${NC}"; }
print_warning() { echo -e "${YELLOW}⚠ $1${NC}"; }

check_port() {
    if lsof -Pi :$PORT -sTCP:LISTEN -t >/dev/null 2>&1; then
        return 0
    else
        return 1
    fi
}

export_env_vars() {
    # Service URLs
    export AUTH_SERVICE_URL="http://localhost:8084"
    export USER_SERVICE_URL="http://localhost:8081"
    export SERVICES_USER_SERVICE_URL="http://localhost:8081"
    export FEED_SERVICE_URL="http://localhost:8083"
    export FEED_USER_BASE_URL="http://localhost:8081"
    export MEDIA_SERVICE_URL="http://localhost:8082"
    export FEED_MEDIA_BASE_URL="http://localhost:8082"
    export COMMENT_SERVICE_URL="http://localhost:8085"
    export SOCIAL_GRAPH_SERVICE_URL="http://localhost:8086"
    export MESSAGING_SERVICE_URL="http://localhost:8087"
    export ML_MODEL_URL="http://localhost:5000"
    export FEED_ML_BASE_URL="http://localhost:5000"

    # Infrastructure
    export REDIS_HOST="localhost"
    export REDIS_PORT="6379"
    export SPRING_REDIS_HOST="localhost"
    export SPRING_REDIS_PORT="6379"
    export SPRING_DATA_REDIS_HOST="localhost"
    export SPRING_DATA_REDIS_PORT="6379"
    export RABBITMQ_HOST="localhost"
    export SPRING_RABBITMQ_HOST="localhost"
    export SPRING_RABBITMQ_PORT="5672"
    export MONGODB_HOST="localhost"
    export MONGODB_PORT="27017"
    export MINIO_ENDPOINT="http://localhost:9000"
    export MEDIA_S3_ENDPOINT="http://localhost:9000"

    # Spring Profile
    export SPRING_PROFILES_ACTIVE="default"

    # Actuator
    export MANAGEMENT_ENDPOINTS_WEB_EXPOSURE_INCLUDE="health,info,metrics,prometheus"
    export MANAGEMENT_ENDPOINT_HEALTH_SHOW_DETAILS="always"
    export MANAGEMENT_ENDPOINT_HEALTH_PROBES_ENABLED="true"
}

wait_for_health() {
    local max_wait=120
    local waited=0
    echo -e "${BLUE}⏳ Waiting for health check on port $PORT...${NC}"
    while [ $waited -lt $max_wait ]; do
        if curl -sf http://localhost:$PORT/actuator/health >/dev/null 2>&1; then
            echo ""
            print_success "Service is healthy after ${waited}s"
            return 0
        fi
        sleep 2
        waited=$((waited + 2))
        printf "."
    done
    echo ""
    print_error "Health check timed out after ${max_wait}s"
    return 1
}

do_run_foreground() {
    print_header
    if check_port; then
        print_error "$SERVICE_NAME is already running on port $PORT"
        echo "Use: $0 --stop to stop it first"
        exit 1
    fi
    print_info "Starting $SERVICE_NAME in FOREGROUND mode (Ctrl+C to stop)"
    echo ""
    export_env_vars
    cd "$SERVICE_DIR"
    export MAVEN_OPTS="--enable-preview"
    mvn spring-boot:run -Dspring-boot.run.jvmArguments="$JAVA_OPTS"
}

do_run_background() {
    print_header
    if check_port; then
        print_error "$SERVICE_NAME is already running on port $PORT"
        echo "Use: $0 --stop to stop it first"
        exit 1
    fi
    mkdir -p "$LOG_DIR"
    print_info "Starting $SERVICE_NAME in BACKGROUND mode"
    print_info "Log file: $LOG_FILE"
    echo ""
    export_env_vars
    cd "$SERVICE_DIR"
    export MAVEN_OPTS="--enable-preview"
    nohup mvn spring-boot:run -Dspring-boot.run.jvmArguments="$JAVA_OPTS" > "$LOG_FILE" 2>&1 &
    local pid=$!
    echo $pid > "$PID_FILE"
    print_info "Process started with PID: $pid"
    if wait_for_health; then
        print_success "$SERVICE_NAME is running on port $PORT"
        echo ""
        echo "Commands:"
        echo "  $0 --logs    # View logs"
        echo "  $0 --stop    # Stop service"
        echo "  $0 --status  # Check status"
    else
        print_error "$SERVICE_NAME failed to start"
        echo "Check logs: tail -f $LOG_FILE"
        exit 1
    fi
}

do_stop() {
    print_header
    local stopped=false
    if [ -f "$PID_FILE" ]; then
        local pid=$(cat "$PID_FILE")
        if ps -p $pid > /dev/null 2>&1; then
            kill $pid 2>/dev/null || true
            print_success "Stopped process $pid"
            stopped=true
        fi
        rm -f "$PID_FILE"
    fi
    pkill -f "$SERVICE_NAME.*spring-boot:run" 2>/dev/null && stopped=true || true
    if check_port; then
        local port_pid=$(lsof -ti :$PORT)
        if [ -n "$port_pid" ]; then
            kill $port_pid 2>/dev/null || true
            print_success "Stopped process on port $PORT (PID: $port_pid)"
            stopped=true
        fi
    fi
    if [ "$stopped" = true ]; then
        print_success "$SERVICE_NAME stopped"
    else
        print_info "$SERVICE_NAME was not running"
    fi
}

do_logs() {
    if [ -f "$LOG_FILE" ]; then
        echo -e "${CYAN}Tailing logs for $SERVICE_NAME (Ctrl+C to exit)${NC}"
        echo ""
        tail -f "$LOG_FILE"
    else
        print_error "No log file found at $LOG_FILE"
        print_info "Start the service in background mode first: $0 --background"
        exit 1
    fi
}

do_status() {
    print_header
    echo "Service: $SERVICE_NAME"
    echo "Port: $PORT"
    echo ""
    if check_port; then
        print_success "Service is RUNNING on port $PORT"
        if curl -sf http://localhost:$PORT/actuator/health >/dev/null 2>&1; then
            local health=$(curl -s http://localhost:$PORT/actuator/health | head -c 200)
            print_success "Health check: PASSED"
            echo "  Response: $health"
        else
            print_warning "Health endpoint not responding"
        fi
        local port_pid=$(lsof -ti :$PORT 2>/dev/null)
        if [ -n "$port_pid" ]; then
            echo ""
            echo "PID: $port_pid"
        fi
    else
        print_error "Service is NOT RUNNING"
    fi
}

show_help() {
    echo "Usage: $0 [option]"
    echo ""
    echo "Options:"
    echo "  (no option)    Run in foreground (debug mode)"
    echo "  --background   Run in background"
    echo "  --stop         Stop the service"
    echo "  --logs         Tail logs (background mode)"
    echo "  --status       Check service status"
    echo "  --help         Show this help"
}

