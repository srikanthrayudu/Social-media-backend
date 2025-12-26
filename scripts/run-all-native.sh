#!/bin/bash

################################################################################
# Run All Services Natively (No Docker)
#
# This script runs all microservices natively on your laptop using the
# installed PostgreSQL, MongoDB, RabbitMQ, and Redis instances.
#
# Usage:
#   ./run-all-native.sh              # Run in tmux (recommended)
#   ./run-all-native.sh --separate   # Generate separate terminal commands
#   ./run-all-native.sh --bg         # Run in background with logs
################################################################################

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
BOLD='\033[1m'
NC='\033[0m'

print_header() {
    echo -e "${BLUE}${BOLD}"
    echo "╔═══════════════════════════════════════════════════════════════╗"
    echo "║        Run All Services Natively (No Docker)                 ║"
    echo "╚═══════════════════════════════════════════════════════════════╝"
    echo -e "${NC}"
}

print_success() {
    echo -e "${GREEN}✓ $1${NC}"
}

print_error() {
    echo -e "${RED}✗ $1${NC}"
}

print_info() {
    echo -e "${BLUE}ℹ $1${NC}"
}

# List of services to run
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

################################################################################
# Check if services are built
################################################################################

check_built() {
    print_info "Checking if services are built..."

    local need_build=false
    for service_port in "${SERVICES[@]}"; do
        service="${service_port%%:*}"
        if [ ! -d "$service/target" ] || [ ! -f "$service/target/*.jar" ]; then
            print_error "$service needs to be built"
            need_build=true
        fi
    done

    if [ "$need_build" = true ]; then
        echo ""
        print_info "Building all services..."
        mvn clean install -DskipTests
        print_success "Build complete!"
    else
        print_success "All services are built"
    fi
    echo ""
}

################################################################################
# Run in tmux
################################################################################

run_tmux() {
    print_header

    if ! command -v tmux &> /dev/null; then
        print_error "tmux is not installed"
        echo "Install with: sudo apt install tmux"
        exit 1
    fi

    SESSION_NAME="social-backend-native"

    # Kill existing session if it exists
    tmux kill-session -t $SESSION_NAME 2>/dev/null || true

    print_info "Starting all services in tmux session: $SESSION_NAME"

    # Create new tmux session
    tmux new-session -d -s $SESSION_NAME

    # Create windows for each service
    local first=true
    for service_port in "${SERVICES[@]}"; do
        service="${service_port%%:*}"
        port="${service_port##*:}"

        if [ "$first" = true ]; then
            tmux rename-window -t $SESSION_NAME:0 "$service"
            tmux send-keys -t $SESSION_NAME:0 "cd $SCRIPT_DIR/$service && mvn spring-boot:run -Dspring-boot.run.profiles=native" C-m
            first=false
        else
            tmux new-window -t $SESSION_NAME -n "$service"
            tmux send-keys -t $SESSION_NAME "$cd $SCRIPT_DIR/$service && mvn spring-boot:run -Dspring-boot.run.profiles=native" C-m
        fi

        print_success "Started $service on port $port"
    done

    # Start ML model in a separate window
    if [ -d "ml-model" ]; then
        tmux new-window -t $SESSION_NAME -n "ml-model"
        tmux send-keys -t $SESSION_NAME "cd $SCRIPT_DIR/ml-model && python3 main.py" C-m
        print_success "Started ml-model on port 5000"
    fi

    echo ""
    print_success "All services started in tmux!"
    echo ""
    print_info "Tmux Commands:"
    echo "  Attach to session:  tmux attach -t $SESSION_NAME"
    echo "  List windows:       Ctrl+B then W"
    echo "  Next window:        Ctrl+B then N"
    echo "  Previous window:    Ctrl+B then P"
    echo "  Switch to window:   Ctrl+B then 0-9"
    echo "  Detach:             Ctrl+B then D"
    echo "  Kill session:       tmux kill-session -t $SESSION_NAME"
    echo ""

    # Attach to session
    tmux attach -t $SESSION_NAME
}

################################################################################
# Run in background with logs
################################################################################

run_background() {
    print_header

    LOG_DIR="$SCRIPT_DIR/logs/native"
    mkdir -p "$LOG_DIR"

    print_info "Starting all services in background..."
    print_info "Logs will be saved to: $LOG_DIR"
    echo ""

    # Array to store PIDs
    declare -a PIDS

    for service_port in "${SERVICES[@]}"; do
        service="${service_port%%:*}"
        port="${service_port##*:}"

        cd "$SCRIPT_DIR/$service"
        nohup mvn spring-boot:run -Dspring-boot.run.profiles=native > "$LOG_DIR/$service.log" 2>&1 &
        PIDS+=($!)

        print_success "Started $service (PID: ${PIDS[-1]}) on port $port"
        sleep 2
    done

    # Start ML model
    if [ -d "$SCRIPT_DIR/ml-model" ]; then
        cd "$SCRIPT_DIR/ml-model"
        nohup python3 main.py > "$LOG_DIR/ml-model.log" 2>&1 &
        PIDS+=($!)
        print_success "Started ml-model (PID: ${PIDS[-1]}) on port 5000"
    fi

    echo ""
    print_success "All services started in background!"
    echo ""
    print_info "View logs:"
    echo "  All: tail -f $LOG_DIR/*.log"
    echo "  Single: tail -f $LOG_DIR/auth-service.log"
    echo ""
    print_info "Check status:"
    echo "  ps -p ${PIDS[*]}"
    echo ""
    print_info "Stop all services:"
    echo "  kill ${PIDS[*]}"
    echo "  Or use: pkill -f 'spring-boot:run'"
    echo ""

    # Save PIDs to file
    echo "${PIDS[*]}" > "$LOG_DIR/pids.txt"
    print_info "PIDs saved to: $LOG_DIR/pids.txt"
}

################################################################################
# Generate separate terminal commands
################################################################################

run_separate() {
    print_header

    print_info "Run each command in a separate terminal window:"
    echo ""

    for service_port in "${SERVICES[@]}"; do
        service="${service_port%%:*}"
        port="${service_port##*:}"

        echo -e "${CYAN}# $service (port $port)${NC}"
        echo "cd $SCRIPT_DIR/$service && mvn spring-boot:run -Dspring-boot.run.profiles=native"
        echo ""
    done

    if [ -d "ml-model" ]; then
        echo -e "${CYAN}# ML Model (port 5000)${NC}"
        echo "cd $SCRIPT_DIR/ml-model && python3 main.py"
        echo ""
    fi
}

################################################################################
# Show service URLs
################################################################################

show_urls() {
    echo -e "${BOLD}Service URLs:${NC}"
    echo "  API Gateway:     http://localhost:8080"
    echo "  Auth Service:    http://localhost:8084"
    echo "  User Service:    http://localhost:8081"
    echo "  Media Service:   http://localhost:8082"
    echo "  Feed Service:    http://localhost:8083"
    echo "  Comment Service: http://localhost:8085"
    echo "  Social Graph:    http://localhost:8086"
    echo "  Messaging:       http://localhost:8087"
    echo "  ML Model:        http://localhost:5000"
    echo ""
}

################################################################################
# Main
################################################################################

main() {
    case "${1:-tmux}" in
        tmux|--tmux|-t)
            check_built
            show_urls
            run_tmux
            ;;
        bg|--bg|--background|-b)
            check_built
            show_urls
            run_background
            ;;
        separate|--separate|-s)
            run_separate
            ;;
        help|--help|-h)
            echo "Usage: $0 [option]"
            echo ""
            echo "Options:"
            echo "  tmux, --tmux, -t        Run in tmux session (default, recommended)"
            echo "  bg, --bg, -b            Run in background with logs"
            echo "  separate, --separate, -s Generate commands for separate terminals"
            echo "  help, --help, -h        Show this help"
            ;;
        *)
            print_error "Unknown option: $1"
            echo "Run '$0 --help' for usage"
            exit 1
            ;;
    esac
}

main "$@"

