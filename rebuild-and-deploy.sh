#!/bin/bash
# Build and Deploy All Services Script
# Created: November 28, 2025

set -e

echo "╔══════════════════════════════════════════════════════════╗"
echo "║                                                          ║"
echo "║   🚀 REBUILDING ALL SERVICES - DOCKER DEPLOYMENT        ║"
echo "║                                                          ║"
echo "╚══════════════════════════════════════════════════════════╝"
echo ""

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}📋 Services to build:${NC}"
echo "  1. eureka-server (Service Discovery)"
echo "  2. api-gateway (API Gateway)"
echo "  3. auth-service (Authentication)"
echo "  4. user-service (User Management)"
echo "  5. media-service (Media Content)"
echo "  6. feed-service (Feed Generation)"
echo "  7. messaging-service (Messaging)"
echo "  8. ml-model (ML Recommendations)"
echo ""

# Step 1: Clean up
echo -e "${YELLOW}🧹 Step 1: Cleaning up old containers and images...${NC}"
docker compose down -v 2>/dev/null || true
echo -e "${GREEN}✓ Cleanup complete${NC}"
echo ""

# Step 2: Clean Maven artifacts
echo -e "${YELLOW}🧹 Step 2: Cleaning Maven build artifacts...${NC}"
find . -type d -name "target" -exec rm -rf {} + 2>/dev/null || true
echo -e "${GREEN}✓ Maven artifacts cleaned${NC}"
echo ""

# Step 3: Build all services
echo -e "${YELLOW}🔨 Step 3: Building all Docker images (this will take several minutes)...${NC}"
echo -e "${BLUE}Starting build at: $(date)${NC}"
echo ""

docker compose build --no-cache

if [ $? -eq 0 ]; then
    echo ""
    echo -e "${GREEN}✓ All services built successfully!${NC}"
else
    echo ""
    echo -e "${RED}✗ Build failed!${NC}"
    exit 1
fi

echo ""
echo -e "${BLUE}Build completed at: $(date)${NC}"
echo ""

# Step 4: Start infrastructure services
echo -e "${YELLOW}🔧 Step 4: Starting infrastructure services...${NC}"
docker compose up -d postgres-auth postgres-user postgres-media mongodb redis minio rabbitmq

echo -e "${BLUE}Waiting for databases to be ready (30 seconds)...${NC}"
sleep 30
echo -e "${GREEN}✓ Infrastructure services started${NC}"
echo ""

# Step 5: Start Eureka Server
echo -e "${YELLOW}🔧 Step 5: Starting Eureka Server...${NC}"
docker compose up -d eureka-server

echo -e "${BLUE}Waiting for Eureka Server (20 seconds)...${NC}"
sleep 20
echo -e "${GREEN}✓ Eureka Server started${NC}"
echo ""

# Step 6: Start application services
echo -e "${YELLOW}🔧 Step 6: Starting application services...${NC}"
docker compose up -d auth-service user-service media-service feed-service messaging-service ml-model

echo -e "${BLUE}Waiting for application services (30 seconds)...${NC}"
sleep 30
echo -e "${GREEN}✓ Application services started${NC}"
echo ""

# Step 7: Start API Gateway
echo -e "${YELLOW}🔧 Step 7: Starting API Gateway...${NC}"
docker compose up -d api-gateway

echo -e "${BLUE}Waiting for API Gateway (15 seconds)...${NC}"
sleep 15
echo -e "${GREEN}✓ API Gateway started${NC}"
echo ""

# Step 8: Check service health
echo -e "${YELLOW}🏥 Step 8: Checking service health...${NC}"
echo ""

check_health() {
    local service=$1
    local port=$2
    local url="http://localhost:${port}/actuator/health"

    echo -n "  Checking ${service}... "

    response=$(curl -s -o /dev/null -w "%{http_code}" $url 2>/dev/null || echo "000")

    if [ "$response" == "200" ]; then
        echo -e "${GREEN}✓ Healthy${NC}"
        return 0
    else
        echo -e "${RED}✗ Not responding (HTTP $response)${NC}"
        return 1
    fi
}

# Check each service
check_health "Eureka Server   " "8761"
check_health "API Gateway     " "8080"
check_health "Auth Service    " "8084"
check_health "User Service    " "8081"
check_health "Media Service   " "8082"
check_health "Feed Service    " "8083"
check_health "Messaging Service" "8087"

echo ""

# Step 9: Show running containers
echo -e "${YELLOW}📦 Step 9: Running containers:${NC}"
docker compose ps
echo ""

# Final Summary
echo "╔══════════════════════════════════════════════════════════╗"
echo "║                                                          ║"
echo "║   ✅ DEPLOYMENT COMPLETE!                                ║"
echo "║                                                          ║"
echo "╚══════════════════════════════════════════════════════════╝"
echo ""
echo -e "${BLUE}📍 Service Endpoints:${NC}"
echo "  • API Gateway:        http://localhost:8080"
echo "  • Eureka Dashboard:   http://localhost:8761"
echo "  • Auth Service:       http://localhost:8084"
echo "  • User Service:       http://localhost:8081"
echo "  • Media Service:      http://localhost:8082"
echo "  • Feed Service:       http://localhost:8083"
echo "  • Messaging Service:  http://localhost:8087"
echo ""
echo -e "${BLUE}🧪 To test the system:${NC}"
echo "  ./test-webhook-migration.sh"
echo ""
echo -e "${BLUE}📊 To view logs:${NC}"
echo "  docker compose logs -f [service-name]"
echo ""
echo -e "${BLUE}🛑 To stop all services:${NC}"
echo "  docker compose down"
echo ""
echo -e "${GREEN}Deployment completed at: $(date)${NC}"

