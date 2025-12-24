#!/bin/bash

# API Gateway Routes Test Script
# Tests all configured routes to verify gateway is routing correctly

GATEWAY_URL="http://localhost:8080"
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo "======================================"
echo "API Gateway Routes Test"
echo "Gateway URL: $GATEWAY_URL"
echo "======================================"
echo ""

# Test 1: Gateway Health
echo -e "${YELLOW}1. Testing Gateway Health${NC}"
HEALTH=$(curl -s -o /dev/null -w "%{http_code}" $GATEWAY_URL/actuator/health)
if [ "$HEALTH" == "200" ]; then
    echo -e "${GREEN}✓ Gateway is healthy (HTTP $HEALTH)${NC}"
else
    echo -e "${RED}✗ Gateway health check failed (HTTP $HEALTH)${NC}"
    echo -e "${RED}Make sure the gateway is running!${NC}"
    exit 1
fi
echo ""

# Test 2: Auth Service Route
echo -e "${YELLOW}2. Testing Auth Service Route${NC}"
echo "   Route: /api/v1/auth/health → auth-service:8084"
AUTH_HEALTH=$(curl -s -o /dev/null -w "%{http_code}" $GATEWAY_URL/api/v1/auth/health 2>/dev/null || echo "000")
if [ "$AUTH_HEALTH" == "200" ] || [ "$AUTH_HEALTH" == "404" ]; then
    echo -e "${GREEN}✓ Auth service route is accessible (HTTP $AUTH_HEALTH)${NC}"
else
    echo -e "${RED}✗ Auth service route failed (HTTP $AUTH_HEALTH)${NC}"
fi
echo ""

# Test 3: User Service Route
echo -e "${YELLOW}3. Testing User Service Route${NC}"
echo "   Route: /api/v1/users → user-service:8081"
USER_HEALTH=$(curl -s -o /dev/null -w "%{http_code}" $GATEWAY_URL/api/v1/users 2>/dev/null || echo "000")
if [ "$USER_HEALTH" == "200" ] || [ "$USER_HEALTH" == "401" ] || [ "$USER_HEALTH" == "403" ]; then
    echo -e "${GREEN}✓ User service route is accessible (HTTP $USER_HEALTH)${NC}"
    echo "   (401/403 expected for authenticated endpoints)"
else
    echo -e "${RED}✗ User service route failed (HTTP $USER_HEALTH)${NC}"
fi
echo ""

# Test 4: Media Service Route
echo -e "${YELLOW}4. Testing Media Service Route${NC}"
echo "   Route: /api/v1/media → media-service:8082"
MEDIA_HEALTH=$(curl -s -o /dev/null -w "%{http_code}" $GATEWAY_URL/api/v1/media 2>/dev/null || echo "000")
if [ "$MEDIA_HEALTH" == "200" ] || [ "$MEDIA_HEALTH" == "401" ] || [ "$MEDIA_HEALTH" == "403" ]; then
    echo -e "${GREEN}✓ Media service route is accessible (HTTP $MEDIA_HEALTH)${NC}"
    echo "   (401/403 expected for authenticated endpoints)"
else
    echo -e "${RED}✗ Media service route failed (HTTP $MEDIA_HEALTH)${NC}"
fi
echo ""

# Test 5: Feed Service Route
echo -e "${YELLOW}5. Testing Feed Service Route${NC}"
echo "   Route: /api/v1/feed → feed-service:8083"
FEED_HEALTH=$(curl -s -o /dev/null -w "%{http_code}" $GATEWAY_URL/api/v1/feed 2>/dev/null || echo "000")
if [ "$FEED_HEALTH" == "200" ] || [ "$FEED_HEALTH" == "401" ] || [ "$FEED_HEALTH" == "403" ]; then
    echo -e "${GREEN}✓ Feed service route is accessible (HTTP $FEED_HEALTH)${NC}"
    echo "   (401/403 expected for authenticated endpoints)"
else
    echo -e "${RED}✗ Feed service route failed (HTTP $FEED_HEALTH)${NC}"
fi
echo ""

# Test 6: Comment Service Route
echo -e "${YELLOW}6. Testing Comment Service Route${NC}"
echo "   Route: /api/v1/comments → comment-service:8085"
COMMENT_HEALTH=$(curl -s -o /dev/null -w "%{http_code}" $GATEWAY_URL/api/v1/comments 2>/dev/null || echo "000")
if [ "$COMMENT_HEALTH" == "200" ] || [ "$COMMENT_HEALTH" == "401" ] || [ "$COMMENT_HEALTH" == "403" ]; then
    echo -e "${GREEN}✓ Comment service route is accessible (HTTP $COMMENT_HEALTH)${NC}"
    echo "   (401/403 expected for authenticated endpoints)"
else
    echo -e "${RED}✗ Comment service route failed (HTTP $COMMENT_HEALTH)${NC}"
fi
echo ""

# Test 7: Social Graph Service Route
echo -e "${YELLOW}7. Testing Social Graph Service Route${NC}"
echo "   Route: /api/v1/social-graph → social-graph-service:8086"
SOCIAL_HEALTH=$(curl -s -o /dev/null -w "%{http_code}" $GATEWAY_URL/api/v1/social-graph 2>/dev/null || echo "000")
if [ "$SOCIAL_HEALTH" == "200" ] || [ "$SOCIAL_HEALTH" == "401" ] || [ "$SOCIAL_HEALTH" == "403" ] || [ "$SOCIAL_HEALTH" == "404" ]; then
    echo -e "${GREEN}✓ Social Graph service route is accessible (HTTP $SOCIAL_HEALTH)${NC}"
    echo "   (401/403/404 expected for authenticated endpoints)"
else
    echo -e "${RED}✗ Social Graph service route failed (HTTP $SOCIAL_HEALTH)${NC}"
fi
echo ""

# Test 8: Messaging Service Route
echo -e "${YELLOW}8. Testing Messaging Service Route${NC}"
echo "   Route: /api/v1/conversations → messaging-service:8087"
MESSAGING_HEALTH=$(curl -s -o /dev/null -w "%{http_code}" $GATEWAY_URL/api/v1/conversations 2>/dev/null || echo "000")
if [ "$MESSAGING_HEALTH" == "200" ] || [ "$MESSAGING_HEALTH" == "401" ] || [ "$MESSAGING_HEALTH" == "403" ]; then
    echo -e "${GREEN}✓ Messaging service route is accessible (HTTP $MESSAGING_HEALTH)${NC}"
    echo "   (401/403 expected for authenticated endpoints)"
else
    echo -e "${RED}✗ Messaging service route failed (HTTP $MESSAGING_HEALTH)${NC}"
fi
echo ""

# Test 9: CORS Configuration
echo -e "${YELLOW}9. Testing CORS Configuration${NC}"
CORS_HEADERS=$(curl -s -I -X OPTIONS $GATEWAY_URL/api/v1/auth/health \
  -H "Origin: http://localhost:3000" \
  -H "Access-Control-Request-Method: GET" | grep -i "access-control")
if [ ! -z "$CORS_HEADERS" ]; then
    echo -e "${GREEN}✓ CORS headers are configured${NC}"
    echo "$CORS_HEADERS" | sed 's/^/   /'
else
    echo -e "${YELLOW}⚠ CORS headers not found (may be OK if not using CORS)${NC}"
fi
echo ""

echo "======================================"
echo "Test Complete!"
echo "======================================"
echo ""
echo "Note: Some services may return 401/403 for authenticated endpoints."
echo "This is expected behavior. The important thing is that routes are accessible."
echo ""
echo "To test with authentication:"
echo "1. Login: curl -X POST $GATEWAY_URL/api/v1/auth/login -H 'Content-Type: application/json' -d '{\"username\":\"demo\",\"password\":\"demo123\"}'"
echo "2. Use returned token: curl -H 'Authorization: Bearer <token>' $GATEWAY_URL/api/v1/users/1"

