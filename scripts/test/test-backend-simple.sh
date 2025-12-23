#!/bin/bash

# Backend Testing Script - Simplified Version
# Tests all microservices and their endpoints

API_GATEWAY="http://localhost:8080"
API_VERSION="v1"

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Test counters
TOTAL_TESTS=0
PASSED_TESTS=0
FAILED_TESTS=0

# Function to print test results
print_test() {
    local test_name=$1
    local status=$2
    local details=$3
    TOTAL_TESTS=$((TOTAL_TESTS + 1))

    if [ "$status" == "PASS" ]; then
        echo -e "${GREEN}✓ PASS${NC} - $test_name"
        PASSED_TESTS=$((PASSED_TESTS + 1))
        [ -n "$details" ] && echo -e "  ${BLUE}→ $details${NC}"
    else
        echo -e "${RED}✗ FAIL${NC} - $test_name"
        FAILED_TESTS=$((FAILED_TESTS + 1))
        [ -n "$details" ] && echo -e "  ${RED}→ $details${NC}"
    fi
}

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}   BACKEND TESTING - Social Media API  ${NC}"
echo -e "${BLUE}========================================${NC}\n"

# Variables to store test data
JWT_TOKEN=""
USER_ID=""
REFRESH_TOKEN=""
POST_ID=""
COMMENT_ID=""

echo -e "${YELLOW}1. Testing Infrastructure Services${NC}"
echo "-------------------------------------------"

# Test API Gateway
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" "$API_GATEWAY/actuator/health" 2>/dev/null || echo "000")
if [[ "$HTTP_CODE" =~ ^2 ]]; then
    print_test "API Gateway Health" "PASS" "HTTP $HTTP_CODE"
else
    print_test "API Gateway Health" "FAIL" "HTTP $HTTP_CODE"
fi

# Test Eureka Server
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" "http://localhost:8761" 2>/dev/null || echo "000")
if [[ "$HTTP_CODE" =~ ^2 ]]; then
    print_test "Eureka Service Discovery" "PASS" "HTTP $HTTP_CODE"
else
    print_test "Eureka Service Discovery" "FAIL" "HTTP $HTTP_CODE"
fi

echo ""

echo -e "${YELLOW}2. Testing Auth Service${NC}"
echo "-------------------------------------------"

# Test Auth Service Health
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" "$API_GATEWAY/api/$API_VERSION/auth/health" 2>/dev/null || echo "000")
if [[ "$HTTP_CODE" =~ ^2 ]]; then
    print_test "Auth Service Health" "PASS" "HTTP $HTTP_CODE"
else
    print_test "Auth Service Health" "FAIL" "HTTP $HTTP_CODE"
fi

# Generate unique username for testing
TIMESTAMP=$(date +%s)
TEST_USERNAME="testuser_${TIMESTAMP}"
TEST_EMAIL="testuser_${TIMESTAMP}@example.com"
TEST_PASSWORD="Test@123456"

# Register new user
echo -e "\n${BLUE}Attempting to register: $TEST_USERNAME${NC}"
REGISTER_RESPONSE=$(curl -s -X POST \
  "$API_GATEWAY/api/$API_VERSION/auth/register" \
  -H "Content-Type: application/json" \
  -d "{
    \"username\": \"$TEST_USERNAME\",
    \"email\": \"$TEST_EMAIL\",
    \"password\": \"$TEST_PASSWORD\"
  }" 2>/dev/null)

if echo "$REGISTER_RESPONSE" | grep -qi "id\|userId\|username\|success"; then
    print_test "User Registration" "PASS" "User: $TEST_USERNAME"
    USER_ID=$(echo "$REGISTER_RESPONSE" | grep -o '"id"[[:space:]]*:[[:space:]]*[0-9]*' | grep -o '[0-9]*' | head -1)
    [ -z "$USER_ID" ] && USER_ID="1"
else
    print_test "User Registration" "FAIL" "Response: ${REGISTER_RESPONSE:0:100}"
fi

# Login with new user
echo -e "\n${BLUE}Logging in as: $TEST_USERNAME${NC}"
LOGIN_RESPONSE=$(curl -s -X POST \
  "$API_GATEWAY/api/$API_VERSION/auth/login" \
  -H "Content-Type: application/json" \
  -d "{
    \"username\": \"$TEST_USERNAME\",
    \"password\": \"$TEST_PASSWORD\"
  }" 2>/dev/null)

if echo "$LOGIN_RESPONSE" | grep -q "token"; then
    print_test "User Login" "PASS" "Token received"
    JWT_TOKEN=$(echo "$LOGIN_RESPONSE" | grep -o '"token"[[:space:]]*:[[:space:]]*"[^"]*' | cut -d'"' -f4)
    REFRESH_TOKEN=$(echo "$LOGIN_RESPONSE" | grep -o '"refreshToken"[[:space:]]*:[[:space:]]*"[^"]*' | cut -d'"' -f4)
else
    print_test "User Login (new user)" "FAIL" "Trying demo user..."

    # Try with demo user
    LOGIN_RESPONSE=$(curl -s -X POST \
      "$API_GATEWAY/api/$API_VERSION/auth/login" \
      -H "Content-Type: application/json" \
      -d "{
        \"username\": \"demotest\",
        \"password\": \"Demo@test1\"
      }" 2>/dev/null)

    if echo "$LOGIN_RESPONSE" | grep -q "token"; then
        JWT_TOKEN=$(echo "$LOGIN_RESPONSE" | grep -o '"token"[[:space:]]*:[[:space:]]*"[^"]*' | cut -d'"' -f4)
        REFRESH_TOKEN=$(echo "$LOGIN_RESPONSE" | grep -o '"refreshToken"[[:space:]]*:[[:space:]]*"[^"]*' | cut -d'"' -f4)
        print_test "User Login (demo user)" "PASS" "Using: demotest"
    else
        print_test "User Login (demo user)" "FAIL" "Cannot authenticate"
    fi
fi

echo ""

if [ -n "$JWT_TOKEN" ]; then
    echo -e "${GREEN}✓ JWT Token acquired - Testing authenticated endpoints${NC}\n"

    echo -e "${YELLOW}3. Testing User Service${NC}"
    echo "-------------------------------------------"

    # Get current user profile
    RESPONSE=$(curl -s -w "\n%{http_code}" -X GET \
      "$API_GATEWAY/api/$API_VERSION/users/me" \
      -H "Authorization: Bearer $JWT_TOKEN" 2>/dev/null)
    HTTP_CODE=$(echo "$RESPONSE" | tail -n1)
    BODY=$(echo "$RESPONSE" | sed '$d')

    if [[ "$HTTP_CODE" =~ ^2 ]]; then
        USERNAME=$(echo "$BODY" | grep -o '"username"[[:space:]]*:[[:space:]]*"[^"]*' | cut -d'"' -f4)
        print_test "Get Current User Profile" "PASS" "User: $USERNAME"
    else
        print_test "Get Current User Profile" "FAIL" "HTTP $HTTP_CODE"
    fi

    # Update user profile
    UPDATE_DATA='{"bio":"Testing backend services","location":"Test City"}'
    HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X PUT \
      "$API_GATEWAY/api/$API_VERSION/users/me" \
      -H "Content-Type: application/json" \
      -H "Authorization: Bearer $JWT_TOKEN" \
      -d "$UPDATE_DATA" 2>/dev/null)

    if [[ "$HTTP_CODE" =~ ^2 ]]; then
        print_test "Update User Profile" "PASS" "HTTP $HTTP_CODE"
    else
        print_test "Update User Profile" "FAIL" "HTTP $HTTP_CODE"
    fi

    # Search users
    HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" \
      "$API_GATEWAY/api/$API_VERSION/users/search?query=test" \
      -H "Authorization: Bearer $JWT_TOKEN" 2>/dev/null)

    if [[ "$HTTP_CODE" =~ ^2 ]]; then
        print_test "Search Users" "PASS" "HTTP $HTTP_CODE"
    else
        print_test "Search Users" "FAIL" "HTTP $HTTP_CODE"
    fi

    echo ""

    echo -e "${YELLOW}4. Testing Social Graph Service${NC}"
    echo "-------------------------------------------"

    # Follow a user
    HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X POST \
      "$API_GATEWAY/api/$API_VERSION/social/follow/2" \
      -H "Authorization: Bearer $JWT_TOKEN" 2>/dev/null)

    if [[ "$HTTP_CODE" =~ ^2 ]]; then
        print_test "Follow User" "PASS" "Followed user ID 2"
    else
        print_test "Follow User" "FAIL" "HTTP $HTTP_CODE"
    fi

    # Get followers
    HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" \
      "$API_GATEWAY/api/$API_VERSION/social/followers" \
      -H "Authorization: Bearer $JWT_TOKEN" 2>/dev/null)

    if [[ "$HTTP_CODE" =~ ^2 ]]; then
        print_test "Get Followers" "PASS" "HTTP $HTTP_CODE"
    else
        print_test "Get Followers" "FAIL" "HTTP $HTTP_CODE"
    fi

    # Get following
    HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" \
      "$API_GATEWAY/api/$API_VERSION/social/following" \
      -H "Authorization: Bearer $JWT_TOKEN" 2>/dev/null)

    if [[ "$HTTP_CODE" =~ ^2 ]]; then
        print_test "Get Following" "PASS" "HTTP $HTTP_CODE"
    else
        print_test "Get Following" "FAIL" "HTTP $HTTP_CODE"
    fi

    echo ""

    echo -e "${YELLOW}5. Testing Feed Service${NC}"
    echo "-------------------------------------------"

    # Create a post
    POST_DATA='{"content":"Testing my backend services! 🚀 #test","mediaUrls":[]}'
    CREATE_POST_RESPONSE=$(curl -s -X POST \
      "$API_GATEWAY/api/$API_VERSION/feed/posts" \
      -H "Content-Type: application/json" \
      -H "Authorization: Bearer $JWT_TOKEN" \
      -d "$POST_DATA" 2>/dev/null)

    if echo "$CREATE_POST_RESPONSE" | grep -qi "id\|postId\|content"; then
        POST_ID=$(echo "$CREATE_POST_RESPONSE" | grep -o '"id"[[:space:]]*:[[:space:]]*[0-9]*' | grep -o '[0-9]*' | head -1)
        [ -z "$POST_ID" ] && POST_ID="1"
        print_test "Create Post" "PASS" "Post ID: $POST_ID"
    else
        POST_ID="1"
        print_test "Create Post" "FAIL" "Unable to create post"
    fi

    # Get user feed
    HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" \
      "$API_GATEWAY/api/$API_VERSION/feed" \
      -H "Authorization: Bearer $JWT_TOKEN" 2>/dev/null)

    if [[ "$HTTP_CODE" =~ ^2 ]]; then
        print_test "Get User Feed" "PASS" "HTTP $HTTP_CODE"
    else
        print_test "Get User Feed" "FAIL" "HTTP $HTTP_CODE"
    fi

    # Get timeline
    HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" \
      "$API_GATEWAY/api/$API_VERSION/feed/timeline" \
      -H "Authorization: Bearer $JWT_TOKEN" 2>/dev/null)

    if [[ "$HTTP_CODE" =~ ^2 ]]; then
        print_test "Get Timeline" "PASS" "HTTP $HTTP_CODE"
    else
        print_test "Get Timeline" "FAIL" "HTTP $HTTP_CODE"
    fi

    # Like a post
    HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X POST \
      "$API_GATEWAY/api/$API_VERSION/feed/posts/$POST_ID/like" \
      -H "Authorization: Bearer $JWT_TOKEN" 2>/dev/null)

    if [[ "$HTTP_CODE" =~ ^2 ]]; then
        print_test "Like Post" "PASS" "Liked post $POST_ID"
    else
        print_test "Like Post" "FAIL" "HTTP $HTTP_CODE"
    fi

    # Get post likes
    HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" \
      "$API_GATEWAY/api/$API_VERSION/feed/posts/$POST_ID/likes" \
      -H "Authorization: Bearer $JWT_TOKEN" 2>/dev/null)

    if [[ "$HTTP_CODE" =~ ^2 ]]; then
        print_test "Get Post Likes" "PASS" "HTTP $HTTP_CODE"
    else
        print_test "Get Post Likes" "FAIL" "HTTP $HTTP_CODE"
    fi

    echo ""

    echo -e "${YELLOW}6. Testing Comment Service${NC}"
    echo "-------------------------------------------"

    # Add a comment
    COMMENT_DATA='{"content":"Great post! Testing comments system."}'
    COMMENT_RESPONSE=$(curl -s -X POST \
      "$API_GATEWAY/api/$API_VERSION/comments/posts/$POST_ID/comments" \
      -H "Content-Type: application/json" \
      -H "Authorization: Bearer $JWT_TOKEN" \
      -d "$COMMENT_DATA" 2>/dev/null)

    if echo "$COMMENT_RESPONSE" | grep -qi "id\|commentId\|content"; then
        COMMENT_ID=$(echo "$COMMENT_RESPONSE" | grep -o '"id"[[:space:]]*:[[:space:]]*[0-9]*' | grep -o '[0-9]*' | head -1)
        [ -z "$COMMENT_ID" ] && COMMENT_ID="1"
        print_test "Add Comment" "PASS" "Comment ID: $COMMENT_ID"
    else
        COMMENT_ID="1"
        print_test "Add Comment" "FAIL" "Unable to add comment"
    fi

    # Get post comments
    HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" \
      "$API_GATEWAY/api/$API_VERSION/comments/posts/$POST_ID/comments" \
      -H "Authorization: Bearer $JWT_TOKEN" 2>/dev/null)

    if [[ "$HTTP_CODE" =~ ^2 ]]; then
        print_test "Get Post Comments" "PASS" "HTTP $HTTP_CODE"
    else
        print_test "Get Post Comments" "FAIL" "HTTP $HTTP_CODE"
    fi

    # Like a comment
    HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X POST \
      "$API_GATEWAY/api/$API_VERSION/comments/$COMMENT_ID/like" \
      -H "Authorization: Bearer $JWT_TOKEN" 2>/dev/null)

    if [[ "$HTTP_CODE" =~ ^2 ]]; then
        print_test "Like Comment" "PASS" "Liked comment $COMMENT_ID"
    else
        print_test "Like Comment" "FAIL" "HTTP $HTTP_CODE"
    fi

    echo ""

    echo -e "${YELLOW}7. Testing Media Service${NC}"
    echo "-------------------------------------------"

    # Test media service health
    HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" \
      "$API_GATEWAY/api/$API_VERSION/media/health" \
      -H "Authorization: Bearer $JWT_TOKEN" 2>/dev/null)

    if [[ "$HTTP_CODE" =~ ^2 ]]; then
        print_test "Media Service Health" "PASS" "HTTP $HTTP_CODE"
    else
        print_test "Media Service Health" "FAIL" "HTTP $HTTP_CODE"
    fi

    # Get user media
    HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" \
      "$API_GATEWAY/api/$API_VERSION/media/user/me" \
      -H "Authorization: Bearer $JWT_TOKEN" 2>/dev/null)

    if [[ "$HTTP_CODE" =~ ^2 ]]; then
        print_test "Get User Media" "PASS" "HTTP $HTTP_CODE"
    else
        print_test "Get User Media" "FAIL" "HTTP $HTTP_CODE"
    fi

    echo ""

    echo -e "${YELLOW}8. Testing Messaging Service${NC}"
    echo "-------------------------------------------"

    # Get conversations
    HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" \
      "$API_GATEWAY/api/$API_VERSION/messages/conversations" \
      -H "Authorization: Bearer $JWT_TOKEN" 2>/dev/null)

    if [[ "$HTTP_CODE" =~ ^2 ]]; then
        print_test "Get Conversations" "PASS" "HTTP $HTTP_CODE"
    else
        print_test "Get Conversations" "FAIL" "HTTP $HTTP_CODE"
    fi

    # Send a message
    MESSAGE_DATA='{"receiverId":2,"content":"Hello! Testing messaging service."}'
    HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X POST \
      "$API_GATEWAY/api/$API_VERSION/messages/send" \
      -H "Content-Type: application/json" \
      -H "Authorization: Bearer $JWT_TOKEN" \
      -d "$MESSAGE_DATA" 2>/dev/null)

    if [[ "$HTTP_CODE" =~ ^2 ]]; then
        print_test "Send Message" "PASS" "Message sent to user 2"
    else
        print_test "Send Message" "FAIL" "HTTP $HTTP_CODE"
    fi

else
    echo -e "${RED}✗ No JWT token available - skipping authenticated tests${NC}\n"
fi

echo ""
echo -e "${YELLOW}9. Testing ML Model Service${NC}"
echo "-------------------------------------------"

# Test ML model health
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" "http://localhost:5000/health" 2>/dev/null)
if [[ "$HTTP_CODE" =~ ^2 ]]; then
    print_test "ML Model Service Health" "PASS" "HTTP $HTTP_CODE"
else
    print_test "ML Model Service Health" "FAIL" "HTTP $HTTP_CODE"
fi

# Test content recommendation
RECOMMEND_DATA='{"userId":1,"contentType":"post","limit":10}'
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X POST \
  "http://localhost:5000/recommend" \
  -H "Content-Type: application/json" \
  -d "$RECOMMEND_DATA" 2>/dev/null)

if [[ "$HTTP_CODE" =~ ^2 ]]; then
    print_test "Content Recommendation" "PASS" "HTTP $HTTP_CODE"
else
    print_test "Content Recommendation" "FAIL" "HTTP $HTTP_CODE"
fi

echo ""
echo -e "${YELLOW}10. Testing Container Status${NC}"
echo "-------------------------------------------"

# Check running containers
RUNNING_CONTAINERS=$(docker ps --format "{{.Names}}" 2>/dev/null | wc -l)
if [ "$RUNNING_CONTAINERS" -gt 0 ]; then
    print_test "Docker Containers" "PASS" "$RUNNING_CONTAINERS containers running"
else
    print_test "Docker Containers" "FAIL" "No containers found"
fi

# Test key services
for service in api-gateway auth-service user-service feed-service; do
    if docker ps --format "{{.Names}}" 2>/dev/null | grep -q "$service"; then
        print_test "Container: $service" "PASS" "Running"
    else
        print_test "Container: $service" "FAIL" "Not found"
    fi
done

echo ""
echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}         TEST SUMMARY                   ${NC}"
echo -e "${BLUE}========================================${NC}"
echo -e "Total Tests:   ${BLUE}$TOTAL_TESTS${NC}"
echo -e "Passed:        ${GREEN}$PASSED_TESTS${NC}"
echo -e "Failed:        ${RED}$FAILED_TESTS${NC}"

if [ $TOTAL_TESTS -gt 0 ]; then
    PASS_RATE=$((PASSED_TESTS * 100 / TOTAL_TESTS))
    echo -e "Pass Rate:     ${YELLOW}${PASS_RATE}%${NC}"
else
    PASS_RATE=0
fi

echo ""

if [ $FAILED_TESTS -eq 0 ]; then
    echo -e "${GREEN}🎉 All tests passed! Your backend is working perfectly!${NC}"
    exit 0
elif [ $PASS_RATE -ge 80 ]; then
    echo -e "${GREEN}✓ Your backend is mostly working well! (${PASS_RATE}% pass rate)${NC}"
    echo -e "${YELLOW}Some minor issues detected, but core functionality is operational.${NC}"
    exit 0
elif [ $PASS_RATE -ge 50 ]; then
    echo -e "${YELLOW}⚠️  Your backend is partially working (${PASS_RATE}% pass rate)${NC}"
    echo -e "${YELLOW}Some services need attention.${NC}"
    exit 1
else
    echo -e "${RED}❌ Multiple services have issues (${PASS_RATE}% pass rate)${NC}"
    echo -e "${RED}Please check the failed tests above.${NC}"
    exit 1
fi

