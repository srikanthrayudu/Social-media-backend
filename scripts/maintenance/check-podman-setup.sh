#!/bin/bash
# Quick check for Podman setup
echo "═══════════════════════════════════════════════════════"
echo "  Podman Setup Check"
echo "═══════════════════════════════════════════════════════"
echo ""
# Check Podman
if command -v podman &> /dev/null; then
    echo "✅ Podman installed: $(podman --version)"
else
    echo "❌ Podman NOT installed"
    echo "   Install: sudo apt-get install -y podman"
    exit 1
fi
# Check Docker
if systemctl is-active --quiet docker 2>/dev/null; then
    echo "⚠️  Docker is RUNNING (may interfere)"
    echo "   Disable: sudo systemctl stop docker && sudo systemctl disable docker"
else
    echo "✅ Docker is not running (good!)"
fi
# Check Podman compose
if podman compose version &> /dev/null 2>&1; then
    echo "✅ Podman native compose available"
else
    echo "⚠️  Podman compose not available"
    echo "   Install: sudo apt-get install -y podman-compose"
fi
echo ""
echo "═══════════════════════════════════════════════════════"
echo "📋 To fix the 'readonly database' error:"
echo "   Run: ./configure-podman-system.sh"
echo ""
echo "🚀 To start services:"
echo "   Run: ./start-system-podman.sh"
echo ""
