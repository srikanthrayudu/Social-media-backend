#!/bin/bash

# Rebuild and restart services with fixes
# This script rebuilds auth-service and feed-service with the DNS and database fixes

set -e

echo "=========================================="
echo "Rebuilding Fixed Services"
echo "=========================================="
echo ""

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Navigate to project root
cd "$(dirname "$0")"

echo -e "${YELLOW}Step 1: Building JARs for fixed services...${NC}"
echo ""

# Build auth-service
echo "Building auth-service..."
cd auth-service
./mvnw clean package -DskipTests
if [ $? -ne 0 ]; then
    echo -e "${RED}Failed to build auth-service${NC}"
    exit 1
fi
cd ..

# Build feed-service
echo "Building feed-service..."
cd feed-service
./mvnw clean package -DskipTests
if [ $? -ne 0 ]; then
    echo -e "${RED}Failed to build feed-service${NC}"
    exit 1
fi
cd ..

echo -e "${GREEN}✓ JARs built successfully${NC}"
echo ""

echo -e "${YELLOW}Step 2: Stopping and removing old containers...${NC}"
podman stop auth-service feed-service 2>/dev/null || true
podman rm auth-service feed-service 2>/dev/null || true
echo -e "${GREEN}✓ Old containers removed${NC}"
echo ""

echo -e "${YELLOW}Step 3: Rebuilding container images...${NC}"

# Rebuild auth-service image
echo "Rebuilding auth-service image..."
cd auth-service
podman build -f Containerfile2 -t social-media-backend_auth-service:latest .
if [ $? -ne 0 ]; then
    echo -e "${RED}Failed to build auth-service image${NC}"
    exit 1
fi
cd ..

# Rebuild feed-service image
echo "Rebuilding feed-service image..."
cd feed-service
podman build -f Containerfile2 -t social-media-backend_feed-service:latest .
if [ $? -ne 0 ]; then
    echo -e "${RED}Failed to build feed-service image${NC}"
    exit 1
fi
cd ..

echo -e "${GREEN}✓ Container images rebuilt${NC}"
echo ""

echo -e "${YELLOW}Step 4: Starting services with podman-compose...${NC}"
podman-compose -f podman-compose2.yml up -d auth-service feed-service

echo ""
echo -e "${GREEN}✓ Services restarted${NC}"
echo ""

echo -e "${YELLOW}Step 5: Waiting for services to be healthy...${NC}"
echo "Waiting 30 seconds for services to start..."
sleep 30

echo ""
echo -e "${GREEN}=========================================="
echo "Services Rebuilt and Restarted!"
echo "==========================================${NC}"
echo ""
echo "Check the logs:"
echo "  podman logs -f auth-service"
echo "  podman logs -f feed-service"
echo ""
echo "Check service health:"
echo "  curl http://localhost:8084/actuator/health"
echo "  curl http://localhost:8083/actuator/health"
echo ""

