#!/bin/bash

# Quick Docker Images Rebuild Script
# This script uses docker-compose for faster parallel builds

echo "=========================================="
echo "Quick Docker Images Rebuild"
echo "=========================================="
echo ""

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# Stop containers
echo -e "${BLUE}Step 1: Stopping containers...${NC}"
docker compose down -v
echo ""

# Remove old images
echo -e "${BLUE}Step 2: Removing old images...${NC}"
echo "Removing all containers..."
docker stop $(docker ps -aq) 2>/dev/null || true
docker rm $(docker ps -aq) 2>/dev/null || true
echo "Removing all images..."
docker rmi -f $(docker images -q) 2>/dev/null || true
echo -e "${GREEN}✓ All containers and images removed${NC}"
echo ""

# Show current state
echo -e "${BLUE}Current Docker state:${NC}"
docker images
docker ps -a
echo ""

# Build with docker compose (parallel builds)
echo -e "${BLUE}Step 3: Building images with docker compose...${NC}"
echo "This will build all images in parallel for faster completion"
echo ""
docker compose build --parallel

if [ $? -eq 0 ]; then
    echo ""
    echo -e "${GREEN}=========================================="
    echo "✓ All images built successfully!"
    echo "==========================================${NC}"
    echo ""
    echo "New images:"
    docker images | grep -E "(REPOSITORY|social-backend-|content-generator-testing)"
    echo ""
    echo "Start services with: docker-compose up -d"
else
    echo ""
    echo -e "${RED}=========================================="
    echo "✗ Build failed. Check logs above."
    echo "==========================================${NC}"
    exit 1
fi

