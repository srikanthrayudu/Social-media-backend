#!/bin/bash

# Comprehensive Demo User Verification Script
# This script checks if the demo user was created in auth-service

echo "╔════════════════════════════════════════════════════════════╗"
echo "║   Demo User Verification Script                           ║"
echo "╚════════════════════════════════════════════════════════════╝"
echo ""

# Check 1: Is Docker running?
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Check 1: Docker Status"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
if docker info > /dev/null 2>&1; then
    echo "✅ Docker is running"
else
    echo "❌ Docker is NOT running"
    echo "   Please start Docker Desktop and try again"
    exit 1
fi
echo ""

# Check 2: Is auth-service container running?
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Check 2: Auth Service Container"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
AUTH_STATUS=$(docker ps --filter "name=auth-service" --format "{{.Status}}" 2>/dev/null)

if [ -n "$AUTH_STATUS" ]; then
    echo "✅ auth-service container is running"
    echo "   Status: $AUTH_STATUS"
else
    echo "❌ auth-service container is NOT running"
    echo ""
    echo "   Solution: Start the services"
    echo "   cd /home/srikanth-r/Desktop/social-media-backend"
    echo "   docker-compose up -d"
    exit 1
fi
echo ""

# Check 3: Check auth-service logs for demo user creation
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Check 3: Demo User Creation Logs"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

DEMO_LOG=$(docker logs auth-service 2>&1 | grep -i "demo user created" | tail -1)

if [ -n "$DEMO_LOG" ]; then
    echo "✅ Demo user creation found in logs:"
    echo ""
    docker logs auth-service 2>&1 | grep -A 4 "demo user created" | tail -5
    echo ""
else
    echo "⚠️  Demo user creation NOT found in logs"
    echo "   (This may be normal if logs were rotated or service restarted)"
    echo ""
fi

# Check 4: Verify environment variables
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Check 4: Environment Variables"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

AUTH_DEV_ENABLED=$(docker exec auth-service env 2>/dev/null | grep "AUTH_DEV_ENABLED=" | cut -d'=' -f2)
AUTH_DEV_USERNAME=$(docker exec auth-service env 2>/dev/null | grep "AUTH_DEV_USERNAME=" | cut -d'=' -f2)
AUTH_DEV_PASSWORD=$(docker exec auth-service env 2>/dev/null | grep "AUTH_DEV_PASSWORD=" | cut -d'=' -f2)
AUTH_DEV_EMAIL=$(docker exec auth-service env 2>/dev/null | grep "AUTH_DEV_EMAIL=" | cut -d'=' -f2)

echo "AUTH_DEV_ENABLED  = $AUTH_DEV_ENABLED"
echo "AUTH_DEV_USERNAME = $AUTH_DEV_USERNAME"
echo "AUTH_DEV_EMAIL    = $AUTH_DEV_EMAIL"
echo "AUTH_DEV_PASSWORD = $AUTH_DEV_PASSWORD"
echo ""

if [ "$AUTH_DEV_ENABLED" = "true" ] && [ "$AUTH_DEV_USERNAME" = "demotest" ]; then
    echo "✅ Environment variables are correctly configured"
else
    echo "❌ Environment variables are NOT correctly configured"
    echo ""
    echo "   Expected:"
    echo "   AUTH_DEV_ENABLED=true"
    echo "   AUTH_DEV_USERNAME=demotest"
    echo "   AUTH_DEV_PASSWORD=Demo@test1"
    echo "   AUTH_DEV_EMAIL=demotest@example.com"
    echo ""
    echo "   Solution: Check docker-compose.yml and restart auth-service"
fi
echo ""

# Check 5: Check database directly
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Check 5: Database Query (Direct Check)"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

DB_RESULT=$(docker exec postgres-auth psql -U postgres -d authdb -t -c \
    "SELECT username, email FROM app_users WHERE username='demotest';" 2>/dev/null)

if [ -n "$DB_RESULT" ]; then
    echo "✅ Demo user EXISTS in database!"
    echo ""
    docker exec postgres-auth psql -U postgres -d authdb -c \
        "SELECT id, username, email, created_at FROM app_users WHERE username='demotest';"
    echo ""

    echo "╔════════════════════════════════════════════════════════════╗"
    echo "║   ✅ SUCCESS: Demo User Exists!                           ║"
    echo "╚════════════════════════════════════════════════════════════╝"
    echo ""
    echo "Demo user 'demotest' was successfully created in auth-service."
    echo ""
    echo "Next steps:"
    echo "  1. Test authentication:"
    echo "     curl -X POST http://localhost:8080/api/auth/login \\"
    echo "       -H 'Content-Type: application/json' \\"
    echo "       -d '{\"identifier\":\"demotest\",\"password\":\"Demo@test1\"}'"
    echo ""
    echo "  2. If authentication works (HTTP 200), run content-generator:"
    echo "     cd content-generator-testing"
    echo "     ./mvnw spring-boot:run"
    echo ""

else
    echo "❌ Demo user DOES NOT exist in database!"
    echo ""
    echo "Checking database connection..."
    DB_CHECK=$(docker exec postgres-auth psql -U postgres -d authdb -c \
        "SELECT COUNT(*) FROM app_users;" 2>/dev/null | grep -E "^ *[0-9]" | tr -d ' ')

    if [ -n "$DB_CHECK" ]; then
        echo "   Database connection works. Total users: $DB_CHECK"
        echo "   But 'demotest' user is missing!"
    else
        echo "   Cannot connect to database"
    fi
    echo ""

    echo "╔════════════════════════════════════════════════════════════╗"
    echo "║   ❌ PROBLEM: Demo User Not Found                         ║"
    echo "╚════════════════════════════════════════════════════════════╝"
    echo ""
    echo "The demo user was NOT created. This is why you're getting 401 errors!"
    echo ""
    echo "Solutions to try:"
    echo ""
    echo "Option 1: Restart auth-service to trigger user creation"
    echo "  docker-compose restart auth-service"
    echo "  sleep 30"
    echo "  docker logs auth-service | grep -i demo"
    echo ""
    echo "Option 2: Check if DevDataInitializer ran"
    echo "  docker logs auth-service | grep -i DevDataInitializer"
    echo ""
    echo "Option 3: Manually create the user via register endpoint"
    echo "  curl -X POST http://localhost:8080/api/auth/register \\"
    echo "    -H 'Content-Type: application/json' \\"
    echo "    -d '{\"username\":\"demotest\",\"email\":\"demotest@example.com\",\"password\":\"Demo@test1\"}'"
    echo ""
    echo "Option 4: Reset database (nuclear option)"
    echo "  docker-compose down auth-service postgres-auth"
    echo "  docker volume rm social-media-backend_postgres-auth-data"
    echo "  docker-compose up -d"
    echo "  sleep 60"
    echo ""
fi

# Check 6: Test authentication endpoint
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Check 6: Authentication Test"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

echo "Testing: POST http://localhost:8080/api/auth/login"
echo ""

AUTH_RESPONSE=$(curl -s -w "\n%{http_code}" -m 10 -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}' 2>/dev/null)

HTTP_CODE=$(echo "$AUTH_RESPONSE" | tail -n1)
RESPONSE_BODY=$(echo "$AUTH_RESPONSE" | head -n-1)

if [ "$HTTP_CODE" = "200" ]; then
    echo "✅ Authentication SUCCESSFUL (HTTP 200)"
    echo ""
    echo "Response:"
    echo "$RESPONSE_BODY" | head -5
    echo ""

    JWT_TOKEN=$(echo "$RESPONSE_BODY" | grep -o '"token":"[^"]*' | cut -d'"' -f4)
    if [ -n "$JWT_TOKEN" ]; then
        echo "✅ JWT Token received: ${JWT_TOKEN:0:50}..."
        echo "$JWT_TOKEN" > /tmp/demo-jwt-token.txt
        echo "   Token saved to: /tmp/demo-jwt-token.txt"
    fi
    echo ""
    echo "╔════════════════════════════════════════════════════════════╗"
    echo "║   🎉 EVERYTHING IS WORKING!                               ║"
    echo "╚════════════════════════════════════════════════════════════╝"
    echo ""
    echo "You can now run the content-generator successfully!"
    echo ""

elif [ "$HTTP_CODE" = "401" ]; then
    echo "❌ Authentication FAILED (HTTP 401 Unauthorized)"
    echo "   Response: $RESPONSE_BODY"
    echo ""
    echo "This confirms: Demo user either doesn't exist or credentials are wrong."
    echo "See solutions above to create the demo user."
    echo ""

elif [ "$HTTP_CODE" = "000" ] || [ -z "$HTTP_CODE" ]; then
    echo "❌ Cannot connect to API Gateway (No response)"
    echo ""
    echo "Solutions:"
    echo "  1. Wait longer (services may still be starting)"
    echo "  2. Check API Gateway logs: docker logs api-gateway"
    echo "  3. Restart API Gateway: docker-compose restart api-gateway"
    echo ""
else
    echo "⚠️  Unexpected response: HTTP $HTTP_CODE"
    echo "   Response: $RESPONSE_BODY"
    echo ""
fi

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Verification Complete"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

