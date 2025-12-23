#!/bin/bash
# ╔════════════════════════════════════════════════════════════════╗
# ║     Remove Docker & Isolated Podman                            ║
# ╚════════════════════════════════════════════════════════════════╝
set -e
echo "════════════════════════════════════════════════════════════"
echo "  Removing Docker and Isolated Podman"
echo "════════════════════════════════════════════════════════════"
echo ""
# Part 1: Remove Docker
echo "🗑️  Part 1: Removing Docker from system..."
echo ""
# Check if Docker is installed
if command -v docker &> /dev/null; then
    echo "  Found Docker installation. Removing..."
    # Stop Docker service
    echo "  Stopping Docker service..."
    sudo systemctl stop docker 2>/dev/null || true
    sudo systemctl stop docker.socket 2>/dev/null || true
    # Disable Docker service
    echo "  Disabling Docker service..."
    sudo systemctl disable docker 2>/dev/null || true
    sudo systemctl disable docker.socket 2>/dev/null || true
    # Remove Docker packages
    echo "  Removing Docker packages..."
    sudo apt-get remove -y docker docker-engine docker.io containerd runc docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin 2>/dev/null || true
    # Remove Docker data
    echo "  Removing Docker data..."
    sudo rm -rf /var/lib/docker 2>/dev/null || true
    sudo rm -rf /var/lib/containerd 2>/dev/null || true
    sudo rm -rf /etc/docker 2>/dev/null || true
    sudo rm -rf ~/.docker 2>/dev/null || true
    echo "  ✅ Docker removed"
else
    echo "  ✅ Docker not installed (nothing to remove)"
fi
echo ""
# Part 2: Remove docker-compose
echo "🗑️  Part 2: Removing docker-compose..."
echo ""
if command -v docker-compose &> /dev/null; then
    echo "  Found docker-compose. Removing..."
    # Remove docker-compose binary
    sudo rm -f /usr/local/bin/docker-compose 2>/dev/null || true
    sudo rm -f /usr/bin/docker-compose 2>/dev/null || true
    # Remove pip installation if exists
    pip3 uninstall -y docker-compose 2>/dev/null || true
    echo "  ✅ docker-compose removed"
else
    echo "  ✅ docker-compose not installed (nothing to remove)"
fi
echo ""
# Part 3: Remove Isolated Podman from project
echo "🗑️  Part 3: Removing Isolated Podman from project..."
echo ""
PROJECT_DIR="/home/srikanth-r/Desktop/social-media-backend"
PODMAN_ROOT="${PROJECT_DIR}/.podman"
if [ -d "${PODMAN_ROOT}" ]; then
    echo "  Found isolated Podman directory: ${PODMAN_ROOT}"
    # Stop containers if any
    if [ -x "${PROJECT_DIR}/podman-isolated" ]; then
        echo "  Stopping isolated containers..."
        "${PROJECT_DIR}/podman-isolated" stop -a 2>/dev/null || true
        "${PROJECT_DIR}/podman-isolated" rm -af 2>/dev/null || true
    fi
    # Remove .podman directory
    echo "  Removing ${PODMAN_ROOT}..."
    rm -rf "${PODMAN_ROOT}"
    echo "  ✅ Isolated Podman directory removed"
else
    echo "  ✅ No isolated Podman directory found"
fi
# Remove isolated Podman scripts and wrappers
echo "  Removing isolated Podman scripts..."
rm -f "${PROJECT_DIR}/podman-isolated"
rm -f "${PROJECT_DIR}/podman-compose-isolated"
rm -f "${PROJECT_DIR}/setup-isolated-podman.sh"
rm -f "${PROJECT_DIR}/cleanup-isolated-podman.sh"
rm -f "${PROJECT_DIR}/start-isolated.sh"
rm -f "${PROJECT_DIR}/verify-isolated-podman.sh"
rm -f "${PROJECT_DIR}/ISOLATED_PODMAN_GUIDE.md"
echo "  ✅ Isolated Podman scripts removed"
echo ""
# Part 4: Verify removals
echo "✅ Part 4: Verification"
echo ""
echo -n "  Docker: "
if command -v docker &> /dev/null; then
    echo "❌ Still installed (manual removal needed)"
else
    echo "✅ Removed"
fi
echo -n "  docker-compose: "
if command -v docker-compose &> /dev/null; then
    echo "❌ Still installed (manual removal needed)"
else
    echo "✅ Removed"
fi
echo -n "  Isolated Podman: "
if [ -d "${PODMAN_ROOT}" ]; then
    echo "❌ Still exists"
else
    echo "✅ Removed"
fi
echo -n "  System Podman: "
if command -v podman &> /dev/null; then
    echo "✅ Still available (kept as requested)"
else
    echo "⚠️  Not installed"
fi
echo ""
echo "════════════════════════════════════════════════════════════"
echo "✅ Cleanup Complete!"
echo "════════════════════════════════════════════════════════════"
echo ""
echo "📋 What was removed:"
echo "   ✅ Docker engine and all data"
echo "   ✅ docker-compose"
echo "   ✅ Isolated Podman (.podman directory)"
echo "   ✅ All isolated Podman scripts and guides"
echo ""
echo "📋 What remains:"
echo "   ✅ System Podman (for your use)"
echo "   ✅ configure-podman-system.sh"
echo "   ✅ start-system-podman.sh"
echo "   ✅ SYSTEM_PODMAN_GUIDE.md"
echo ""
echo "🚀 Next steps:"
echo "   1. Configure system Podman: ./configure-podman-system.sh"
echo "   2. Start services: ./start-system-podman.sh"
echo ""
