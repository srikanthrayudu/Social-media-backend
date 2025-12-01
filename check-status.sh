#!/bin/bash

# Quick Status Check Script
# Shows current status of all services

echo "============================================"
echo "Social Media Backend - Status Check"
echo "============================================"
echo ""

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo "Running Containers:"
echo "-------------------"
docker ps --format "table {{.Names}}\t{{.Status}}" | grep -E "NAME|postgres|redis|mongo|minio|rabbit|eureka|gateway|auth|user|media|feed|messaging|ml-model"
echo ""

echo "Service Health:"
echo "---------------"

# Check each service
services=(
    "eureka-server:8761:Eureka"
    "api-gateway:8080/actuator/health:API Gateway"
    "auth-service:8084/actuator/health:Auth Service"
    "user-service:8081/actuator/health:User Service"
    "media-service:8082/actuator/health:Media Service"
    "feed-service:8083/actuator/health:Feed Service"
    "messaging-service:8087/actuator/health:Messaging Service"
    "ml-model:5000/health:ML Model"
)

for service in "${services[@]}"; do
    IFS=: read -r name endpoint display <<< "$service"
    status=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:$endpoint 2>/dev/null || echo "DOWN")
    if [ "$status" = "200" ]; then
        echo -e "${GREEN}✅ $display: UP${NC}"
    else
        echo -e "${RED}❌ $display: DOWN${NC}"
    fi
done

echo ""
echo "Docker Volumes:"
echo "---------------"
docker volume ls | grep social-media

echo ""
echo "Recent Logs:"
echo "------------"
echo "To view logs: docker logs -f <service-name>"
echo "To view all: docker-compose logs -f"

