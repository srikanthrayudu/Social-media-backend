#!/bin/bash

# Alternative Deployment Script using Podman directly
# Use this if podman-compose is not available

set -e

echo "======================================================================"
echo "  Social Media Backend - Podman Direct Deployment (No Eureka)"
echo "======================================================================"
echo ""

cd "$(dirname "$0")"

echo "📍 Working Directory: $(pwd)"
echo ""

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Step 1: Check if podman is installed
echo "🔍 Step 1: Checking Podman installation..."
if ! command -v podman &> /dev/null; then
    echo -e "${RED}❌ Podman is not installed!${NC}"
    echo "Please install podman first: sudo apt install podman"
    exit 1
fi
echo -e "${GREEN}✅ Podman is installed${NC}"
PODMAN_VERSION=$(podman --version)
echo "   Version: $PODMAN_VERSION"
echo ""

# Step 2: Check if podman-compose is available
echo "🔍 Step 2: Checking for compose tools..."
COMPOSE_CMD=""

if command -v podman-compose &> /dev/null; then
    COMPOSE_CMD="podman-compose"
    echo -e "${GREEN}✅ Found: podman-compose${NC}"
elif command -v docker-compose &> /dev/null; then
    # Check if we can use docker-compose with podman backend
    if systemctl --user is-active --quiet podman.socket; then
        COMPOSE_CMD="docker-compose"
        export DOCKER_HOST=unix:///run/user/$(id -u)/podman/podman.sock
        echo -e "${GREEN}✅ Found: docker-compose (will use Podman backend)${NC}"
    fi
elif [ -f "/usr/local/bin/podman-compose" ]; then
    COMPOSE_CMD="/usr/local/bin/podman-compose"
    echo -e "${GREEN}✅ Found: /usr/local/bin/podman-compose${NC}"
fi

if [ -z "$COMPOSE_CMD" ]; then
    echo -e "${YELLOW}⚠️  No compose tool found${NC}"
    echo "   Installing podman-compose..."
    pip3 install --user podman-compose
    COMPOSE_CMD="$HOME/.local/bin/podman-compose"

    if [ ! -f "$COMPOSE_CMD" ]; then
        echo -e "${RED}❌ Failed to install podman-compose${NC}"
        echo "Please install manually: pip3 install podman-compose"
        exit 1
    fi
    echo -e "${GREEN}✅ Installed podman-compose${NC}"
fi

echo "   Using: $COMPOSE_CMD"
echo ""

# Step 3: Stop existing containers
echo "🛑 Step 3: Stopping existing containers..."
$COMPOSE_CMD -f podman-compose.yml down 2>/dev/null || true
echo -e "${GREEN}✅ Stopped${NC}"
echo ""

# Step 4: Pull base images
echo "📥 Step 4: Pulling base images..."
podman pull docker.io/library/postgres:16-alpine
podman pull docker.io/library/redis:7-alpine
podman pull docker.io/library/mongo:7-jammy
podman pull docker.io/minio/minio:latest
podman pull docker.io/library/rabbitmq:3-management-alpine
echo -e "${GREEN}✅ Base images pulled${NC}"
echo ""

# Step 5: Build containers
echo "🔨 Step 5: Building application containers..."
echo "   This may take 5-10 minutes..."
$COMPOSE_CMD -f podman-compose.yml build
echo -e "${GREEN}✅ Build complete${NC}"
echo ""

# Step 6: Start services
echo "🚀 Step 6: Starting all services..."
$COMPOSE_CMD -f podman-compose.yml up -d
echo -e "${GREEN}✅ Services started${NC}"
echo ""

# Step 7: Wait for initialization
echo "⏳ Step 7: Waiting for services to initialize..."
for i in {1..60}; do
    echo -n "."
    sleep 1
    if [ $((i % 10)) -eq 0 ]; then
        echo -n " ${i}s"
    fi
done
echo ""
echo -e "${GREEN}✅ Wait complete${NC}"
echo ""

# Step 8: Check status
echo "📊 Step 8: Checking service status..."
echo ""
$COMPOSE_CMD -f podman-compose.yml ps
echo ""

# Step 9: Health checks
echo "🏥 Step 9: Running health checks..."
echo ""

check_health() {
    SERVICE=$1
    URL=$2
    MAX_ATTEMPTS=5

    echo -n "  ├─ $SERVICE: "

    for i in $(seq 1 $MAX_ATTEMPTS); do
        if curl -s -f "$URL" > /dev/null 2>&1; then
            echo -e "${GREEN}✅ Healthy${NC}"
            return 0
        fi
        sleep 2
    done

    echo -e "${YELLOW}⚠️  Not ready yet (may need more time)${NC}"
    return 1
}

check_health "API Gateway   " "http://localhost:8080/actuator/health"
check_health "Auth Service  " "http://localhost:8084/actuator/health"
check_health "User Service  " "http://localhost:8081/actuator/health"
check_health "Media Service " "http://localhost:8082/actuator/health"
check_health "Feed Service  " "http://localhost:8083/actuator/health"
check_health "Messaging Svc " "http://localhost:8087/actuator/health"
check_health "ML Model      " "http://localhost:5000/health"

echo ""
echo "======================================================================"
echo -e "  ${GREEN}✅ DEPLOYMENT COMPLETE${NC}"
echo "======================================================================"
echo ""
echo "🌐 Access Points:"
echo "   • API Gateway:        http://localhost:8080"
echo "   • API Gateway Health: http://localhost:8080/actuator/health"
echo "   • MinIO Console:      http://localhost:9001 (minioadmin/minioadmin)"
echo "   • RabbitMQ Console:   http://localhost:15672 (guest/guest)"
echo ""
echo "📋 Useful Commands:"
echo "   • View all logs:      $COMPOSE_CMD -f podman-compose.yml logs -f"
echo "   • View service logs:  $COMPOSE_CMD -f podman-compose.yml logs -f <service>"
echo "   • View status:        $COMPOSE_CMD -f podman-compose.yml ps"
echo "   • Stop all:           $COMPOSE_CMD -f podman-compose.yml down"
echo "   • Restart service:    $COMPOSE_CMD -f podman-compose.yml restart <service>"
echo ""
echo "🔍 Service-specific logs:"
echo "   • API Gateway:        $COMPOSE_CMD logs -f api-gateway"
echo "   • Auth Service:       $COMPOSE_CMD logs -f auth-service"
echo "   • User Service:       $COMPOSE_CMD logs -f user-service"
echo "   • Media Service:      $COMPOSE_CMD logs -f media-service"
echo "   • Feed Service:       $COMPOSE_CMD logs -f feed-service"
echo "   • Messaging Service:  $COMPOSE_CMD logs -f messaging-service"
echo ""
echo "📚 Documentation:"
echo "   • BUILD_AND_DEPLOY_NO_EUREKA.md"
echo "   • EUREKA_REMOVAL_COMPLETE.md"
echo ""
echo "======================================================================"
echo ""
echo -e "${GREEN}🎉 All services are running without Eureka!${NC}"
echo ""

