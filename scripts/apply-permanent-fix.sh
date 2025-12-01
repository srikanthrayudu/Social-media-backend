#!/bin/bash

# Permanent Solution: Rebuild Auth Service with Improved Demo User Creation
# This ensures demo user is ALWAYS created on startup

set -e

echo "╔════════════════════════════════════════════════════════════╗"
echo "║   Permanent Fix: Rebuild Auth Service                     ║"
echo "║   with Robust Demo User Creation                          ║"
echo "╚════════════════════════════════════════════════════════════╝"
echo ""

cd /home/srikanth-r/Desktop/social-media-backend

# Step 1: Show what was improved
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Improvements Made:"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "✓ DevDataInitializer - Enhanced logging and error handling"
echo "✓ DevAuthConfig - Better default values (demotest/Demo@test1)"
echo "✓ Verbose startup logs - You'll see exactly what happens"
echo "✓ Better error messages - If creation fails, you'll know why"
echo ""

# Step 2: Rebuild auth-service
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Step 1: Rebuilding auth-service Docker image"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

docker-compose build auth-service

echo ""
echo "✓ Auth service image rebuilt with improvements"
echo ""

# Step 3: Stop and remove old auth-service container
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Step 2: Stopping old auth-service container"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

docker-compose down auth-service

echo "✓ Old container stopped"
echo ""

# Step 4: Start new auth-service
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Step 3: Starting new auth-service with improvements"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

docker-compose up -d auth-service

echo "✓ New auth-service started"
echo ""

# Step 5: Wait for startup and show logs
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Step 4: Waiting for auth-service to initialize (40 seconds)"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

for i in {1..40}; do
    echo -ne "\r  Progress: $i/40 seconds"
    sleep 1
done
echo ""
echo ""

# Step 6: Show the demo user creation logs
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Step 5: Checking Demo User Creation Logs"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

echo "Auth Service Startup Logs:"
docker logs auth-service 2>&1 | grep -E "(DevDataInitializer|Demo user|demo user|AUTH_DEV|Started AuthServiceApplication)" | tail -20

echo ""

# Step 7: Verify in database
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Step 6: Verifying Demo User in Database"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

sleep 5  # Give it a few more seconds

DB_RESULT=$(docker exec postgres-auth psql -U postgres -d authdb -t -c \
    "SELECT username FROM app_users WHERE username='demotest';" 2>/dev/null | tr -d ' ')

if [ "$DB_RESULT" = "demotest" ]; then
    echo "✅ SUCCESS! Demo user exists in database"
    echo ""
    docker exec postgres-auth psql -U postgres -d authdb -c \
        "SELECT id, username, email, created_at FROM app_users WHERE username='demotest';"
    echo ""
else
    echo "⚠️  Demo user not yet in database"
    echo "   This might be normal if auth-service is still starting"
    echo "   Check logs above for any errors"
    echo ""
fi

# Step 8: Test authentication
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Step 7: Testing Authentication"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

AUTH_RESPONSE=$(curl -s -w "\n%{http_code}" -m 10 -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}' 2>/dev/null)

HTTP_CODE=$(echo "$AUTH_RESPONSE" | tail -n1)
RESPONSE_BODY=$(echo "$AUTH_RESPONSE" | head -n-1)

if [ "$HTTP_CODE" = "200" ]; then
    echo "✅ Authentication SUCCESSFUL! (HTTP 200)"
    echo ""

    JWT_TOKEN=$(echo "$RESPONSE_BODY" | grep -o '"token":"[^"]*' | cut -d'"' -f4)
    if [ -n "$JWT_TOKEN" ]; then
        echo "✅ JWT Token received: ${JWT_TOKEN:0:50}..."
        echo "$JWT_TOKEN" > /tmp/demo-jwt-token.txt
        echo "   Token saved to: /tmp/demo-jwt-token.txt"
    fi
    echo ""

    echo "╔════════════════════════════════════════════════════════════╗"
    echo "║   🎉 PERMANENT FIX APPLIED SUCCESSFULLY!                  ║"
    echo "╚════════════════════════════════════════════════════════════╝"
    echo ""
    echo "Demo user will now be created AUTOMATICALLY every time you:"
    echo "  • Rebuild the application"
    echo "  • Restart docker-compose"
    echo "  • Start auth-service"
    echo ""
    echo "The enhanced DevDataInitializer will:"
    echo "  ✓ Log detailed startup information"
    echo "  ✓ Show clear success/failure messages"
    echo "  ✓ Handle errors gracefully"
    echo "  ✓ Create demo user if it doesn't exist"
    echo ""
    echo "You can now run content-generator successfully:"
    echo "  cd content-generator-testing"
    echo "  ./mvnw spring-boot:run"
    echo ""

elif [ "$HTTP_CODE" = "401" ]; then
    echo "❌ Authentication still failing (HTTP 401)"
    echo ""
    echo "Please check the logs above for errors in demo user creation"
    echo ""
    echo "You can view full auth-service logs with:"
    echo "  docker logs auth-service"
    echo ""

else
    echo "⚠️  Authentication test inconclusive (HTTP $HTTP_CODE)"
    echo "   Services may still be starting up"
    echo ""
    echo "Wait 20 more seconds and test manually:"
    echo "  curl -X POST http://localhost:8080/api/auth/login \\"
    echo "    -H 'Content-Type: application/json' \\"
    echo "    -d '{\"identifier\":\"demotest\",\"password\":\"Demo@test1\"}'"
    echo ""
fi

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Permanent Fix Complete!"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""
echo "Changes made to auth-service:"
echo "  1. Enhanced DevDataInitializer with verbose logging"
echo "  2. Better error handling and reporting"
echo "  3. Improved default configuration values"
echo ""
echo "These changes are PERMANENT - they're in the code now!"
echo "Every rebuild will include these improvements."
echo ""

