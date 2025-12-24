#!/bin/bash

################################################################################
# Authentication Testing Script - Through API Gateway
#
# This script tests the complete authentication flow through the API Gateway
# including registration, login, token validation, and protected endpoints.
################################################################################

set -e

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
BOLD='\033[1m'
NC='\033[0m'

# Configuration
API_GATEWAY_URL="http://localhost:8080"
AUTH_SERVICE_URL="http://localhost:8084"

# Test user data
TEST_EMAIL="test-$(date +%s)@example.com"
TEST_USERNAME="testuser-$(date +%s)"
TEST_PASSWORD="Test@123456"

# Storage for tokens
ACCESS_TOKEN=""
REFRESH_TOKEN=""
USER_ID=""

################################################################################
# Helper Functions
################################################################################

print_header() {
    echo -e "${BLUE}${BOLD}"
    echo "╔═══════════════════════════════════════════════════════════════╗"
    echo "║    Authentication Testing - Through API Gateway              ║"
    echo "╚═══════════════════════════════════════════════════════════════╝"
    echo -e "${NC}"
}

print_section() {
    echo ""
    echo -e "${CYAN}${BOLD}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo -e "${CYAN}${BOLD}  $1${NC}"
    echo -e "${CYAN}${BOLD}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
}

print_test() {
    echo -e "${YELLOW}▶ $1${NC}"
}

print_success() {
    echo -e "${GREEN}✓ $1${NC}"
}

print_error() {
    echo -e "${RED}✗ $1${NC}"
}

print_info() {
    echo -e "${BLUE}ℹ $1${NC}"
}

print_response() {
    echo -e "${CYAN}Response:${NC}"
    echo "$1" | jq . 2>/dev/null || echo "$1"
}

################################################################################
# Test 1: Service Health Checks
################################################################################

test_health_checks() {
    print_section "Test 1: Service Health Checks"

    print_test "Checking API Gateway health..."
    local gateway_health=$(curl -s -w "\n%{http_code}" http://localhost:8080/actuator/health)
    local gateway_status=$(echo "$gateway_health" | tail -1)
    local gateway_body=$(echo "$gateway_health" | head -n -1)

    if [ "$gateway_status" = "200" ]; then
        print_success "API Gateway is healthy"
        print_response "$gateway_body"
    else
        print_error "API Gateway is not healthy (HTTP $gateway_status)"
        return 1
    fi

    echo ""
    print_test "Checking Auth Service health (direct)..."
    local auth_health=$(curl -s -w "\n%{http_code}" http://localhost:8084/actuator/health)
    local auth_status=$(echo "$auth_health" | tail -1)
    local auth_body=$(echo "$auth_health" | head -n -1)

    if [ "$auth_status" = "200" ]; then
        print_success "Auth Service is healthy"
        print_response "$auth_body"
    else
        print_error "Auth Service is not healthy (HTTP $auth_status)"
        return 1
    fi
}

################################################################################
# Test 2: User Registration
################################################################################

test_registration() {
    print_section "Test 2: User Registration"

    print_info "Test User Details:"
    echo "  Email:    $TEST_EMAIL"
    echo "  Username: $TEST_USERNAME"
    echo "  Password: $TEST_PASSWORD"
    echo ""

    print_test "Registering new user through API Gateway..."

    local response=$(curl -s -w "\n%{http_code}" -X POST \
        "$API_GATEWAY_URL/api/auth/register" \
        -H "Content-Type: application/json" \
        -d "{
            \"username\": \"$TEST_USERNAME\",
            \"email\": \"$TEST_EMAIL\",
            \"password\": \"$TEST_PASSWORD\"
        }")

    local status_code=$(echo "$response" | tail -1)
    local body=$(echo "$response" | head -n -1)

    if [ "$status_code" = "200" ] || [ "$status_code" = "201" ]; then
        print_success "User registered successfully (HTTP $status_code)"
        print_response "$body"

        # Extract user ID if available
        USER_ID=$(echo "$body" | jq -r '.userId // .id // .data.userId // .data.id // empty' 2>/dev/null)
        if [ -n "$USER_ID" ] && [ "$USER_ID" != "null" ]; then
            print_info "User ID: $USER_ID"
        fi
    else
        print_error "Registration failed (HTTP $status_code)"
        print_response "$body"
        return 1
    fi
}

################################################################################
# Test 3: User Login
################################################################################

test_login() {
    print_section "Test 3: User Login"

    print_test "Logging in with credentials..."

    local response=$(curl -s -w "\n%{http_code}" -X POST \
        "$API_GATEWAY_URL/api/auth/login" \
        -H "Content-Type: application/json" \
        -d "{
            \"username\": \"$TEST_USERNAME\",
            \"password\": \"$TEST_PASSWORD\"
        }")

    local status_code=$(echo "$response" | tail -1)
    local body=$(echo "$response" | head -n -1)

    if [ "$status_code" = "200" ]; then
        print_success "Login successful (HTTP $status_code)"
        print_response "$body"

        # Extract tokens
        ACCESS_TOKEN=$(echo "$body" | jq -r '.accessToken // .access_token // .token // empty' 2>/dev/null)
        REFRESH_TOKEN=$(echo "$body" | jq -r '.refreshToken // .refresh_token // empty' 2>/dev/null)

        if [ -n "$ACCESS_TOKEN" ] && [ "$ACCESS_TOKEN" != "null" ]; then
            print_success "Access Token received: ${ACCESS_TOKEN:0:50}..."
        else
            print_error "No access token in response"
            return 1
        fi

        if [ -n "$REFRESH_TOKEN" ] && [ "$REFRESH_TOKEN" != "null" ]; then
            print_success "Refresh Token received: ${REFRESH_TOKEN:0:50}..."
        fi
    else
        print_error "Login failed (HTTP $status_code)"
        print_response "$body"
        return 1
    fi
}

################################################################################
# Test 4: Access Protected Endpoint
################################################################################

test_protected_endpoint() {
    print_section "Test 4: Access Protected Endpoint"

    if [ -z "$ACCESS_TOKEN" ] || [ "$ACCESS_TOKEN" = "null" ]; then
        print_error "No access token available. Skipping protected endpoint test."
        return 1
    fi

    print_test "Accessing protected user profile endpoint..."

    local response=$(curl -s -w "\n%{http_code}" -X GET \
        "$API_GATEWAY_URL/api/users/me" \
        -H "Authorization: Bearer $ACCESS_TOKEN")

    local status_code=$(echo "$response" | tail -1)
    local body=$(echo "$response" | head -n -1)

    if [ "$status_code" = "200" ]; then
        print_success "Protected endpoint accessed successfully (HTTP $status_code)"
        print_response "$body"
    else
        print_error "Failed to access protected endpoint (HTTP $status_code)"
        print_response "$body"
        return 1
    fi
}

################################################################################
# Test 5: Invalid Token Test
################################################################################

test_invalid_token() {
    print_section "Test 5: Invalid Token Test"

    print_test "Attempting to access protected endpoint with invalid token..."

    local invalid_token="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.invalid.token"

    local response=$(curl -s -w "\n%{http_code}" -X GET \
        "$API_GATEWAY_URL/api/users/me" \
        -H "Authorization: Bearer $invalid_token")

    local status_code=$(echo "$response" | tail -1)
    local body=$(echo "$response" | head -n -1)

    if [ "$status_code" = "401" ] || [ "$status_code" = "403" ]; then
        print_success "Invalid token correctly rejected (HTTP $status_code)"
        print_response "$body"
    else
        print_error "Invalid token was not rejected properly (HTTP $status_code)"
        print_response "$body"
        return 1
    fi
}

################################################################################
# Test 6: No Token Test
################################################################################

test_no_token() {
    print_section "Test 6: No Token Test"

    print_test "Attempting to access protected endpoint without token..."

    local response=$(curl -s -w "\n%{http_code}" -X GET \
        "$API_GATEWAY_URL/api/users/me")

    local status_code=$(echo "$response" | tail -1)
    local body=$(echo "$response" | head -n -1)

    if [ "$status_code" = "401" ] || [ "$status_code" = "403" ]; then
        print_success "Request without token correctly rejected (HTTP $status_code)"
        print_response "$body"
    else
        print_error "Request without token was not rejected (HTTP $status_code)"
        print_response "$body"
        return 1
    fi
}

################################################################################
# Test 7: Refresh Token (if available)
################################################################################

test_refresh_token() {
    print_section "Test 7: Refresh Token Test"

    if [ -z "$REFRESH_TOKEN" ] || [ "$REFRESH_TOKEN" = "null" ]; then
        print_info "No refresh token available. Skipping refresh token test."
        return 0
    fi

    print_test "Refreshing access token..."

    local response=$(curl -s -w "\n%{http_code}" -X POST \
        "$API_GATEWAY_URL/api/auth/refresh" \
        -H "Content-Type: application/json" \
        -d "{
            \"refreshToken\": \"$REFRESH_TOKEN\"
        }")

    local status_code=$(echo "$response" | tail -1)
    local body=$(echo "$response" | head -n -1)

    if [ "$status_code" = "200" ]; then
        print_success "Token refreshed successfully (HTTP $status_code)"
        print_response "$body"

        local new_token=$(echo "$body" | jq -r '.accessToken // .access_token // .token // empty' 2>/dev/null)
        if [ -n "$new_token" ] && [ "$new_token" != "null" ]; then
            print_success "New Access Token: ${new_token:0:50}..."
            ACCESS_TOKEN="$new_token"
        fi
    else
        print_info "Token refresh endpoint may not be available (HTTP $status_code)"
        print_response "$body"
    fi
}

################################################################################
# Test 8: Logout
################################################################################

test_logout() {
    print_section "Test 8: Logout Test"

    if [ -z "$ACCESS_TOKEN" ] || [ "$ACCESS_TOKEN" = "null" ]; then
        print_info "No access token available. Skipping logout test."
        return 0
    fi

    print_test "Logging out..."

    local response=$(curl -s -w "\n%{http_code}" -X POST \
        "$API_GATEWAY_URL/api/auth/logout" \
        -H "Authorization: Bearer $ACCESS_TOKEN")

    local status_code=$(echo "$response" | tail -1)
    local body=$(echo "$response" | head -n -1)

    if [ "$status_code" = "200" ] || [ "$status_code" = "204" ]; then
        print_success "Logout successful (HTTP $status_code)"
        print_response "$body"
    else
        print_info "Logout endpoint may not be available or token already invalidated (HTTP $status_code)"
        print_response "$body"
    fi
}

################################################################################
# Test Summary
################################################################################

print_summary() {
    print_section "Test Summary"

    echo -e "${BOLD}Test Results:${NC}"
    echo ""
    echo "Test User Created:"
    echo "  Email:    $TEST_EMAIL"
    echo "  Username: $TEST_USERNAME"
    [ -n "$USER_ID" ] && echo "  User ID:  $USER_ID"
    echo ""
    echo "Tokens:"
    if [ -n "$ACCESS_TOKEN" ] && [ "$ACCESS_TOKEN" != "null" ]; then
        echo "  Access Token:  ${ACCESS_TOKEN:0:50}..."
    else
        echo "  Access Token:  Not obtained"
    fi
    if [ -n "$REFRESH_TOKEN" ] && [ "$REFRESH_TOKEN" != "null" ]; then
        echo "  Refresh Token: ${REFRESH_TOKEN:0:50}..."
    else
        echo "  Refresh Token: Not obtained"
    fi
    echo ""
    echo -e "${GREEN}${BOLD}All authentication tests completed!${NC}"
}

################################################################################
# Main Execution
################################################################################

main() {
    print_header

    # Check if services are running
    print_test "Checking if services are running..."
    if ! curl -s http://localhost:8080/actuator/health >/dev/null 2>&1; then
        print_error "API Gateway is not running on port 8080"
        echo ""
        print_info "Please start services first:"
        echo "  ./run-local-complete.sh start"
        exit 1
    fi
    print_success "Services are running"
    echo ""

    # Run all tests
    local failed=0

    test_health_checks || ((failed++))
    test_registration || ((failed++))
    test_login || ((failed++))
    test_protected_endpoint || ((failed++))
    test_invalid_token || ((failed++))
    test_no_token || ((failed++))
    test_refresh_token || ((failed++))
    test_logout || ((failed++))

    echo ""
    print_summary

    if [ $failed -gt 0 ]; then
        echo ""
        print_error "$failed test(s) failed"
        exit 1
    fi
}

main "$@"

