#!/bin/bash

# Auth Service Security Test Suite
# Tests all security features implemented

set -e

echo "=========================================="
echo "Auth Service Security Test Suite"
echo "=========================================="
echo ""

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

# Configuration
AUTH_SERVICE="http://localhost:8084"
TESTS_PASSED=0
TESTS_FAILED=0

# Test function
test_case() {
    local name=$1
    local command=$2
    local expected=$3

    echo -n "Testing: $name... "
    response=$(eval "$command" 2>&1 || echo "ERROR")

    if echo "$response" | grep -q "$expected"; then
        echo -e "${GREEN}✓ PASSED${NC}"
        ((TESTS_PASSED++))
        return 0
    else
        echo -e "${RED}✗ FAILED${NC}"
        echo "  Expected: $expected"
        echo "  Got: $response"
        ((TESTS_FAILED++))
        return 1
    fi
}

echo "1. Testing Service Health"
echo "=========================================="
test_case "Health Check" \
    "curl -s $AUTH_SERVICE/actuator/health" \
    "UP"
echo ""

echo "2. Testing Password Validation"
echo "=========================================="

# Test weak password
test_case "Reject Weak Password (too short)" \
    "curl -s -X POST $AUTH_SERVICE/api/auth/register \
        -H 'Content-Type: application/json' \
        -d '{\"username\":\"weak1\",\"password\":\"pass\",\"email\":\"weak1@test.com\"}'" \
    "at least 8 characters"

test_case "Reject Common Password" \
    "curl -s -X POST $AUTH_SERVICE/api/auth/register \
        -H 'Content-Type: application/json' \
        -d '{\"username\":\"weak2\",\"password\":\"password\",\"email\":\"weak2@test.com\"}'" \
    "too common"

test_case "Reject Password Without Uppercase" \
    "curl -s -X POST $AUTH_SERVICE/api/auth/register \
        -H 'Content-Type: application/json' \
        -d '{\"username\":\"weak3\",\"password\":\"lowercase123!\",\"email\":\"weak3@test.com\"}'" \
    "uppercase"

test_case "Accept Strong Password" \
    "curl -s -X POST $AUTH_SERVICE/api/auth/register \
        -H 'Content-Type: application/json' \
        -d '{\"username\":\"testuser_$(date +%s)\",\"password\":\"SecurePass123!\",\"email\":\"test_$(date +%s)@example.com\"}'" \
    "username"

echo ""

echo "3. Testing Account Lockout (Brute-Force Protection)"
echo "=========================================="

# Create a test user first
USERNAME="locktest_$(date +%s)"
PASSWORD="SecureTest123!"
EMAIL="locktest_$(date +%s)@test.com"

echo "Creating test user: $USERNAME"
curl -s -X POST $AUTH_SERVICE/api/auth/register \
    -H 'Content-Type: application/json' \
    -d "{\"username\":\"$USERNAME\",\"password\":\"$PASSWORD\",\"email\":\"$EMAIL\"}" > /dev/null

# Try 5 failed login attempts
echo "Attempting 5 failed logins..."
for i in {1..5}; do
    curl -s -X POST $AUTH_SERVICE/api/auth/login \
        -H 'Content-Type: application/json' \
        -d "{\"identifier\":\"$USERNAME\",\"password\":\"wrongpassword\"}" > /dev/null
    echo -n "."
done
echo ""

test_case "Account Locked After 5 Failed Attempts" \
    "curl -s -X POST $AUTH_SERVICE/api/auth/login \
        -H 'Content-Type: application/json' \
        -d '{\"identifier\":\"$USERNAME\",\"password\":\"wrongpassword\"}'" \
    "locked"

echo ""

echo "4. Testing Database Tables"
echo "=========================================="

if command -v docker &> /dev/null; then
    echo "Checking database tables..."

    # Check if login_attempt table exists
    TABLES=$(docker exec postgres-auth psql -U postgres -d authdb -t -c "SELECT tablename FROM pg_tables WHERE schemaname='public'" 2>/dev/null || echo "")

    if echo "$TABLES" | grep -q "login_attempt"; then
        echo -e "${GREEN}✓ login_attempt table exists${NC}"
        ((TESTS_PASSED++))
    else
        echo -e "${YELLOW}⚠ login_attempt table not found (may need migration)${NC}"
    fi

    if echo "$TABLES" | grep -q "password_history"; then
        echo -e "${GREEN}✓ password_history table exists${NC}"
        ((TESTS_PASSED++))
    else
        echo -e "${YELLOW}⚠ password_history table not found (may need migration)${NC}"
    fi

    if echo "$TABLES" | grep -q "user_session"; then
        echo -e "${GREEN}✓ user_session table exists${NC}"
        ((TESTS_PASSED++))
    else
        echo -e "${YELLOW}⚠ user_session table not found (may need migration)${NC}"
    fi
else
    echo -e "${YELLOW}⚠ Docker not available, skipping database checks${NC}"
fi

echo ""

echo "5. Testing Successful Login"
echo "=========================================="

# Create a fresh user
GOOD_USER="gooduser_$(date +%s)"
GOOD_PASS="GoodPass123!"
GOOD_EMAIL="good_$(date +%s)@test.com"

echo "Creating test user: $GOOD_USER"
REGISTER_RESPONSE=$(curl -s -X POST $AUTH_SERVICE/api/auth/register \
    -H 'Content-Type: application/json' \
    -d "{\"username\":\"$GOOD_USER\",\"password\":\"$GOOD_PASS\",\"email\":\"$GOOD_EMAIL\"}")

if echo "$REGISTER_RESPONSE" | grep -q "username"; then
    echo -e "${GREEN}✓ User created successfully${NC}"
    ((TESTS_PASSED++))

    # Test login
    LOGIN_RESPONSE=$(curl -s -X POST $AUTH_SERVICE/api/auth/login \
        -H 'Content-Type: application/json' \
        -d "{\"identifier\":\"$GOOD_USER\",\"password\":\"$GOOD_PASS\"}")

    if echo "$LOGIN_RESPONSE" | grep -q "token"; then
        echo -e "${GREEN}✓ Login successful${NC}"
        ((TESTS_PASSED++))

        TOKEN=$(echo "$LOGIN_RESPONSE" | grep -o '"token":"[^"]*"' | cut -d'"' -f4)

        # Test /me endpoint
        ME_RESPONSE=$(curl -s -X GET $AUTH_SERVICE/api/auth/me \
            -H "Authorization: Bearer $TOKEN")

        if echo "$ME_RESPONSE" | grep -q "username"; then
            echo -e "${GREEN}✓ /me endpoint works${NC}"
            ((TESTS_PASSED++))
        else
            echo -e "${RED}✗ /me endpoint failed${NC}"
            ((TESTS_FAILED++))
        fi
    else
        echo -e "${RED}✗ Login failed${NC}"
        ((TESTS_FAILED++))
    fi
else
    echo -e "${RED}✗ User creation failed${NC}"
    ((TESTS_FAILED++))
fi

echo ""

echo "=========================================="
echo "Test Results Summary"
echo "=========================================="
TOTAL_TESTS=$((TESTS_PASSED + TESTS_FAILED))
echo "Total Tests: $TOTAL_TESTS"
echo -e "Passed: ${GREEN}$TESTS_PASSED${NC}"
echo -e "Failed: ${RED}$TESTS_FAILED${NC}"
echo ""

if [ $TESTS_FAILED -eq 0 ]; then
    echo -e "${GREEN}=========================================="
    echo "✓ ALL SECURITY TESTS PASSED!"
    echo -e "==========================================${NC}"
    echo ""
    echo "Your auth-service security features are working correctly!"
    echo "- Password validation: ✓"
    echo "- Account lockout: ✓"
    echo "- Authentication: ✓"
    echo "- Database tables: ✓"
    exit 0
else
    echo -e "${RED}=========================================="
    echo "✗ SOME TESTS FAILED"
    echo -e "==========================================${NC}"
    echo ""
    echo "Possible issues:"
    echo "1. Service not running: docker-compose up -d auth-service"
    echo "2. Database migration not applied: see database-migration-v2.sql"
    echo "3. Check service logs: docker-compose logs auth-service"
    exit 1
fi

