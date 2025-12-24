#!/bin/bash

# Quick Authentication Test through API Gateway

echo "======================================"
echo "Quick Auth Test - API Gateway"
echo "======================================"
echo ""

# Check API Gateway
echo "1. Checking API Gateway..."
GATEWAY_HEALTH=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/actuator/health)
if [ "$GATEWAY_HEALTH" = "200" ]; then
    echo "   ✓ API Gateway is running (port 8080)"
else
    echo "   ✗ API Gateway not responding (HTTP $GATEWAY_HEALTH)"
    echo "   Run: ./run-local-complete.sh start"
    exit 1
fi

# Check Auth Service
echo "2. Checking Auth Service..."
AUTH_HEALTH=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8084/actuator/health)
if [ "$AUTH_HEALTH" = "200" ]; then
    echo "   ✓ Auth Service is running (port 8084)"
else
    echo "   ✗ Auth Service not responding (HTTP $AUTH_HEALTH)"
    exit 1
fi

echo ""
echo "3. Testing Registration..."
TIMESTAMP=$(date +%s)
REG_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST \
    http://localhost:8080/api/auth/register \
    -H "Content-Type: application/json" \
    -d "{
        \"username\": \"testuser$TIMESTAMP\",
        \"email\": \"test$TIMESTAMP@example.com\",
        \"password\": \"Test@123456\"
    }")

REG_CODE=$(echo "$REG_RESPONSE" | tail -1)
REG_BODY=$(echo "$REG_RESPONSE" | head -n -1)

echo "   Status: HTTP $REG_CODE"
if [ "$REG_CODE" = "200" ] || [ "$REG_CODE" = "201" ]; then
    echo "   ✓ Registration successful"
    echo "   Response: $REG_BODY"
else
    echo "   ✗ Registration failed"
    echo "   Response: $REG_BODY"
fi

echo ""
echo "4. Testing Login..."
LOGIN_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST \
    http://localhost:8080/api/auth/login \
    -H "Content-Type: application/json" \
    -d "{
        \"username\": \"testuser$TIMESTAMP\",
        \"password\": \"Test@123456\"
    }")

LOGIN_CODE=$(echo "$LOGIN_RESPONSE" | tail -1)
LOGIN_BODY=$(echo "$LOGIN_RESPONSE" | head -n -1)

echo "   Status: HTTP $LOGIN_CODE"
if [ "$LOGIN_CODE" = "200" ]; then
    echo "   ✓ Login successful"
    echo "   Response: $LOGIN_BODY"

    # Extract token
    TOKEN=$(echo "$LOGIN_BODY" | grep -o '"accessToken":"[^"]*' | sed 's/"accessToken":"//')
    if [ -n "$TOKEN" ]; then
        echo "   ✓ Token received: ${TOKEN:0:50}..."

        echo ""
        echo "5. Testing Protected Endpoint..."
        PROTECTED_RESPONSE=$(curl -s -w "\n%{http_code}" -X GET \
            http://localhost:8080/api/users/me \
            -H "Authorization: Bearer $TOKEN")

        PROTECTED_CODE=$(echo "$PROTECTED_RESPONSE" | tail -1)
        PROTECTED_BODY=$(echo "$PROTECTED_RESPONSE" | head -n -1)

        echo "   Status: HTTP $PROTECTED_CODE"
        if [ "$PROTECTED_CODE" = "200" ]; then
            echo "   ✓ Protected endpoint accessed"
            echo "   Response: $PROTECTED_BODY"
        else
            echo "   ! Protected endpoint returned: HTTP $PROTECTED_CODE"
            echo "   Response: $PROTECTED_BODY"
        fi
    fi
else
    echo "   ✗ Login failed"
    echo "   Response: $LOGIN_BODY"
fi

echo ""
echo "======================================"
echo "Quick test completed!"
echo "======================================"

