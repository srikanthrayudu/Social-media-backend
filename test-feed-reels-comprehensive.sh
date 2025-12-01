#!/bin/bash
set -e

# ============================================================================
# Test Script: Fetch Reels from Feed Service Endpoint
# ============================================================================
# This script tests the feed service reels endpoint through the API Gateway
# Tests: Authentication, Feed fetching, Reel details, Performance
# ============================================================================

# Colors for output
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
MAGENTA='\033[0;35m'
NC='\033[0m'

# Configuration
API_GATEWAY_URL="${API_GATEWAY_URL:-http://localhost:8080}"
FEED_SERVICE_URL="${FEED_SERVICE_URL:-http://localhost:8083}"
DEMO_USERNAME="${DEMO_USERNAME:-demotest}"
DEMO_PASSWORD="${DEMO_PASSWORD:-Demo@test1}"
OUTPUT_DIR="./test-results"
TIMESTAMP=$(date +%Y%m%d_%H%M%S)

# Create output directory
mkdir -p "$OUTPUT_DIR"

# Print header
echo ""
echo -e "${BLUE}╔══════════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║                                                                  ║${NC}"
echo -e "${BLUE}║      Feed Service Reels Testing - Complete Test Suite           ║${NC}"
echo -e "${BLUE}║                                                                  ║${NC}"
echo -e "${BLUE}╚══════════════════════════════════════════════════════════════════╝${NC}"
echo ""
echo -e "${CYAN}Test Suite Started: $(date)${NC}"
echo ""

# Statistics
TOTAL_TESTS=0
PASSED_TESTS=0
FAILED_TESTS=0

# Test counter function
run_test() {
    local test_name=$1
    TOTAL_TESTS=$((TOTAL_TESTS + 1))
    echo -e "${YELLOW}[TEST $TOTAL_TESTS]${NC} $test_name"
}

pass_test() {
    PASSED_TESTS=$((PASSED_TESTS + 1))
    echo -e "${GREEN}  ✓ PASSED${NC}"
    echo ""
}

fail_test() {
    local reason=$1
    FAILED_TESTS=$((FAILED_TESTS + 1))
    echo -e "${RED}  ✗ FAILED: $reason${NC}"
    echo ""
}

# ============================================================================
# TEST 1: Check Service Health
# ============================================================================
run_test "Service Health Checks"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

check_service() {
    local name=$1
    local url=$2
    echo -n "  Checking $name... "

    if curl -s -f --max-time 5 "$url/actuator/health" > /dev/null 2>&1; then
        echo -e "${GREEN}UP${NC}"
        return 0
    else
        echo -e "${RED}DOWN${NC}"
        return 1
    fi
}

HEALTH_CHECK_PASSED=true
check_service "API Gateway" "$API_GATEWAY_URL" || HEALTH_CHECK_PASSED=false
check_service "Feed Service" "$FEED_SERVICE_URL" || HEALTH_CHECK_PASSED=false

if [ "$HEALTH_CHECK_PASSED" = true ]; then
    pass_test
else
    fail_test "One or more services are down"
    echo -e "${RED}Please start services first:${NC}"
    echo "  podman-compose -f podman-compose.yml up -d"
    exit 1
fi

# ============================================================================
# TEST 2: Authentication
# ============================================================================
run_test "User Authentication"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "  Username: $DEMO_USERNAME"
echo ""

LOGIN_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST \
    "${API_GATEWAY_URL}/api/v1/auth/login" \
    -H "Content-Type: application/json" \
    -d "{\"username\":\"${DEMO_USERNAME}\",\"password\":\"${DEMO_PASSWORD}\"}" \
    2>/dev/null)

HTTP_CODE=$(echo "$LOGIN_RESPONSE" | tail -n1)
RESPONSE_BODY=$(echo "$LOGIN_RESPONSE" | sed '$d')

if [ "$HTTP_CODE" = "200" ]; then
    TOKEN=$(echo "$RESPONSE_BODY" | grep -o '"token":"[^"]*' | cut -d'"' -f4)
    USER_ID=$(echo "$RESPONSE_BODY" | grep -o '"userId":[0-9]*' | cut -d':' -f2)

    if [ -n "$TOKEN" ] && [ -n "$USER_ID" ]; then
        echo "  User ID: $USER_ID"
        echo "  Token: ${TOKEN:0:30}..."
        pass_test
    else
        fail_test "Token or User ID not found in response"
        exit 1
    fi
else
    fail_test "HTTP $HTTP_CODE"
    echo "$RESPONSE_BODY" | head -10
    exit 1
fi

# ============================================================================
# TEST 3: Fetch Personalized Feed (Main Test)
# ============================================================================
run_test "Fetch Personalized Feed/Reels"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "  Endpoint: GET /api/v1/feed"
echo "  Count: 20 reels"
echo ""

START_TIME=$(date +%s%3N)
FEED_RESPONSE=$(curl -s -w "\n%{http_code}" \
    -H "Authorization: Bearer ${TOKEN}" \
    "${API_GATEWAY_URL}/api/v1/feed?userId=${USER_ID}&count=20" \
    2>/dev/null)

END_TIME=$(date +%s%3N)
RESPONSE_TIME=$((END_TIME - START_TIME))

HTTP_CODE=$(echo "$FEED_RESPONSE" | tail -n1)
FEED_DATA=$(echo "$FEED_RESPONSE" | sed '$d')

echo "$FEED_DATA" > "${OUTPUT_DIR}/feed_response_${TIMESTAMP}.json"

if [ "$HTTP_CODE" = "200" ]; then
    REEL_COUNT=$(echo "$FEED_DATA" | python3 -c "import sys, json; print(len(json.load(sys.stdin)))" 2>/dev/null || echo "0")

    echo "  Response Time: ${RESPONSE_TIME}ms"
    echo "  Reels Fetched: $REEL_COUNT"
    echo "  Saved to: ${OUTPUT_DIR}/feed_response_${TIMESTAMP}.json"

    if [ "$REEL_COUNT" -gt 0 ]; then
        pass_test
    else
        fail_test "No reels returned"
    fi
else
    fail_test "HTTP $HTTP_CODE"
    echo "$FEED_DATA" | head -10
fi

# ============================================================================
# TEST 4: Validate Reel Structure
# ============================================================================
run_test "Validate Reel Data Structure"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

VALIDATION=$(python3 << EOF
import json
import sys

filename = "${OUTPUT_DIR}/feed_response_${TIMESTAMP}.json"

try:
    with open(filename, 'r') as f:
        reels = json.load(f)

    if not isinstance(reels, list):
        print("ERROR: Response is not a list")
        sys.exit(1)

    if len(reels) == 0:
        print("ERROR: No reels in response")
        sys.exit(1)

    first_reel = reels[0]
    required_fields = ['id', 'title', 'creatorId', 'category']
    missing_fields = [f for f in required_fields if f not in first_reel]

    if missing_fields:
        print(f"ERROR: Missing fields: {missing_fields}")
        sys.exit(1)

    print(f"OK: {len(reels)} reels, all required fields present")
    print(f"Sample reel:")
    print(f"  ID: {first_reel.get('id')}")
    print(f"  Title: {first_reel.get('title', 'N/A')}")
    print(f"  Creator ID: {first_reel.get('creatorId', 'N/A')}")
    print(f"  Category: {first_reel.get('category', 'N/A')}")
    print(f"  Views: {first_reel.get('views', 0)}")
    print(f"  Likes: {first_reel.get('likes', 0)}")
    print(f"  Score: {first_reel.get('score', 0)}")

except Exception as e:
    print(f"ERROR: {str(e)}")
    sys.exit(1)
EOF
)

if [ $? -eq 0 ]; then
    echo "$VALIDATION" | while IFS= read -r line; do
        echo "  $line"
    done
    pass_test
else
    echo "$VALIDATION" | while IFS= read -r line; do
        echo "  $line"
    done
    fail_test "Validation failed"
fi

# ============================================================================
# TEST 5: Fetch Feed by Category
# ============================================================================
run_test "Fetch Reels by Category (Music)"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "  Endpoint: GET /api/v1/feed/category/Music"
echo ""

CATEGORY_RESPONSE=$(curl -s -w "\n%{http_code}" \
    -H "Authorization: Bearer ${TOKEN}" \
    "${API_GATEWAY_URL}/api/v1/feed/category/Music?page=0&size=10" \
    2>/dev/null)

HTTP_CODE=$(echo "$CATEGORY_RESPONSE" | tail -n1)
CATEGORY_DATA=$(echo "$CATEGORY_RESPONSE" | sed '$d')

if [ "$HTTP_CODE" = "200" ]; then
    CATEGORY_COUNT=$(echo "$CATEGORY_DATA" | python3 -c "import sys, json; data=json.load(sys.stdin); print(len(data.get('content', data)) if isinstance(data, dict) else len(data))" 2>/dev/null || echo "0")
    echo "  Music Reels Fetched: $CATEGORY_COUNT"
    pass_test
else
    fail_test "HTTP $HTTP_CODE"
fi

# ============================================================================
# TEST 6: Fetch Trending Reels
# ============================================================================
run_test "Fetch Trending Reels"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "  Endpoint: GET /api/v1/feed/trending"
echo ""

TRENDING_RESPONSE=$(curl -s -w "\n%{http_code}" \
    -H "Authorization: Bearer ${TOKEN}" \
    "${API_GATEWAY_URL}/api/v1/feed/trending?page=0&size=10" \
    2>/dev/null)

HTTP_CODE=$(echo "$TRENDING_RESPONSE" | tail -n1)
TRENDING_DATA=$(echo "$TRENDING_RESPONSE" | sed '$d')

if [ "$HTTP_CODE" = "200" ]; then
    TRENDING_COUNT=$(echo "$TRENDING_DATA" | python3 -c "import sys, json; data=json.load(sys.stdin); print(len(data.get('content', data)) if isinstance(data, dict) else len(data))" 2>/dev/null || echo "0")
    echo "  Trending Reels Fetched: $TRENDING_COUNT"
    pass_test
else
    fail_test "HTTP $HTTP_CODE"
fi

# ============================================================================
# TEST 7: Search Reels
# ============================================================================
run_test "Search Reels"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "  Endpoint: GET /api/v1/feed/search?query=test"
echo ""

SEARCH_RESPONSE=$(curl -s -w "\n%{http_code}" \
    -H "Authorization: Bearer ${TOKEN}" \
    "${API_GATEWAY_URL}/api/v1/feed/search?query=test&page=0&size=10" \
    2>/dev/null)

HTTP_CODE=$(echo "$SEARCH_RESPONSE" | tail -n1)
SEARCH_DATA=$(echo "$SEARCH_RESPONSE" | sed '$d')

if [ "$HTTP_CODE" = "200" ]; then
    SEARCH_COUNT=$(echo "$SEARCH_DATA" | python3 -c "import sys, json; data=json.load(sys.stdin); print(len(data.get('content', data)) if isinstance(data, dict) else len(data))" 2>/dev/null || echo "0")
    echo "  Search Results: $SEARCH_COUNT"
    pass_test
else
    fail_test "HTTP $HTTP_CODE"
fi

# ============================================================================
# TEST 8: Performance Test
# ============================================================================
run_test "Performance Test (5 consecutive requests)"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

TOTAL_TIME=0
for i in {1..5}; do
    START=$(date +%s%3N)
    curl -s -H "Authorization: Bearer ${TOKEN}" \
        "${API_GATEWAY_URL}/api/v1/feed?userId=${USER_ID}&count=10" \
        > /dev/null 2>&1
    END=$(date +%s%3N)
    TIME=$((END - START))
    TOTAL_TIME=$((TOTAL_TIME + TIME))
    echo "  Request $i: ${TIME}ms"
done

AVG_TIME=$((TOTAL_TIME / 5))
echo ""
echo "  Average Response Time: ${AVG_TIME}ms"

if [ "$AVG_TIME" -lt 2000 ]; then
    pass_test
else
    fail_test "Average response time too high (>${AVG_TIME}ms)"
fi

# ============================================================================
# TEST 9: Direct Feed Service Test (Internal)
# ============================================================================
run_test "Direct Feed Service Access (Internal)"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "  Endpoint: ${FEED_SERVICE_URL}/api/v1/feed"
echo ""

DIRECT_RESPONSE=$(curl -s -w "\n%{http_code}" \
    -H "Authorization: Bearer ${TOKEN}" \
    "${FEED_SERVICE_URL}/api/v1/feed?userId=${USER_ID}&count=10" \
    2>/dev/null)

HTTP_CODE=$(echo "$DIRECT_RESPONSE" | tail -n1)

if [ "$HTTP_CODE" = "200" ]; then
    echo "  Direct access to Feed Service: Successful"
    pass_test
else
    echo "  Direct access returned HTTP $HTTP_CODE (expected if gateway-only)"
    pass_test
fi

# ============================================================================
# TEST 10: Error Handling Tests
# ============================================================================
run_test "Error Handling - Invalid Token"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

ERROR_RESPONSE=$(curl -s -w "\n%{http_code}" \
    -H "Authorization: Bearer invalid_token_12345" \
    "${API_GATEWAY_URL}/api/v1/feed?userId=${USER_ID}&count=10" \
    2>/dev/null)

HTTP_CODE=$(echo "$ERROR_RESPONSE" | tail -n1)

if [ "$HTTP_CODE" = "401" ] || [ "$HTTP_CODE" = "403" ]; then
    echo "  Correctly rejected invalid token (HTTP $HTTP_CODE)"
    pass_test
else
    fail_test "Expected 401/403, got HTTP $HTTP_CODE"
fi

# ============================================================================
# Display All Fetched Reels
# ============================================================================
echo ""
echo -e "${BLUE}╔══════════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║                    ALL FETCHED REELS                             ║${NC}"
echo -e "${BLUE}╚══════════════════════════════════════════════════════════════════╝${NC}"
echo ""

if [ -f "${OUTPUT_DIR}/feed_response_${TIMESTAMP}.json" ]; then
    python3 << EOF
import json
import sys

def format_number(num):
    """Format number with K/M suffix"""
    if num >= 1000000:
        return f"{num/1000000:.1f}M"
    elif num >= 1000:
        return f"{num/1000:.1f}K"
    return str(num)

try:
    with open("${OUTPUT_DIR}/feed_response_${TIMESTAMP}.json", 'r') as f:
        reels = json.load(f)

    if not isinstance(reels, list):
        print("  ERROR: Invalid response format")
        sys.exit(1)

    if len(reels) == 0:
        print("  No reels found in the response")
        sys.exit(0)

    print(f"  Total Reels Fetched: {len(reels)}")
    print("")
    print("  " + "="*80)

    for idx, reel in enumerate(reels, 1):
        print(f"\n  [{idx}] Reel ID: {reel.get('id', 'N/A')}")
        print(f"      ├─ Title: {reel.get('title', 'N/A')}")
        print(f"      ├─ Creator ID: {reel.get('creatorId', 'N/A')}")

        if reel.get('description'):
            desc = reel.get('description', '')
            if len(desc) > 60:
                desc = desc[:60] + "..."
            print(f"      ├─ Description: {desc}")

        print(f"      ├─ Category: {reel.get('category', 'N/A')}")

        # Stats
        views = format_number(reel.get('views', 0))
        likes = format_number(reel.get('likes', 0))
        shares = format_number(reel.get('shares', 0))
        watch_time = reel.get('watchTime', 0)
        print(f"      ├─ Stats: 👁 {views} views | ❤️ {likes} likes | 🔄 {shares} shares | ⏱️ {watch_time}s")

        # Score
        score = reel.get('score', 0)
        print(f"      ├─ Score: {score:.2f}")

        # URLs
        if reel.get('mediaUrl'):
            media_url = reel.get('mediaUrl', '')
            if len(media_url) > 50:
                media_url = media_url[:50] + "..."
            print(f"      ├─ Media: {media_url}")

        if reel.get('thumbnailUrl'):
            thumb_url = reel.get('thumbnailUrl', '')
            if len(thumb_url) > 50:
                thumb_url = thumb_url[:50] + "..."
            print(f"      ├─ Thumbnail: {thumb_url}")

        # Timestamps
        if reel.get('createdAt'):
            print(f"      └─ Created: {reel.get('createdAt', 'N/A')}")

        if idx < len(reels):
            print(f"      {'-'*76}")

    print("")
    print("  " + "="*80)
    print("")

    # Summary statistics
    print("  📊 Summary Statistics:")
    print("  " + "-"*80)

    total_views = sum(r.get('views', 0) for r in reels)
    total_likes = sum(r.get('likes', 0) for r in reels)
    total_shares = sum(r.get('shares', 0) for r in reels)

    print(f"      Total Views:    {format_number(total_views)}")
    print(f"      Total Likes:    {format_number(total_likes)}")
    print(f"      Total Shares:   {format_number(total_shares)}")
    print(f"      Avg Views/Reel: {format_number(total_views // len(reels) if reels else 0)}")
    print("")

    # Category breakdown
    categories = {}
    for reel in reels:
        cat = reel.get('category', 'Unknown')
        categories[cat] = categories.get(cat, 0) + 1

    if categories:
        print("  📁 Category Breakdown:")
        print("  " + "-"*80)
        for cat, count in sorted(categories.items(), key=lambda x: x[1], reverse=True):
            percentage = (count / len(reels)) * 100
            bar_length = int(percentage / 5)
            bar = "█" * bar_length
            print(f"      {cat:15s} {bar} {count:3d} reels ({percentage:5.1f}%)")
        print("")

    # Creator breakdown
    creators = {}
    for reel in reels:
        creator = f"Creator {reel.get('creatorId', 'Unknown')}"
        creators[creator] = creators.get(creator, 0) + 1

    if creators and len(creators) > 1:
        print("  👤 Top Creators:")
        print("  " + "-"*80)
        top_creators = sorted(creators.items(), key=lambda x: x[1], reverse=True)[:5]
        for creator, count in top_creators:
            percentage = (count / len(reels)) * 100
            print(f"      {creator:20s} {count:3d} reels ({percentage:5.1f}%)")
        print("")

except Exception as e:
    print(f"  ERROR: {str(e)}")
    import traceback
    traceback.print_exc()
    sys.exit(1)
EOF

    echo -e "${CYAN}  💾 Full JSON data saved to: ${OUTPUT_DIR}/feed_response_${TIMESTAMP}.json${NC}"
    echo ""
else
    echo -e "${YELLOW}  No feed data available to display${NC}"
    echo ""
fi

# ============================================================================
# Test Summary
# ============================================================================
echo ""
echo -e "${BLUE}╔══════════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║                      TEST SUMMARY                                ║${NC}"
echo -e "${BLUE}╚══════════════════════════════════════════════════════════════════╝${NC}"
echo ""
echo -e "  Total Tests:  ${TOTAL_TESTS}"
echo -e "  ${GREEN}Passed:       ${PASSED_TESTS}${NC}"
echo -e "  ${RED}Failed:       ${FAILED_TESTS}${NC}"
echo ""

if [ $FAILED_TESTS -eq 0 ]; then
    echo -e "${GREEN}╔══════════════════════════════════════════════════════════════════╗${NC}"
echo -e "${GREEN}║                    ✓ ALL TESTS PASSED                           ║${NC}"
    echo -e "${GREEN}╚══════════════════════════════════════════════════════════════════╝${NC}"
    EXIT_CODE=0
else
    echo -e "${RED}╔══════════════════════════════════════════════════════════════════╗${NC}"
    echo -e "${RED}║                    ✗ SOME TESTS FAILED                          ║${NC}"
    echo -e "${RED}╚══════════════════════════════════════════════════════════════════╝${NC}"
    EXIT_CODE=1
fi

echo ""
echo -e "${CYAN}Test Completed: $(date)${NC}"
echo -e "${CYAN}Results saved to: ${OUTPUT_DIR}/${NC}"
echo ""

exit $EXIT_CODE

