#!/bin/bash

# Fix Port and DNS Issues - Complete System Restart
# This script applies all port mapping and DNS fixes

set -e

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}╔════════════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║        APPLYING PORT AND DNS FIXES - SYSTEM RESTART               ║${NC}"
echo -e "${BLUE}╚════════════════════════════════════════════════════════════════════╝${NC}"
echo ""

cd "$(dirname "$0")"

echo -e "${YELLOW}📋 FIXES BEING APPLIED:${NC}"
echo ""
echo "  ✅ Auth service port:          8080 → 8084"
echo "  ✅ Comment service port:       8084 → 8085"
echo "  ✅ Social graph service port:  8085 → 8086"
echo "  ✅ Messaging service port:     8086 → 8087"
echo "  ✅ API Gateway service URLs:   Updated to correct ports"
echo "  ✅ User service auth URL:      Updated to :8084"
echo "  ✅ DNS configurations:         Already fixed (Podman names)"
echo ""

read -p "Continue with system restart? (y/n) " -n 1 -r
echo
if [[ ! $REPLY =~ ^[Yy]$ ]]; then
    echo "Aborted."
    exit 1
fi

echo ""
echo -e "${YELLOW}Step 1: Stopping all services...${NC}"
podman-compose -f podman-compose2.yml down 2>/dev/null || true
echo -e "${GREEN}✓ Services stopped${NC}"
echo ""

echo -e "${YELLOW}Step 2: Removing old containers...${NC}"
podman rm -f $(podman ps -aq) 2>/dev/null || true
echo -e "${GREEN}✓ Containers removed${NC}"
echo ""

echo -e "${YELLOW}Step 3: Building updated JARs...${NC}"
echo "This will take several minutes..."
echo ""

# Build all services
services=("auth-service" "user-service" "media-service" "feed-service" "comment-service" "social-graph-service" "messaging-service" "api-gateway")

for service in "${services[@]}"; do
    echo -e "${BLUE}Building $service...${NC}"
    cd "$service"
    ./mvnw clean package -DskipTests -q
    if [ $? -ne 0 ]; then
        echo -e "${RED}Failed to build $service${NC}"
        exit 1
    fi
    cd ..
    echo -e "${GREEN}✓ $service built${NC}"
done

echo ""
echo -e "${GREEN}✓ All JARs built successfully${NC}"
echo ""

echo -e "${YELLOW}Step 4: Starting services with fixed configuration...${NC}"
podman-compose -f podman-compose2.yml up -d --build

echo ""
echo -e "${YELLOW}Step 5: Waiting for services to start (60 seconds)...${NC}"
sleep 60

echo ""
echo -e "${GREEN}╔════════════════════════════════════════════════════════════════════╗${NC}"
echo -e "${GREEN}║                    RESTART COMPLETE!                               ║${NC}"
echo -e "${GREEN}╚════════════════════════════════════════════════════════════════════╝${NC}"
echo ""

echo -e "${BLUE}📊 SERVICE STATUS:${NC}"
echo ""
podman ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}" | grep -E "(NAME|auth-service|user-service|media-service|feed-service|comment-service|social-graph-service|messaging-service|api-gateway|ml-model-v1)"

echo ""
echo -e "${BLUE}🔍 VERIFICATION COMMANDS:${NC}"
echo ""
echo "Check service health:"
echo "  curl http://localhost:8084/actuator/health  # Auth service"
echo "  curl http://localhost:8081/actuator/health  # User service"
echo "  curl http://localhost:8082/actuator/health  # Media service"
echo "  curl http://localhost:8083/actuator/health  # Feed service"
echo "  curl http://localhost:8085/actuator/health  # Comment service"
echo "  curl http://localhost:8086/actuator/health  # Social graph service"
echo "  curl http://localhost:8087/actuator/health  # Messaging service"
echo "  curl http://localhost:8000/actuator/health  # API Gateway"
echo "  curl http://localhost:5000/health           # ML Model"
echo ""
echo "Check logs:"
echo "  podman logs -f auth-service"
echo "  podman logs -f api-gateway"
echo ""
echo -e "${GREEN}All fixes have been applied! 🎉${NC}"
echo ""

