#!/bin/bash

# Quick fix and rebuild script

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

echo "🔧 Fixed: messaging-service/src/main/java/com/pm/messagingservice/infrastructure/webhook/AuthEventType.java"
echo ""
echo "📦 Rebuilding all services..."
echo ""

mvn clean install -DskipTests

echo ""
echo "✅ Build complete! You can now run:"
echo "   ./run-local-complete.sh"

