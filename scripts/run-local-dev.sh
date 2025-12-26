#!/bin/bash

# Local Development Helper Script
# Starts infrastructure in Docker and provides commands to run services locally

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

# Detect container runtime (docker or podman)
if command -v docker &> /dev/null && docker ps &> /dev/null 2>&1; then
    CONTAINER_CMD="docker"
    COMPOSE_CMD="docker compose"
elif command -v podman &> /dev/null; then
    CONTAINER_CMD="podman"
    COMPOSE_CMD="podman-compose"
else
    echo -e "${RED}Error: Neither docker nor podman found${NC}"
    exit 1
fi

echo "Using container runtime: $CONTAINER_CMD"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}======================================"
echo "Local Development Setup"
echo "======================================${NC}"
echo ""

# Function to display help
show_help() {
    echo "Usage: ./run-local-dev.sh [COMMAND]"
    echo ""
    echo "Commands:"
    echo "  start-infra      Start infrastructure services in Docker"
    echo "  stop-infra       Stop infrastructure services"
    echo "  status           Show status of infrastructure services"
    echo "  logs             Show logs of infrastructure services"
    echo "  clean            Stop and remove all infrastructure containers and volumes"
    echo "  help             Show this help message"
    echo ""
    echo "After starting infrastructure, run services locally with:"
    echo "  ./run-local-dev.sh run-service <service-name>"
    echo ""
    echo "Available services:"
    echo "  - auth-service"
    echo "  - user-service"
    echo "  - media-service"
    echo "  - feed-service"
    echo "  - comment-service"
    echo "  - social-graph-service"
    echo "  - messaging-service"
    echo "  - api-gateway"
    echo ""
}

# Start infrastructure
start_infra() {
    echo -e "${GREEN}Starting infrastructure services...${NC}"
    $COMPOSE_CMD -f docker-compose-infra.yml up -d

    echo ""
    echo -e "${GREEN}Waiting for services to be healthy...${NC}"
    sleep 5

    $COMPOSE_CMD -f docker-compose-infra.yml ps

    echo ""
    echo -e "${GREEN}✅ Infrastructure is ready!${NC}"
    echo ""
    echo -e "${YELLOW}Connection Details:${NC}"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo "PostgreSQL Auth DB:    localhost:5432 (authdb)"
    echo "PostgreSQL User DB:    localhost:5433 (userdb)"
    echo "PostgreSQL Media DB:   localhost:5434 (mediadb)"
    echo "Redis:                 localhost:6379"
    echo "MongoDB:               localhost:27017"
    echo "RabbitMQ:              localhost:5672"
    echo "RabbitMQ Management:   http://localhost:15672 (guest/guest)"
    echo "MinIO API:             http://localhost:9000"
    echo "MinIO Console:         http://localhost:9001 (minioadmin/minioadmin)"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo ""
    echo -e "${YELLOW}Next Steps:${NC}"
    echo "1. Run services locally using your IDE or Maven"
    echo "2. Or use: ./run-local-dev.sh run-service <service-name>"
    echo ""
}

# Stop infrastructure
stop_infra() {
    echo -e "${YELLOW}Stopping infrastructure services...${NC}"
    $COMPOSE_CMD -f docker-compose-infra.yml stop
    echo -e "${GREEN}✅ Infrastructure stopped${NC}"
}

# Show status
show_status() {
    echo -e "${BLUE}Infrastructure Status:${NC}"
    $COMPOSE_CMD -f docker-compose-infra.yml ps
}

# Show logs
show_logs() {
    $COMPOSE_CMD -f docker-compose-infra.yml logs -f
}

# Clean everything
clean_infra() {
    echo -e "${RED}⚠️  This will remove all containers and volumes!${NC}"
    read -p "Are you sure? (yes/no): " confirm
    if [ "$confirm" = "yes" ]; then
        echo -e "${YELLOW}Cleaning up...${NC}"
        $COMPOSE_CMD -f docker-compose-infra.yml down -v
        echo -e "${GREEN}✅ Cleanup complete${NC}"
    else
        echo "Cancelled"
    fi
}

# Run a service locally
run_service() {
    local service=$1

    if [ -z "$service" ]; then
        echo -e "${RED}Error: Service name required${NC}"
        echo "Usage: ./run-local-dev.sh run-service <service-name>"
        exit 1
    fi

    if [ ! -d "$service" ]; then
        echo -e "${RED}Error: Service directory '$service' not found${NC}"
        exit 1
    fi

    echo -e "${GREEN}Starting $service locally...${NC}"
    echo -e "${YELLOW}Note: Make sure infrastructure is running (./run-local-dev.sh start-infra)${NC}"
    echo ""

    cd "$service"

    # Use default profile for local development
    export SPRING_PROFILES_ACTIVE=default

    # Run the service
    if [ -f "pom.xml" ]; then
        echo -e "${BLUE}Running Maven Spring Boot application...${NC}"
        ./mvnw spring-boot:run
    elif [ -f "main.py" ]; then
        echo -e "${BLUE}Running Python application...${NC}"
        python main.py
    else
        echo -e "${RED}Error: Don't know how to run this service${NC}"
        exit 1
    fi
}

# Main command handler
case "${1:-help}" in
    start-infra|start)
        start_infra
        ;;
    stop-infra|stop)
        stop_infra
        ;;
    status)
        show_status
        ;;
    logs)
        show_logs
        ;;
    clean)
        clean_infra
        ;;
    run-service)
        run_service "$2"
        ;;
    help|--help|-h)
        show_help
        ;;
    *)
        echo -e "${RED}Unknown command: $1${NC}"
        echo ""
        show_help
        exit 1
        ;;
esac

