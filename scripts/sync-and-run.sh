#!/bin/bash

echo "╔════════════════════════════════════════════════════════════╗"
echo "║   QUICK FIX: Sync User and Run Content Generator          ║"
echo "╚════════════════════════════════════════════════════════════╝"
echo ""

# Step 1: Sync user to user-service
echo "Step 1: Syncing demo user to user-service..."
curl -X POST http://localhost:8081/internal/user-sync \
  -H "Content-Type: application/json" \
  -H "X-Webhook-Secret: production-user-sync-webhook-secret-2025" \
  -d '{"userId":1,"username":"demotest","email":"demotest@example.com","eventType":"USER_CREATED"}' \
  -w "\nHTTP_CODE:%{http_code}\n" 2>&1

echo ""
echo "Waiting 5 seconds for sync to complete..."
sleep 5

# Step 2: Verify user exists in user-service
echo ""
echo "Step 2: Verifying user in user-service..."
USER_CHECK=$(curl -s http://localhost:8081/internal/users/1 2>&1)

if echo "$USER_CHECK" | grep -q "demotest"; then
    echo "✅ User successfully synced to user-service!"
    echo "   $USER_CHECK"
else
    echo "⚠️  User not found in user-service"
    echo "   Response: $USER_CHECK"
fi

echo ""
echo "Step 3: Running content-generator..."
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

cd /home/srikanth-r/Desktop/social-media-backend/content-generator-testing
./mvnw spring-boot:run

