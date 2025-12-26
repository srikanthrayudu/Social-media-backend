#!/bin/bash

# Script to stop all services and clean up
# Usage: ./stop-all.sh [--clean]

CLEAN=false

if [ "$1" == "--clean" ] || [ "$1" == "-c" ]; then
  CLEAN=true
fi

echo "🛑 Stopping all services..."
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

# Try to stop podman-compose2.yml first (most likely running)
if [ -f "podman-compose2.yml" ]; then
  echo "Stopping services from podman-compose2.yml..."
  podman-compose -f podman-compose2.yml down
fi

# Also try regular podman-compose.yml
if [ -f "podman-compose.yml" ]; then
  echo "Stopping services from podman-compose.yml..."
  podman-compose down
fi

if [ "$CLEAN" = true ]; then
  echo ""
  echo "🧹 Cleaning up..."
  echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

  # Remove volumes
  echo "Removing volumes..."
  podman-compose -f podman-compose2.yml down -v 2>/dev/null || true
  podman-compose down -v 2>/dev/null || true

  # Optional: Remove built JARs
  read -p "Remove built JAR files? (y/N): " -n 1 -r
  echo
  if [[ $REPLY =~ ^[Yy]$ ]]; then
    echo "Removing JAR files..."
    find . -type d -name "target" -exec rm -rf {} + 2>/dev/null || true
    echo "✅ JAR files removed"
  fi

  # Optional: Remove images
  read -p "Remove container images? (y/N): " -n 1 -r
  echo
  if [[ $REPLY =~ ^[Yy]$ ]]; then
    echo "Removing container images..."
    podman images | grep -E "auth-service|user-service|media-service|feed-service|comment-service|social-graph-service|messaging-service|api-gateway|ml-model" | awk '{print $3}' | xargs -r podman rmi -f
    echo "✅ Container images removed"
  fi
fi

echo ""
echo "✅ All services stopped!"

if [ "$CLEAN" = true ]; then
  echo ""
  echo "📊 Cleanup summary:"
  echo "   - Containers: stopped and removed"
  echo "   - Networks: removed"
  if [[ $REPLY =~ ^[Yy]$ ]]; then
    echo "   - Volumes: removed"
    echo "   - Images: removed"
  fi
fi

echo ""
echo "🚀 To start again: ./build-and-run.sh"

