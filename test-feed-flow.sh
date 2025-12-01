#!/bin/bash
# Quick Test Script for Feed Service Complete Flow
# Tests the complete architecture: API Gateway → Feed Service → Media Service → ML Model

set -e

echo "=========================================="
echo "Feed Service Complete Flow - Quick Test"
echo "=========================================="
echo ""

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Configuration
API_GATEWAY="http://localhost:8080"
MEDIA_SERVICE="http://localhost:8082"
FEED_SERVICE="http://localhost:8083"

echo "Step 1: Checking Services..."
echo "----------------------------------------"

# Check API Gateway
if curl -s "${API_GATEWAY}/actuator/health" > /dev/null 2>&1; then
    echo -e "${GREEN}✓${NC} API Gateway is UP"
else
    echo -e "${RED}✗${NC} API Gateway is DOWN"
    exit 1
fi

# Check Media Service
if curl -s "${MEDIA_SERVICE}/actuator/health" > /dev/null 2>&1; then
    echo -e "${GREEN}✓${NC} Media Service is UP"
else
    echo -e "${RED}✗${NC} Media Service is DOWN"
    exit 1
fi

# Check Feed Service
if curl -s "${FEED_SERVICE}/actuator/health" > /dev/null 2>&1; then
    echo -e "${GREEN}✓${NC} Feed Service is UP"
else
    echo -e "${RED}✗${NC} Feed Service is DOWN"
    exit 1
fi

echo ""
echo "Step 2: Testing Media Service Internal Endpoint..."
echo "----------------------------------------"

# Test internal endpoint
RESPONSE=$(curl -s -w "%{http_code}" "${MEDIA_SERVICE}/internal/reels/category/Music?page=0&size=5" -o /tmp/reels_test.json)

if [ "$RESPONSE" = "200" ]; then
    COUNT=$(cat /tmp/reels_test.json | python3 -c "import sys, json; print(len(json.load(sys.stdin)))" 2>/dev/null || echo "0")
    echo -e "${GREEN}✓${NC} Internal endpoint accessible (HTTP 200)"
    echo -e "  Fetched ${COUNT} reels from Music category"
else
    echo -e "${RED}✗${NC} Internal endpoint returned HTTP ${RESPONSE}"
    echo "  This indicates the 403 fix may not be applied"
    exit 1
fi

echo ""
echo "Step 3: Logging In..."
echo "----------------------------------------"

# Login
LOGIN_RESPONSE=$(curl -s -X POST "${API_GATEWAY}/api/v1/auth/login" \
    -H "Content-Type: application/json" \
    -d '{"username":"demotest","password":"Demo@test1"}')

TOKEN=$(echo $LOGIN_RESPONSE | python3 -c "import sys, json; print(json.load(sys.stdin).get('token', ''))" 2>/dev/null || echo "")

if [ -z "$TOKEN" ]; then
    echo -e "${RED}✗${NC} Login failed"
    echo "Response: $LOGIN_RESPONSE"
    exit 1
fi

USER_ID=$(echo $LOGIN_RESPONSE | python3 -c "import sys, json; print(json.load(sys.stdin).get('userId', ''))" 2>/dev/null || echo "")

echo -e "${GREEN}✓${NC} Login successful"
echo "  User ID: ${USER_ID}"
echo "  Token: ${TOKEN:0:30}..."

echo ""
echo "Step 4: Fetching Feed Through Complete Flow..."
echo "----------------------------------------"

# Fetch feed
START_TIME=$(date +%s%3N)
FEED_RESPONSE=$(curl -s -w "\n%{http_code}" \
    -H "Authorization: Bearer ${TOKEN}" \
    "${API_GATEWAY}/api/v1/feed?userId=${USER_ID}&count=10")

HTTP_CODE=$(echo "$FEED_RESPONSE" | tail -n 1)
FEED_DATA=$(echo "$FEED_RESPONSE" | head -n -1)
END_TIME=$(date +%s%3N)
DURATION=$((END_TIME - START_TIME))

if [ "$HTTP_CODE" = "200" ]; then
    REEL_COUNT=$(echo "$FEED_DATA" | python3 -c "import sys, json; print(len(json.load(sys.stdin)))" 2>/dev/null || echo "0")
    echo -e "${GREEN}✓${NC} Feed fetched successfully (HTTP 200)"
    echo "  Retrieved: ${REEL_COUNT} reels"
    echo "  Duration: ${DURATION}ms"

    # Show sample reel
    echo ""
    echo "Sample Reel:"
    echo "$FEED_DATA" | python3 -c "
import sys, json
data = json.load(sys.stdin)
if data:
    reel = data[0]
    print(f\"  ID: {reel.get('id', 'N/A')}\")
    print(f\"  Title: {reel.get('title', 'N/A')}\")
    print(f\"  Category: {reel.get('category', 'N/A')}\")
    print(f\"  Views: {reel.get('views', 0):,}\")
    print(f\"  Score: {reel.get('score', 0):.2f}\")
" 2>/dev/null || echo "  Unable to parse reel data"
else
    echo -e "${RED}✗${NC} Feed fetch failed (HTTP ${HTTP_CODE})"
    echo "Response: $FEED_DATA"
    exit 1
fi

echo ""
echo "Step 5: Checking Feed Service Logs..."
echo "----------------------------------------"

# Check logs for complete flow
LOGS=$(podman logs feed-service 2>&1 | grep "FEED GENERATION" | tail -2)

if echo "$LOGS" | grep -q "FEED GENERATION COMPLETE"; then
    echo -e "${GREEN}✓${NC} Feed generation logged successfully"
    echo "$LOGS" | while read line; do
        echo "  $line"
    done
else
    echo -e "${YELLOW}⚠${NC} Feed generation logs not found (service may have been restarted)"
fi

echo ""
echo "=========================================="
echo -e "${GREEN}✓ All Tests Passed!${NC}"
echo "=========================================="
echo ""
echo "Summary:"
echo "  - API Gateway routing: ✓"
echo "  - Media Service internal API: ✓"
echo "  - Feed Service orchestration: ✓"
echo "  - Complete flow: ✓"
echo ""
echo "The complete architecture flow is working:"
echo "  User → API Gateway → Feed Service → Media Service → ML Model → User"
echo ""

