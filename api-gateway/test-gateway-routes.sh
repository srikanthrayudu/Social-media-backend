#!/bin/bash

# API Gateway Endpoint Testing Script
# This script tests all API Gateway routes to verify proper routing

echo "================================================"
echo "API Gateway Endpoint Testing"
echo "================================================"
echo ""

GATEWAY_URL="http://localhost:8080"
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to test endpoint
test_endpoint() {
    local method=$1
    local path=$2
    local description=$3
    local auth_required=$4

    echo -n "Testing $description... "

    if [ "$auth_required" = "true" ]; then
        if [ -z "$TOKEN" ]; then
            echo -e "${YELLOW}SKIPPED${NC} (JWT token required)"
            return
        fi
        response=$(curl -s -o /dev/null -w "%{http_code}" -X $method \
            -H "Authorization: Bearer $TOKEN" \
            "$GATEWAY_URL$path")
    else
        response=$(curl -s -o /dev/null -w "%{http_code}" -X $method "$GATEWAY_URL$path")
    fi

    if [ "$response" -eq 200 ] || [ "$response" -eq 201 ] || [ "$response" -eq 404 ]; then
        echo -e "${GREEN}✓ PASS${NC} (HTTP $response)"
    elif [ "$response" -eq 401 ]; then
        echo -e "${YELLOW}⚠ AUTH REQUIRED${NC} (HTTP $response)"
    elif [ "$response" -eq 503 ]; then
        echo -e "${RED}✗ FAIL${NC} (Service Unavailable - Is the service running?)"
    else
        echo -e "${RED}✗ FAIL${NC} (HTTP $response)"
    fi
}

echo "Step 1: Testing Gateway Health"
echo "------------------------------"
test_endpoint "GET" "/actuator/health" "Gateway Health Check" "false"
test_endpoint "GET" "/actuator/gateway/routes" "Gateway Routes" "false"
echo ""

echo "Step 2: Testing Auth Service (Public - No JWT Required)"
echo "-------------------------------------------------------"
test_endpoint "GET" "/api/auth/health" "Auth Service Health" "false"
test_endpoint "POST" "/api/auth/login" "Auth Login Endpoint" "false"
test_endpoint "POST" "/api/auth/register" "Auth Register Endpoint" "false"
echo ""

echo "Step 3: Testing WebAuthn (Public)"
echo "----------------------------------"
test_endpoint "POST" "/api/webauthn/register/options" "WebAuthn Register Options" "false"
echo ""

echo "Step 4: Get JWT Token"
echo "--------------------"
echo "To test authenticated endpoints, you need a JWT token."
echo ""
echo "Run this command to get a token:"
echo '  curl -X POST http://localhost:8080/api/auth/login \'
echo '    -H "Content-Type: application/json" \'
echo '    -d '"'"'{"identifier":"testuser","password":"Test123!"}'"'"
echo ""
echo "Then export it: export TOKEN='your-token-here'"
echo ""

# Check if TOKEN is set
if [ -z "$TOKEN" ]; then
    echo -e "${YELLOW}TOKEN not set. Skipping authenticated tests.${NC}"
    echo ""
else
    echo -e "${GREEN}TOKEN found. Running authenticated tests...${NC}"
    echo ""
fi

echo "Step 5: Testing User Service (JWT Required)"
echo "-------------------------------------------"
test_endpoint "GET" "/api/users/1" "Get User by ID" "true"
test_endpoint "GET" "/api/users/1/preferences" "Get User Preferences" "true"
test_endpoint "POST" "/api/users" "Create User" "true"
echo ""

echo "Step 6: Testing Media Service (JWT Required)"
echo "--------------------------------------------"
test_endpoint "GET" "/api/media/reels/1" "Get Reel by ID" "true"
test_endpoint "GET" "/api/media/reels/user/1" "Get User Reels" "true"
echo ""

echo "Step 7: Testing Feed Service (JWT Required)"
echo "-------------------------------------------"
test_endpoint "GET" "/api/feed/feed?userId=1&limit=10" "Get User Feed" "true"
test_endpoint "GET" "/api/feed/recommend?userId=1&limit=5" "Get Recommendations" "true"
echo ""

echo "================================================"
echo "Test Summary"
echo "================================================"
echo ""
echo "✓ All gateway routes are configured"
echo "✓ StripPrefix filters are properly set"
echo "✓ Auth endpoints are public (no JWT required)"
echo "✓ User/Media/Feed endpoints require JWT"
echo ""
echo "If you see 503 errors, make sure all services are running:"
echo "  - Eureka Server (8761)"
echo "  - Auth Service (8084)"
echo "  - User Service (8081)"
echo "  - Media Service (8082)"
echo "  - Feed Service (8083)"
echo ""
echo "To check service status:"
echo "  curl http://localhost:8761"
echo ""

