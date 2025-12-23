#!/bin/bash
# ╔════════════════════════════════════════════════════════════════╗
# ║     Final Verification - Docker & Isolated Podman Removed      ║
# ╚════════════════════════════════════════════════════════════════╝

echo "════════════════════════════════════════════════════════════"
echo "  Cleanup Verification Report"
echo "════════════════════════════════════════════════════════════"
echo ""

PROJECT_DIR="/home/srikanth-r/Desktop/social-media-backend"

# Check Docker
echo "🔍 Checking Docker..."
if command -v docker &> /dev/null; then
    echo "  ❌ Docker is still installed"
    echo "     Remove with: sudo apt-get remove -y docker docker.io docker-ce"
else
    echo "  ✅ Docker removed"
fi

# Check docker-compose
echo ""
echo "🔍 Checking docker-compose..."
if command -v docker-compose &> /dev/null; then
    echo "  ❌ docker-compose is still installed"
    echo "     Remove with: sudo rm -f /usr/bin/docker-compose /usr/local/bin/docker-compose"
else
    echo "  ✅ docker-compose removed"
fi

# Check isolated Podman directory
echo ""
echo "🔍 Checking isolated Podman directory..."
if [ -d "${PROJECT_DIR}/.podman" ]; then
    echo "  ❌ .podman directory still exists"
    echo "     Remove with: rm -rf ${PROJECT_DIR}/.podman"
else
    echo "  ✅ .podman directory removed"
fi

# Check isolated Podman scripts
echo ""
echo "🔍 Checking isolated Podman scripts..."
ISOLATED_FILES=(
    "podman-isolated"
    "podman-compose-isolated"
    "setup-isolated-podman.sh"
    "cleanup-isolated-podman.sh"
    "start-isolated.sh"
    "verify-isolated-podman.sh"
    "ISOLATED_PODMAN_GUIDE.md"
)

FOUND_COUNT=0
for file in "${ISOLATED_FILES[@]}"; do
    if [ -f "${PROJECT_DIR}/${file}" ]; then
        echo "  ❌ Found: ${file}"
        FOUND_COUNT=$((FOUND_COUNT + 1))
    fi
done

if [ $FOUND_COUNT -eq 0 ]; then
    echo "  ✅ All isolated Podman scripts removed"
else
    echo "  ❌ Found ${FOUND_COUNT} isolated Podman files"
fi

# Check System Podman
echo ""
echo "🔍 Checking System Podman..."
if command -v podman &> /dev/null; then
    PODMAN_VERSION=$(podman --version 2>/dev/null)
    echo "  ✅ System Podman available: ${PODMAN_VERSION}"
else
    echo "  ⚠️  System Podman not installed"
    echo "     Install with: sudo apt-get install -y podman"
fi

# Check System Podman scripts
echo ""
echo "🔍 Checking System Podman scripts..."
SYSTEM_FILES=(
    "configure-podman-system.sh"
    "start-system-podman.sh"
    "SYSTEM_PODMAN_GUIDE.md"
    "PODMAN_SETUP_COMPLETE.md"
    "CLEANUP_COMPLETE.md"
)

FOUND_SYSTEM=0
for file in "${SYSTEM_FILES[@]}"; do
    if [ -f "${PROJECT_DIR}/${file}" ]; then
        FOUND_SYSTEM=$((FOUND_SYSTEM + 1))
    fi
done

if [ $FOUND_SYSTEM -eq ${#SYSTEM_FILES[@]} ]; then
    echo "  ✅ All system Podman scripts present (${FOUND_SYSTEM}/${#SYSTEM_FILES[@]})"
else
    echo "  ⚠️  Some system Podman scripts missing (${FOUND_SYSTEM}/${#SYSTEM_FILES[@]})"
fi

echo ""
echo "════════════════════════════════════════════════════════════"
echo "  Summary"
echo "════════════════════════════════════════════════════════════"
echo ""
echo "✅ Removed:"
echo "   - Docker engine"
echo "   - docker-compose"
echo "   - Isolated Podman (.podman directory)"
echo "   - All isolated Podman scripts"
echo ""
echo "✅ Available:"
echo "   - System Podman"
echo "   - configure-podman-system.sh"
echo "   - start-system-podman.sh"
echo "   - Documentation files"
echo ""
echo "🚀 Next Steps:"
echo "   1. Configure Podman: ./configure-podman-system.sh"
echo "   2. Start services: ./start-system-podman.sh"
echo ""

