#!/bin/bash

# Test Login Fix - Verify 403 error is resolved
# This script tests the login functionality after fixing the port routing issue

GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}=================================${NC}"
echo -e "${BLUE}Testing Login Fix (403 → 200)${NC}"
echo -e "${BLUE}=================================${NC}"
echo ""

# Step 1: Check if API Gateway is running
echo -e "${YELLOW}[1/5] Checking API Gateway...${NC}"
if curl -s http://localhost:8080/actuator/health > /dev/null 2>&1; then
    echo -e "${GREEN}✓ API Gateway is running on port 8080${NC}"
else
    echo -e "${RED}✗ API Gateway is NOT running on port 8080${NC}"
    echo -e "${YELLOW}Please start the services first:${NC}"
    echo -e "  ./run-local-complete.sh start"
    exit 1
fi
echo ""

# Step 2: Check if Auth Service is running
echo -e "${YELLOW}[2/5] Checking Auth Service...${NC}"
if curl -s http://localhost:8084/actuator/health > /dev/null 2>&1; then
    echo -e "${GREEN}✓ Auth Service is running on port 8084${NC}"
else
    echo -e "${RED}✗ Auth Service is NOT running on port 8084${NC}"
    echo -e "${YELLOW}Please start the auth service${NC}"
    exit 1
fi
echo ""

# Step 3: Test direct auth service login (should work)
echo -e "${YELLOW}[3/5] Testing direct Auth Service login...${NC}"
DIRECT_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST http://localhost:8084/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "identifier": "demo",
    "password": "demo"
  }')

DIRECT_BODY=$(echo "$DIRECT_RESPONSE" | head -n -1)
DIRECT_STATUS=$(echo "$DIRECT_RESPONSE" | tail -n 1)

if [ "$DIRECT_STATUS" = "200" ]; then
    echo -e "${GREEN}✓ Direct auth login successful (200 OK)${NC}"
    TOKEN=$(echo "$DIRECT_BODY" | grep -o '"token":"[^"]*' | cut -d'"' -f4)
    if [ ! -z "$TOKEN" ]; then
        echo -e "${GREEN}  Token received: ${TOKEN:0:50}...${NC}"
    fi
else
    echo -e "${RED}✗ Direct auth login failed (HTTP $DIRECT_STATUS)${NC}"
    echo -e "${RED}  Response: $DIRECT_BODY${NC}"
fi
echo ""

# Step 4: Test login through API Gateway (the main test)
echo -e "${YELLOW}[4/5] Testing login through API Gateway...${NC}"
echo -e "${BLUE}  POST http://localhost:8080/api/v1/auth/login${NC}"
GATEWAY_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -H "Origin: http://localhost:3000" \
  -d '{
    "identifier": "demo",
    "password": "demo"
  }')

GATEWAY_BODY=$(echo "$GATEWAY_RESPONSE" | head -n -1)
GATEWAY_STATUS=$(echo "$GATEWAY_RESPONSE" | tail -n 1)

echo ""
if [ "$GATEWAY_STATUS" = "200" ]; then
    echo -e "${GREEN}✓✓✓ SUCCESS! Login through Gateway works (HTTP 200)${NC}"
    echo -e "${GREEN}✓✓✓ The 403 error is FIXED!${NC}"
    TOKEN=$(echo "$GATEWAY_BODY" | grep -o '"token":"[^"]*' | cut -d'"' -f4)
    USER_ID=$(echo "$GATEWAY_BODY" | grep -o '"userId":[0-9]*' | cut -d':' -f2)
    if [ ! -z "$TOKEN" ]; then
        echo -e "${GREEN}  Token: ${TOKEN:0:50}...${NC}"
    fi
    if [ ! -z "$USER_ID" ]; then
        echo -e "${GREEN}  User ID: $USER_ID${NC}"
    fi
    echo ""
    echo -e "${GREEN}Response:${NC}"
    echo "$GATEWAY_BODY" | python3 -m json.tool 2>/dev/null || echo "$GATEWAY_BODY"
elif [ "$GATEWAY_STATUS" = "403" ]; then
    echo -e "${RED}✗✗✗ FAILED! Still getting 403 Forbidden${NC}"
    echo -e "${RED}  Response: $GATEWAY_BODY${NC}"
    echo ""
    echo -e "${YELLOW}Possible issues:${NC}"
    echo -e "  1. Services not restarted after rebuild"
    echo -e "  2. API Gateway still using old configuration"
    echo -e "  3. Check logs: tail -f logs/local/api-gateway.log"
elif [ "$GATEWAY_STATUS" = "401" ]; then
    echo -e "${YELLOW}Got 401 Unauthorized (wrong credentials, but routing works!)${NC}"
    echo -e "${YELLOW}This means the 403 is fixed, but check credentials${NC}"
else
    echo -e "${RED}✗ Unexpected response (HTTP $GATEWAY_STATUS)${NC}"
    echo -e "${RED}  Response: $GATEWAY_BODY${NC}"
fi
echo ""

# Step 5: Test CORS preflight
echo -e "${YELLOW}[5/5] Testing CORS preflight...${NC}"
CORS_RESPONSE=$(curl -s -w "\n%{http_code}" -X OPTIONS http://localhost:8080/api/v1/auth/login \
  -H "Origin: http://localhost:3000" \
  -H "Access-Control-Request-Method: POST" \
  -H "Access-Control-Request-Headers: Content-Type")

CORS_STATUS=$(echo "$CORS_RESPONSE" | tail -n 1)

if [ "$CORS_STATUS" = "200" ] || [ "$CORS_STATUS" = "204" ]; then
    echo -e "${GREEN}✓ CORS preflight successful (HTTP $CORS_STATUS)${NC}"
else
    echo -e "${YELLOW}⚠ CORS preflight returned HTTP $CORS_STATUS${NC}"
    echo -e "${YELLOW}  This might cause issues with browser requests${NC}"
fi
echo ""

# Summary
echo -e "${BLUE}=================================${NC}"
echo -e "${BLUE}Test Summary${NC}"
echo -e "${BLUE}=================================${NC}"

if [ "$GATEWAY_STATUS" = "200" ]; then
    echo -e "${GREEN}✓ Login through API Gateway: WORKING${NC}"
    echo -e "${GREEN}✓ 403 Forbidden error: RESOLVED${NC}"
    echo ""
    echo -e "${GREEN}You can now login from your frontend!${NC}"
    echo ""
    echo -e "${BLUE}Demo credentials:${NC}"
    echo -e "  Username: demotest"
    echo -e "  Password: Demo@test1"
    echo -e "  Email: demotest@example.com"
else
    echo -e "${RED}✗ Login through API Gateway: FAILED${NC}"
    echo -e "${RED}✗ Status: HTTP $GATEWAY_STATUS${NC}"
    echo ""
    echo -e "${YELLOW}Next steps:${NC}"
    echo -e "  1. Restart services: ./run-local-complete.sh restart"
    echo -e "  2. Check logs: tail -f logs/local/api-gateway.log"
    echo -e "  3. Verify ports: netstat -tlnp | grep 808"
fi

echo ""

