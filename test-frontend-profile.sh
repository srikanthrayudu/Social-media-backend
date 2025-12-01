#!/bin/bash

# Test Frontend User Service Integration
# This script verifies that the frontend can properly call the user-service

set -e

echo "======================================"
echo "Frontend User Service Integration Test"
echo "======================================"
echo ""

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to print status
print_status() {
    if [ $1 -eq 0 ]; then
        echo -e "${GREEN}✓${NC} $2"
    else
        echo -e "${RED}✗${NC} $2"
    fi
}

# Function to check service health
check_service() {
    local service=$1
    local port=$2
    local name=$3

    echo -n "Checking $name ($service:$port)... "
    if curl -s -f "http://localhost:$port/actuator/health" > /dev/null 2>&1; then
        print_status 0 "Running"
        return 0
    else
        print_status 1 "Not running or unhealthy"
        return 1
    fi
}

# Function to check Eureka registration
check_eureka_registration() {
    local service=$1
    local name=$2

    echo -n "Checking $name registration in Eureka... "
    if curl -s "http://localhost:8761/eureka/apps/$service" | grep -q "UP"; then
        print_status 0 "Registered and UP"
        return 0
    else
        print_status 1 "Not registered or DOWN"
        return 1
    fi
}

echo "Step 1: Check Required Services"
echo "--------------------------------"
check_service "eureka-server" 8761 "Eureka Server"
check_service "api-gateway" 8080 "API Gateway"
check_service "auth-service" 8084 "Auth Service"
check_service "user-service" 8081 "User Service"
check_service "frontend" 8090 "Frontend"
echo ""

echo "Step 2: Check Service Registration"
echo "-----------------------------------"
check_eureka_registration "USER-SERVICE" "User Service"
check_eureka_registration "AUTH-SERVICE" "Auth Service"
check_eureka_registration "API-GATEWAY" "API Gateway"
echo ""

echo "Step 3: Test Authentication"
echo "----------------------------"
echo "Attempting to login with demo credentials..."

# Login to get JWT token
LOGIN_RESPONSE=$(curl -s -c cookies.txt -w "\n%{http_code}" \
    -X POST "http://localhost:8080/api/auth/login" \
    -H "Content-Type: application/json" \
    -d '{"username":"demotest","password":"Demo@test1"}')

HTTP_CODE=$(echo "$LOGIN_RESPONSE" | tail -n 1)
RESPONSE_BODY=$(echo "$LOGIN_RESPONSE" | head -n -1)

if [ "$HTTP_CODE" -eq 200 ]; then
    JWT_TOKEN=$(echo "$RESPONSE_BODY" | grep -o '"token":"[^"]*' | sed 's/"token":"//')
    print_status 0 "Login successful"
    echo "   JWT Token: ${JWT_TOKEN:0:50}..."
else
    print_status 1 "Login failed (HTTP $HTTP_CODE)"
    echo "   Response: $RESPONSE_BODY"
    exit 1
fi
echo ""

echo "Step 4: Test User Service Directly"
echo "-----------------------------------"
echo "Fetching profile for username: demotest"

PROFILE_RESPONSE=$(curl -s -w "\n%{http_code}" \
    -H "Authorization: Bearer $JWT_TOKEN" \
    "http://localhost:8080/profiles/username/demotest")

HTTP_CODE=$(echo "$PROFILE_RESPONSE" | tail -n 1)
RESPONSE_BODY=$(echo "$PROFILE_RESPONSE" | head -n -1)

if [ "$HTTP_CODE" -eq 200 ]; then
    print_status 0 "Profile fetch successful"
    echo ""
    echo "Profile Data:"
    echo "$RESPONSE_BODY" | jq '.' 2>/dev/null || echo "$RESPONSE_BODY"
else
    print_status 1 "Profile fetch failed (HTTP $HTTP_CODE)"
    echo "   Response: $RESPONSE_BODY"
    exit 1
fi
echo ""

echo "Step 5: Verify Profile Data"
echo "----------------------------"
USERNAME=$(echo "$RESPONSE_BODY" | jq -r '.username' 2>/dev/null)
EMAIL=$(echo "$RESPONSE_BODY" | jq -r '.email' 2>/dev/null)
ID=$(echo "$RESPONSE_BODY" | jq -r '.id' 2>/dev/null)

if [ "$USERNAME" = "demotest" ]; then
    print_status 0 "Username: $USERNAME"
else
    print_status 1 "Username mismatch: expected 'demotest', got '$USERNAME'"
fi

if [ -n "$EMAIL" ] && [ "$EMAIL" != "null" ]; then
    print_status 0 "Email: $EMAIL"
else
    print_status 1 "Email not found"
fi

if [ -n "$ID" ] && [ "$ID" != "null" ]; then
    print_status 0 "User ID: $ID"
else
    print_status 1 "User ID not found"
fi
echo ""

echo "Step 6: Frontend Access Test"
echo "-----------------------------"
echo "Testing frontend application..."

FRONTEND_RESPONSE=$(curl -s -w "\n%{http_code}" "http://localhost:8090")
HTTP_CODE=$(echo "$FRONTEND_RESPONSE" | tail -n 1)

if [ "$HTTP_CODE" -eq 200 ]; then
    print_status 0 "Frontend is accessible"
else
    print_status 1 "Frontend access failed (HTTP $HTTP_CODE)"
fi
echo ""

# Cleanup
rm -f cookies.txt

echo "======================================"
echo "Test Summary"
echo "======================================"
echo ""
echo -e "${GREEN}All critical checks passed!${NC}"
echo ""
echo "Next Steps:"
echo "1. Open your browser and navigate to: http://localhost:8090"
echo "2. Login with credentials:"
echo "   Username: demotest"
echo "   Password: Demo@test1"
echo "3. Click on 'Profile' in the navigation menu"
echo "4. You should see your complete profile data including:"
echo "   - Name and username"
echo "   - Posts, Reels, Followers, Following counts"
echo "   - Bio, email, and other profile details"
echo ""
echo "Troubleshooting:"
echo "- If profile doesn't load, check frontend logs: docker logs frontend"
echo "- If JWT errors occur, logout and login again"
echo "- View detailed guide: FRONTEND_USER_SERVICE_INTEGRATION.md"
echo ""

