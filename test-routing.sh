#!/bin/bash

# Test script to verify all routing fixes
# Run this after rebuilding and restarting services

echo "================================================"
echo "Testing API Gateway Routing"
echo "================================================"
echo ""

GATEWAY="http://localhost:8080"
SUCCESS=0
FAILED=0

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

test_endpoint() {
    local method=$1
    local endpoint=$2
    local description=$3
    local headers=$4

    echo -n "Testing: $description ... "

    if [ -z "$headers" ]; then
        response=$(curl -s -o /dev/null -w "%{http_code}" -X $method "$GATEWAY$endpoint")
    else
        response=$(curl -s -o /dev/null -w "%{http_code}" -X $method -H "$headers" "$GATEWAY$endpoint")
    fi

    # Consider 200, 201, 401, 403 as "routing success" (endpoint found)
    # Only 404, 500 are routing failures
    if [ "$response" = "404" ] || [ "$response" = "500" ]; then
        echo -e "${RED}FAILED${NC} (HTTP $response)"
        ((FAILED++))
        return 1
    else
        echo -e "${GREEN}OK${NC} (HTTP $response)"
        ((SUCCESS++))
        return 0
    fi
}

echo "=== Auth Service ==="
test_endpoint GET "/api/auth/test" "Auth service health"
echo ""

echo "=== User Service ==="
test_endpoint GET "/api/users" "Get all users"
test_endpoint GET "/api/users/1" "Get user by ID"
test_endpoint GET "/api/profiles/1" "Get profile by ID"
test_endpoint GET "/api/accounts/1" "Get account by ID"
test_endpoint GET "/api/users/1/settings" "Get user settings"
test_endpoint GET "/api/users/1/preferences" "Get user preferences"
echo ""

echo "=== Media Service ==="
test_endpoint GET "/api/media/reels" "Get all reels"
test_endpoint GET "/api/media/reels/1" "Get reel by ID"
test_endpoint GET "/api/media/posts" "Get all posts"
echo ""

echo "=== Feed Service ==="
test_endpoint GET "/api/feed?userId=1&count=10" "Get feed"
test_endpoint GET "/api/feed/recommend?userId=1&count=10" "Get recommendations"
echo ""

echo "=== Messaging Service ==="
test_endpoint GET "/api/conversations" "Get conversations" "X-User-Id: 1"
test_endpoint GET "/api/conversations/123/messages" "Get messages" "X-User-Id: 1"
echo ""

echo "================================================"
echo "Test Results"
echo "================================================"
echo -e "${GREEN}Success: $SUCCESS${NC}"
echo -e "${RED}Failed: $FAILED${NC}"
echo ""

if [ $FAILED -eq 0 ]; then
    echo -e "${GREEN}✅ All routing tests passed!${NC}"
    exit 0
else
    echo -e "${RED}❌ Some routing tests failed!${NC}"
    echo -e "${YELLOW}Note: 401/403 responses are OK - they mean routing works but auth is required${NC}"
    exit 1
fi

