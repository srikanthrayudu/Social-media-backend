#!/bin/bash
# ╔════════════════════════════════════════════════════════════════╗
# ║     Stop All Podman Compose Services                           ║
# ╚════════════════════════════════════════════════════════════════╝

set -e

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

echo "════════════════════════════════════════════════════════════"
echo "  Stopping All Podman Services"
echo "════════════════════════════════════════════════════════════"
echo ""

cd "$PROJECT_DIR"

# Method 1: Try stopping podman-compose2.yml
echo "🛑 Stopping services from podman-compose2.yml..."
if podman compose -f podman-compose2.yml down 2>/dev/null; then
    echo "  ✅ podman-compose2.yml services stopped"
else
    echo "  ⚠️  No services running from podman-compose2.yml (or command failed)"
fi

echo ""

# Method 2: Try stopping podman-compose.yml
echo "🛑 Stopping services from podman-compose.yml..."
if podman compose -f podman-compose.yml down 2>/dev/null; then
    echo "  ✅ podman-compose.yml services stopped"
else
    echo "  ⚠️  No services running from podman-compose.yml (or command failed)"
fi

echo ""

# Method 3: Stop all containers directly
echo "🛑 Stopping all running containers..."
RUNNING=$(podman ps -q 2>/dev/null)
if [ -n "$RUNNING" ]; then
    podman stop --all 2>/dev/null || true
    echo "  ✅ All containers stopped"
else
    echo "  ✅ No containers running"
fi

echo ""

# Show status
echo "📋 Current container status:"
podman ps -a 2>/dev/null || echo "  No containers found"

echo ""
echo "════════════════════════════════════════════════════════════"
echo "✅ All services stopped!"
echo "════════════════════════════════════════════════════════════"
echo ""
echo "📋 Options:"
echo "   Remove containers: podman rm -af"
echo "   Remove volumes:    podman volume prune -af"
echo "   Remove images:     podman rmi -af"
echo "   Complete reset:    podman system reset"
echo ""

