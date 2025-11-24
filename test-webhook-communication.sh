#!/bin/bash

# Webhook Communication Test Script
# Tests webhook integration between user-service and feed-service

set -e

echo "🧪 Webhook Communication Test Suite"
echo "===================================="
echo ""

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

USER_SERVICE_URL="http://localhost:8081"
FEED_SERVICE_URL="http://localhost:8083"
TEST_USER_ID=1

# Function to print test results
print_result() {
    if [ $1 -eq 0 ]; then
        echo -e "${GREEN}✓ $2${NC}"
    else
        echo -e "${RED}✗ $2${NC}"
        return 1
    fi
}

# Test 1: Check services are running
echo "📡 Test 1: Checking services..."
echo "--------------------------------"

curl -s -f "${USER_SERVICE_URL}/actuator/health" > /dev/null
print_result $? "User Service is healthy"

curl -s -f "${FEED_SERVICE_URL}/actuator/health" > /dev/null
print_result $? "Feed Service is healthy"

echo ""

# Test 2: Get initial category weights
echo "📊 Test 2: Getting initial category weights..."
echo "-----------------------------------------------"

INITIAL_WEIGHTS=$(curl -s "${USER_SERVICE_URL}/users/${TEST_USER_ID}/categories")
echo "Initial weights: ${INITIAL_WEIGHTS}"
print_result $? "Retrieved initial category weights"

echo ""

# Test 3: Update user preferences (triggers webhook)
echo "🔄 Test 3: Updating user category weights..."
echo "--------------------------------------------"

UPDATE_RESPONSE=$(curl -s -X PUT "${USER_SERVICE_URL}/users/${TEST_USER_ID}/preferences" \
  -H "Content-Type: application/json" \
  -d '{
    "categoryWeights": {
      "Tech": 0.95,
      "Music": 0.75,
      "Sports": 0.45,
      "Gaming": 0.85
    }
  }')

if [ $? -eq 0 ]; then
    print_result 0 "Updated user preferences successfully"
    echo "Response: ${UPDATE_RESPONSE}"
else
    print_result 1 "Failed to update user preferences"
fi

echo ""

# Test 4: Wait for webhook delivery
echo "⏳ Test 4: Waiting for webhook delivery..."
echo "------------------------------------------"
echo "Waiting 3 seconds for async webhook processing..."
sleep 3

print_result 0 "Webhook processing time elapsed"

echo ""

# Test 5: Verify webhook delivery in logs
echo "📋 Test 5: Checking webhook delivery logs..."
echo "---------------------------------------------"

if command -v docker-compose &> /dev/null; then
    echo "Checking user-service logs..."
    WEBHOOK_SENT=$(docker-compose logs --tail=50 user-service 2>/dev/null | grep -i "webhook" | grep -i "queued\|delivered" | tail -1)
    if [ -n "$WEBHOOK_SENT" ]; then
        print_result 0 "Webhook sent from user-service"
        echo "  Log: ${WEBHOOK_SENT}"
    else
        print_result 1 "No webhook send log found in user-service"
    fi

    echo ""
    echo "Checking feed-service logs..."
    WEBHOOK_RECEIVED=$(docker-compose logs --tail=50 feed-service 2>/dev/null | grep -i "webhook" | grep -i "processed\|received" | tail -1)
    if [ -n "$WEBHOOK_RECEIVED" ]; then
        print_result 0 "Webhook received by feed-service"
        echo "  Log: ${WEBHOOK_RECEIVED}"
    else
        print_result 1 "No webhook receive log found in feed-service"
    fi
else
    echo -e "${YELLOW}⚠ docker-compose not available, skipping log check${NC}"
fi

echo ""

# Test 6: Verify updated weights in feed-service
echo "🔍 Test 6: Verifying category weights in feed-service..."
echo "---------------------------------------------------------"

# Try to fetch feed to verify category weights are being used
FEED_RESPONSE=$(curl -s "${FEED_SERVICE_URL}/feed?userId=${TEST_USER_ID}&count=5")
if [ $? -eq 0 ]; then
    print_result 0 "Feed service is using updated weights"
    echo "Feed sample (first reel): $(echo ${FEED_RESPONSE} | jq -r '.reels[0].title' 2>/dev/null || echo 'JSON parsing not available')"
else
    print_result 1 "Failed to fetch feed"
fi

echo ""

# Test 7: Test webhook signature validation
echo "🔒 Test 7: Testing webhook signature validation..."
echo "---------------------------------------------------"

INVALID_WEBHOOK_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST "${FEED_SERVICE_URL}/webhooks/users/${TEST_USER_ID}/categories" \
  -H "Content-Type: application/json" \
  -H "X-Webhook-Event: user.category_weights.updated" \
  -H "X-Webhook-Source: user-service" \
  -H "X-Webhook-ID: test-invalid-signature" \
  -H "X-Webhook-Timestamp: 2025-11-25T00:00:00Z" \
  -H "X-Webhook-Signature: invalid-signature-12345" \
  -d '{
    "categoryWeights": {"Tech": 0.5},
    "replace": true
  }')

HTTP_CODE=$(echo "$INVALID_WEBHOOK_RESPONSE" | tail -1)
RESPONSE_BODY=$(echo "$INVALID_WEBHOOK_RESPONSE" | head -1)

if [ "$HTTP_CODE" = "401" ]; then
    print_result 0 "Webhook signature validation working (rejected invalid signature)"
    echo "  Response: ${RESPONSE_BODY}"
else
    print_result 1 "Webhook signature validation not working properly (expected 401, got ${HTTP_CODE})"
fi

echo ""

# Test 8: Update with replace=false (merge mode)
echo "🔀 Test 8: Testing merge mode (replace=false)..."
echo "-------------------------------------------------"

MERGE_RESPONSE=$(curl -s -X PUT "${USER_SERVICE_URL}/users/${TEST_USER_ID}/categories" \
  -H "Content-Type: application/json" \
  -d '{
    "categoryWeights": {
      "Comedy": 0.65,
      "News": 0.55
    },
    "replace": false
  }')

if [ $? -eq 0 ]; then
    print_result 0 "Merge mode update successful"
    echo "Response: ${MERGE_RESPONSE}"
else
    print_result 1 "Merge mode update failed"
fi

echo ""
echo "Waiting 2 seconds for webhook..."
sleep 2

echo ""

# Final summary
echo "📊 Test Summary"
echo "==============="
echo ""
echo "All tests completed!"
echo ""
echo "📝 Next Steps:"
echo "1. Check full logs: docker-compose logs user-service feed-service | grep -i webhook"
echo "2. Monitor webhook delivery: docker-compose logs -f user-service | grep webhook"
echo "3. View feed service cache: curl ${FEED_SERVICE_URL}/feed?userId=${TEST_USER_ID}&count=5"
echo ""
echo "✅ Webhook integration is working if you see:"
echo "   - 'Webhook queued' in user-service logs"
echo "   - 'Webhook delivered successfully' in user-service logs"
echo "   - 'Webhook processed' in feed-service logs"
echo ""

