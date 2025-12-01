#!/bin/bash

echo "================================================"
echo "  Testing Podman API for IntelliJ Integration"
echo "================================================"
echo ""

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Get socket path
SOCKET_PATH="$XDG_RUNTIME_DIR/podman/podman.sock"

echo "1. Checking Podman socket..."
if [ -S "$SOCKET_PATH" ]; then
    echo -e "${GREEN}✓${NC} Socket exists at: $SOCKET_PATH"
else
    echo -e "${RED}✗${NC} Socket not found!"
    echo "   Run: systemctl --user start podman.socket"
    exit 1
fi

echo ""
echo "2. Testing API ping..."
PING_RESULT=$(curl --unix-socket "$SOCKET_PATH" -s http://localhost/v1.40/_ping 2>/dev/null)
if [ "$PING_RESULT" = "OK" ]; then
    echo -e "${GREEN}✓${NC} API responding: $PING_RESULT"
else
    echo -e "${RED}✗${NC} API not responding"
    exit 1
fi

echo ""
echo "3. Fetching container list from API..."
CONTAINERS=$(curl --unix-socket "$SOCKET_PATH" -s http://localhost/v1.40/containers/json 2>/dev/null)

if [ -n "$CONTAINERS" ] && [ "$CONTAINERS" != "[]" ]; then
    # Count containers
    COUNT=$(echo "$CONTAINERS" | grep -o '"Id"' | wc -l)
    echo -e "${GREEN}✓${NC} API returned $COUNT containers"

    echo ""
    echo "4. Container names from API:"
    echo "$CONTAINERS" | grep -o '"Names":\["[^"]*"' | sed 's/"Names":\["/  - /' | sed 's/"//'

else
    echo -e "${YELLOW}⚠${NC} API returned empty or no containers"
    echo "   Containers might not be running"
fi

echo ""
echo "5. Comparing with podman ps..."
PODMAN_COUNT=$(podman ps -q | wc -l)
echo "   Podman CLI shows: $PODMAN_COUNT containers"

echo ""
echo "================================================"
echo "  IntelliJ Connection Path"
echo "================================================"
echo ""
echo "Use this in IntelliJ Settings → Docker:"
echo -e "${YELLOW}unix://$SOCKET_PATH${NC}"
echo ""

echo "================================================"
echo "  Troubleshooting for IntelliJ"
echo "================================================"
echo ""
if [ "$COUNT" -gt 0 ]; then
    echo -e "${GREEN}✓ API is working correctly!${NC}"
    echo ""
    echo "If IntelliJ still doesn't show containers:"
    echo "  1. In IntelliJ Services panel (Alt+8)"
    echo "  2. Right-click on 'Docker' → 'Refresh'"
    echo "  3. Check for filter icon in toolbar"
    echo "  4. Try: File → Invalidate Caches / Restart"
else
    echo -e "${RED}✗ No containers found${NC}"
    echo ""
    echo "Start your containers:"
    echo "  cd /home/srikanth-r/Desktop/social-media-backend"
    echo "  podman-compose up -d"
fi

echo ""
echo "================================================"
echo "  Full Details"
echo "================================================"
echo ""
echo "Socket Path: unix://$SOCKET_PATH"
echo "API Version: v1.40 (Docker-compatible)"
echo "Containers Running: $PODMAN_COUNT"
echo "API Reports: $COUNT containers"
echo ""

if command -v jq &> /dev/null; then
    echo "Container Details (JSON):"
    echo "$CONTAINERS" | jq -r '.[] | "  - \(.Names[0]) (\(.State))"' 2>/dev/null || echo "  (install jq for formatted output)"
fi

echo ""
echo "Done! ✓"

