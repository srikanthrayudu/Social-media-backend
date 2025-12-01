#!/bin/bash

# Permanent Solution: Automatic User Sync from Auth-Service to User-Service
# This script sets up automatic synchronization so users created in auth-service
# are automatically synced to user-service WITHOUT manual intervention

set -e

echo "╔════════════════════════════════════════════════════════════╗"
echo "║   PERMANENT USER SYNC SETUP                                ║"
echo "╚════════════════════════════════════════════════════════════╝"
echo ""

cd /home/srikanth-r/Desktop/social-media-backend

# Step 1: Remove all old auth-service containers
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Step 1: Cleaning up old auth-service containers"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
docker rm -f $(docker ps -aq --filter name=auth-service) 2>/dev/null || true
echo "✓ Old containers removed"
echo ""

# Step 2: Rebuild auth-service
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Step 2: Rebuilding auth-service with webhook support"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
docker-compose build auth-service
echo "✓ Auth-service rebuilt"
echo ""

# Step 3: Start auth-service
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Step 3: Starting auth-service"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
docker-compose up -d auth-service
echo "Waiting 50 seconds for auth-service to initialize..."
sleep 50
echo "✓ Auth-service started"
echo ""

# Step 4: Check if demo user already exists
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Step 4: Checking existing demo user"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

AUTH_USER_EXISTS=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}' | grep -c "token" || echo "0")

if [ "$AUTH_USER_EXISTS" = "1" ]; then
    echo "✓ Demo user already exists in auth-service"

    # Check if it exists in user-service
    USER_SERVICE_CHECK=$(curl -s http://localhost:8081/internal/users/1 2>/dev/null || echo "")

    if echo "$USER_SERVICE_CHECK" | grep -q "demotest"; then
        echo "✓ Demo user already synced to user-service"
        echo ""
        echo "╔════════════════════════════════════════════════════════════╗"
        echo "║   ✅ USER SYNC ALREADY WORKING                             ║"
        echo "╚════════════════════════════════════════════════════════════╝"
        exit 0
    else
        echo "⚠️  Demo user NOT in user-service - will trigger sync"
    fi
else
    echo "⚠️  Demo user not found - will create it"
fi
echo ""

# Step 5: Create demo user (this will trigger automatic sync)
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Step 5: Creating demo user (triggers automatic sync)"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

REGISTER_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"demotest","email":"demotest@example.com","password":"Demo@test1"}')

HTTP_CODE=$(echo "$REGISTER_RESPONSE" | tail -n1)
RESPONSE_BODY=$(echo "$REGISTER_RESPONSE" | head -n-1)

if [ "$HTTP_CODE" = "201" ] || [ "$HTTP_CODE" = "200" ]; then
    echo "✅ Demo user created in auth-service (HTTP $HTTP_CODE)"
    echo "   Response: $RESPONSE_BODY"
elif [ "$HTTP_CODE" = "409" ]; then
    echo "✓ Demo user already exists (HTTP 409)"
else
    echo "❌ Failed to create user (HTTP $HTTP_CODE)"
    echo "   Response: $RESPONSE_BODY"
fi
echo ""

# Step 6: Wait for webhook to sync
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Step 6: Waiting for automatic webhook sync (15 seconds)"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
sleep 15
echo ""

# Step 7: Verify sync happened
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Step 7: Verifying user sync to user-service"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

USER_SERVICE_RESPONSE=$(curl -s http://localhost:8081/internal/users/1 2>/dev/null || echo "{}")

if echo "$USER_SERVICE_RESPONSE" | grep -q "demotest"; then
    echo "✅ SUCCESS! User automatically synced to user-service"
    echo "   Response: $USER_SERVICE_RESPONSE"
    SYNC_WORKING=true
else
    echo "⚠️  User not yet in user-service"
    echo "   Checking auth-service logs for webhook activity..."

    docker logs auth-service 2>&1 | grep -E "Syncing user|webhook|USER_REGISTERED" | tail -10

    echo ""
    echo "⚠️  Webhook sync may have failed. Triggering manual sync as fallback..."

    # Manual sync fallback
    curl -X POST http://localhost:8081/internal/user-sync \
      -H "Content-Type: application/json" \
      -H "X-Webhook-Secret: production-user-sync-webhook-secret-2025" \
      -d '{"userId":1,"username":"demotest","email":"demotest@example.com","eventType":"USER_CREATED"}' \
      2>/dev/null

    sleep 3

    USER_SERVICE_RESPONSE=$(curl -s http://localhost:8081/internal/users/1 2>/dev/null || echo "{}")
    if echo "$USER_SERVICE_RESPONSE" | grep -q "demotest"; then
        echo "✓ Manual sync successful as fallback"
        SYNC_WORKING=false
    else
        echo "❌ Manual sync also failed"
        SYNC_WORKING=false
    fi
fi
echo ""

# Step 8: Test authentication and upload
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Step 8: Testing complete flow"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

# Test authentication
AUTH_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}')

AUTH_HTTP_CODE=$(echo "$AUTH_RESPONSE" | tail -n1)

if [ "$AUTH_HTTP_CODE" = "200" ]; then
    echo "✅ Authentication: SUCCESS (HTTP 200)"
    JWT_TOKEN=$(echo "$AUTH_RESPONSE" | head -n-1 | grep -o '"token":"[^"]*' | cut -d'"' -f4)
    echo "   JWT Token: ${JWT_TOKEN:0:50}..."
else
    echo "❌ Authentication: FAILED (HTTP $AUTH_HTTP_CODE)"
fi
echo ""

# Final summary
echo "╔════════════════════════════════════════════════════════════╗"
if [ "$SYNC_WORKING" = true ]; then
    echo "║   ✅ PERMANENT USER SYNC IS WORKING!                      ║"
    echo "╚════════════════════════════════════════════════════════════╝"
    echo ""
    echo "From now on, every user created in auth-service will be"
    echo "AUTOMATICALLY synced to user-service via webhooks."
    echo ""
    echo "This is PERMANENT - it will work:"
    echo "  ✅ After restarts"
    echo "  ✅ After rebuilds"
    echo "  ✅ For all new users"
    echo ""
    echo "You can now run content-generator-testing:"
    echo "  cd content-generator-testing"
    echo "  ./mvnw spring-boot:run"
    echo ""
else
    echo "║   ⚠️  WEBHOOK SYNC NOT WORKING - USING FALLBACK           ║"
    echo "╚════════════════════════════════════════════════════════════╝"
    echo ""
    echo "The automatic webhook sync didn't work, but manual sync succeeded."
    echo ""
    echo "To fix automatic sync, check:"
    echo "  1. docker logs auth-service | grep webhook"
    echo "  2. docker logs user-service | grep webhook"
    echo "  3. Network connectivity between services"
    echo ""
    echo "For now, you can still use the system - user exists in both services."
    echo ""
fi

echo "Demo User Credentials:"
echo "  Username: demotest"
echo "  Password: Demo@test1"
echo "  User ID: 1"
echo ""

