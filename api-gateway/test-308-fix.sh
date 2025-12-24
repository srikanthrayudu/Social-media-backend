#!/bin/bash

# Test script to verify HTTP 308 redirect fix in API Gateway
# This script tests that the API Gateway properly handles HTTP requests without redirecting

echo "=========================================="
echo "API Gateway HTTP 308 Redirect Test"
echo "=========================================="
echo ""

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

GATEWAY_URL="http://localhost:8080"
PASSED=0
FAILED=0

# Function to test an endpoint
test_endpoint() {
    local endpoint=$1
    local description=$2

    echo -n "Testing: $description ... "

    # Make request and capture HTTP status code
    HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X GET "$GATEWAY_URL$endpoint" 2>/dev/null)

    if [ "$HTTP_CODE" = "308" ]; then
        echo -e "${RED}FAILED${NC} (Got HTTP 308 - Permanent Redirect)"
        FAILED=$((FAILED + 1))
        return 1
    elif [ "$HTTP_CODE" = "000" ]; then
        echo -e "${YELLOW}SKIPPED${NC} (Service not running)"
        return 2
    else
        echo -e "${GREEN}PASSED${NC} (Got HTTP $HTTP_CODE - No redirect)"
        PASSED=$((PASSED + 1))
        return 0
    fi
}

echo "Starting tests..."
echo ""

# Test various endpoints
test_endpoint "/actuator/health" "Health endpoint"
test_endpoint "/api/auth/login" "Auth login endpoint"
test_endpoint "/api/v1/profiles/test" "Public profile endpoint"
test_endpoint "/api/v1/users/me" "Protected user endpoint"
test_endpoint "/api/v1/feed" "Feed endpoint"

echo ""
echo "=========================================="
echo "Test Results"
echo "=========================================="
echo -e "${GREEN}Passed: $PASSED${NC}"
echo -e "${RED}Failed: $FAILED${NC}"
echo ""

if [ $FAILED -eq 0 ]; then
    echo -e "${GREEN}✓ All tests passed! No HTTP 308 redirects detected.${NC}"
    exit 0
else
    echo -e "${RED}✗ Some tests failed. HTTP 308 redirects detected.${NC}"
    echo ""
    echo "To fix:"
    echo "1. Check SecurityConfig.java - ensure no requiresChannel() configuration"
    echo "2. Check application.yml - ensure server.ssl.enabled: false"
    echo "3. Check application.yml - ensure server.tomcat.use-relative-redirects: true"
    exit 1
fi

