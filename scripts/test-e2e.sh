#!/bin/bash

# ============================================
# End-to-End API Testing Script
# Tests all major functionalities
# ============================================

set -e

GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

BASE_URL="http://localhost:8080"
TOTAL_TESTS=0
PASSED_TESTS=0
FAILED_TESTS=0

echo "=========================================="
echo "API End-to-End Testing"
echo "=========================================="
echo ""

# Function to run test
run_test() {
    local test_name=$1
    local command=$2
    local expected_pattern=$3

    TOTAL_TESTS=$((TOTAL_TESTS + 1))

    echo -n "Test $TOTAL_TESTS: $test_name ... "

    RESULT=$(eval "$command" 2>&1)

    if echo "$RESULT" | grep -q "$expected_pattern"; then
        echo -e "${GREEN}PASS${NC}"
        PASSED_TESTS=$((PASSED_TESTS + 1))
        return 0
    else
        echo -e "${RED}FAIL${NC}"
        echo "  Expected pattern: $expected_pattern"
        echo "  Got: ${RESULT:0:100}..."
        FAILED_TESTS=$((FAILED_TESTS + 1))
        return 1
    fi
}

echo "1. Testing Authentication Service"
echo "-------------------------------------------"

# Test 1: Register new user
TIMESTAMP=$(date +%s)
TEST_USER="testuser_$TIMESTAMP"
run_test "Register new user" \
    "curl -s -X POST $BASE_URL/auth/register \
      -H 'Content-Type: application/json' \
      -d '{\"username\":\"$TEST_USER\",\"email\":\"$TEST_USER@test.com\",\"password\":\"Test@123\"}'" \
    "id"

# Test 2: Login with demo user
run_test "Login with demo user" \
    "curl -s -X POST $BASE_URL/auth/login \
      -H 'Content-Type: application/json' \
      -d '{\"username\":\"demo_user\",\"password\":\"demo123\"}'" \
    "token"

# Get JWT token for subsequent tests
TOKEN=$(curl -s -X POST $BASE_URL/auth/login \
    -H 'Content-Type: application/json' \
    -d '{"username":"demo_user","password":"demo123"}' | grep -o '"token":"[^"]*"' | cut -d'"' -f4)

echo ""
echo "2. Testing User Service"
echo "-------------------------------------------"

# Test 3: Get user profile
run_test "Get user profile" \
    "curl -s -H 'Authorization: Bearer $TOKEN' $BASE_URL/users/username/demo_user" \
    "demo_user"

# Test 4: Get user quota
run_test "Get user quota" \
    "curl -s -H 'Authorization: Bearer $TOKEN' $BASE_URL/users/demo_user/quota" \
    "maxVideoSize"

echo ""
echo "3. Testing Media Service"
echo "-------------------------------------------"

# Test 5: Get media feed
run_test "Get media feed" \
    "curl -s $BASE_URL/media/reels/feed?page=0&size=10" \
    "\\["

# Test 6: Media health check
run_test "Media service health" \
    "curl -s $BASE_URL/media/actuator/health" \
    "UP"

echo ""
echo "4. Testing Feed Service"
echo "-------------------------------------------"

# Test 7: Get personalized feed
run_test "Get personalized feed" \
    "curl -s -H 'Authorization: Bearer $TOKEN' $BASE_URL/feed/personalized?page=0&size=10" \
    "\\["

# Test 8: Get trending content
run_test "Get trending content" \
    "curl -s $BASE_URL/feed/trending?page=0&size=10" \
    "\\["

echo ""
echo "5. Testing Messaging Service"
echo "-------------------------------------------"

# Test 9: Get conversation list
run_test "Get conversations" \
    "curl -s -H 'Authorization: Bearer $TOKEN' $BASE_URL/messages/conversations" \
    "\\["

# Test 10: Messaging health check
run_test "Messaging service health" \
    "curl -s $BASE_URL/messages/actuator/health" \
    "UP"

echo ""
echo "6. Testing Infrastructure"
echo "-------------------------------------------"

# Test 11: Eureka health
run_test "Eureka Server health" \
    "curl -s http://localhost:8761/actuator/health" \
    "UP"

# Test 12: API Gateway health
run_test "API Gateway health" \
    "curl -s http://localhost:8080/actuator/health" \
    "UP"

echo ""
echo "=========================================="
echo "Test Summary"
echo "=========================================="
echo ""
echo "Total Tests:  $TOTAL_TESTS"
echo -e "Passed:       ${GREEN}$PASSED_TESTS${NC}"
echo -e "Failed:       ${RED}$FAILED_TESTS${NC}"

if [ $FAILED_TESTS -eq 0 ]; then
    echo ""
    echo -e "${GREEN}✓ All tests passed!${NC}"
    exit 0
else
    echo ""
    echo -e "${RED}✗ Some tests failed${NC}"
    echo "Check the output above for details"
    exit 1
fi

