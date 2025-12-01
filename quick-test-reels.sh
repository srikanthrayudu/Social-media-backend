#!/bin/bash

# Quick Reels Fetch Test - Simple version without complex error handling

set -e

echo "================================"
echo "Quick Reels Fetch Test"
echo "================================"
echo ""

# Step 1: Login
echo "[1/3] Logging in as demotest..."
RESPONSE=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"demotest","password":"Demo@test1"}' 2>&1)

echo "$RESPONSE" > login-response.json

# Extract token and userId using grep and cut (safer than jq for this case)
TOKEN=$(echo "$RESPONSE" | grep -o '"token":"[^"]*' | head -1 | cut -d'"' -f4)
USER_ID=$(echo "$RESPONSE" | grep -o '"userId":[0-9]*' | head -1 | cut -d':' -f2)

if [ -z "$TOKEN" ]; then
    echo "ERROR: Login failed!"
    echo "Response saved to: login-response.json"
    cat login-response.json
    exit 1
fi

echo "✓ Login successful"
echo "  Token: ${TOKEN:0:30}..."
echo "  User ID: $USER_ID"
echo ""

# Step 2: Fetch reels
echo "[2/3] Fetching reels from Feed Service..."
REELS_RESPONSE=$(curl -s -X GET \
  "http://localhost:8080/api/v1/feed?userId=${USER_ID}&count=10" \
  -H "Authorization: Bearer ${TOKEN}" \
  -H "Accept: application/json" 2>&1)

echo "$REELS_RESPONSE" > reels-response.json

# Check if we got a valid response
if echo "$REELS_RESPONSE" | grep -q "reelId\|^\[\]"; then
    REEL_COUNT=$(echo "$REELS_RESPONSE" | grep -o '"reelId"' | wc -l)
    echo "✓ Successfully fetched reels"
    echo "  Count: $REEL_COUNT reels"
    echo "  Response saved to: reels-response.json"
elif echo "$REELS_RESPONSE" | grep -q "^\[\]"; then
    echo "⚠ No reels found (empty array)"
    echo "  The API is working, but no reels exist in the database yet."
else
    echo "✗ Failed to fetch reels"
    echo "  Response saved to: reels-response.json"
fi

echo ""

# Step 3: Check database
echo "[3/3] Checking database..."
CONTAINER_CMD="podman"
which podman > /dev/null 2>&1 || CONTAINER_CMD="docker"

DB_COUNT=$($CONTAINER_CMD exec postgres-media psql -U postgres -d mediadb -t -c \
  "SELECT COUNT(*) FROM media WHERE media_type = 'VIDEO';" 2>/dev/null | tr -d ' ' || echo "0")

echo "  Videos in database: $DB_COUNT"

if [ "$DB_COUNT" -eq 0 ]; then
    echo ""
    echo "To populate with test data, run:"
    echo "  cd content-generator-testing && ./run-200-reels.sh"
fi

echo ""
echo "================================"
echo "Test completed!"
echo "================================"
echo ""
echo "Files created:"
echo "  - login-response.json (login response)"
echo "  - reels-response.json (reels data)"
echo ""

