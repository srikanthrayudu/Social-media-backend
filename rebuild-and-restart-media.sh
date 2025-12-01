#!/bin/bash

echo "🔨 Rebuilding and Restarting media-service..."
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

cd /home/srikanth-r/Desktop/social-media-backend

# Detect podman compose command
if command -v podman-compose > /dev/null 2>&1; then
    COMPOSE_CMD="podman-compose"
elif podman compose version > /dev/null 2>&1; then
    COMPOSE_CMD="podman compose"
else
    echo "❌ Podman Compose not found!"
    exit 1
fi

# Stop the current container
echo "⏹️  Stopping media-service container..."
$COMPOSE_CMD stop media-service
$COMPOSE_CMD rm -f media-service

# Rebuild the Podman image
echo ""
echo "🔨 Rebuilding Podman image..."
$COMPOSE_CMD build media-service

if [ $? -ne 0 ]; then
    echo ""
    echo "❌ Podman build failed!"
    exit 1
fi

# Start the container
echo ""
echo "🚀 Starting media-service container..."
$COMPOSE_CMD up -d media-service

# Wait a bit for startup
echo ""
echo "⏳ Waiting for service to start (10 seconds)..."
sleep 10

# Check status
echo ""
echo "📊 Container Status:"
$COMPOSE_CMD ps media-service

echo ""
echo "📋 Recent Logs:"
$COMPOSE_CMD logs --tail=20 media-service

echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "✅ Done! Check logs above for any errors."
echo ""
echo "To view live logs: $COMPOSE_CMD logs -f media-service"
echo "To check health: curl http://localhost:8082/actuator/health"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

