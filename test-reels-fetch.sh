#!/bin/bash

# Test Script: Fetch Reels through API Gateway to Feed Service
# Tests the complete flow with demo credentials

set -e

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
NC='\033[0m'

echo -e "${BLUE}╔════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║   Test: Fetch Reels via API Gateway → Feed Service        ║${NC}"
echo -e "${BLUE}║   Using Demo Credentials                                   ║${NC}"
echo -e "${BLUE}╚════════════════════════════════════════════════════════════╝${NC}"
echo ""

# Configuration
API_GATEWAY_URL="http://localhost:8080"
AUTH_SERVICE_URL="http://localhost:8084"
FEED_SERVICE_URL="http://localhost:8083"
DEMO_USERNAME="demotest"
DEMO_EMAIL="demotest@example.com"
DEMO_PASSWORD="Demo@test1"

# Step 1: Check if services are running
echo -e "${CYAN}Step 1: Checking Service Health${NC}"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

check_service() {
    local name=$1
    local url=$2

    echo -n "  Checking $name... "
    if curl -s -f "$url/actuator/health" > /dev/null 2>&1; then
        echo -e "${GREEN}✓ UP${NC}"
        return 0
    else
        echo -e "${RED}✗ DOWN${NC}"
        return 1
    fi
}

# Check services
SERVICES_OK=true
check_service "API Gateway" "$API_GATEWAY_URL" || SERVICES_OK=false
check_service "Auth Service" "$AUTH_SERVICE_URL" || SERVICES_OK=false
check_service "Feed Service" "$FEED_SERVICE_URL" || SERVICES_OK=false

if [ "$SERVICES_OK" = false ]; then
    echo ""
    echo -e "${RED}✗ Some services are not running!${NC}"
    echo ""
    echo "Please start the services first using:"
    echo "  docker-compose up -d"
    echo "  or"
    echo "  ./scripts/startup-with-demo.sh"
    echo ""
    exit 1
fi

echo ""

# Step 2: Login with demo credentials
echo -e "${CYAN}Step 2: Authenticating with Demo Credentials${NC}"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "  Username: $DEMO_USERNAME"
echo "  Password: $DEMO_PASSWORD"
echo ""

# Try login
LOGIN_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST \
    "${API_GATEWAY_URL}/api/v1/auth/login" \
    -H "Content-Type: application/json" \
    -d "{\"username\":\"${DEMO_USERNAME}\",\"password\":\"${DEMO_PASSWORD}\"}")

HTTP_CODE=$(echo "$LOGIN_RESPONSE" | tail -n1)
RESPONSE_BODY=$(echo "$LOGIN_RESPONSE" | sed '$d')

if [ "$HTTP_CODE" = "200" ]; then
    echo -e "${GREEN}✓ Login successful!${NC}"

    # Extract token and userId
    TOKEN=$(echo "$RESPONSE_BODY" | grep -o '"token":"[^"]*' | cut -d'"' -f4)
    USER_ID=$(echo "$RESPONSE_BODY" | grep -o '"userId":[0-9]*' | cut -d':' -f2)

    echo "  Token: ${TOKEN:0:20}..."
    echo "  User ID: $USER_ID"
    echo ""
else
    echo -e "${RED}✗ Login failed! HTTP $HTTP_CODE${NC}"
    echo ""
    echo "Response:"
    echo "$RESPONSE_BODY" | head -10
    echo ""

    # Check if demo user exists
    echo -e "${YELLOW}Checking if demo user was created...${NC}"
    docker logs auth-service 2>&1 | grep -i "demo user created" || echo "Demo user creation log not found"
    echo ""
    exit 1
fi

# Step 3: Fetch reels through API Gateway
echo -e "${CYAN}Step 3: Fetching Reels through API Gateway${NC}"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "  Endpoint: GET ${API_GATEWAY_URL}/api/v1/feed"
echo "  User ID: $USER_ID"
echo "  Count: 10"
echo ""

REELS_RESPONSE=$(curl -s -w "\n%{http_code}" -X GET \
    "${API_GATEWAY_URL}/api/v1/feed?userId=${USER_ID}&count=10" \
    -H "Authorization: Bearer ${TOKEN}" \
    -H "Accept: application/json")

HTTP_CODE=$(echo "$REELS_RESPONSE" | tail -n1)
RESPONSE_BODY=$(echo "$REELS_RESPONSE" | sed '$d')

if [ "$HTTP_CODE" = "200" ]; then
    echo -e "${GREEN}✓ Reels fetched successfully! HTTP $HTTP_CODE${NC}"
    echo ""

    # Parse and display results
    REEL_COUNT=$(echo "$RESPONSE_BODY" | grep -o '"reelId":' | wc -l)

    echo -e "${GREEN}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo -e "${GREEN}  Successfully retrieved $REEL_COUNT reels${NC}"
    echo -e "${GREEN}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo ""

    # Display first few reels
    echo "Sample Reels:"
    echo "$RESPONSE_BODY" | python3 -m json.tool 2>/dev/null | head -50 || echo "$RESPONSE_BODY" | head -50

    echo ""
    echo -e "${CYAN}Full response saved to: reels-response.json${NC}"
    echo "$RESPONSE_BODY" | python3 -m json.tool 2>/dev/null > reels-response.json || echo "$RESPONSE_BODY" > reels-response.json

elif [ "$HTTP_CODE" = "404" ]; then
    echo -e "${YELLOW}⚠ No reels found or endpoint not available (HTTP 404)${NC}"
    echo ""
    echo "This could mean:"
    echo "  1. No reels exist in the database yet"
    echo "  2. The feed service routing is not configured"
    echo ""
    echo "Response:"
    echo "$RESPONSE_BODY"

elif [ "$HTTP_CODE" = "403" ]; then
    echo -e "${RED}✗ Access denied! HTTP 403${NC}"
    echo ""
    echo "Response:"
    echo "$RESPONSE_BODY"
    echo ""
    echo "This could mean:"
    echo "  1. Token is invalid or expired"
    echo "  2. User does not have permission to access this endpoint"
    echo "  3. Security configuration issue"

else
    echo -e "${RED}✗ Request failed! HTTP $HTTP_CODE${NC}"
    echo ""
    echo "Response:"
    echo "$RESPONSE_BODY"
fi

echo ""

# Step 4: Test direct access to Feed Service (for comparison)
echo -e "${CYAN}Step 4: Testing Direct Feed Service Access (for comparison)${NC}"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "  Endpoint: GET ${FEED_SERVICE_URL}/v1/feed"
echo ""

DIRECT_RESPONSE=$(curl -s -w "\n%{http_code}" -X GET \
    "${FEED_SERVICE_URL}/v1/feed?userId=${USER_ID}&count=10" \
    -H "Accept: application/json")

HTTP_CODE=$(echo "$DIRECT_RESPONSE" | tail -n1)
RESPONSE_BODY=$(echo "$DIRECT_RESPONSE" | sed '$d')

if [ "$HTTP_CODE" = "200" ]; then
    REEL_COUNT=$(echo "$RESPONSE_BODY" | grep -o '"reelId":' | wc -l)
    echo -e "${GREEN}✓ Direct access successful! Retrieved $REEL_COUNT reels (HTTP $HTTP_CODE)${NC}"
elif [ "$HTTP_CODE" = "404" ]; then
    echo -e "${YELLOW}⚠ No reels found (HTTP 404)${NC}"
else
    echo -e "${YELLOW}⚠ Direct access returned HTTP $HTTP_CODE${NC}"
    echo "Response: $RESPONSE_BODY" | head -3
fi

echo ""

# Step 5: Check if reels exist in the database
echo -e "${CYAN}Step 5: Checking Reels in Database${NC}"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

# Check Feed Service database for reels
# Use podman if docker is not available
CONTAINER_CMD="docker"
which podman > /dev/null 2>&1 && CONTAINER_CMD="podman"

REEL_COUNT=$($CONTAINER_CMD exec postgres-media psql -U postgres -d mediadb -t -c "SELECT COUNT(*) FROM media WHERE media_type = 'VIDEO';" 2>/dev/null | tr -d ' ' || echo "0")

if [ "$REEL_COUNT" -gt 0 ]; then
    echo -e "${GREEN}✓ Found $REEL_COUNT videos in media database${NC}"

    # Get sample reel info
    echo ""
    echo "Sample reels from database:"
    $CONTAINER_CMD exec postgres-media psql -U postgres -d mediadb -c "SELECT media_id, user_id, title, media_type, created_at FROM media WHERE media_type = 'VIDEO' LIMIT 5;" 2>/dev/null || echo "Could not fetch sample data"
else
    echo -e "${YELLOW}⚠ No videos/reels found in database${NC}"
    echo ""
    echo "To populate the database with reels, you can:"
    echo "  1. Use the content generator: cd content-generator-testing && ./run-200-reels.sh"
    echo "  2. Upload reels via API: POST /api/v1/media/upload"
fi

echo ""

# Summary
echo -e "${BLUE}╔════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║   Test Summary                                             ║${NC}"
echo -e "${BLUE}╚════════════════════════════════════════════════════════════╝${NC}"
echo ""
echo "✓ Services Health: OK"
echo "✓ Authentication: Successful"
echo "✓ API Gateway → Feed Service: $([[ "$HTTP_CODE" == "200" ]] && echo "Success" || echo "Check output above")"
echo "✓ Reels in Database: $REEL_COUNT videos"
echo ""

if [ "$REEL_COUNT" -eq 0 ]; then
    echo -e "${YELLOW}Next Steps:${NC}"
    echo "  The system is working, but no reels exist yet."
    echo "  To populate with test data, run:"
    echo ""
    echo "    cd content-generator-testing"
    echo "    ./run-200-reels.sh"
    echo ""
fi

echo "Test completed!"
echo ""

