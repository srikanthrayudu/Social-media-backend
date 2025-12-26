#!/bin/bash

################################################################################
# Local Infrastructure Setup Script
#
# This script sets up all the infrastructure components required to run
# the social media backend services locally:
# - PostgreSQL (3 instances for auth, user, media services)
# - Redis (caching)
# - MongoDB (comment and social graph services)
# - RabbitMQ (message queue)
# - MinIO (S3-compatible object storage)
#
# Usage:
#   ./setup-local-infra.sh          # Start infrastructure
#   ./setup-local-infra.sh start    # Start infrastructure
#   ./setup-local-infra.sh stop     # Stop infrastructure
#   ./setup-local-infra.sh restart  # Restart infrastructure
#   ./setup-local-infra.sh status   # Check status
#   ./setup-local-infra.sh logs     # View logs
#   ./setup-local-infra.sh clean    # Stop and remove everything
#   ./setup-local-infra.sh help     # Show help
################################################################################

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
MAGENTA='\033[0;35m'
BOLD='\033[1m'
NC='\033[0m' # No Color

# Infrastructure configuration
COMPOSE_FILE="docker-compose-infra.yml"

################################################################################
# Utility Functions
################################################################################

print_header() {
    echo -e "${BLUE}${BOLD}"
    echo "╔═══════════════════════════════════════════════════════════════╗"
    echo "║        Local Infrastructure Setup - Social Media Backend      ║"
    echo "╚═══════════════════════════════════════════════════════════════╝"
    echo -e "${NC}"
}

print_section() {
    echo -e "${CYAN}${BOLD}▶ $1${NC}"
}

print_success() {
    echo -e "${GREEN}✓ $1${NC}"
}

print_warning() {
    echo -e "${YELLOW}⚠ $1${NC}"
}

print_error() {
    echo -e "${RED}✗ $1${NC}"
}

print_info() {
    echo -e "${BLUE}ℹ $1${NC}"
}

################################################################################
# Container Runtime Detection
################################################################################

detect_container_runtime() {
    print_section "Detecting container runtime..."

    if command -v docker &> /dev/null && docker ps &> /dev/null 2>&1; then
        CONTAINER_CMD="docker"
        COMPOSE_CMD="docker compose"
        print_success "Using Docker"
    elif command -v podman &> /dev/null; then
        CONTAINER_CMD="podman"
        COMPOSE_CMD="podman-compose"
        print_success "Using Podman"
    else
        print_error "Neither Docker nor Podman found!"
        echo ""
        echo "Please install Docker or Podman to continue:"
        echo "  Docker: https://docs.docker.com/get-docker/"
        echo "  Podman: https://podman.io/getting-started/installation"
        exit 1
    fi
    echo ""
}

################################################################################
# Infrastructure Management Functions
################################################################################

start_infrastructure() {
    print_header
    detect_container_runtime

    print_section "Starting infrastructure services..."
    echo ""

    if [ ! -f "$COMPOSE_FILE" ]; then
        print_error "File $COMPOSE_FILE not found!"
        exit 1
    fi

    # Pull latest images
    print_info "Pulling latest images..."
    $COMPOSE_CMD -f "$COMPOSE_FILE" pull
    echo ""

    # Start services
    print_info "Starting containers..."
    $COMPOSE_CMD -f "$COMPOSE_FILE" up -d
    echo ""

    # Wait for services to be healthy
    print_section "Waiting for services to be healthy..."
    echo ""

    wait_for_services

    echo ""
    print_section "Infrastructure Status"
    $COMPOSE_CMD -f "$COMPOSE_FILE" ps
    echo ""

    display_connection_info
    display_next_steps
}

wait_for_services() {
    local max_wait=120  # 2 minutes
    local elapsed=0
    local interval=5

    services=(
        "postgres-auth:5432"
        "postgres-user:5433"
        "postgres-media:5434"
        "redis:6379"
        "mongodb:27017"
        "rabbitmq:5672"
        "minio:9000"
    )

    echo -e "${YELLOW}Waiting for all services to be ready (timeout: ${max_wait}s)...${NC}"
    echo ""

    while [ $elapsed -lt $max_wait ]; do
        all_healthy=true

        # Check PostgreSQL instances
        for port in 5432 5433 5434; do
            if ! nc -z localhost $port 2>/dev/null; then
                all_healthy=false
            fi
        done

        # Check Redis
        if ! nc -z localhost 6379 2>/dev/null; then
            all_healthy=false
        fi

        # Check MongoDB
        if ! nc -z localhost 27017 2>/dev/null; then
            all_healthy=false
        fi

        # Check RabbitMQ
        if ! nc -z localhost 5672 2>/dev/null; then
            all_healthy=false
        fi

        # Check MinIO
        if ! nc -z localhost 9000 2>/dev/null; then
            all_healthy=false
        fi

        if [ "$all_healthy" = true ]; then
            print_success "All services are ready!"
            return 0
        fi

        echo -ne "\r${YELLOW}Elapsed: ${elapsed}s / ${max_wait}s${NC}"
        sleep $interval
        elapsed=$((elapsed + interval))
    done

    echo ""
    print_warning "Some services may not be fully ready yet. Check status with: ./setup-local-infra.sh status"
}

stop_infrastructure() {
    print_header
    detect_container_runtime

    print_section "Stopping infrastructure services..."
    echo ""

    $COMPOSE_CMD -f "$COMPOSE_FILE" stop

    echo ""
    print_success "Infrastructure stopped successfully!"
    echo ""
    print_info "To start again, run: ./setup-local-infra.sh start"
    print_info "To remove volumes, run: ./setup-local-infra.sh clean"
    echo ""
}

restart_infrastructure() {
    print_header
    detect_container_runtime

    print_section "Restarting infrastructure services..."
    echo ""

    $COMPOSE_CMD -f "$COMPOSE_FILE" restart

    echo ""
    wait_for_services

    echo ""
    print_success "Infrastructure restarted successfully!"
    echo ""
}

show_status() {
    print_header
    detect_container_runtime

    print_section "Infrastructure Status"
    echo ""

    $COMPOSE_CMD -f "$COMPOSE_FILE" ps

    echo ""
    print_section "Health Checks"
    echo ""

    check_service_health "PostgreSQL Auth" "localhost" "5432"
    check_service_health "PostgreSQL User" "localhost" "5433"
    check_service_health "PostgreSQL Media" "localhost" "5434"
    check_service_health "Redis" "localhost" "6379"
    check_service_health "MongoDB" "localhost" "27017"
    check_service_health "RabbitMQ AMQP" "localhost" "5672"
    check_service_health "RabbitMQ Mgmt" "localhost" "15672"
    check_service_health "MinIO API" "localhost" "9000"
    check_service_health "MinIO Console" "localhost" "9001"

    echo ""
}

check_service_health() {
    local name=$1
    local host=$2
    local port=$3

    if nc -z $host $port 2>/dev/null; then
        print_success "$name ($host:$port) - Healthy"
    else
        print_error "$name ($host:$port) - Not responding"
    fi
}

show_logs() {
    detect_container_runtime

    if [ -z "$2" ]; then
        print_info "Showing logs for all services (Ctrl+C to exit)..."
        echo ""
        $COMPOSE_CMD -f "$COMPOSE_FILE" logs -f
    else
        print_info "Showing logs for $2 (Ctrl+C to exit)..."
        echo ""
        $COMPOSE_CMD -f "$COMPOSE_FILE" logs -f "$2"
    fi
}

clean_infrastructure() {
    print_header
    detect_container_runtime

    echo -e "${RED}${BOLD}WARNING: This will stop all containers and DELETE all data!${NC}"
    echo ""
    echo "The following will be removed:"
    echo "  - All infrastructure containers"
    echo "  - All database data (PostgreSQL, MongoDB)"
    echo "  - All cache data (Redis)"
    echo "  - All message queue data (RabbitMQ)"
    echo "  - All object storage data (MinIO)"
    echo ""
    read -p "Are you sure you want to continue? (yes/no): " -r
    echo ""

    if [[ ! $REPLY =~ ^[Yy][Ee][Ss]$ ]]; then
        print_info "Clean operation cancelled."
        exit 0
    fi

    print_section "Stopping and removing containers..."
    $COMPOSE_CMD -f "$COMPOSE_FILE" down

    echo ""
    print_section "Removing volumes..."
    $COMPOSE_CMD -f "$COMPOSE_FILE" down -v

    echo ""
    print_success "All infrastructure has been cleaned up!"
    echo ""
    print_info "To start fresh, run: ./setup-local-infra.sh start"
    echo ""
}

################################################################################
# Display Functions
################################################################################

display_connection_info() {
    echo -e "${GREEN}${BOLD}"
    echo "╔═══════════════════════════════════════════════════════════════╗"
    echo "║                    ✓ Infrastructure Ready!                    ║"
    echo "╚═══════════════════════════════════════════════════════════════╝"
    echo -e "${NC}"
    echo ""

    echo -e "${CYAN}${BOLD}📊 Connection Details${NC}"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo ""

    echo -e "${YELLOW}Databases:${NC}"
    echo "  PostgreSQL Auth DB:    ${GREEN}localhost:5432${NC} (authdb/postgres/postgres)"
    echo "  PostgreSQL User DB:    ${GREEN}localhost:5433${NC} (userdb/postgres/postgres)"
    echo "  PostgreSQL Media DB:   ${GREEN}localhost:5434${NC} (mediadb/postgres/postgres)"
    echo "  MongoDB:               ${GREEN}localhost:27017${NC} (admin/admin123)"
    echo ""

    echo -e "${YELLOW}Caching & Messaging:${NC}"
    echo "  Redis:                 ${GREEN}localhost:6379${NC}"
    echo "  RabbitMQ AMQP:         ${GREEN}localhost:5672${NC} (guest/guest)"
    echo "  RabbitMQ Management:   ${GREEN}http://localhost:15672${NC} (guest/guest)"
    echo ""

    echo -e "${YELLOW}Object Storage:${NC}"
    echo "  MinIO API:             ${GREEN}http://localhost:9000${NC}"
    echo "  MinIO Console:         ${GREEN}http://localhost:9001${NC} (minioadmin/minioadmin)"
    echo ""
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo ""
}

display_next_steps() {
    echo -e "${CYAN}${BOLD}🚀 Next Steps${NC}"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo ""
    echo "1. Run individual services using your IDE or Maven:"
    echo "   ${GREEN}cd <service-name> && mvn spring-boot:run${NC}"
    echo ""
    echo "2. Or use the local dev script:"
    echo "   ${GREEN}./run-local-dev.sh run-service <service-name>${NC}"
    echo ""
    echo "3. Available services:"
    echo "   • auth-service (port 8084)"
    echo "   • user-service (port 8081)"
    echo "   • media-service (port 8082)"
    echo "   • feed-service (port 8083)"
    echo "   • comment-service (port 8085)"
    echo "   • social-graph-service (port 8086)"
    echo "   • messaging-service (port 8087)"
    echo "   • api-gateway (port 8080)"
    echo "   • ml-model (port 5000)"
    echo ""
    echo "4. Monitor infrastructure:"
    echo "   ${GREEN}./setup-local-infra.sh status${NC}  - Check health status"
    echo "   ${GREEN}./setup-local-infra.sh logs${NC}    - View all logs"
    echo ""
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo ""
}

show_help() {
    print_header

    echo "This script manages all infrastructure components for local development."
    echo ""
    echo -e "${CYAN}${BOLD}Usage:${NC}"
    echo "  ./setup-local-infra.sh [COMMAND]"
    echo ""
    echo -e "${CYAN}${BOLD}Commands:${NC}"
    echo "  ${GREEN}start${NC}           Start all infrastructure services (default)"
    echo "  ${GREEN}stop${NC}            Stop all infrastructure services"
    echo "  ${GREEN}restart${NC}         Restart all infrastructure services"
    echo "  ${GREEN}status${NC}          Show status and health of all services"
    echo "  ${GREEN}logs${NC} [service]  Show logs (all services or specific service)"
    echo "  ${GREEN}clean${NC}           Stop and remove all containers and volumes"
    echo "  ${GREEN}help${NC}            Show this help message"
    echo ""
    echo -e "${CYAN}${BOLD}Infrastructure Components:${NC}"
    echo "  • PostgreSQL (3 instances) - Auth, User, Media databases"
    echo "  • Redis - Caching layer"
    echo "  • MongoDB - Comment and Social Graph services"
    echo "  • RabbitMQ - Message queue for async processing"
    echo "  • MinIO - S3-compatible object storage for media files"
    echo ""
    echo -e "${CYAN}${BOLD}Examples:${NC}"
    echo "  ${YELLOW}./setup-local-infra.sh${NC}              # Start infrastructure"
    echo "  ${YELLOW}./setup-local-infra.sh status${NC}       # Check health status"
    echo "  ${YELLOW}./setup-local-infra.sh logs redis${NC}   # View Redis logs"
    echo "  ${YELLOW}./setup-local-infra.sh restart${NC}      # Restart all services"
    echo "  ${YELLOW}./setup-local-infra.sh clean${NC}        # Clean everything"
    echo ""
    echo -e "${CYAN}${BOLD}Service Names for Logs:${NC}"
    echo "  postgres-auth, postgres-user, postgres-media, redis,"
    echo "  mongodb, rabbitmq, minio"
    echo ""
}

################################################################################
# Main Script Logic
################################################################################

main() {
    local command=${1:-start}

    case "$command" in
        start)
            start_infrastructure
            ;;
        stop)
            stop_infrastructure
            ;;
        restart)
            restart_infrastructure
            ;;
        status)
            show_status
            ;;
        logs)
            show_logs "$@"
            ;;
        clean)
            clean_infrastructure
            ;;
        help|--help|-h)
            show_help
            ;;
        *)
            print_error "Unknown command: $command"
            echo ""
            echo "Run './setup-local-infra.sh help' for usage information."
            exit 1
            ;;
    esac
}

# Run main function with all arguments
main "$@"

