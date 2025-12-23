#!/bin/bash

# Quick script to rebuild services with graceful shutdown fix

echo "=============================================="
echo "Rebuilding Services with Graceful Shutdown"
echo "=============================================="
echo ""

cd "$(dirname "$0")"

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo -e "${YELLOW}Rebuilding all services with graceful shutdown fixes...${NC}"
echo ""
echo "Changes applied:"
echo "  ✓ Added STOPSIGNAL SIGTERM to all Containerfile2s"
echo "  ✓ Added 'exec' to properly forward signals"
echo "  ✓ Added stop_grace_period: 30s to compose file"
echo ""

# Rebuild all services
podman-compose -f podman-compose.yml build

echo ""
echo -e "${GREEN}Rebuild complete!${NC}"
echo ""
echo "Test graceful shutdown:"
echo "  1. Start: podman-compose -f podman-compose.yml up -d"
echo "  2. Stop:  podman-compose -f podman-compose.yml down"
echo "  3. Check: Should see NO 'SIGKILL' warnings"
echo ""
echo -e "${GREEN}Expected: Clean shutdown with no warnings! ✅${NC}"

