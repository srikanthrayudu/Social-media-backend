#!/bin/bash

# Quick Fix for 401 Unauthorized Error
# This script will automatically fix common causes of authentication failure

set -e

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

echo -e "${BLUE}╔════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║   Quick Fix: 401 Unauthorized Error                       ║${NC}"
echo -e "${BLUE}╚════════════════════════════════════════════════════════════╝${NC}"
echo ""

cd /home/srikanth-r/Desktop/social-media-backend

# Step 1: Check if Docker is running
echo -e "${YELLOW}[1/5]${NC} Checking Docker..."
if ! docker info > /dev/null 2>&1; then
    echo -e "${RED}✗${NC} Docker is not running!"
    echo "Please start Docker and run this script again."
    exit 1
fi
echo -e "${GREEN}✓${NC} Docker is running"
echo ""

# Step 2: Start services if not running
echo -e "${YELLOW}[2/5]${NC} Ensuring all services are running..."
docker-compose up -d
echo -e "${GREEN}✓${NC} Services started"
echo ""

# Step 3: Wait for services to initialize
echo -e "${YELLOW}[3/5]${NC} Waiting for services to initialize (60 seconds)..."
for i in {1..60}; do
    echo -ne "\r  Progress: $i/60 seconds"
    sleep 1
done
echo ""
echo -e "${GREEN}✓${NC} Wait complete"
echo ""

# Step 4: Verify demo user creation
echo -e "${YELLOW}[4/5]${NC} Verifying demo user creation..."
DEMO_LOG=$(docker logs auth-service 2>&1 | grep -i "demo user created" | tail -1)

if [ -n "$DEMO_LOG" ]; then
    echo -e "${GREEN}✓${NC} Demo user exists"
else
    echo -e "${YELLOW}⚠${NC} Demo user not found in logs, restarting auth-service..."
    docker-compose restart auth-service
    sleep 30

    DEMO_LOG=$(docker logs auth-service 2>&1 | grep -i "demo user created" | tail -1)
    if [ -n "$DEMO_LOG" ]; then
        echo -e "${GREEN}✓${NC} Demo user created after restart"
    else
        echo -e "${RED}✗${NC} Demo user still not created"
        echo ""
        echo "Checking environment variables..."
        docker exec auth-service env | grep AUTH_DEV
        echo ""
        echo -e "${YELLOW}If AUTH_DEV_ENABLED is not 'true', check docker-compose.yml${NC}"
    fi
fi
echo ""

# Step 5: Test authentication
echo -e "${YELLOW}[5/5]${NC} Testing authentication..."
AUTH_RESPONSE=$(curl -s -w "\n%{http_code}" -m 10 -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}' \
  2>/dev/null || echo -e "\n000")

HTTP_CODE=$(echo "$AUTH_RESPONSE" | tail -n1)
RESPONSE_BODY=$(echo "$AUTH_RESPONSE" | head -n-1)

if [ "$HTTP_CODE" = "200" ]; then
    echo -e "${GREEN}✓${NC} Authentication SUCCESSFUL!"

    JWT_TOKEN=$(echo "$RESPONSE_BODY" | grep -o '"token":"[^"]*' | cut -d'"' -f4)
    if [ -n "$JWT_TOKEN" ]; then
        echo -e "${GREEN}✓${NC} JWT Token received"
        echo "  Token: ${JWT_TOKEN:0:50}..."

        # Save token
        echo "$JWT_TOKEN" > /tmp/demo-jwt-token.txt
        echo "  Saved to: /tmp/demo-jwt-token.txt"
    fi

    echo ""
    echo -e "${GREEN}╔════════════════════════════════════════════════════════════╗${NC}"
    echo -e "${GREEN}║   ✓ FIXED! Authentication is now working!                 ║${NC}"
    echo -e "${GREEN}╚════════════════════════════════════════════════════════════╝${NC}"
    echo ""
    echo "You can now run the content-generator:"
    echo "  cd content-generator-testing"
    echo "  ./mvnw spring-boot:run"
    echo ""
    exit 0

elif [ "$HTTP_CODE" = "401" ]; then
    echo -e "${RED}✗${NC} Still getting 401 Unauthorized"
    echo ""
    echo -e "${YELLOW}Advanced fix required:${NC}"
    echo ""
    echo "1. Check if demo user exists in database:"
    echo "   docker exec postgres-auth psql -U postgres -d authdb -c \\"
    echo "     \"SELECT username, email FROM app_users WHERE username='demotest';\""
    echo ""
    echo "2. If user doesn't exist, recreate database:"
    echo "   docker-compose down auth-service postgres-auth"
    echo "   docker volume rm social-media-backend_postgres-auth-data"
    echo "   docker-compose up -d"
    echo "   sleep 60"
    echo ""
    echo "3. Check auth-service logs for errors:"
    echo "   docker logs auth-service --tail 100"
    echo ""
    exit 1

else
    echo -e "${RED}✗${NC} Cannot connect to auth service (HTTP $HTTP_CODE)"
    echo ""
    echo "Check if API Gateway is ready:"
    echo "  docker logs api-gateway --tail 50"
    echo ""
    echo "Try waiting longer and running this script again:"
    echo "  sleep 30 && ./scripts/fix-401-error.sh"
    echo ""
    exit 1
fi

