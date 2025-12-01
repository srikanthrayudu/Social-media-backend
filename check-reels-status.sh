#!/bin/bash

# Simple Status Check - No hanging, just quick checks

echo "========================================"
echo "Reels Testing - Status Check"
echo "========================================"
echo ""

# Check if services are running
echo "[1] Checking Services..."
CONTAINER_CMD="podman"
which podman > /dev/null 2>&1 || CONTAINER_CMD="docker"

SERVICES=("api-gateway" "auth-service" "feed-service" "postgres-media")
for service in "${SERVICES[@]}"; do
    if $CONTAINER_CMD ps --format "{{.Names}}" | grep -q "^${service}$"; then
        echo "  ✓ $service is running"
    else
        echo "  ✗ $service is NOT running"
    fi
done

echo ""

# Check demo user in logs
echo "[2] Checking Demo User..."
if $CONTAINER_CMD logs auth-service 2>&1 | grep -q "demotest"; then
    echo "  ✓ Demo user 'demotest' found in logs"
    echo "    Username: demotest"
    echo "    Password: Demo@test1"
else
    echo "  ⚠ Demo user not found in logs"
fi

echo ""

# Check reels in database
echo "[3] Checking Reels in Database..."
REEL_COUNT=$($CONTAINER_CMD exec postgres-media psql -U postgres -d mediadb -t -c \
  "SELECT COUNT(*) FROM media WHERE media_type = 'VIDEO';" 2>/dev/null | tr -d ' ')

if [ -n "$REEL_COUNT" ] && [ "$REEL_COUNT" -gt 0 ]; then
    echo "  ✓ Found $REEL_COUNT video(s) in database"
else
    echo "  ⚠ No videos found in database (database might be empty)"
    echo "    To populate: cd content-generator-testing && ./run-200-reels.sh"
fi

echo ""

# Show test script options
echo "========================================"
echo "How to Test Reels Fetch:"
echo "========================================"
echo ""
echo "Option 1 (Python - Recommended):"
echo "  python3 test-reels-api.py"
echo ""
echo "Option 2 (Quick Bash Script):"
echo "  ./quick-test-reels.sh"
echo ""
echo "Option 3 (Manual):"
echo "  See REELS_FETCH_TESTING_GUIDE.md"
echo ""
echo "Documentation:"
echo "  - REELS_TESTING_COMPLETE.md (Full guide)"
echo "  - REELS_FETCH_TESTING_GUIDE.md (Step-by-step)"
echo ""

