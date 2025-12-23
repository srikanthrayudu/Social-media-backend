#!/bin/bash

# Clean Start Script - Start all services fresh
# This script starts everything from scratch with all fixes applied

set -e

cd /home/srikanth-r/Desktop/social-media-backend

echo "╔════════════════════════════════════════════════════════════════════╗"
echo "║          STARTING ALL SERVICES - CLEAN START                      ║"
echo "╚════════════════════════════════════════════════════════════════════╝"
echo ""

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}Starting with podman-compose2.yml...${NC}"
echo ""

# Start all services using podman-compose
podman-compose -f podman-compose2.yml up -d

echo ""
echo -e "${YELLOW}Waiting 90 seconds for services to initialize...${NC}"
sleep 90

echo ""
echo -e "${BLUE}=== Container Status ===${NC}"
podman ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"

echo ""
echo -e "${BLUE}=== Health Checks ===${NC}"

check_health() {
    local name=$1
    local port=$2
    local response=$(curl -s -w "%{http_code}" -o /dev/null http://localhost:$port/actuator/health 2>/dev/null || echo "000")
    if [ "$response" = "200" ]; then
        echo -e "${GREEN}✓ $name (port $port): UP${NC}"
    else
        echo -e "${YELLOW}⏳ $name (port $port): Starting... (HTTP $response)${NC}"
    fi
}

check_health "Auth Service" "8084"
check_health "User Service" "8081"
check_health "Media Service" "8082"
check_health "Feed Service" "8083"
check_health "Comment Service" "8085"
check_health "Social Graph Service" "8086"
check_health "Messaging Service" "8087"
check_health "API Gateway" "8000"

# Check ML Model separately (different health endpoint)
ml_response=$(curl -s -w "%{http_code}" -o /dev/null http://localhost:5000/health 2>/dev/null || echo "000")
if [ "$ml_response" = "200" ]; then
    echo -e "${GREEN}✓ ML Model (port 5000): UP${NC}"
else
    echo -e "${YELLOW}⏳ ML Model (port 5000): Starting... (HTTP $ml_response)${NC}"
fi

echo ""
echo -e "${GREEN}╔════════════════════════════════════════════════════════════════════╗${NC}"
echo -e "${GREEN}║                  SERVICES STARTED!                                 ║${NC}"
echo -e "${GREEN}╚════════════════════════════════════════════════════════════════════╝${NC}"
echo ""
echo "If any services show 'Starting...', wait another minute and check again:"
echo "  podman ps"
echo ""
echo "To check logs:"
echo "  podman logs -f auth-service"
echo "  podman logs -f api-gateway"
echo ""
echo "To check health again:"
echo "  curl http://localhost:8084/actuator/health"
echo ""

