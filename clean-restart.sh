#!/bin/bash

# Simple Clean Restart Script
# Clears volumes and restarts all services

set -e

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m'

cd /home/srikanth-r/Desktop/social-media-backend

# Detect podman compose command
if command -v podman-compose > /dev/null 2>&1; then
    COMPOSE_CMD="podman-compose"
elif podman compose version > /dev/null 2>&1; then
    COMPOSE_CMD="podman compose"
else
    echo -e "${RED}❌ Podman Compose not found${NC}"
    exit 1
fi

echo -e "${YELLOW}Step 1: Stopping all containers...${NC}"
$COMPOSE_CMD down -v
echo -e "${GREEN}✅ Containers stopped and volumes removed${NC}"
echo ""

echo -e "${YELLOW}Step 2: Removing unused volumes...${NC}"
podman volume prune -f
echo -e "${GREEN}✅ Volumes cleaned${NC}"
echo ""

echo -e "${YELLOW}Step 3: Starting infrastructure services...${NC}"
$COMPOSE_CMD up -d postgres-auth postgres-user postgres-media mongodb redis rabbitmq minio
echo "Waiting 30 seconds for databases..."
sleep 30
podman ps
echo ""

echo -e "${YELLOW}Step 4: Starting Eureka Server...${NC}"
$COMPOSE_CMD up -d eureka-server
echo "Waiting 40 seconds..."
sleep 40
echo ""

echo -e "${YELLOW}Step 5: Starting microservices...${NC}"
$COMPOSE_CMD up -d api-gateway auth-service user-service media-service feed-service messaging-service ml-model
echo "Waiting 60 seconds for services to register..."
sleep 60
echo ""

echo -e "${GREEN}✅ Deployment Complete!${NC}"
echo ""
echo "Check status:"
echo "  podman ps"
echo "  curl http://localhost:8761"
echo "  curl http://localhost:8080/actuator/health"
echo ""
podman ps

