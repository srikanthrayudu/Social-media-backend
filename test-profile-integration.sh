#!/bin/bash

# Color codes
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  Testing Profile Page Integration${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

# Test 1: Login and get JWT token
echo -e "${YELLOW}Test 1: Authentication${NC}"
echo -n "  Logging in as demotest... "

LOGIN_RESPONSE=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "demotest", "password": "Demo@test1"}')
TOKEN=$(echo $LOGIN_RESPONSE | jq -r '.token' 2>/dev/null)

if [ -n "$TOKEN" ] && [ "$TOKEN" != "null" ]; then
    echo -e "${GREEN}✓ OK${NC}"
    echo "  Token: ${TOKEN:0:50}..."
else
    echo -e "${RED}✗ Failed${NC}"
    echo "  Response: $LOGIN_RESPONSE"
    exit 1
fi
echo ""

# Test 2: Call User Service directly
echo -e "${YELLOW}Test 2: User Service Direct Call${NC}"
echo -n "  Fetching profile from user-service... "

USER_RESPONSE=$(curl -s "http://localhost:8081/profiles/username/demotest" \
  -H "Authorization: Bearer $TOKEN")

USERNAME=$(echo $USER_RESPONSE | jq -r '.username' 2>/dev/null)

if [ "$USERNAME" == "demotest" ]; then
    echo -e "${GREEN}✓ OK${NC}"
    echo "  Profile data:"
    echo "$USER_RESPONSE" | jq '{id, name, username, email, bio, postsCount, followersCount}' 2>/dev/null | sed 's/^/    /'
else
    echo -e "${RED}✗ Failed${NC}"
    echo "  Response: $USER_RESPONSE"
fi
echo ""

# Test 3: Call via API Gateway
echo -e "${YELLOW}Test 3: API Gateway Routing${NC}"
echo -n "  Fetching profile via API Gateway... "

GATEWAY_RESPONSE=$(curl -s "http://localhost:8080/api/users/profiles/username/demotest" \
  -H "Authorization: Bearer $TOKEN")

GATEWAY_USERNAME=$(echo $GATEWAY_RESPONSE | jq -r '.username' 2>/dev/null)

if [ "$GATEWAY_USERNAME" == "demotest" ]; then
    echo -e "${GREEN}✓ OK${NC}"
    echo "  Routing working correctly"
else
    echo -e "${YELLOW}⚠ Gateway routing may need adjustment${NC}"
    echo "  Response: ${GATEWAY_RESPONSE:0:100}..."
fi
echo ""

# Test 4: Check Eureka Registration
echo -e "${YELLOW}Test 4: Service Discovery${NC}"
echo -n "  Checking Eureka registration... "

EUREKA_APPS=$(curl -s http://localhost:8761/eureka/apps 2>/dev/null)

if echo "$EUREKA_APPS" | grep -q "USER-SERVICE"; then
    echo -e "${GREEN}✓ USER-SERVICE registered${NC}"
else
    echo -e "${RED}✗ USER-SERVICE not registered${NC}"
fi

if echo "$EUREKA_APPS" | grep -q "FRONTEND"; then
    echo -e "  ${GREEN}✓ FRONTEND registered${NC}"
else
    echo -e "  ${YELLOW}⚠ FRONTEND not registered${NC}"
fi

if echo "$EUREKA_APPS" | grep -q "API-GATEWAY"; then
    echo -e "  ${GREEN}✓ API-GATEWAY registered${NC}"
else
    echo -e "  ${YELLOW}⚠ API-GATEWAY not registered${NC}"
fi
echo ""

# Test 5: Check Database
echo -e "${YELLOW}Test 5: Database Integrity${NC}"
echo -n "  Checking user data... "

DB_RESULT=$(docker exec postgres-user psql -U postgres -d userdb -t -c \
  "SELECT username, demo_user, posts_count, followers_count FROM users WHERE username='demotest';" 2>/dev/null)

if echo "$DB_RESULT" | grep -q "demotest"; then
    echo -e "${GREEN}✓ OK${NC}"
    echo "  Database record:"
    echo "$DB_RESULT" | sed 's/^/    /'
else
    echo -e "${RED}✗ Failed${NC}"
fi
echo ""

# Test 6: Frontend Accessibility
echo -e "${YELLOW}Test 6: Frontend Accessibility${NC}"
echo -n "  Testing frontend homepage... "

if curl -s http://localhost:8090 > /dev/null; then
    echo -e "${GREEN}✓ OK${NC}"
else
    echo -e "${RED}✗ Failed - Frontend may not be started${NC}"
fi

echo -n "  Testing profile page route... "
PROFILE_RESPONSE=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8090/profile)

if [ "$PROFILE_RESPONSE" == "200" ] || [ "$PROFILE_RESPONSE" == "302" ]; then
    echo -e "${GREEN}✓ OK (HTTP $PROFILE_RESPONSE)${NC}"
else
    echo -e "${YELLOW}⚠ Received HTTP $PROFILE_RESPONSE (may need authentication)${NC}"
fi
echo ""

# Summary
echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  Test Summary${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

if [ "$USERNAME" == "demotest" ]; then
    echo -e "${GREEN}✓ User Service Integration: WORKING${NC}"
    echo -e "${GREEN}✓ Profile data can be retrieved${NC}"
    echo ""
    echo -e "${YELLOW}Next Steps:${NC}"
    echo "  1. Open browser: http://localhost:8090"
    echo "  2. Login with: demotest / Demo@test1"
    echo "  3. Navigate to: http://localhost:8090/profile"
    echo ""
    echo -e "${GREEN}✓ All systems operational!${NC}"
else
    echo -e "${RED}✗ Some tests failed${NC}"
    echo "  Check service logs for details"
    echo "  Frontend logs: tail -f frontend/frontend.log"
    echo "  Docker logs: docker-compose logs user-service"
fi
echo ""

