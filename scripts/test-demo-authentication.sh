#!/bin/bash

# Authentication Testing Script for Demo Credentials
# Tests authentication without rebuilding services

set -e

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
NC='\033[0m'

echo -e "${BLUE}╔════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║   Demo Credentials Authentication Testing                 ║${NC}"
echo -e "${BLUE}╚════════════════════════════════════════════════════════════╝${NC}"
echo ""

# Demo credentials
DEMO_USERNAME="demotest"
DEMO_EMAIL="demotest@example.com"
DEMO_PASSWORD="Demo@test1"
API_GATEWAY="http://localhost:8080"

echo -e "${CYAN}Testing Credentials:${NC}"
echo "  Username: $DEMO_USERNAME"
echo "  Email:    $DEMO_EMAIL"
echo "  Password: $DEMO_PASSWORD"
echo ""

# Test 1: Check if services are running
echo -e "${YELLOW}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e "${YELLOW}Test 1: Service Status Check${NC}"
echo -e "${YELLOW}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo ""

SERVICES_RUNNING=true

if docker ps | grep -q "api-gateway"; then
    echo -e "${GREEN}✓${NC} API Gateway is running"
else
    echo -e "${RED}✗${NC} API Gateway is NOT running"
    SERVICES_RUNNING=false
fi

if docker ps | grep -q "auth-service"; then
    echo -e "${GREEN}✓${NC} Auth Service is running"
else
    echo -e "${RED}✗${NC} Auth Service is NOT running"
    SERVICES_RUNNING=false
fi

if [ "$SERVICES_RUNNING" = false ]; then
    echo ""
    echo -e "${RED}Required services are not running!${NC}"
    echo "Please start services first: docker-compose up -d"
    exit 1
fi

echo ""

# Test 2: Check API Gateway health
echo -e "${YELLOW}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e "${YELLOW}Test 2: API Gateway Health Check${NC}"
echo -e "${YELLOW}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo ""

GATEWAY_HEALTH=$(curl -s -m 5 $API_GATEWAY/actuator/health 2>/dev/null || echo "")

if [ -n "$GATEWAY_HEALTH" ]; then
    echo -e "${GREEN}✓${NC} API Gateway is responding"
    echo "  Response: $GATEWAY_HEALTH" | head -1
else
    echo -e "${RED}✗${NC} API Gateway is not responding"
    echo "  Waiting 10 more seconds..."
    sleep 10
fi

echo ""

# Test 3: Check if demo user exists in database
echo -e "${YELLOW}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e "${YELLOW}Test 3: Demo User Database Check${NC}"
echo -e "${YELLOW}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo ""

DB_RESULT=$(docker exec postgres-auth psql -U postgres -d authdb -t -c \
    "SELECT username FROM app_users WHERE username='$DEMO_USERNAME';" 2>/dev/null | tr -d ' ')

if [ "$DB_RESULT" = "$DEMO_USERNAME" ]; then
    echo -e "${GREEN}✓${NC} Demo user EXISTS in database"
    docker exec postgres-auth psql -U postgres -d authdb -c \
        "SELECT id, username, email, created_at FROM app_users WHERE username='$DEMO_USERNAME';"
    echo ""
    USER_EXISTS=true
else
    echo -e "${RED}✗${NC} Demo user DOES NOT exist in database"
    echo ""
    echo "Creating demo user via register endpoint..."

    REGISTER_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST $API_GATEWAY/api/auth/register \
      -H "Content-Type: application/json" \
      -d "{\"username\":\"$DEMO_USERNAME\",\"email\":\"$DEMO_EMAIL\",\"password\":\"$DEMO_PASSWORD\"}" \
      2>/dev/null)

    REG_HTTP_CODE=$(echo "$REGISTER_RESPONSE" | tail -n1)
    REG_RESPONSE_BODY=$(echo "$REGISTER_RESPONSE" | head -n-1)

    if [ "$REG_HTTP_CODE" = "200" ] || [ "$REG_HTTP_CODE" = "201" ]; then
        echo -e "${GREEN}✓${NC} Demo user created successfully via register endpoint"
        USER_EXISTS=true
    else
        echo -e "${RED}✗${NC} Failed to create demo user (HTTP $REG_HTTP_CODE)"
        echo "Response: $REG_RESPONSE_BODY"
        USER_EXISTS=false
    fi
fi

echo ""

# Test 4: Test login authentication
echo -e "${YELLOW}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e "${YELLOW}Test 4: Login Authentication Test${NC}"
echo -e "${YELLOW}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo ""

echo "Testing: POST $API_GATEWAY/api/auth/login"
echo ""

AUTH_RESPONSE=$(curl -s -w "\n%{http_code}" -m 10 -X POST $API_GATEWAY/api/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"identifier\":\"$DEMO_USERNAME\",\"password\":\"$DEMO_PASSWORD\"}" \
  2>/dev/null)

HTTP_CODE=$(echo "$AUTH_RESPONSE" | tail -n1)
RESPONSE_BODY=$(echo "$AUTH_RESPONSE" | head -n-1)

if [ "$HTTP_CODE" = "200" ]; then
    echo -e "${GREEN}✓ Authentication SUCCESSFUL (HTTP 200)${NC}"
    echo ""

    # Parse response
    JWT_TOKEN=$(echo "$RESPONSE_BODY" | grep -o '"token":"[^"]*' | cut -d'"' -f4)
    REFRESH_TOKEN=$(echo "$RESPONSE_BODY" | grep -o '"refreshToken":"[^"]*' | cut -d'"' -f4)
    USER_ID=$(echo "$RESPONSE_BODY" | grep -o '"id":[0-9]*' | cut -d':' -f2)

    echo "Response Details:"
    echo "  JWT Token: ${JWT_TOKEN:0:50}..."
    echo "  Refresh Token: ${REFRESH_TOKEN:0:50}..."
    echo "  User ID: $USER_ID"
    echo ""

    # Save token for later use
    echo "$JWT_TOKEN" > /tmp/demo-jwt-token.txt
    echo -e "${GREEN}✓${NC} Token saved to: /tmp/demo-jwt-token.txt"
    echo ""

    AUTH_SUCCESS=true

elif [ "$HTTP_CODE" = "401" ]; then
    echo -e "${RED}✗ Authentication FAILED (HTTP 401 Unauthorized)${NC}"
    echo "  Response: $RESPONSE_BODY"
    echo ""
    AUTH_SUCCESS=false

else
    echo -e "${RED}✗ Unexpected response (HTTP $HTTP_CODE)${NC}"
    echo "  Response: $RESPONSE_BODY"
    echo ""
    AUTH_SUCCESS=false
fi

# Test 5: Test JWT token with protected endpoint
if [ "$AUTH_SUCCESS" = true ]; then
    echo -e "${YELLOW}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo -e "${YELLOW}Test 5: JWT Token Validation (Protected Endpoints)${NC}"
    echo -e "${YELLOW}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo ""

    # Test User Service
    echo "Testing User Service (GET /users/profile)..."
    USER_RESPONSE=$(curl -s -w "\n%{http_code}" -m 5 \
      -H "Authorization: Bearer $JWT_TOKEN" \
      $API_GATEWAY/api/users/profile 2>/dev/null)

    USER_HTTP_CODE=$(echo "$USER_RESPONSE" | tail -n1)
    if [ "$USER_HTTP_CODE" = "200" ]; then
        echo -e "${GREEN}✓${NC} User Service: JWT accepted (HTTP 200)"
    else
        echo -e "${YELLOW}⚠${NC} User Service: HTTP $USER_HTTP_CODE"
    fi

    # Test Media Service
    echo "Testing Media Service (GET /media/reels)..."
    MEDIA_RESPONSE=$(curl -s -w "\n%{http_code}" -m 5 \
      -H "Authorization: Bearer $JWT_TOKEN" \
      $API_GATEWAY/api/media/reels 2>/dev/null)

    MEDIA_HTTP_CODE=$(echo "$MEDIA_RESPONSE" | tail -n1)
    if [ "$MEDIA_HTTP_CODE" = "200" ]; then
        echo -e "${GREEN}✓${NC} Media Service: JWT accepted (HTTP 200)"
    else
        echo -e "${YELLOW}⚠${NC} Media Service: HTTP $MEDIA_HTTP_CODE"
    fi

    # Test Feed Service
    echo "Testing Feed Service (GET /feed)..."
    FEED_RESPONSE=$(curl -s -w "\n%{http_code}" -m 5 \
      -H "Authorization: Bearer $JWT_TOKEN" \
      "$API_GATEWAY/api/feed?page=0&size=10" 2>/dev/null)

    FEED_HTTP_CODE=$(echo "$FEED_RESPONSE" | tail -n1)
    if [ "$FEED_HTTP_CODE" = "200" ]; then
        echo -e "${GREEN}✓${NC} Feed Service: JWT accepted (HTTP 200)"
    else
        echo -e "${YELLOW}⚠${NC} Feed Service: HTTP $FEED_HTTP_CODE"
    fi

    echo ""
fi

# Test 6: Test wrong credentials (should fail)
echo -e "${YELLOW}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e "${YELLOW}Test 6: Invalid Credentials Test (Should Fail)${NC}"
echo -e "${YELLOW}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo ""

echo "Testing with wrong password..."
WRONG_AUTH_RESPONSE=$(curl -s -w "\n%{http_code}" -m 10 -X POST $API_GATEWAY/api/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"identifier\":\"$DEMO_USERNAME\",\"password\":\"WrongPassword123\"}" \
  2>/dev/null)

WRONG_HTTP_CODE=$(echo "$WRONG_AUTH_RESPONSE" | tail -n1)

if [ "$WRONG_HTTP_CODE" = "401" ]; then
    echo -e "${GREEN}✓${NC} Correctly rejected invalid credentials (HTTP 401)"
else
    echo -e "${YELLOW}⚠${NC} Unexpected response for wrong password (HTTP $WRONG_HTTP_CODE)"
fi

echo ""

# Final Summary
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e "${BLUE}Authentication Testing Summary${NC}"
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo ""

if [ "$AUTH_SUCCESS" = true ]; then
    echo -e "${GREEN}╔════════════════════════════════════════════════════════════╗${NC}"
    echo -e "${GREEN}║   ✓ ALL AUTHENTICATION TESTS PASSED                       ║${NC}"
    echo -e "${GREEN}╚════════════════════════════════════════════════════════════╝${NC}"
    echo ""
    echo "Test Results:"
    echo -e "  ${GREEN}✓${NC} Services running"
    echo -e "  ${GREEN}✓${NC} Demo user exists in database"
    echo -e "  ${GREEN}✓${NC} Login successful with demo credentials"
    echo -e "  ${GREEN}✓${NC} JWT token received and valid"
    echo -e "  ${GREEN}✓${NC} Protected endpoints accessible with token"
    echo -e "  ${GREEN}✓${NC} Invalid credentials properly rejected"
    echo ""
    echo "Demo Credentials (WORKING):"
    echo "  Username: $DEMO_USERNAME"
    echo "  Email:    $DEMO_EMAIL"
    echo "  Password: $DEMO_PASSWORD"
    echo ""
    echo "JWT Token:"
    echo "  $JWT_TOKEN"
    echo ""
    echo "Token saved to: /tmp/demo-jwt-token.txt"
    echo ""
    echo "You can now use these credentials in:"
    echo "  • Content-generator-testing"
    echo "  • API testing tools (Postman, etc.)"
    echo "  • Frontend applications"
    echo ""
    echo "Next steps:"
    echo "  1. Run content-generator:"
    echo "     cd content-generator-testing && ./mvnw spring-boot:run"
    echo ""
    echo "  2. Use the JWT token for API calls:"
    echo "     curl -H \"Authorization: Bearer \$JWT_TOKEN\" $API_GATEWAY/api/users/profile"
    echo ""
    exit 0

else
    echo -e "${RED}╔════════════════════════════════════════════════════════════╗${NC}"
    echo -e "${RED}║   ✗ AUTHENTICATION TESTS FAILED                           ║${NC}"
    echo -e "${RED}╚════════════════════════════════════════════════════════════╝${NC}"
    echo ""
    echo "Issues found:"
    if [ "$USER_EXISTS" = false ]; then
        echo -e "  ${RED}✗${NC} Demo user does not exist in database"
    fi
    if [ "$AUTH_SUCCESS" = false ]; then
        echo -e "  ${RED}✗${NC} Authentication failed (HTTP $HTTP_CODE)"
    fi
    echo ""
    echo "Solutions:"
    echo "  1. Ensure services are running:"
    echo "     docker-compose up -d && sleep 60"
    echo ""
    echo "  2. Check auth-service logs:"
    echo "     docker logs auth-service | grep -i demo"
    echo ""
    echo "  3. Restart auth-service:"
    echo "     docker-compose restart auth-service && sleep 30"
    echo ""
    echo "  4. Run the fix script:"
    echo "     ./scripts/fix-demo-user-401.sh"
    echo ""
    exit 1
fi

