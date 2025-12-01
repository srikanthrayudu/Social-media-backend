#!/bin/bash

# Script to build Docker images and run all services
# Prerequisite: All services must be built locally first (run ./build-all-services.sh)

set -e

echo "🐳 Building Docker Images and Starting Services"
echo "================================================"
echo ""

# Get the directory where this script is located
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# Get the project root directory (parent of scripts)
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"

# Change to project root
cd "$PROJECT_ROOT"

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m'

# Check if services are built
echo "Checking if services are built..."
MISSING_BUILDS=()

for service in eureka-server api-gateway auth-service user-service media-service feed-service messaging-service; do
    if [ ! -f "$service/target/$service-0.0.1-SNAPSHOT.jar" ]; then
        MISSING_BUILDS+=("$service")
    fi
done

if [ ${#MISSING_BUILDS[@]} -gt 0 ]; then
    echo -e "${RED}❌ Some services are not built:${NC}"
    for service in "${MISSING_BUILDS[@]}"; do
        echo "   ✗ $service"
    done
    echo ""
    echo "Please run: ./build-all-services.sh first"
    exit 1
fi

echo -e "${GREEN}✅ All services are built locally${NC}"
echo ""

# Detect docker compose command
if command -v docker-compose > /dev/null 2>&1; then
    DOCKER_COMPOSE="docker-compose"
elif docker compose version > /dev/null 2>&1; then
    DOCKER_COMPOSE="docker compose"
else
    echo -e "${RED}❌ Docker Compose not found${NC}"
    echo ""
    echo "Please install Docker Compose:"
    echo "  - Docker Compose v2: https://docs.docker.com/compose/install/"
    echo "  - Or install docker-compose: sudo apt-get install docker-compose"
    echo ""
    echo "Alternative: Run services locally with ./run-all-local.sh"
    exit 1
fi

echo "Using: $DOCKER_COMPOSE"
echo ""

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo -e "${YELLOW}⚠️  Docker is not running${NC}"
    echo "Starting Docker..."
    sudo systemctl start docker
    sleep 3

    if ! docker info > /dev/null 2>&1; then
        echo -e "${RED}❌ Failed to start Docker${NC}"
        echo "Please start Docker manually: sudo systemctl start docker"
        exit 1
    fi
fi

echo -e "${GREEN}✅ Docker is running${NC}"
echo ""

# Stop any existing containers
echo "🛑 Stopping any existing containers..."
$DOCKER_COMPOSE down 2>/dev/null || true
echo ""

# Build Docker images
echo "🔨 Building Docker images..."
echo "This may take several minutes..."
echo ""

$DOCKER_COMPOSE build --parallel

echo ""
echo -e "${GREEN}✅ Docker images built successfully${NC}"
echo ""

# Start services
echo "🚀 Starting all services..."
echo ""

$DOCKER_COMPOSE up -d

echo ""
echo "⏳ Waiting for services to start..."
sleep 10

# Check service status
echo ""
echo "📊 Service Status:"
echo "=================="
$DOCKER_COMPOSE ps

echo ""
echo "================================================"
echo -e "${GREEN}✅ All services are starting!${NC}"
echo "================================================"
echo ""
echo "Service URLs:"
echo "  - Eureka Server:   http://localhost:8761"
echo "  - API Gateway:     http://localhost:8080"
echo "  - Auth Service:    http://localhost:8084"
echo "  - User Service:    http://localhost:8081"
echo "  - Media Service:   http://localhost:8082"
echo "  - Feed Service:    http://localhost:8083"
echo "  - Messaging:       http://localhost:8087"
echo "  - MinIO Console:   http://localhost:9001"
echo ""
echo "Databases:"
echo "  - PostgreSQL (auth):   localhost:5432"
echo "  - PostgreSQL (media):  localhost:5433"
echo "  - PostgreSQL (user):   localhost:5434"
echo "  - MongoDB:             localhost:27017"
echo "  - Redis:               localhost:6379"
echo ""
echo "Useful commands:"
echo "  - View logs:       $DOCKER_COMPOSE logs -f [service-name]"
echo "  - Check status:    $DOCKER_COMPOSE ps"
echo "  - Stop all:        $DOCKER_COMPOSE down"
echo "  - Restart service: $DOCKER_COMPOSE restart [service-name]"
echo ""
echo "⏳ Services may take 1-2 minutes to be fully healthy."
echo "   Check health: curl http://localhost:8080/actuator/health"
echo ""

