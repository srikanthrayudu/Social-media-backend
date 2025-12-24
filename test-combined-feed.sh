#!/bin/bash

# Test Combined Feed Implementation
# This script tests the new combined feed endpoints

BASE_URL="http://localhost:8080"
USER_ID="1"

echo "======================================"
echo "Testing Combined Feed Implementation"
echo "======================================"
echo ""

# Colors for output
GREEN='\033[0;32m'
BLUE='\033[0;34m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Function to test an endpoint
test_endpoint() {
    local name=$1
    local url=$2
    local token=$3

    echo -e "${BLUE}Testing: $name${NC}"
    echo "URL: $url"
    echo ""

    if [ -z "$token" ]; then
        echo -e "${RED}Error: No JWT token provided${NC}"
        echo "Please set JWT_TOKEN environment variable"
        echo "Example: export JWT_TOKEN='your_token_here'"
        echo ""
        return 1
    fi

    response=$(curl -s -w "\n%{http_code}" -X GET "$url" \
        -H "Authorization: Bearer $token" \
        -H "Content-Type: application/json")

    http_code=$(echo "$response" | tail -n 1)
    body=$(echo "$response" | sed '$d')

    if [ "$http_code" -eq 200 ]; then
        echo -e "${GREEN}✓ Success (HTTP $http_code)${NC}"
        echo ""
        echo "Response Preview:"
        echo "$body" | jq -C '.[0:2]' 2>/dev/null || echo "$body" | head -20
        echo ""

        # Count items if it's an array
        item_count=$(echo "$body" | jq 'length' 2>/dev/null)
        if [ -n "$item_count" ]; then
            echo "Total items returned: $item_count"

            # For combined feed, show content type breakdown
            if [[ "$url" == *"/home"* ]]; then
                reel_count=$(echo "$body" | jq '[.[] | select(.type == "REEL")] | length' 2>/dev/null)
                post_count=$(echo "$body" | jq '[.[] | select(.type == "POST")] | length' 2>/dev/null)
                echo "  - Reels: $reel_count"
                echo "  - Posts: $post_count"
            fi
        fi
    else
        echo -e "${RED}✗ Failed (HTTP $http_code)${NC}"
        echo "Response:"
        echo "$body" | jq -C '.' 2>/dev/null || echo "$body"
    fi

    echo ""
    echo "--------------------------------------"
    echo ""
}

# Check if JWT token is provided
if [ -z "$JWT_TOKEN" ]; then
    echo -e "${RED}Error: JWT_TOKEN environment variable not set${NC}"
    echo ""
    echo "Please login first and export the token:"
    echo "  1. Login: curl -X POST http://localhost:8080/api/v1/auth/login \\"
    echo "            -H 'Content-Type: application/json' \\"
    echo "            -d '{\"username\":\"your_username\",\"password\":\"your_password\"}'"
    echo ""
    echo "  2. Export token: export JWT_TOKEN='token_from_login_response'"
    echo ""
    echo "  3. Run this script again: ./test-combined-feed.sh"
    echo ""
    exit 1
fi

# Test 1: Combined Home Feed
echo "TEST 1: Combined Home Feed (Reels + Posts)"
test_endpoint "Combined Home Feed" \
    "$BASE_URL/api/v1/feed/home?userId=$USER_ID&count=20" \
    "$JWT_TOKEN"

# Test 2: Reels-Only Feed
echo "TEST 2: Reels-Only Feed"
test_endpoint "Reels Feed" \
    "$BASE_URL/api/v1/feed/reels?userId=$USER_ID&count=50" \
    "$JWT_TOKEN"

# Test 3: Legacy Feed Endpoint
echo "TEST 3: Legacy Feed Endpoint (Backward Compatibility)"
test_endpoint "Legacy Feed" \
    "$BASE_URL/api/v1/feed?userId=$USER_ID&count=20" \
    "$JWT_TOKEN"

echo "======================================"
echo "Testing Complete!"
echo "======================================"
echo ""
echo "Summary:"
echo "  - /api/v1/feed/home  → Combined feed (reels + posts)"
echo "  - /api/v1/feed/reels → Reels only"
echo "  - /api/v1/feed       → Legacy (reels only)"
echo ""

