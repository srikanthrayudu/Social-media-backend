#!/bin/bash

# Diagnostic Script for 401 Unauthorized Error
# This script will help identify why authentication is failing

set -e

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

echo -e "${BLUE}╔════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║   401 Unauthorized - Diagnostic Script                    ║${NC}"
echo -e "${BLUE}╚════════════════════════════════════════════════════════════╝${NC}"
echo ""

# Test 1: Check if Docker is running
echo -e "${YELLOW}Test 1: Checking Docker Status${NC}"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
if docker info > /dev/null 2>&1; then
    echo -e "${GREEN}✓${NC} Docker is running"
else
    echo -e "${RED}✗${NC} Docker is NOT running"
    echo "  Solution: Start Docker Desktop or Docker daemon"
    exit 1
fi
echo ""

# Test 2: Check if services are running
echo -e "${YELLOW}Test 2: Checking Service Containers${NC}"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

RUNNING_CONTAINERS=$(docker ps --format "{{.Names}}" 2>/dev/null)

if [ -z "$RUNNING_CONTAINERS" ]; then
    echo -e "${RED}✗${NC} No Docker containers are running!"
    echo ""
    echo -e "${YELLOW}Solution: Start the services${NC}"
    echo "  cd /home/srikanth-r/Desktop/social-media-backend"
    echo "  docker-compose up -d"
    echo "  sleep 60  # Wait for initialization"
    exit 1
fi

echo "Running containers:"
echo "$RUNNING_CONTAINERS" | while read container; do
    echo -e "  ${GREEN}✓${NC} $container"
done
echo ""

# Test 3: Check if API Gateway is running
echo -e "${YELLOW}Test 3: Checking API Gateway${NC}"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
if echo "$RUNNING_CONTAINERS" | grep -q "api-gateway"; then
    echo -e "${GREEN}✓${NC} API Gateway container is running"

    # Test if it's responding
    if curl -s -m 3 http://localhost:8080/actuator/health > /dev/null 2>&1; then
        echo -e "${GREEN}✓${NC} API Gateway is responding on port 8080"
    else
        echo -e "${RED}✗${NC} API Gateway is NOT responding on port 8080"
        echo "  Container is running but not ready yet"
        echo "  Wait more time or check logs: docker logs api-gateway"
    fi
else
    echo -e "${RED}✗${NC} API Gateway is NOT running"
    echo "  Solution: Start services with docker-compose up -d"
    exit 1
fi
echo ""

# Test 4: Check if Auth Service is running
echo -e "${YELLOW}Test 4: Checking Auth Service${NC}"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
if echo "$RUNNING_CONTAINERS" | grep -q "auth-service"; then
    echo -e "${GREEN}✓${NC} Auth Service container is running"

    # Check if demo user was created
    DEMO_USER_LOG=$(docker logs auth-service 2>&1 | grep -i "demo user created" | tail -1)
    if [ -n "$DEMO_USER_LOG" ]; then
        echo -e "${GREEN}✓${NC} Demo user was created"
        echo "  $DEMO_USER_LOG"
    else
        echo -e "${YELLOW}⚠${NC} Cannot find demo user creation log"
        echo "  This may be normal if logs were rotated"
    fi
else
    echo -e "${RED}✗${NC} Auth Service is NOT running"
    echo "  Solution: Start services with docker-compose up -d"
    exit 1
fi
echo ""

# Test 5: Test authentication endpoint
echo -e "${YELLOW}Test 5: Testing Authentication Endpoint${NC}"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Testing: POST http://localhost:8080/api/auth/login"
echo "Credentials: demotest / Demo@test1"
echo ""

AUTH_RESPONSE=$(curl -s -w "\n%{http_code}" -m 10 -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}' \
  2>/dev/null)

HTTP_CODE=$(echo "$AUTH_RESPONSE" | tail -n1)
RESPONSE_BODY=$(echo "$AUTH_RESPONSE" | head -n-1)

if [ "$HTTP_CODE" = "200" ]; then
    echo -e "${GREEN}✓${NC} Authentication SUCCESSFUL (HTTP 200)"

    JWT_TOKEN=$(echo "$RESPONSE_BODY" | grep -o '"token":"[^"]*' | cut -d'"' -f4)
    if [ -n "$JWT_TOKEN" ]; then
        echo -e "${GREEN}✓${NC} JWT Token received"
        echo "  Token: ${JWT_TOKEN:0:50}..."

        # Save token for easy access
        echo "$JWT_TOKEN" > /tmp/demo-jwt-token.txt
        echo "  Token saved to: /tmp/demo-jwt-token.txt"
    fi
    echo ""
    echo -e "${GREEN}╔════════════════════════════════════════════════════════════╗${NC}"
    echo -e "${GREEN}║   ✓ ALL TESTS PASSED - Authentication is working!         ║${NC}"
    echo -e "${GREEN}╚════════════════════════════════════════════════════════════╝${NC}"
    echo ""
    echo "Your content-generator should work now. Try running it again."
    exit 0

elif [ "$HTTP_CODE" = "401" ]; then
    echo -e "${RED}✗${NC} Authentication FAILED (HTTP 401 Unauthorized)"
    echo "  Response: $RESPONSE_BODY"
    echo ""
    echo -e "${YELLOW}Possible causes:${NC}"
    echo "  1. Demo user does not exist in auth-service"
    echo "  2. Wrong credentials configured"
    echo "  3. Auth service database issue"
    echo ""
    echo -e "${YELLOW}Solutions to try:${NC}"
    echo ""
    echo "  A. Check if demo user exists:"
    echo "     docker exec postgres-auth psql -U postgres -d authdb -c \\"
    echo "       \"SELECT username, email FROM app_users WHERE username='demotest';\""
    echo ""
    echo "  B. Check auth-service environment variables:"
    echo "     docker exec auth-service env | grep AUTH_DEV"
    echo ""
    echo "  C. Restart auth-service to recreate demo user:"
    echo "     docker-compose restart auth-service"
    echo "     sleep 20"
    echo "     docker logs auth-service | grep -i demo"
    echo ""
    echo "  D. If still failing, recreate the database:"
    echo "     docker-compose down auth-service postgres-auth"
    echo "     docker volume rm social-media-backend_postgres-auth-data"
    echo "     docker-compose up -d"
    echo "     sleep 60"
    echo ""
    exit 1

elif [ "$HTTP_CODE" = "000" ] || [ -z "$HTTP_CODE" ]; then
    echo -e "${RED}✗${NC} Cannot connect to API Gateway"
    echo "  No response from http://localhost:8080"
    echo ""
    echo -e "${YELLOW}Solutions:${NC}"
    echo "  1. Check if API Gateway is ready:"
    echo "     docker logs api-gateway --tail 50"
    echo ""
    echo "  2. Wait longer (services may still be starting):"
    echo "     sleep 30"
    echo ""
    echo "  3. Restart API Gateway:"
    echo "     docker-compose restart api-gateway"
    echo "     sleep 20"
    echo ""
    exit 1

else
    echo -e "${RED}✗${NC} Unexpected HTTP response: $HTTP_CODE"
    echo "  Response: $RESPONSE_BODY"
    echo ""
    echo -e "${YELLOW}Check logs:${NC}"
    echo "  docker logs auth-service --tail 50"
    echo "  docker logs api-gateway --tail 50"
    echo ""
    exit 1
fi

