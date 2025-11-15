#!/bin/bash

echo "=========================================="
echo "Authentication Testing Script"
echo "=========================================="
echo ""

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# Test 1: Check service health
echo -e "${BLUE}Test 1: Checking service health${NC}"
echo "Eureka Server:"
curl -s http://localhost:8761/actuator/health | grep -o '"status":"[^"]*"' || echo "Failed"
echo ""
echo "Auth Service:"
curl -s http://localhost:8084/actuator/health | grep -o '"status":"[^"]*"' || echo "Failed"
echo ""
echo "API Gateway:"
curl -s http://localhost:8080/actuator/health | grep -o '"status":"[^"]*"' || echo "Failed"
echo ""

# Test 2: Direct auth service registration
echo -e "${BLUE}Test 2: Direct registration to auth-service (port 8084)${NC}"
REGISTER_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST http://localhost:8084/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"directuser","email":"direct@example.com","password":"Test@1234"}')

HTTP_CODE=$(echo "$REGISTER_RESPONSE" | tail -n 1)
RESPONSE_BODY=$(echo "$REGISTER_RESPONSE" | sed '$d')

if [ "$HTTP_CODE" == "201" ] || [ "$HTTP_CODE" == "200" ]; then
    echo -e "${GREEN}✓ Registration successful: $RESPONSE_BODY${NC}"
elif [ "$HTTP_CODE" == "409" ] || [ "$HTTP_CODE" == "400" ]; then
    echo -e "${YELLOW}⚠ User may already exist: $RESPONSE_BODY${NC}"
else
    echo -e "${RED}✗ Registration failed (HTTP $HTTP_CODE): $RESPONSE_BODY${NC}"
fi
echo ""

# Test 3: Direct auth service login
echo -e "${BLUE}Test 3: Direct login to auth-service (port 8084)${NC}"
LOGIN_RESPONSE=$(timeout 10 curl -s -w "\n%{http_code}" -X POST http://localhost:8084/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"directuser","password":"Test@1234"}' 2>&1)

HTTP_CODE=$(echo "$LOGIN_RESPONSE" | tail -n 1)
RESPONSE_BODY=$(echo "$LOGIN_RESPONSE" | sed '$d')

if [ "$HTTP_CODE" == "200" ]; then
    echo -e "${GREEN}✓ Login successful${NC}"
    TOKEN=$(echo "$RESPONSE_BODY" | grep -o '"token":"[^"]*"' | cut -d'"' -f4)
    if [ -n "$TOKEN" ]; then
        echo "Token received: ${TOKEN:0:50}..."
        export AUTH_TOKEN="$TOKEN"
    fi
elif [ "$HTTP_CODE" == "401" ]; then
    echo -e "${RED}✗ Login failed - Invalid credentials${NC}"
else
    echo -e "${RED}✗ Login failed or timed out (HTTP $HTTP_CODE)${NC}"
fi
echo ""

# Test 4: Gateway registration
echo -e "${BLUE}Test 4: Registration through API Gateway (port 8080)${NC}"
GW_REGISTER_RESPONSE=$(timeout 10 curl -s -w "\n%{http_code}" -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"gwuser","email":"gw@example.com","password":"Test@1234"}' 2>&1)

HTTP_CODE=$(echo "$GW_REGISTER_RESPONSE" | tail -n 1)
RESPONSE_BODY=$(echo "$GW_REGISTER_RESPONSE" | sed '$d')

if [ "$HTTP_CODE" == "201" ] || [ "$HTTP_CODE" == "200" ]; then
    echo -e "${GREEN}✓ Gateway registration successful: $RESPONSE_BODY${NC}"
elif [ "$HTTP_CODE" == "404" ]; then
    echo -e "${RED}✗ Gateway returned 404 - Route not found${NC}"
    echo "Response: $RESPONSE_BODY"
elif [ "$HTTP_CODE" == "409" ] || [ "$HTTP_CODE" == "400" ]; then
    echo -e "${YELLOW}⚠ User may already exist: $RESPONSE_BODY${NC}"
elif [ -z "$HTTP_CODE" ]; then
    echo -e "${RED}✗ Request timed out - Gateway may be misconfigured${NC}"
else
    echo -e "${RED}✗ Gateway registration failed (HTTP $HTTP_CODE): $RESPONSE_BODY${NC}"
fi
echo ""

# Test 5: Gateway login
echo -e "${BLUE}Test 5: Login through API Gateway (port 8080)${NC}"
GW_LOGIN_RESPONSE=$(timeout 10 curl -s -w "\n%{http_code}" -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"gwuser","password":"Test@1234"}' 2>&1)

HTTP_CODE=$(echo "$GW_LOGIN_RESPONSE" | tail -n 1)
RESPONSE_BODY=$(echo "$GW_LOGIN_RESPONSE" | sed '$d')

if [ "$HTTP_CODE" == "200" ]; then
    echo -e "${GREEN}✓ Gateway login successful${NC}"
    TOKEN=$(echo "$RESPONSE_BODY" | grep -o '"token":"[^"]*"' | cut -d'"' -f4)
    if [ -n "$TOKEN" ]; then
        echo "Token received: ${TOKEN:0:50}..."
        export GW_AUTH_TOKEN="$TOKEN"
    fi
elif [ "$HTTP_CODE" == "404" ]; then
    echo -e "${RED}✗ Gateway returned 404 - Route not found${NC}"
elif [ "$HTTP_CODE" == "401" ]; then
    echo -e "${RED}✗ Login failed - Invalid credentials${NC}"
elif [ -z "$HTTP_CODE" ]; then
    echo -e "${RED}✗ Request timed out - Gateway may be misconfigured${NC}"
else
    echo -e "${RED}✗ Gateway login failed (HTTP $HTTP_CODE): $RESPONSE_BODY${NC}"
fi
echo ""

# Test 6: Test authenticated endpoint if we have a token
if [ -n "$AUTH_TOKEN" ]; then
    echo -e "${BLUE}Test 6: Testing authenticated endpoint with token${NC}"
    ME_RESPONSE=$(curl -s -w "\n%{http_code}" -X GET http://localhost:8084/api/auth/me \
      -H "Authorization: Bearer $AUTH_TOKEN")

    HTTP_CODE=$(echo "$ME_RESPONSE" | tail -n 1)
    RESPONSE_BODY=$(echo "$ME_RESPONSE" | sed '$d')

    if [ "$HTTP_CODE" == "200" ]; then
        echo -e "${GREEN}✓ Authenticated endpoint successful: $RESPONSE_BODY${NC}"
    else
        echo -e "${RED}✗ Authenticated endpoint failed (HTTP $HTTP_CODE)${NC}"
    fi
else
    echo -e "${YELLOW}⚠ Skipping authenticated endpoint test - no token available${NC}"
fi
echo ""

# Summary
echo "=========================================="
echo "Test Summary"
echo "=========================================="
echo "Check the results above to diagnose any issues."
echo "If direct auth-service works but gateway doesn't, check:"
echo "  1. Gateway routing configuration"
echo "  2. Service discovery (Eureka)"
echo "  3. Gateway logs: docker logs api-gateway"
echo ""

