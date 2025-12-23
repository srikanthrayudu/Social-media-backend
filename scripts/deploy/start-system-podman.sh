#!/bin/bash
# ╔════════════════════════════════════════════════════════════════╗
# ║     Start Services with System Podman (No Docker)             ║
# ╚════════════════════════════════════════════════════════════════╝

set -e

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

echo "════════════════════════════════════════════════════════════"
echo "  Starting Social Media Backend Services"
echo "  Using: System Podman (Native Compose)"
echo "════════════════════════════════════════════════════════════"
echo ""

cd "$PROJECT_DIR"

# Method 1: Try Podman's native compose first
echo "🚀 Starting services with Podman native compose..."
echo ""

if podman compose version &> /dev/null; then
    echo "Using: podman compose"
    podman compose -f podman-compose.yml -p social-media-backend up -d
else
    # Method 2: Fallback to podman-compose if available
    if command -v podman-compose &> /dev/null; then
        echo "Using: podman-compose"
        podman-compose -f podman-compose.yml -p social-media-backend up -d
    else
        echo "❌ Neither 'podman compose' nor 'podman-compose' is available"
        echo ""
        echo "Install one of:"
        echo "  1. Podman with compose plugin: sudo apt-get install -y podman podman-compose"
        echo "  2. Or via pip: pip3 install podman-compose"
        exit 1
    fi
fi

echo ""
echo "✅ Services started successfully!"
echo ""
echo "📋 Useful commands:"
echo "   View status:  podman compose -f podman-compose.yml ps"
echo "   View logs:    podman compose -f podman-compose.yml logs -f"
echo "   Stop all:     podman compose -f podman-compose.yml down"
echo ""
echo "📋 Or use podman directly:"
echo "   List containers:  podman ps"
echo "   View logs:        podman logs <container-name>"
echo ""

