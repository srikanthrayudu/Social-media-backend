#!/bin/bash

# Backend Testing Script
# Tests all microservices and their endpoints

set -e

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
    TOTAL_TESTS=$((TOTAL_TESTS + 1))

    if [ "$status" == "PASS" ]; then
        echo -e "${GREEN}✓ PASS${NC} - $test_name"
        PASSED_TESTS=$((PASSED_TESTS + 1))
    else
        echo -e "${RED}✗ FAIL${NC} - $test_name"
        FAILED_TESTS=$((FAILED_TESTS + 1))
    fi
}

# Function to test endpoint
test_endpoint() {
    local name=$1
    local url=$2
    local method=${3:-GET}
    local data=${4:-}
    local auth_token=${5:-}

    local headers="-H 'Content-Type: application/json'"
    if [ -n "$auth_token" ]; then
        headers="$headers -H 'Authorization: Bearer $auth_token'"
    fi

    if [ "$method" == "GET" ]; then
        response=$(eval curl -s -w '\n%{http_code}' $headers "$url" 2>/dev/null || echo "000")
    else
        response=$(eval curl -s -w '\n%{http_code}' -X $method $headers -d "'$data'" "$url" 2>/dev/null || echo "000")
    fi

    http_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | sed '$d')

    if [[ "$http_code" =~ ^[2] ]]; then
        print_test "$name" "PASS"
        return 0
    else
        print_test "$name (HTTP $http_code)" "FAIL"
        return 1
    fi
}

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}   BACKEND TESTING - Social Media API  ${NC}"
echo -e "${BLUE}========================================${NC}\n"

# Variables to store test data
JWT_TOKEN=""
USER_ID=""
REFRESH_TOKEN=""

echo -e "${YELLOW}1. Testing Infrastructure Services${NC}"
echo "-------------------------------------------"

# Test API Gateway
test_endpoint "API Gateway Health" "$API_GATEWAY/actuator/health" "GET"

# Test Eureka Server
test_endpoint "Eureka Service Discovery" "http://localhost:8761" "GET"

echo ""

echo -e "${YELLOW}2. Testing Auth Service${NC}"
echo "-------------------------------------------"

# Test Auth Service Health
test_endpoint "Auth Service Health" "$API_GATEWAY/api/$API_VERSION/auth/health" "GET"

# Generate unique username for testing
TIMESTAMP=$(date +%s)
TEST_USERNAME="testuser_${TIMESTAMP}"
TEST_EMAIL="testuser_${TIMESTAMP}@example.com"
TEST_PASSWORD="Test@123456"

# Register new user
echo -e "${BLUE}Registering test user: $TEST_USERNAME${NC}"
REGISTER_RESPONSE=$(curl -s -X POST \
  "$API_GATEWAY/api/$API_VERSION/auth/register" \
  -H "Content-Type: application/json" \
  -d "{
    \"username\": \"$TEST_USERNAME\",
    \"email\": \"$TEST_EMAIL\",
    \"password\": \"$TEST_PASSWORD\"
  }" 2>/dev/null || echo "{}")

if echo "$REGISTER_RESPONSE" | grep -q "id\|userId\|username"; then
    print_test "User Registration" "PASS"
    USER_ID=$(echo "$REGISTER_RESPONSE" | grep -o '"id"[^,]*' | head -1 | grep -o '[0-9]*' || echo "1")
else
    print_test "User Registration" "FAIL"
fi

# Login
echo -e "${BLUE}Logging in as: $TEST_USERNAME${NC}"
LOGIN_RESPONSE=$(curl -s -X POST \
  "$API_GATEWAY/api/$API_VERSION/auth/login" \
  -H "Content-Type: application/json" \
  -d "{
    \"username\": \"$TEST_USERNAME\",
    \"password\": \"$TEST_PASSWORD\"
  }" 2>/dev/null || echo "{}")

if echo "$LOGIN_RESPONSE" | grep -q "token"; then
    print_test "User Login" "PASS"
    JWT_TOKEN=$(echo "$LOGIN_RESPONSE" | grep -o '"token":"[^"]*' | cut -d'"' -f4)
    REFRESH_TOKEN=$(echo "$LOGIN_RESPONSE" | grep -o '"refreshToken":"[^"]*' | cut -d'"' -f4)
    echo -e "${GREEN}JWT Token obtained successfully${NC}"
else
    print_test "User Login" "FAIL"
    echo -e "${RED}Login failed, using default credentials...${NC}"

    # Try with demo user
    LOGIN_RESPONSE=$(curl -s -X POST \
      "$API_GATEWAY/api/$API_VERSION/auth/login" \
      -H "Content-Type: application/json" \
      -d "{
        \"username\": \"demotest\",
        \"password\": \"Demo@test1\"
      }" 2>/dev/null || echo "{}")

    if echo "$LOGIN_RESPONSE" | grep -q "token"; then
        JWT_TOKEN=$(echo "$LOGIN_RESPONSE" | grep -o '"token":"[^"]*' | cut -d'"' -f4)
        REFRESH_TOKEN=$(echo "$LOGIN_RESPONSE" | grep -o '"refreshToken":"[^"]*' | cut -d'"' -f4)
        echo -e "${GREEN}Logged in with demo user${NC}"
    fi
fi

echo ""

if [ -n "$JWT_TOKEN" ]; then
    echo -e "${YELLOW}3. Testing User Service${NC}"
    echo "-------------------------------------------"

    # Get current user profile
    test_endpoint "Get Current User Profile" "$API_GATEWAY/api/$API_VERSION/users/me" "GET" "" "$JWT_TOKEN"

    # Update user profile
    UPDATE_DATA='{"bio":"Testing backend services","location":"Test City"}'
    test_endpoint "Update User Profile" "$API_GATEWAY/api/$API_VERSION/users/me" "PUT" "$UPDATE_DATA" "$JWT_TOKEN"

    # Search users
    test_endpoint "Search Users" "$API_GATEWAY/api/$API_VERSION/users/search?query=test" "GET" "" "$JWT_TOKEN"

    echo ""

    echo -e "${YELLOW}4. Testing Social Graph Service${NC}"
    echo "-------------------------------------------"

    # Follow a user
    test_endpoint "Follow User" "$API_GATEWAY/api/$API_VERSION/social/follow/2" "POST" "" "$JWT_TOKEN"

    # Get followers
    test_endpoint "Get Followers" "$API_GATEWAY/api/$API_VERSION/social/followers" "GET" "" "$JWT_TOKEN"

    # Get following
    test_endpoint "Get Following" "$API_GATEWAY/api/$API_VERSION/social/following" "GET" "" "$JWT_TOKEN"

    echo ""

    echo -e "${YELLOW}5. Testing Feed Service${NC}"
    echo "-------------------------------------------"

    # Create a post
    POST_DATA='{"content":"Testing my backend services! 🚀","mediaUrls":[]}'
    CREATE_POST_RESPONSE=$(curl -s -X POST \
      "$API_GATEWAY/api/$API_VERSION/feed/posts" \
      -H "Content-Type: application/json" \
      -H "Authorization: Bearer $JWT_TOKEN" \
      -d "$POST_DATA" 2>/dev/null || echo "{}")

    if echo "$CREATE_POST_RESPONSE" | grep -q "id\|postId"; then
        print_test "Create Post" "PASS"
        POST_ID=$(echo "$CREATE_POST_RESPONSE" | grep -o '"id"[^,]*' | head -1 | grep -o '[0-9]*' || echo "1")
    else
        print_test "Create Post" "FAIL"
        POST_ID="1"
    fi

    # Get user feed
    test_endpoint "Get User Feed" "$API_GATEWAY/api/$API_VERSION/feed" "GET" "" "$JWT_TOKEN"

    # Get timeline
    test_endpoint "Get Timeline" "$API_GATEWAY/api/$API_VERSION/feed/timeline" "GET" "" "$JWT_TOKEN"

    # Like a post
    test_endpoint "Like Post" "$API_GATEWAY/api/$API_VERSION/feed/posts/$POST_ID/like" "POST" "" "$JWT_TOKEN"

    # Get post likes
    test_endpoint "Get Post Likes" "$API_GATEWAY/api/$API_VERSION/feed/posts/$POST_ID/likes" "GET" "" "$JWT_TOKEN"

    echo ""

    echo -e "${YELLOW}6. Testing Comment Service${NC}"
    echo "-------------------------------------------"

    # Add a comment
    COMMENT_DATA='{"content":"Great post! Testing comments."}'
    COMMENT_RESPONSE=$(curl -s -X POST \
      "$API_GATEWAY/api/$API_VERSION/comments/posts/$POST_ID/comments" \
      -H "Content-Type: application/json" \
      -H "Authorization: Bearer $JWT_TOKEN" \
      -d "$COMMENT_DATA" 2>/dev/null || echo "{}")

    if echo "$COMMENT_RESPONSE" | grep -q "id\|commentId"; then
        print_test "Add Comment" "PASS"
        COMMENT_ID=$(echo "$COMMENT_RESPONSE" | grep -o '"id"[^,]*' | head -1 | grep -o '[0-9]*' || echo "1")
    else
        print_test "Add Comment" "FAIL"
        COMMENT_ID="1"
    fi

    # Get post comments
    test_endpoint "Get Post Comments" "$API_GATEWAY/api/$API_VERSION/comments/posts/$POST_ID/comments" "GET" "" "$JWT_TOKEN"

    # Like a comment
    test_endpoint "Like Comment" "$API_GATEWAY/api/$API_VERSION/comments/$COMMENT_ID/like" "POST" "" "$JWT_TOKEN"

    echo ""

    echo -e "${YELLOW}7. Testing Media Service${NC}"
    echo "-------------------------------------------"

    # Test media service health
    test_endpoint "Media Service Health" "$API_GATEWAY/api/$API_VERSION/media/health" "GET" "" "$JWT_TOKEN"

    # Get user media
    test_endpoint "Get User Media" "$API_GATEWAY/api/$API_VERSION/media/user/me" "GET" "" "$JWT_TOKEN"

    echo ""

    echo -e "${YELLOW}8. Testing Messaging Service${NC}"
    echo "-------------------------------------------"

    # Get conversations
    test_endpoint "Get Conversations" "$API_GATEWAY/api/$API_VERSION/messages/conversations" "GET" "" "$JWT_TOKEN"

    # Send a message (to user ID 2)
    MESSAGE_DATA='{"receiverId":2,"content":"Hello! Testing messaging service."}'
    test_endpoint "Send Message" "$API_GATEWAY/api/$API_VERSION/messages/send" "POST" "$MESSAGE_DATA" "$JWT_TOKEN"

    echo ""

    echo -e "${YELLOW}9. Testing ML Model Service${NC}"
    echo "-------------------------------------------"

    # Test ML model health
    ML_HEALTH=$(curl -s http://localhost:5000/health 2>/dev/null || echo "")
    if [ -n "$ML_HEALTH" ]; then
        print_test "ML Model Service Health" "PASS"
    else
        print_test "ML Model Service Health" "FAIL"
    fi

    # Test content recommendation
    RECOMMEND_DATA='{"userId":1,"contentType":"post","limit":10}'
    RECOMMEND_RESPONSE=$(curl -s -X POST \
      "http://localhost:5000/recommend" \
      -H "Content-Type: application/json" \
      -d "$RECOMMEND_DATA" 2>/dev/null || echo "")

    if [ -n "$RECOMMEND_RESPONSE" ]; then
        print_test "Content Recommendation" "PASS"
    else
        print_test "Content Recommendation" "FAIL"
    fi

else
    echo -e "${RED}Skipping authenticated tests - no JWT token available${NC}"
fi

echo ""
echo -e "${YELLOW}10. Testing Database Connections${NC}"
echo "-------------------------------------------"

# Test PostgreSQL connections
for port in 5432 5433 5434; do
    nc -z localhost $port 2>/dev/null
    if [ $? -eq 0 ]; then
        print_test "PostgreSQL connection on port $port" "PASS"
    else
        print_test "PostgreSQL connection on port $port" "FAIL"
    fi
done

# Test Redis
nc -z localhost 6379 2>/dev/null
if [ $? -eq 0 ]; then
    print_test "Redis connection" "PASS"
else
    print_test "Redis connection" "FAIL"
fi

# Test MongoDB
nc -z localhost 27017 2>/dev/null
if [ $? -eq 0 ]; then
    print_test "MongoDB connection" "PASS"
else
    print_test "MongoDB connection" "FAIL"
fi

# Test RabbitMQ
nc -z localhost 5672 2>/dev/null
if [ $? -eq 0 ]; then
    print_test "RabbitMQ connection" "PASS"
else
    print_test "RabbitMQ connection" "FAIL"
fi

# Test MinIO
nc -z localhost 9000 2>/dev/null
if [ $? -eq 0 ]; then
    print_test "MinIO connection" "PASS"
else
    print_test "MinIO connection" "FAIL"
fi

echo ""
echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}         TEST SUMMARY                   ${NC}"
echo -e "${BLUE}========================================${NC}"
echo -e "Total Tests:   ${BLUE}$TOTAL_TESTS${NC}"
echo -e "Passed:        ${GREEN}$PASSED_TESTS${NC}"
echo -e "Failed:        ${RED}$FAILED_TESTS${NC}"

if [ $FAILED_TESTS -eq 0 ]; then
    echo -e "\n${GREEN}🎉 All tests passed! Your backend is working perfectly!${NC}"
    exit 0
else
    PASS_RATE=$((PASSED_TESTS * 100 / TOTAL_TESTS))
    echo -e "\n${YELLOW}⚠️  Pass Rate: ${PASS_RATE}%${NC}"
    if [ $PASS_RATE -ge 80 ]; then
        echo -e "${GREEN}Your backend is mostly working well!${NC}"
        exit 0
    else
        echo -e "${RED}Some services need attention.${NC}"
        exit 1
    fi
fi

