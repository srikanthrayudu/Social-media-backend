#!/bin/bash
# ═══════════════════════════════════════════════════════════════════
# Login Testing Script via API Gateway
# ═══════════════════════════════════════════════════════════════════

set -e

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$PROJECT_DIR"

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo "════════════════════════════════════════════════════════════════"
echo "  API Gateway Login Testing Suite"
echo "════════════════════════════════════════════════════════════════"
echo ""

# Configuration
API_GATEWAY_URL="${API_GATEWAY_URL:-http://localhost:8080}"
AUTH_SERVICE_URL="${AUTH_SERVICE_URL:-http://localhost:8084}"
DEMO_USERNAME="${DEMO_USERNAME:-demotest}"
DEMO_PASSWORD="${DEMO_PASSWORD:-Demo@test1}"
DEMO_EMAIL="${DEMO_EMAIL:-demotest@example.com}"

# Check if services are running
check_services() {
    echo -e "${BLUE}[1/5] Checking if services are running...${NC}"
    echo ""

    # Check podman containers
    RUNNING_CONTAINERS=$(podman ps --format "{{.Names}}" 2>/dev/null || echo "")

    if [[ -z "$RUNNING_CONTAINERS" ]]; then
        echo -e "${YELLOW}⚠️  No containers running. Starting services...${NC}"
        echo ""
        ./start-system-podman.sh
        echo ""
        echo -e "${YELLOW}⏳ Waiting 30 seconds for services to initialize...${NC}"
        sleep 30
    else
        echo -e "${GREEN}✓ Containers are running:${NC}"
        echo "$RUNNING_CONTAINERS" | head -10
        echo ""
    fi

    # Check if auth-service is in the list
    if ! echo "$RUNNING_CONTAINERS" | grep -q "auth-service"; then
        echo -e "${RED}✗ auth-service is not running${NC}"
        echo -e "${YELLOW}  Starting auth-service...${NC}"
        podman compose -f podman-compose.yml up -d auth-service
        sleep 20
    fi

    # Check if api-gateway is in the list
    if ! echo "$RUNNING_CONTAINERS" | grep -q "api-gateway"; then
        echo -e "${RED}✗ api-gateway is not running${NC}"
        echo -e "${YELLOW}  Starting api-gateway...${NC}"
        podman compose -f podman-compose.yml up -d api-gateway
        sleep 15
    fi
}

# Test API Gateway accessibility
test_gateway_health() {
    echo -e "${BLUE}[2/5] Testing API Gateway accessibility...${NC}"
    echo ""

    # Try different possible ports
    for PORT in 8080 8000; do
        if curl -s -f "http://localhost:${PORT}/actuator/health" > /dev/null 2>&1; then
            API_GATEWAY_URL="http://localhost:${PORT}"
            echo -e "${GREEN}✓ API Gateway is accessible at ${API_GATEWAY_URL}${NC}"
            echo ""
            return 0
        fi
    done

    echo -e "${RED}✗ API Gateway is not accessible${NC}"
    echo -e "${YELLOW}  Checking logs...${NC}"
    podman logs api-gateway --tail 20 2>&1 || echo "Could not fetch logs"
    echo ""
    return 1
}

# Test Auth Service accessibility
test_auth_service_health() {
    echo -e "${BLUE}[3/5] Testing Auth Service accessibility...${NC}"
    echo ""

    if curl -s -f "http://localhost:8084/actuator/health" > /dev/null 2>&1; then
        echo -e "${GREEN}✓ Auth Service is accessible${NC}"
        echo ""
        return 0
    else
        echo -e "${RED}✗ Auth Service is not accessible${NC}"
        echo -e "${YELLOW}  Checking logs...${NC}"
        podman logs auth-service --tail 30 2>&1 || echo "Could not fetch logs"
        echo ""
        return 1
    fi
}

# Register a test user (if needed)
register_user() {
    echo -e "${BLUE}[4/5] Registering test user...${NC}"
    echo ""

    REGISTER_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST \
        "${API_GATEWAY_URL}/api/v1/auth/register" \
        -H "Content-Type: application/json" \
        -d "{
            \"username\": \"${DEMO_USERNAME}\",
            \"password\": \"${DEMO_PASSWORD}\",
            \"email\": \"${DEMO_EMAIL}\"
        }" 2>&1)

    HTTP_CODE=$(echo "$REGISTER_RESPONSE" | tail -n1)
    RESPONSE_BODY=$(echo "$REGISTER_RESPONSE" | head -n-1)

    if [[ "$HTTP_CODE" == "201" ]]; then
        echo -e "${GREEN}✓ User registered successfully${NC}"
        echo "Response: $RESPONSE_BODY"
        echo ""
        return 0
    elif [[ "$HTTP_CODE" == "409" ]] || [[ "$RESPONSE_BODY" == *"already exists"* ]]; then
        echo -e "${YELLOW}⚠️  User already exists (this is OK)${NC}"
        echo ""
        return 0
    else
        echo -e "${YELLOW}⚠️  Registration response: HTTP $HTTP_CODE${NC}"
        echo "Response: $RESPONSE_BODY"
        echo ""
        return 0  # Continue anyway
    fi
}

# Test login through API Gateway
test_login() {
    echo -e "${BLUE}[5/5] Testing login through API Gateway...${NC}"
    echo ""

    echo "Endpoint: ${API_GATEWAY_URL}/api/v1/auth/login"
    echo "Username: ${DEMO_USERNAME}"
    echo "Password: ${DEMO_PASSWORD}"
    echo ""

    LOGIN_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST \
        "${API_GATEWAY_URL}/api/v1/auth/login" \
        -H "Content-Type: application/json" \
        -H "User-Agent: LoginTestScript/1.0" \
        -d "{
            \"identifier\": \"${DEMO_USERNAME}\",
            \"password\": \"${DEMO_PASSWORD}\"
        }" 2>&1)

    HTTP_CODE=$(echo "$LOGIN_RESPONSE" | tail -n1)
    RESPONSE_BODY=$(echo "$LOGIN_RESPONSE" | head -n-1)

    echo "HTTP Status: $HTTP_CODE"
    echo "Response Body:"
    echo "$RESPONSE_BODY" | jq '.' 2>/dev/null || echo "$RESPONSE_BODY"
    echo ""

    if [[ "$HTTP_CODE" == "200" ]]; then
        echo -e "${GREEN}════════════════════════════════════════════════════════════════${NC}"
        echo -e "${GREEN}✓✓✓ LOGIN SUCCESSFUL! ✓✓✓${NC}"
        echo -e "${GREEN}════════════════════════════════════════════════════════════════${NC}"
        echo ""

        # Extract and display token
        TOKEN=$(echo "$RESPONSE_BODY" | jq -r '.token' 2>/dev/null || echo "")
        if [[ -n "$TOKEN" && "$TOKEN" != "null" ]]; then
            echo -e "${GREEN}JWT Token:${NC}"
            echo "$TOKEN"
            echo ""
            echo -e "${YELLOW}To use this token in requests:${NC}"
            echo "curl -H \"Authorization: Bearer $TOKEN\" ${API_GATEWAY_URL}/api/v1/users/me"
            echo ""
        fi

        return 0
    else
        echo -e "${RED}════════════════════════════════════════════════════════════════${NC}"
        echo -e "${RED}✗✗✗ LOGIN FAILED! ✗✗✗${NC}"
        echo -e "${RED}════════════════════════════════════════════════════════════════${NC}"
        echo ""
        return 1
    fi
}

# Alternative: Test direct auth-service login
test_direct_auth_login() {
    echo ""
    echo -e "${BLUE}[BONUS] Testing direct auth-service login (bypass gateway)...${NC}"
    echo ""

    DIRECT_LOGIN_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST \
        "http://localhost:8084/v1/auth/login" \
        -H "Content-Type: application/json" \
        -H "User-Agent: LoginTestScript/1.0" \
        -d "{
            \"identifier\": \"${DEMO_USERNAME}\",
            \"password\": \"${DEMO_PASSWORD}\"
        }" 2>&1)

    HTTP_CODE=$(echo "$DIRECT_LOGIN_RESPONSE" | tail -n1)
    RESPONSE_BODY=$(echo "$DIRECT_LOGIN_RESPONSE" | head -n-1)

    echo "HTTP Status: $HTTP_CODE"
    echo "Response Body:"
    echo "$RESPONSE_BODY" | jq '.' 2>/dev/null || echo "$RESPONSE_BODY"
    echo ""

    if [[ "$HTTP_CODE" == "200" ]]; then
        echo -e "${GREEN}✓ Direct auth-service login works${NC}"
        echo ""
    else
        echo -e "${RED}✗ Direct auth-service login failed${NC}"
        echo ""
    fi
}

# Display service information
display_service_info() {
    echo ""
    echo "════════════════════════════════════════════════════════════════"
    echo "  Service Information"
    echo "════════════════════════════════════════════════════════════════"
    echo ""
    echo "Running containers:"
    podman ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}" 2>/dev/null || echo "Could not list containers"
    echo ""
    echo "API Endpoints:"
    echo "  Gateway:      ${API_GATEWAY_URL}"
    echo "  Auth Service: http://localhost:8084"
    echo ""
}

# Main execution
main() {
    check_services

    if ! test_gateway_health; then
        echo -e "${RED}Cannot proceed without API Gateway${NC}"
        display_service_info
        exit 1
    fi

    if ! test_auth_service_health; then
        echo -e "${RED}Cannot proceed without Auth Service${NC}"
        display_service_info
        exit 1
    fi

    register_user
    test_login
    test_direct_auth_login
    display_service_info

    echo "════════════════════════════════════════════════════════════════"
    echo "  Testing Complete!"
    echo "════════════════════════════════════════════════════════════════"
}

# Run main function
main

