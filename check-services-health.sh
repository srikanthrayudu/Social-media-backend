#!/bin/bash

# Service Health Check Script
# Checks all services are running and healthy

echo "========================================"
echo "Service Health Check"
echo "========================================"
echo ""

# Color codes
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to check service health
check_service() {
    local name=$1
    local url=$2

    echo -n "Checking $name... "

    response=$(curl -s -o /dev/null -w "%{http_code}" "$url" 2>/dev/null)

    if [ "$response" == "200" ]; then
        echo -e "${GREEN}✓ OK${NC} (HTTP $response)"
        return 0
    else
        echo -e "${RED}✗ FAILED${NC} (HTTP $response)"
        return 1
    fi
}

# Track results
total=0
passed=0

# Check all services
services=(
    "API Gateway:http://localhost:8080/actuator/health"
    "Auth Service:http://localhost:8084/actuator/health"
    "User Service:http://localhost:8081/actuator/health"
    "Media Service:http://localhost:8082/actuator/health"
    "Feed Service:http://localhost:8083/actuator/health"
    "Comment Service:http://localhost:8085/actuator/health"
    "Social Graph Service:http://localhost:8086/actuator/health"
    "Messaging Service:http://localhost:8087/actuator/health"
    "ML Model Service:http://localhost:5000/health"
)

for service in "${services[@]}"; do
    IFS=':' read -r name url <<< "$service"
    total=$((total + 1))
    if check_service "$name" "$url"; then
        passed=$((passed + 1))
    fi
done

echo ""
echo "========================================"
echo "Summary: $passed/$total services healthy"
echo "========================================"

if [ $passed -eq $total ]; then
    echo -e "${GREEN}All services are running!${NC}"
    exit 0
else
    echo -e "${RED}Some services are down!${NC}"
    exit 1
fi

