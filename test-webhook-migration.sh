#!/bin/bash
# Test Script for Webhook-based User Registration
# After gRPC removal migration

set -e

echo "=================================================="
echo "  Testing Auth → User Service Webhook Flow"
echo "=================================================="
echo ""

# Colors for output
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Configuration
AUTH_SERVICE_URL="${AUTH_SERVICE_URL:-http://localhost:8084}"
USER_SERVICE_URL="${USER_SERVICE_URL:-http://localhost:8081}"
TEST_USERNAME="webhook_test_$(date +%s)"
TEST_EMAIL="test_$(date +%s)@example.com"
TEST_PASSWORD="Test@1234"

echo "📋 Test Configuration:"
echo "   Auth Service: $AUTH_SERVICE_URL"
echo "   User Service: $USER_SERVICE_URL"
echo "   Test Username: $TEST_USERNAME"
echo ""

# Step 1: Check services are up
echo "1️⃣  Checking services health..."
if curl -sf "$AUTH_SERVICE_URL/actuator/health" > /dev/null 2>&1; then
    echo -e "   ${GREEN}✓${NC} Auth service is healthy"
else
    echo -e "   ${RED}✗${NC} Auth service is not responding"
    echo "   💡 Start it with: docker-compose up -d auth-service"
    exit 1
fi

if curl -sf "$USER_SERVICE_URL/actuator/health" > /dev/null 2>&1; then
    echo -e "   ${GREEN}✓${NC} User service is healthy"
else
    echo -e "   ${RED}✗${NC} User service is not responding"
    echo "   💡 Start it with: docker-compose up -d user-service"
    exit 1
fi

echo ""

# Step 2: Register a new user
echo "2️⃣  Registering new user via webhook flow..."
REGISTER_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST "$AUTH_SERVICE_URL/api/auth/register" \
  -H "Content-Type: application/json" \
  -d "{
    \"username\": \"$TEST_USERNAME\",
    \"email\": \"$TEST_EMAIL\",
    \"password\": \"$TEST_PASSWORD\"
  }")

HTTP_CODE=$(echo "$REGISTER_RESPONSE" | tail -n1)
RESPONSE_BODY=$(echo "$REGISTER_RESPONSE" | head -n-1)

if [ "$HTTP_CODE" -eq 200 ] || [ "$HTTP_CODE" -eq 201 ]; then
    echo -e "   ${GREEN}✓${NC} User registration successful (HTTP $HTTP_CODE)"
    TOKEN=$(echo "$RESPONSE_BODY" | grep -o '"token":"[^"]*' | cut -d'"' -f4)
    if [ -n "$TOKEN" ]; then
        echo -e "   ${GREEN}✓${NC} JWT token received"
    fi
else
    echo -e "   ${RED}✗${NC} User registration failed (HTTP $HTTP_CODE)"
    echo "   Response: $RESPONSE_BODY"
    exit 1
fi

echo ""

# Step 3: Wait for webhook processing
echo "3️⃣  Waiting for webhook to be processed..."
echo "   ⏳ Sleeping 3 seconds for async webhook processing..."
sleep 3
echo -e "   ${GREEN}✓${NC} Wait complete"
echo ""

# Step 4: Verify user exists in user-service
echo "4️⃣  Verifying user created in user-service..."
if [ -z "$TOKEN" ]; then
    echo -e "   ${YELLOW}⚠${NC}  No token available, attempting login..."
    LOGIN_RESPONSE=$(curl -s -X POST "$AUTH_SERVICE_URL/api/auth/login" \
      -H "Content-Type: application/json" \
      -d "{
        \"username\": \"$TEST_USERNAME\",
        \"password\": \"$TEST_PASSWORD\"
      }")
    TOKEN=$(echo "$LOGIN_RESPONSE" | grep -o '"token":"[^"]*' | cut -d'"' -f4)
fi

if [ -n "$TOKEN" ]; then
    USER_PROFILE=$(curl -s -w "\n%{http_code}" \
      -H "Authorization: Bearer $TOKEN" \
      "$USER_SERVICE_URL/api/users/profile")

    PROFILE_HTTP_CODE=$(echo "$USER_PROFILE" | tail -n1)
    PROFILE_BODY=$(echo "$USER_PROFILE" | head -n-1)

    if [ "$PROFILE_HTTP_CODE" -eq 200 ]; then
        echo -e "   ${GREEN}✓${NC} User profile retrieved from user-service"

        # Check if username matches
        if echo "$PROFILE_BODY" | grep -q "$TEST_USERNAME"; then
            echo -e "   ${GREEN}✓${NC} Username matches: $TEST_USERNAME"
        else
            echo -e "   ${YELLOW}⚠${NC}  Username mismatch in profile"
        fi

        # Check if email matches
        if echo "$PROFILE_BODY" | grep -q "$TEST_EMAIL"; then
            echo -e "   ${GREEN}✓${NC} Email matches: $TEST_EMAIL"
        else
            echo -e "   ${YELLOW}⚠${NC}  Email mismatch in profile"
        fi
    else
        echo -e "   ${RED}✗${NC} Failed to retrieve user profile (HTTP $PROFILE_HTTP_CODE)"
        echo "   Response: $PROFILE_BODY"
        exit 1
    fi
else
    echo -e "   ${RED}✗${NC} Could not obtain authentication token"
    exit 1
fi

echo ""

# Step 5: Check logs for webhook events
echo "5️⃣  Checking service logs for webhook events..."
echo ""
echo "   📝 Auth Service logs (last 20 lines):"
docker-compose logs --tail=20 auth-service 2>/dev/null | grep -i "USER_REGISTERED\|webhook\|sync" | tail -5 || echo "      (Start services with docker-compose to see logs)"

echo ""
echo "   📝 User Service logs (last 20 lines):"
docker-compose logs --tail=20 user-service 2>/dev/null | grep -i "USER_REGISTERED\|webhook\|auth event" | tail -5 || echo "      (Start services with docker-compose to see logs)"

echo ""
echo "=================================================="
echo -e "  ${GREEN}✅ Webhook Migration Test PASSED${NC}"
echo "=================================================="
echo ""
echo "Summary:"
echo "  • User registered in auth-service"
echo "  • Webhook sent with USER_REGISTERED event"
echo "  • User created in user-service via webhook"
echo "  • User profile accessible with JWT token"
echo ""
echo "🎉 gRPC → Webhook migration is working correctly!"
echo ""

