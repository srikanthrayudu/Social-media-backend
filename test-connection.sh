#!/bin/bash

# WSL2 Docker Networking Test Script
# Run this script from inside WSL to verify that services are accessible

echo "=========================================="
echo "WSL2 Docker Networking Connection Test"
echo "=========================================="
echo ""

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Test function
test_endpoint() {
    local name=$1
    local url=$2

    echo -n "Testing $name... "

    if curl -s -f -o /dev/null -w "%{http_code}" "$url" > /dev/null 2>&1; then
        echo -e "${GREEN}✓ OK${NC}"
        return 0
    else
        response_code=$(curl -s -o /dev/null -w "%{http_code}" "$url" 2>/dev/null)
        if [ "$response_code" = "000" ]; then
            echo -e "${RED}✗ FAILED (Cannot connect)${NC}"
        else
            echo -e "${YELLOW}⚠ Response code: $response_code${NC}"
        fi
        return 1
    fi
}

# Check if Docker is running
echo "1. Checking Docker status..."
if ! docker ps > /dev/null 2>&1; then
    echo -e "${RED}✗ Docker is not running or not accessible${NC}"
    echo "Please start Docker and try again."
    exit 1
fi
echo -e "${GREEN}✓ Docker is running${NC}"
echo ""

# Check running containers
echo "2. Checking running containers..."
running_containers=$(docker ps --format "{{.Names}}" | wc -l)
if [ "$running_containers" -eq 0 ]; then
    echo -e "${RED}✗ No containers are running${NC}"
    echo "Start your services with: docker-compose up -d"
    exit 1
fi
echo -e "${GREEN}✓ Found $running_containers running containers${NC}"
docker ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}" | head -10
echo ""

# Test WSL localhost access
echo "3. Testing endpoints from WSL (localhost)..."
echo "-------------------------------------------"

test_endpoint "Eureka Server" "http://localhost:8761"
test_endpoint "API Gateway Health" "http://localhost:8080/actuator/health"
test_endpoint "Auth Service" "http://localhost:8084/actuator/health"
test_endpoint "User Service" "http://localhost:8081/actuator/health"
test_endpoint "Media Service" "http://localhost:8082/actuator/health"
test_endpoint "Feed Service" "http://localhost:8083/actuator/health"
test_endpoint "MinIO" "http://localhost:9000/minio/health/live"
test_endpoint "PostgreSQL Auth" "localhost:5432" 2>/dev/null || echo -e "${YELLOW}⚠ PostgreSQL test skipped (requires psql)${NC}"

echo ""

# Get WSL IP
echo "4. Network Information..."
echo "-------------------------"
WSL_IP=$(hostname -I | awk '{print $1}')
echo "WSL IP Address: $WSL_IP"
echo ""

# Check if services are binding to 0.0.0.0
echo "5. Checking service bindings..."
echo "-------------------------------"
echo "Services should bind to 0.0.0.0 to be accessible from Windows"
echo ""

# Check for 0.0.0.0 bindings
if netstat -tuln 2>/dev/null | grep -q "0.0.0.0:8080"; then
    echo -e "${GREEN}✓ Port 8080 is bound to 0.0.0.0${NC}"
else
    echo -e "${YELLOW}⚠ Port 8080 binding check failed${NC}"
fi

if netstat -tuln 2>/dev/null | grep -q "0.0.0.0:8761"; then
    echo -e "${GREEN}✓ Port 8761 is bound to 0.0.0.0${NC}"
else
    echo -e "${YELLOW}⚠ Port 8761 binding check failed${NC}"
fi

echo ""

# Final instructions
echo "=========================================="
echo "Next Steps:"
echo "=========================================="
echo ""
echo "From Windows PowerShell, run these commands:"
echo ""
echo -e "${YELLOW}curl http://localhost:8080/actuator/health${NC}"
echo -e "${YELLOW}curl http://localhost:8761${NC}"
echo ""
echo "Or open in browser:"
echo "  - Eureka Dashboard: http://localhost:8761"
echo "  - API Gateway Health: http://localhost:8080/actuator/health"
echo ""
echo "If Windows cannot connect:"
echo "  1. Restart WSL: wsl --shutdown (from Windows)"
echo "  2. Check Windows Firewall"
echo "  3. Verify Docker Desktop uses WSL 2 backend"
echo ""
echo "See WSL2_DOCKER_NETWORKING_GUIDE.md for detailed troubleshooting"
echo "=========================================="

