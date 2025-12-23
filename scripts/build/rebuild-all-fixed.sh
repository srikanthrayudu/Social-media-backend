#!/bin/bash

# Rebuild all JARs and container images with correct Containerfiles

set -e

cd /home/srikanth-r/Desktop/social-media-backend

echo "╔════════════════════════════════════════════════════════════════════╗"
echo "║         REBUILDING ALL SERVICES WITH FIXED CONTAINERFILES         ║"
echo "╚════════════════════════════════════════════════════════════════════╝"
echo ""

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m'

# Stop and remove all existing containers
echo -e "${YELLOW}Cleaning up existing containers...${NC}"
podman stop $(podman ps -aq) 2>/dev/null || true
podman rm -f $(podman ps -aq) 2>/dev/null || true
echo -e "${GREEN}✓ Containers cleaned${NC}"
echo ""

# List of services to build
services=("auth-service" "user-service" "media-service" "feed-service" "comment-service" "social-graph-service" "messaging-service" "api-gateway")

echo -e "${YELLOW}Step 1: Building JAR files...${NC}"
for service in "${services[@]}"; do
    echo "Building $service JAR..."
    cd "$service"
    ./mvnw clean package -DskipTests -q 2>&1 | tail -5
    if [ -f "target/${service}-0.0.1-SNAPSHOT.jar" ]; then
        echo -e "${GREEN}✓ $service JAR built${NC}"
    else
        echo -e "${RED}✗ $service JAR build failed!${NC}"
        exit 1
    fi
    cd ..
done
echo ""

echo -e "${YELLOW}Step 2: Building container images...${NC}"
for service in "${services[@]}"; do
    echo "Building $service image..."
    cd "$service"
    podman build -f Containerfile2 -t social-media-backend_${service}:latest . 2>&1 | tail -3
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✓ $service image built${NC}"
    else
        echo -e "${RED}✗ $service image build failed!${NC}"
        exit 1
    fi
    cd ..
done
echo ""

echo -e "${GREEN}✓ All services rebuilt successfully!${NC}"
echo ""
echo "Now starting services with podman-compose..."
echo ""

# Start all services
podman-compose -f podman-compose2.yml up -d

echo ""
echo "Waiting 60 seconds for services to start..."
sleep 60

echo ""
echo "=== Container Status ==="
podman ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"

echo ""
echo -e "${GREEN}╔════════════════════════════════════════════════════════════════════╗${NC}"
echo -e "${GREEN}║                   REBUILD COMPLETE!                                ║${NC}"
echo -e "${GREEN}╚════════════════════════════════════════════════════════════════════╝${NC}"
echo ""
echo "Check service health:"
echo "  ./check-status.sh"
echo ""
echo "View logs:"
echo "  podman logs -f auth-service"
echo ""

