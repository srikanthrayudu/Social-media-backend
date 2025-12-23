#!/bin/bash

# Rebuild and restart services with curl health checks

set -e

cd "$(dirname "$0")"

echo "=============================================="
echo "Standardizing ALL Services to Use CURL"
echo "=============================================="
echo ""

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

echo -e "${YELLOW}Step 1: Stopping and removing affected containers...${NC}"
podman rm -f comment-service social-graph-service messaging-service 2>/dev/null || true

echo ""
echo -e "${YELLOW}Step 2: Rebuilding containers with curl...${NC}"
echo "This will rebuild: comment-service, social-graph-service, messaging-service"
echo ""

podman-compose -f podman-compose.yml build comment-service social-graph-service messaging-service

echo ""
echo -e "${YELLOW}Step 3: Starting rebuilt containers...${NC}"
podman-compose -f podman-compose.yml up -d comment-service social-graph-service messaging-service

echo ""
echo -e "${YELLOW}Step 4: Waiting 60 seconds for services to start and become healthy...${NC}"
sleep 60

echo ""
echo -e "${GREEN}Step 5: Checking health status...${NC}"
echo ""

for service in comment-service social-graph-service messaging-service; do
    echo -n "Testing $service with curl: "
    if podman exec "$service" curl -f http://localhost:$(podman port "$service" | grep -oP ':\d+$' | tr -d ':' || echo "8085")/actuator/health >/dev/null 2>&1; then
        echo -e "${GREEN}✓ OK${NC}"
    else
        echo -e "${RED}✗ FAILED${NC}"
    fi

    echo -n "Health status: "
    status=$(podman inspect --format='{{.State.Health.Status}}' "$service" 2>/dev/null || echo "no healthcheck")

    if [ "$status" = "healthy" ]; then
        echo -e "${GREEN}✓ healthy${NC}"
    elif [ "$status" = "starting" ]; then
        echo -e "${YELLOW}⋯ starting${NC}"
    else
        echo -e "${RED}✗ $status${NC}"
    fi
    echo ""
done

echo -e "${GREEN}=============================================="
echo "Standardization Complete!"
echo "==============================================${NC}"
echo ""
echo "All services now use CURL for health checks."
echo ""
echo "Verify manually:"
echo "  podman exec comment-service curl -f http://localhost:8085/actuator/health"
echo "  podman exec social-graph-service curl -f http://localhost:8086/actuator/health"
echo "  podman exec messaging-service curl -f http://localhost:8087/actuator/health"

