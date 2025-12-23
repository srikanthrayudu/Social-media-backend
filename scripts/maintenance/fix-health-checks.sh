#!/bin/bash

# Fix Health Checks for All Services
# This script recreates containers with the correct health check configuration

set -e

cd "$(dirname "$0")"

echo "=============================================="
echo "Fixing Health Checks for All Services"
echo "=============================================="
echo ""

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

echo -e "${YELLOW}Stopping and removing containers with incorrect health checks...${NC}"
podman rm -f comment-service social-graph-service messaging-service 2>/dev/null || true

echo ""
echo -e "${YELLOW}Recreating containers with correct health checks...${NC}"
podman-compose -f podman-compose2.yml up -d comment-service social-graph-service messaging-service

echo ""
echo -e "${YELLOW}Waiting 60 seconds for services to become healthy...${NC}"
sleep 60

echo ""
echo -e "${GREEN}Checking health status...${NC}"

for service in comment-service social-graph-service messaging-service; do
    echo -n "Checking $service: "
    status=$(podman inspect --format='{{.State.Health.Status}}' "$service" 2>/dev/null || echo "no healthcheck")

    if [ "$status" = "healthy" ]; then
        echo -e "${GREEN}✓ healthy${NC}"
    elif [ "$status" = "starting" ]; then
        echo -e "${YELLOW}⋯ starting${NC}"
    else
        echo -e "${RED}✗ $status${NC}"
    fi
done

echo ""
echo -e "${GREEN}Health check fix complete!${NC}"
echo ""
echo "To verify manually:"
echo "  podman exec comment-service wget --spider http://localhost:8085/actuator/health"
echo "  podman exec social-graph-service wget --spider http://localhost:8086/actuator/health"
echo "  podman exec messaging-service wget --spider http://localhost:8087/actuator/health"

