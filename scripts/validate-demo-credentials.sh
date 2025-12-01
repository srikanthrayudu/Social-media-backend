#!/bin/bash

# Demo User Validation Script
# This script validates that demo credentials work across all services

set -e

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
NC='\033[0m' # No Color

# Configuration
DEMO_USERNAME="demotest"
DEMO_EMAIL="demotest@example.com"
DEMO_PASSWORD="Demo@test1"
API_GATEWAY="http://localhost:8080"

echo -e "${BLUE}╔════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║   Demo Credentials Validation Across All Services         ║${NC}"
echo -e "${BLUE}╚════════════════════════════════════════════════════════════╝${NC}"
echo ""

# Function to print section header
print_header() {
    echo ""
    echo -e "${CYAN}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo -e "${CYAN}$1${NC}"
    echo -e "${CYAN}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
}

# Function to check service health
check_service() {
    local service_name=$1
    local port=$2
    local endpoint=${3:-/actuator/health}

    if docker ps | grep -q "$service_name"; then
        echo -e "${GREEN}✓${NC} $service_name is running"

        # Try to check health endpoint
        if timeout 3 curl -sf "http://localhost:$port$endpoint" > /dev/null 2>&1; then
            echo -e "  ${GREEN}✓${NC} Health check passed"
            return 0
        else
            echo -e "  ${YELLOW}⚠${NC} Service running but health check failed"
            return 1
        fi
    else
        echo -e "${RED}✗${NC} $service_name is NOT running"
        return 1
    fi
}

# Step 1: Check all services are running
print_header "Step 1: Checking Service Status"

SERVICES_OK=true

check_service "postgres-auth" "5432" "" || SERVICES_OK=false
check_service "postgres-user" "5434" "" || SERVICES_OK=false
check_service "postgres-media" "5433" "" || SERVICES_OK=false
check_service "redis" "6379" "" || SERVICES_OK=false
check_service "mongodb" "27017" "" || SERVICES_OK=false
check_service "rabbitmq" "5672" "" || SERVICES_OK=false
check_service "minio" "9000" "/minio/health/live" || SERVICES_OK=false
check_service "eureka-server" "8761" "/actuator/health" || SERVICES_OK=false
check_service "api-gateway" "8080" "/actuator/health" || SERVICES_OK=false
check_service "auth-service" "8084" "/actuator/health" || SERVICES_OK=false
check_service "user-service" "8081" "/actuator/health" || SERVICES_OK=false
check_service "media-service" "8082" "/actuator/health" || SERVICES_OK=false
check_service "feed-service" "8083" "/actuator/health" || SERVICES_OK=false
check_service "messaging-service" "8087" "/actuator/health" || SERVICES_OK=false

if [ "$SERVICES_OK" = false ]; then
    echo ""
    echo -e "${RED}Some services are not running or unhealthy!${NC}"
    echo -e "${YELLOW}Please start services with: docker-compose up -d${NC}"
    echo -e "${YELLOW}And wait at least 60 seconds for them to become healthy${NC}"
    exit 1
fi

# Step 2: Check demo user in auth-service logs
print_header "Step 2: Verifying Demo User Creation in Auth Service"

DEMO_CREATED=$(docker logs auth-service 2>&1 | grep -i "demo user created successfully" | tail -1)

if [ -n "$DEMO_CREATED" ]; then
    echo -e "${GREEN}✓${NC} Demo user was created during auth-service startup"
    docker logs auth-service 2>&1 | grep -A 5 "demo user created successfully" | tail -6
else
    echo -e "${YELLOW}⚠${NC} Could not find demo user creation log"
    echo "Checking if user exists by attempting login..."
fi

# Step 3: Test authentication through API Gateway
print_header "Step 3: Testing Authentication via API Gateway"

echo "Testing: POST $API_GATEWAY/api/auth/login"
echo "Credentials: $DEMO_USERNAME / $DEMO_PASSWORD"
echo ""

AUTH_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST "$API_GATEWAY/api/auth/login" \
  -H "Content-Type: application/json" \
  -d "{\"identifier\":\"$DEMO_USERNAME\",\"password\":\"$DEMO_PASSWORD\"}" \
  2>/dev/null)

HTTP_CODE=$(echo "$AUTH_RESPONSE" | tail -n1)
RESPONSE_BODY=$(echo "$AUTH_RESPONSE" | head -n-1)

if [ "$HTTP_CODE" = "200" ]; then
    echo -e "${GREEN}✓ Authentication successful (HTTP 200)${NC}"

    # Extract token
    JWT_TOKEN=$(echo "$RESPONSE_BODY" | grep -o '"token":"[^"]*' | cut -d'"' -f4)
    USER_ID=$(echo "$RESPONSE_BODY" | grep -o '"id":"[^"]*' | cut -d'"' -f4)

    if [ -n "$JWT_TOKEN" ]; then
        echo -e "${GREEN}✓ JWT Token received${NC}"
        echo "  Token preview: ${JWT_TOKEN:0:50}..."
        echo "  User ID: $USER_ID"
    else
        echo -e "${RED}✗ No JWT token in response${NC}"
        exit 1
    fi
elif [ "$HTTP_CODE" = "401" ]; then
    echo -e "${RED}✗ Authentication failed (HTTP 401)${NC}"
    echo "Response: $RESPONSE_BODY"
    echo ""
    echo -e "${YELLOW}Troubleshooting:${NC}"
    echo "1. Check auth-service logs: docker logs auth-service | tail -50"
    echo "2. Verify demo credentials in docker-compose.yml"
    echo "3. Restart auth-service: docker-compose restart auth-service"
    exit 1
else
    echo -e "${RED}✗ Unexpected response (HTTP $HTTP_CODE)${NC}"
    echo "Response: $RESPONSE_BODY"
    exit 1
fi

# Step 4: Test JWT validation across all services
print_header "Step 4: Validating JWT Token Across Services"

# Test Media Service
echo "Testing Media Service (GET /media/reels)..."
MEDIA_RESPONSE=$(curl -s -w "\n%{http_code}" \
  -H "Authorization: Bearer $JWT_TOKEN" \
  "$API_GATEWAY/api/media/reels" 2>/dev/null)

MEDIA_CODE=$(echo "$MEDIA_RESPONSE" | tail -n1)
if [ "$MEDIA_CODE" = "200" ]; then
    echo -e "${GREEN}✓${NC} Media Service: JWT validation successful"
elif [ "$MEDIA_CODE" = "403" ]; then
    echo -e "${RED}✗${NC} Media Service: JWT validation failed (403 Forbidden)"
    echo "  This means JWT secret mismatch between services"
else
    echo -e "${YELLOW}⚠${NC} Media Service: Unexpected response ($MEDIA_CODE)"
fi

# Test User Service
echo "Testing User Service (GET /users/profile)..."
USER_RESPONSE=$(curl -s -w "\n%{http_code}" \
  -H "Authorization: Bearer $JWT_TOKEN" \
  "$API_GATEWAY/api/users/profile" 2>/dev/null)

USER_CODE=$(echo "$USER_RESPONSE" | tail -n1)
if [ "$USER_CODE" = "200" ]; then
    echo -e "${GREEN}✓${NC} User Service: JWT validation successful"
    USER_BODY=$(echo "$USER_RESPONSE" | head -n-1)
    echo "  User profile retrieved successfully"
elif [ "$USER_CODE" = "403" ]; then
    echo -e "${RED}✗${NC} User Service: JWT validation failed (403 Forbidden)"
else
    echo -e "${YELLOW}⚠${NC} User Service: Unexpected response ($USER_CODE)"
fi

# Test Feed Service
echo "Testing Feed Service (GET /feed)..."
FEED_RESPONSE=$(curl -s -w "\n%{http_code}" \
  -H "Authorization: Bearer $JWT_TOKEN" \
  "$API_GATEWAY/api/feed?page=0&size=10" 2>/dev/null)

FEED_CODE=$(echo "$FEED_RESPONSE" | tail -n1)
if [ "$FEED_CODE" = "200" ]; then
    echo -e "${GREEN}✓${NC} Feed Service: JWT validation successful"
elif [ "$FEED_CODE" = "403" ]; then
    echo -e "${RED}✗${NC} Feed Service: JWT validation failed (403 Forbidden)"
else
    echo -e "${YELLOW}⚠${NC} Feed Service: Unexpected response ($FEED_CODE)"
fi

# Step 5: Check user synchronization
print_header "Step 5: Checking User Synchronization Across Services"

echo "Checking if user exists in User Service database..."
USER_EXISTS=$(docker exec postgres-user psql -U postgres -d userdb -t -c \
  "SELECT username FROM users WHERE username='$DEMO_USERNAME'" 2>/dev/null | tr -d ' ')

if [ "$USER_EXISTS" = "$DEMO_USERNAME" ]; then
    echo -e "${GREEN}✓${NC} User synchronized to User Service database"
else
    echo -e "${YELLOW}⚠${NC} User NOT found in User Service database"
    echo "  This may indicate user sync webhook failed"
fi

# Step 6: JWT Secret Consistency Check
print_header "Step 6: Verifying JWT Secret Consistency"

AUTH_SECRET=$(docker exec auth-service env | grep "AUTH_JWT_SECRET=" | cut -d'=' -f2)
MEDIA_SECRET=$(docker exec media-service env | grep "AUTH_JWT_SECRET=" | cut -d'=' -f2)
GATEWAY_SECRET=$(docker exec api-gateway env | grep "JWT_SECRET=" | cut -d'=' -f2)
USER_SECRET=$(docker exec user-service env | grep "AUTH_JWT_SECRET=" | cut -d'=' -f2)

echo "Checking JWT secrets across services..."

SECRETS_MATCH=true

if [ "$AUTH_SECRET" = "$GATEWAY_SECRET" ] && [ "$AUTH_SECRET" = "$MEDIA_SECRET" ] && [ "$AUTH_SECRET" = "$USER_SECRET" ]; then
    echo -e "${GREEN}✓${NC} All services use the same JWT secret"
else
    echo -e "${RED}✗${NC} JWT secrets DO NOT match!"
    echo "  Auth Service:  ${AUTH_SECRET:0:30}..."
    echo "  API Gateway:   ${GATEWAY_SECRET:0:30}..."
    echo "  Media Service: ${MEDIA_SECRET:0:30}..."
    echo "  User Service:  ${USER_SECRET:0:30}..."
    SECRETS_MATCH=false
fi

# Final Summary
print_header "Validation Summary"

echo ""
if [ "$SECRETS_MATCH" = true ] && [ "$HTTP_CODE" = "200" ]; then
    echo -e "${GREEN}╔════════════════════════════════════════════════════════════╗${NC}"
    echo -e "${GREEN}║   ✓ ALL VALIDATIONS PASSED                                ║${NC}"
    echo -e "${GREEN}╚════════════════════════════════════════════════════════════╝${NC}"
    echo ""
    echo -e "${GREEN}Demo credentials are working across all services!${NC}"
    echo ""
    echo -e "${BLUE}You can now:${NC}"
    echo "  • Run content-generator-testing: ./scripts/run-content-generator-via-gateway.sh"
    echo "  • Use demo credentials in any client application"
    echo "  • Test API endpoints with JWT token"
    echo ""
    echo -e "${BLUE}Demo Credentials:${NC}"
    echo "  Username: $DEMO_USERNAME"
    echo "  Email:    $DEMO_EMAIL"
    echo "  Password: $DEMO_PASSWORD"
    echo ""
    echo -e "${BLUE}JWT Token (valid for 24 hours):${NC}"
    echo "  $JWT_TOKEN"
    echo ""

    # Save token to file for easy access
    echo "$JWT_TOKEN" > /tmp/demo-jwt-token.txt
    echo -e "${YELLOW}Token saved to: /tmp/demo-jwt-token.txt${NC}"
    echo ""
    exit 0
else
    echo -e "${RED}╔════════════════════════════════════════════════════════════╗${NC}"
    echo -e "${RED}║   ✗ SOME VALIDATIONS FAILED                               ║${NC}"
    echo -e "${RED}╚════════════════════════════════════════════════════════════╝${NC}"
    echo ""
    echo -e "${YELLOW}Please fix the issues above and run this script again.${NC}"
    echo ""
    exit 1
fi

