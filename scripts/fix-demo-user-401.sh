#!/bin/bash

# Fix Script: Create Demo User and Resolve 401 Error
# This script will ensure the demo user is created

set -e

echo "╔════════════════════════════════════════════════════════════╗"
echo "║   Fix 401 Error - Create Demo User                        ║"
echo "╚════════════════════════════════════════════════════════════╝"
echo ""

cd /home/srikanth-r/Desktop/social-media-backend

# Step 1: Restart auth-service to trigger demo user creation
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Step 1: Restarting auth-service"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

docker-compose restart auth-service

echo "Waiting 30 seconds for auth-service to fully start..."
for i in {1..30}; do
    echo -ne "\r  Progress: $i/30 seconds"
    sleep 1
done
echo ""
echo "✓ Auth service restarted"
echo ""

# Step 2: Check logs for demo user creation
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Step 2: Checking logs for demo user creation"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

DEMO_LOG=$(docker logs auth-service 2>&1 | grep -i "demo user created" | tail -1)

if [ -n "$DEMO_LOG" ]; then
    echo "✅ Demo user was created!"
    docker logs auth-service 2>&1 | grep -A 4 "demo user created" | tail -5
    echo ""
else
    echo "⚠️  Demo user creation not found in logs"
    echo ""

    # Check for errors
    echo "Checking for errors..."
    ERROR_LOG=$(docker logs auth-service 2>&1 | grep -i "Failed to create demo user" | tail -1)

    if [ -n "$ERROR_LOG" ]; then
        echo "❌ Error found:"
        echo "$ERROR_LOG"
        echo ""
        echo "Checking full error context..."
        docker logs auth-service 2>&1 | grep -A 5 "Failed to create demo user" | tail -10
        echo ""
    fi
fi

# Step 3: Verify in database
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Step 3: Checking database"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

DB_RESULT=$(docker exec postgres-auth psql -U postgres -d authdb -t -c \
    "SELECT username FROM app_users WHERE username='demotest';" 2>/dev/null | tr -d ' ')

if [ "$DB_RESULT" = "demotest" ]; then
    echo "✅ Demo user EXISTS in database!"
    echo ""
    docker exec postgres-auth psql -U postgres -d authdb -c \
        "SELECT id, username, email, created_at FROM app_users WHERE username='demotest';"
    echo ""
    USER_EXISTS=true
else
    echo "❌ Demo user DOES NOT exist in database"
    echo ""
    USER_EXISTS=false
fi

# Step 4: If user doesn't exist, try to create manually via register endpoint
if [ "$USER_EXISTS" = false ]; then
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo "Step 4: Creating demo user manually via register endpoint"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo ""

    echo "Calling: POST http://localhost:8080/api/auth/register"

    REGISTER_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST http://localhost:8080/api/auth/register \
      -H "Content-Type: application/json" \
      -d '{
        "username": "demotest",
        "email": "demotest@example.com",
        "password": "Demo@test1"
      }' 2>/dev/null)

    HTTP_CODE=$(echo "$REGISTER_RESPONSE" | tail -n1)
    RESPONSE_BODY=$(echo "$REGISTER_RESPONSE" | head -n-1)

    if [ "$HTTP_CODE" = "200" ] || [ "$HTTP_CODE" = "201" ]; then
        echo "✅ Demo user created successfully via register endpoint!"
        echo "Response:"
        echo "$RESPONSE_BODY" | head -10
        echo ""
        USER_EXISTS=true
    else
        echo "❌ Failed to create user via register (HTTP $HTTP_CODE)"
        echo "Response: $RESPONSE_BODY"
        echo ""
    fi
fi

# Step 5: Test authentication
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Step 5: Testing authentication"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

AUTH_RESPONSE=$(curl -s -w "\n%{http_code}" -m 10 -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}' 2>/dev/null)

HTTP_CODE=$(echo "$AUTH_RESPONSE" | tail -n1)
RESPONSE_BODY=$(echo "$AUTH_RESPONSE" | head -n-1)

if [ "$HTTP_CODE" = "200" ]; then
    echo "✅ Authentication SUCCESSFUL (HTTP 200)"
    echo ""

    JWT_TOKEN=$(echo "$RESPONSE_BODY" | grep -o '"token":"[^"]*' | cut -d'"' -f4)
    if [ -n "$JWT_TOKEN" ]; then
        echo "✅ JWT Token received: ${JWT_TOKEN:0:50}..."
        echo "$JWT_TOKEN" > /tmp/demo-jwt-token.txt
        echo "   Token saved to: /tmp/demo-jwt-token.txt"
        echo ""
    fi

    echo "╔════════════════════════════════════════════════════════════╗"
    echo "║   🎉 SUCCESS! 401 Error FIXED!                            ║"
    echo "╚════════════════════════════════════════════════════════════╝"
    echo ""
    echo "Demo user is created and authentication is working!"
    echo ""
    echo "You can now run the content-generator:"
    echo "  cd content-generator-testing"
    echo "  ./mvnw spring-boot:run"
    echo ""
    exit 0

elif [ "$HTTP_CODE" = "401" ]; then
    echo "❌ Authentication still FAILED (HTTP 401)"
    echo ""
    echo "╔════════════════════════════════════════════════════════════╗"
    echo "║   ⚠️  PROBLEM PERSISTS                                     ║"
    echo "╚════════════════════════════════════════════════════════════╝"
    echo ""
    echo "The demo user may not have been created properly."
    echo ""
    echo "Try these advanced solutions:"
    echo ""
    echo "1. Check all auth-service logs for errors:"
    echo "   docker logs auth-service | less"
    echo ""
    echo "2. Reset the auth database completely:"
    echo "   docker-compose down auth-service postgres-auth"
    echo "   docker volume rm social-media-backend_postgres-auth-data"
    echo "   docker-compose up -d"
    echo "   sleep 60"
    echo ""
    echo "3. Check if DevDataInitializer is being loaded:"
    echo "   docker logs auth-service | grep DevDataInitializer"
    echo ""
    exit 1
else
    echo "⚠️  Unexpected response: HTTP $HTTP_CODE"
    echo "Response: $RESPONSE_BODY"
    echo ""
    echo "Services may not be ready. Wait 30 seconds and try again:"
    echo "  sleep 30 && ./scripts/fix-demo-user-401.sh"
    echo ""
    exit 1
fi

