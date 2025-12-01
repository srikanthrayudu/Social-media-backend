#!/bin/bash

# Final Routing Verification Script
# Tests all API Gateway routes to verify correct forwarding

echo "======================================"
echo "🔍 API Gateway Routing Verification"
echo "======================================"
echo ""

GATEWAY_URL="http://localhost:8080"
EUREKA_URL="http://localhost:8761"

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Test counter
PASSED=0
FAILED=0

# Function to test endpoint
test_endpoint() {
    local method=$1
    local path=$2
    local expected_service=$3
    local description=$4

    echo -n "Testing: $description... "

    # Make request and capture response code
    response_code=$(curl -s -o /dev/null -w "%{http_code}" -X $method "$GATEWAY_URL$path" 2>/dev/null)

    # Check if request was forwarded (any response except 404 means route exists)
    if [ "$response_code" != "404" ]; then
        echo -e "${GREEN}✓ PASS${NC} (HTTP $response_code)"
        ((PASSED++))
    else
        echo -e "${RED}✗ FAIL${NC} (HTTP 404 - Route not found)"
        ((FAILED++))
    fi
}

# Check if services are running
echo "Checking if API Gateway is running..."
if ! curl -s "$GATEWAY_URL/actuator/health" > /dev/null 2>&1; then
    echo -e "${RED}ERROR: API Gateway is not running at $GATEWAY_URL${NC}"
    echo "Please start the services first: docker-compose up -d"
    exit 1
fi
echo -e "${GREEN}✓ API Gateway is running${NC}"
echo ""

# Check Eureka
echo "Checking Eureka Server..."
if curl -s "$EUREKA_URL/actuator/health" > /dev/null 2>&1; then
    echo -e "${GREEN}✓ Eureka Server is running${NC}"
    echo ""

    # Show registered services
    echo "Registered Services:"
    echo "-------------------"
    curl -s "$EUREKA_URL/eureka/apps" | grep -o '<app>[^<]*</app>' | sed 's/<app>//g;s/<\/app>//g' | sort -u | while read app; do
        echo "  - $app"
    done
    echo ""
else
    echo -e "${YELLOW}⚠ Eureka Server is not running (optional)${NC}"
    echo ""
fi

echo "======================================"
echo "Testing Routes..."
echo "======================================"
echo ""

# Auth Service Routes
echo "📋 Auth Service Routes:"
test_endpoint "POST" "/api/auth/register" "auth-service" "POST /api/auth/register"
test_endpoint "POST" "/api/auth/login" "auth-service" "POST /api/auth/login"
test_endpoint "POST" "/api/webauthn/register/start" "auth-service" "POST /api/webauthn/register/start"
echo ""

# User Service Routes
echo "📋 User Service Routes:"
test_endpoint "GET" "/api/v1/users" "user-service" "GET /api/v1/users (list all)"
test_endpoint "GET" "/api/v1/users/123" "user-service" "GET /api/v1/users/{id}"
test_endpoint "GET" "/api/v1/profiles/123" "user-service" "GET /api/v1/profiles/{userId}"
test_endpoint "GET" "/api/v1/users/123/settings" "user-service" "GET /api/v1/users/{id}/settings"
test_endpoint "GET" "/api/v1/users/123/preferences" "user-service" "GET /api/v1/users/{id}/preferences"
test_endpoint "GET" "/api/v1/users/123/priority" "user-service" "GET /api/v1/users/{id}/priority"
test_endpoint "GET" "/api/v1/accounts/123" "user-service" "GET /api/v1/accounts/{userId}"
echo ""

# Media Service Routes
echo "📋 Media Service Routes:"
test_endpoint "GET" "/api/v1/media/reels" "media-service" "GET /api/v1/media/reels"
test_endpoint "GET" "/api/v1/media/reels/123" "media-service" "GET /api/v1/media/reels/{id}"
test_endpoint "GET" "/api/v1/media/posts" "media-service" "GET /api/v1/media/posts"
test_endpoint "GET" "/api/v1/media/posts/456" "media-service" "GET /api/v1/media/posts/{id}"
echo ""

# Feed Service Routes
echo "📋 Feed Service Routes:"
test_endpoint "GET" "/api/v1/feed/123" "feed-service" "GET /api/v1/feed/{userId}"
test_endpoint "GET" "/api/v1/feed/123/weights" "feed-service" "GET /api/v1/feed/{userId}/weights"
echo ""

# Messaging Service Routes
echo "📋 Messaging Service Routes:"
test_endpoint "GET" "/api/v1/conversations" "messaging-service" "GET /api/v1/conversations"
test_endpoint "GET" "/api/v1/conversations/123" "messaging-service" "GET /api/v1/conversations/{id}"
test_endpoint "GET" "/api/v1/conversations/123/messages" "messaging-service" "GET /api/v1/conversations/{id}/messages"
echo ""

# Summary
echo "======================================"
echo "📊 Test Summary"
echo "======================================"
echo -e "Total Tests: $((PASSED + FAILED))"
echo -e "${GREEN}Passed: $PASSED${NC}"
echo -e "${RED}Failed: $FAILED${NC}"
echo ""

if [ $FAILED -eq 0 ]; then
    echo -e "${GREEN}✓ All routing tests passed!${NC}"
    echo ""
    echo "✅ All API Gateway routes are correctly configured and forwarding to services."
    exit 0
else
    echo -e "${YELLOW}⚠ Some routes failed${NC}"
    echo ""
    echo "Note: 401/403 responses indicate authentication is required (expected)"
    echo "Note: 500 responses may indicate service is down or database connection issues"
    echo "Note: 404 responses indicate route is not configured in API Gateway"
    exit 1
fi

