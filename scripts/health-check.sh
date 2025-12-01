#!/bin/bash

# ============================================
# System Health Check Script
# Checks all microservices and infrastructure
# ============================================

set -e

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo "=========================================="
echo "Social Media Backend - Health Check"
echo "=========================================="
echo ""

# Function to check HTTP endpoint
check_http() {
    local name=$1
    local url=$2
    local expected=$3

    if curl -s -f -m 5 "$url" > /dev/null 2>&1; then
        echo -e "${GREEN}✓${NC} $name - OK"
        return 0
    else
        echo -e "${RED}✗${NC} $name - FAILED"
        return 1
    fi
}

# Function to check Docker container
check_container() {
    local name=$1

    if docker ps --format '{{.Names}}' | grep -q "^${name}$"; then
        local status=$(docker inspect -f '{{.State.Health.Status}}' "$name" 2>/dev/null || echo "unknown")
        if [ "$status" = "healthy" ] || [ "$status" = "unknown" ]; then
            echo -e "${GREEN}✓${NC} Container: $name - Running"
            return 0
        else
            echo -e "${YELLOW}⚠${NC} Container: $name - Unhealthy"
            return 1
        fi
    else
        echo -e "${RED}✗${NC} Container: $name - Not Running"
        return 1
    fi
}

echo "1. Checking Docker Containers..."
echo "-------------------------------------------"
check_container "eureka-server" || true
check_container "api-gateway" || true
check_container "auth-service" || true
check_container "user-service" || true
check_container "media-service" || true
check_container "feed-service" || true
check_container "messaging-service" || true
check_container "ml-model" || true
echo ""

echo "2. Checking Infrastructure..."
echo "-------------------------------------------"
check_container "postgres-auth" || true
check_container "postgres-user" || true
check_container "postgres-media" || true
check_container "postgres-feed" || true
check_container "postgres-messaging" || true
check_container "redis" || true
check_container "rabbitmq" || true
check_container "minio" || true
echo ""

echo "3. Checking Service Health Endpoints..."
echo "-------------------------------------------"
check_http "Eureka Server" "http://localhost:8761/actuator/health" || true
check_http "API Gateway" "http://localhost:8080/actuator/health" || true
check_http "Auth Service" "http://localhost:8084/actuator/health" || true
check_http "User Service" "http://localhost:8081/actuator/health" || true
check_http "Media Service" "http://localhost:8082/actuator/health" || true
check_http "Feed Service" "http://localhost:8083/actuator/health" || true
check_http "Messaging Service" "http://localhost:8087/actuator/health" || true
check_http "ML Model" "http://localhost:5000/health" || true
echo ""

echo "4. Checking Infrastructure Endpoints..."
echo "-------------------------------------------"
check_http "Redis" "http://localhost:6379" || echo -e "${YELLOW}⚠${NC} Redis - No HTTP endpoint (expected)"
check_http "RabbitMQ Management" "http://localhost:15672" || true
check_http "MinIO Health" "http://localhost:9000/minio/health/live" || true
echo ""

echo "5. Checking Service Registration..."
echo "-------------------------------------------"
if curl -s http://localhost:8761/eureka/apps | grep -q "application"; then
    echo -e "${GREEN}✓${NC} Services registered with Eureka"
    REGISTERED=$(curl -s http://localhost:8761/eureka/apps | grep -o "<name>.*</name>" | sed 's/<[^>]*>//g' | sort -u)
    echo "$REGISTERED" | while read -r service; do
        if [ -n "$service" ]; then
            echo "  - $service"
        fi
    done
else
    echo -e "${YELLOW}⚠${NC} No services registered or Eureka not accessible"
fi
echo ""

echo "6. Testing Authentication Flow..."
echo "-------------------------------------------"
# Try to login with demo user
LOGIN_RESPONSE=$(curl -s -X POST http://localhost:8080/auth/login \
    -H "Content-Type: application/json" \
    -d '{"username":"demo_user","password":"demo123"}' 2>/dev/null || echo "")

if echo "$LOGIN_RESPONSE" | grep -q "token"; then
    echo -e "${GREEN}✓${NC} Authentication working (demo_user login successful)"
    TOKEN=$(echo "$LOGIN_RESPONSE" | grep -o '"token":"[^"]*"' | cut -d'"' -f4)
    echo "  JWT Token: ${TOKEN:0:50}..."
else
    echo -e "${YELLOW}⚠${NC} Demo user not found or auth service not ready"
    echo "  Run: ./scripts/startup-with-demo.sh to create demo user"
fi
echo ""

echo "7. System Resource Usage..."
echo "-------------------------------------------"
echo "Docker containers memory usage:"
docker stats --no-stream --format "table {{.Name}}\t{{.CPUPerc}}\t{{.MemUsage}}" | head -15
echo ""

echo "=========================================="
echo "Health Check Complete"
echo "=========================================="
echo ""
echo "Quick Actions:"
echo "  - Start services: docker-compose up -d"
echo "  - View logs: docker-compose logs -f"
echo "  - Restart service: docker-compose restart <service-name>"
echo "  - Create demo user: ./scripts/startup-with-demo.sh"
echo ""
echo "Documentation: docs/active/"
echo ""

