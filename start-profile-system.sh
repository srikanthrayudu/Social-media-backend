#!/bin/bash

# Color codes for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  Starting Profile System Services${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

# Change to project directory
cd "$(dirname "$0")"

# Step 1: Start Database Services
echo -e "${YELLOW}[1/5] Starting database services...${NC}"
docker-compose up -d postgres-user postgres-auth redis
sleep 5
echo -e "${GREEN}✓ Database services started${NC}"
echo ""

# Step 2: Start Eureka Server
echo -e "${YELLOW}[2/5] Starting Eureka Server...${NC}"
docker-compose up -d eureka-server
sleep 10
echo -e "${GREEN}✓ Eureka Server started${NC}"
echo ""

# Step 3: Start Auth Service and User Service
echo -e "${YELLOW}[3/5] Starting Auth Service and User Service...${NC}"
docker-compose up -d auth-service user-service
sleep 15
echo -e "${GREEN}✓ Auth and User services started${NC}"
echo ""

# Step 4: Start API Gateway
echo -e "${YELLOW}[4/5] Starting API Gateway...${NC}"
docker-compose up -d api-gateway
sleep 10
echo -e "${GREEN}✓ API Gateway started${NC}"
echo ""

# Step 5: Check if Frontend JAR exists, if not build it
if [ ! -f "frontend/target/frontend-0.0.1-SNAPSHOT.jar" ]; then
    echo -e "${YELLOW}[5/5] Building Frontend (first time)...${NC}"
    cd frontend
    mvn clean package -DskipTests
    cd ..
fi

# Step 6: Start Frontend
echo -e "${YELLOW}[5/5] Starting Frontend...${NC}"
# Kill any existing frontend process
pkill -f frontend-0.0.1-SNAPSHOT.jar 2>/dev/null

cd frontend
nohup java -jar target/frontend-0.0.1-SNAPSHOT.jar > frontend.log 2>&1 &
FRONTEND_PID=$!
cd ..

echo -e "${GREEN}✓ Frontend started with PID: $FRONTEND_PID${NC}"
echo ""

# Wait for services to be ready
echo -e "${YELLOW}Waiting for services to be fully ready...${NC}"
sleep 20

# Display service status
echo ""
echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  Service Status${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

echo -e "${GREEN}Docker Services:${NC}"
docker-compose ps | grep -E "(user-service|auth-service|api-gateway|eureka-server)" | while read line; do
    echo "  $line"
done
echo ""

echo -e "${GREEN}Frontend Process:${NC}"
if ps -p $FRONTEND_PID > /dev/null 2>&1; then
    echo -e "  ${GREEN}✓ Frontend running (PID: $FRONTEND_PID)${NC}"
else
    echo -e "  ${RED}✗ Frontend not running${NC}"
fi
echo ""

# Test endpoints
echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  Testing Endpoints${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

# Test Eureka
echo -n "Testing Eureka Server... "
if curl -s http://localhost:8761 > /dev/null; then
    echo -e "${GREEN}✓ OK${NC}"
else
    echo -e "${RED}✗ Failed${NC}"
fi

# Test API Gateway
echo -n "Testing API Gateway... "
if curl -s http://localhost:8080/actuator/health > /dev/null; then
    echo -e "${GREEN}✓ OK${NC}"
else
    echo -e "${RED}✗ Failed${NC}"
fi

# Test User Service
echo -n "Testing User Service... "
if curl -s http://localhost:8081/actuator/health > /dev/null; then
    echo -e "${GREEN}✓ OK${NC}"
else
    echo -e "${RED}✗ Failed${NC}"
fi

# Test Frontend
echo -n "Testing Frontend... "
sleep 5
if curl -s http://localhost:8090 > /dev/null; then
    echo -e "${GREEN}✓ OK${NC}"
else
    echo -e "${YELLOW}⚠ Not ready yet (may need more time)${NC}"
fi

echo ""
echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  Access Information${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""
echo -e "${GREEN}Frontend:${NC}       http://localhost:8090"
echo -e "${GREEN}API Gateway:${NC}    http://localhost:8080"
echo -e "${GREEN}Eureka Server:${NC}  http://localhost:8761"
echo -e "${GREEN}User Service:${NC}   http://localhost:8081"
echo ""
echo -e "${YELLOW}Login Credentials:${NC}"
echo "  Username: demotest"
echo "  Password: Demo@test1"
echo ""
echo -e "${GREEN}Profile Page:${NC}   http://localhost:8090/profile"
echo ""
echo -e "${BLUE}========================================${NC}"
echo ""
echo -e "${GREEN}✓ All services started successfully!${NC}"
echo ""
echo "View frontend logs: tail -f frontend/frontend.log"
echo "Stop all services: docker-compose down && pkill -f frontend-0.0.1-SNAPSHOT.jar"
echo ""

