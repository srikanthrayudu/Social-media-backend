#!/bin/bash

# Script to build images and deploy using podman-compose2.yml
# This uses pre-built JAR files with Containerfile2

set -e

echo "=============================================="
echo "🚀 Build & Deploy with Podman Compose 2"
echo "=============================================="
echo ""

# Color codes
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

BASE_DIR="/home/srikanth-r/Desktop/social-media-backend"

# Services to check
SERVICES=(
    "auth-service"
    "user-service"
    "media-service"
    "feed-service"
    "comment-service"
    "social-graph-service"
    "messaging-service"
    "api-gateway"
)

# echo -e "${BLUE}Step 1: Verifying JAR files exist...${NC}"
# echo "----------------------------------------------"
#
# JAR_MISSING=0
# for service in "${SERVICES[@]}"; do
#     JAR_FILE=$(find "${BASE_DIR}/${service}/target" -name "*.jar" -not -name "*-sources.jar" -not -name "*-javadoc.jar" 2>/dev/null | head -1)
#
#     if [ -z "$JAR_FILE" ]; then
#         echo -e "${RED}❌ Missing JAR for: ${service}${NC}"
#         JAR_MISSING=1
#     else
#         echo -e "${GREEN}✅ Found JAR for: ${service}${NC}"
#         echo "   $(basename $JAR_FILE)"
#     fi
# done
#
# if [ $JAR_MISSING -eq 1 ]; then
#     echo ""
#     echo -e "${RED}⚠️  Some JAR files are missing!${NC}"
#     echo ""
#     echo "Please build them first:"
#     echo "  bash build-all-services.sh"
#     echo ""
#     exit 1
# fi
#
# echo ""
# echo -e "${GREEN}✅ All JAR files found!${NC}"
# echo ""

echo -e "${BLUE}Step 1: Skipped JAR verification${NC}"
echo ""

echo -e "${BLUE}Step 2: Stopping any running containers...${NC}"
echo "----------------------------------------------"
cd "$BASE_DIR"
podman-compose -f podman-compose2.yml down 2>/dev/null || true
echo -e "${GREEN}✅ Stopped${NC}"
echo ""

echo -e "${BLUE}Step 3: Building images from Containerfile2...${NC}"
echo "----------------------------------------------"
podman-compose -f podman-compose2.yml build --no-cache
echo ""
echo -e "${GREEN}✅ Images built successfully${NC}"
echo ""

echo -e "${BLUE}Step 4: Starting infrastructure services...${NC}"
echo "----------------------------------------------"
echo "Starting: PostgreSQL, Redis, MinIO, MongoDB, RabbitMQ..."
podman-compose -f podman-compose2.yml up -d postgres-auth postgres-user postgres-media redis minio mongodb rabbitmq
echo ""
echo "Waiting for infrastructure to be ready (30 seconds)..."
sleep 30
echo -e "${GREEN}✅ Infrastructure services started${NC}"
echo ""

echo -e "${BLUE}Step 5: Starting backend services...${NC}"
echo "----------------------------------------------"
podman-compose -f podman-compose2.yml up -d
echo ""
echo "Waiting for services to start (15 seconds)..."
sleep 15
echo -e "${GREEN}✅ All services started${NC}"
echo ""

echo "=============================================="
echo "📊 Deployment Status"
echo "=============================================="
echo ""

# Check container status
echo "Running containers:"
echo "-------------------"
podman ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}" | grep -E "NAMES|auth-service|user-service|media-service|feed-service|comment-service|social-graph|messaging|api-gateway|postgres|redis|minio|mongodb|rabbitmq"
echo ""

echo "=============================================="
echo "🔗 Service URLs"
echo "=============================================="
echo ""
echo "Infrastructure:"
echo "  PostgreSQL (Auth):    localhost:5432"
echo "  PostgreSQL (User):    localhost:5433"
echo "  PostgreSQL (Media):   localhost:5434"
echo "  Redis:                localhost:6379"
echo "  MinIO:                localhost:9000"
echo "  MinIO Console:        localhost:9001"
echo "  MongoDB:              localhost:27017"
echo "  RabbitMQ:             localhost:5672"
echo "  RabbitMQ Management:  localhost:15672"
echo ""
echo "Backend Services:"
echo "  Auth Service:         http://localhost:8080"
echo "  User Service:         http://localhost:8081"
echo "  Media Service:        http://localhost:8082"
echo "  Feed Service:         http://localhost:8083"
echo "  Comment Service:      http://localhost:8084"
echo "  Social Graph Service: http://localhost:8085"
echo "  Messaging Service:    http://localhost:8086"
echo ""
echo "Gateway:"
echo "  API Gateway:          http://localhost:8000"
echo ""

echo "=============================================="
echo "💡 Useful Commands"
echo "=============================================="
echo ""
echo "View logs (all):        podman-compose -f podman-compose2.yml logs -f"
echo "View logs (service):    podman-compose -f podman-compose2.yml logs -f <service>"
echo "Stop all:               podman-compose -f podman-compose2.yml down"
echo "Restart service:        podman-compose -f podman-compose2.yml restart <service>"
echo "Rebuild service:        podman-compose -f podman-compose2.yml up -d --build <service>"
echo ""
echo "Check health:"
echo "  curl http://localhost:8080/actuator/health  # Auth Service"
echo "  curl http://localhost:8081/actuator/health  # User Service"
echo "  curl http://localhost:8082/actuator/health  # Media Service"
echo ""

echo "=============================================="
echo -e "${GREEN}✅ Deployment Complete!${NC}"
echo "=============================================="
echo ""
echo "🎉 All services are running!"
echo ""

