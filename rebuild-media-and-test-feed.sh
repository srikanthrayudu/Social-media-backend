#!/bin/bash
# Rebuild Media Service and Test Feed Flow

set -e

echo "========================================"
echo "Media Service Rebuild & Feed Testing"
echo "========================================"
echo ""

cd /home/srikanth-r/Desktop/social-media-backend

# Step 1: Check what container runtime is available
echo "Step 1: Detecting container runtime..."
if command -v podman &> /dev/null; then
    CONTAINER_CMD="podman"
    COMPOSE_CMD="podman-compose"
    echo "✓ Using Podman"
elif command -v docker &> /dev/null; then
    CONTAINER_CMD="docker"
    COMPOSE_CMD="docker-compose"
    echo "✓ Using Docker"
else
    echo "✗ Neither Docker nor Podman found!"
    echo "Please install one of them first."
    exit 1
fi

echo ""

# Step 2: Check if services are running
echo "Step 2: Checking service status..."
GATEWAY_UP=0
MEDIA_UP=0
FEED_UP=0

curl -s http://localhost:8080/actuator/health > /dev/null 2>&1 && GATEWAY_UP=1 || true
curl -s http://localhost:8082/actuator/health > /dev/null 2>&1 && MEDIA_UP=1 || true
curl -s http://localhost:8083/actuator/health > /dev/null 2>&1 && FEED_UP=1 || true

if [ $GATEWAY_UP -eq 1 ]; then
    echo "✓ API Gateway is running"
else
    echo "✗ API Gateway is NOT running"
fi

if [ $MEDIA_UP -eq 1 ]; then
    echo "✓ Media Service is running"
else
    echo "✗ Media Service is NOT running"
fi

if [ $FEED_UP -eq 1 ]; then
    echo "✓ Feed Service is running"
else
    echo "✗ Feed Service is NOT running"
fi

echo ""

# Step 3: Rebuild media service
echo "Step 3: Rebuilding Media Service..."
echo "Stopping media service..."
$COMPOSE_CMD -f docker-compose.yml stop media-service 2>/dev/null || true
$COMPOSE_CMD -f docker-compose.yml rm -f media-service 2>/dev/null || true

echo "Building new image..."
$COMPOSE_CMD -f docker-compose.yml build media-service

if [ $? -ne 0 ]; then
    echo "✗ Build failed!"
    exit 1
fi

echo "✓ Media Service image built successfully"
echo ""

# Step 4: Start media service
echo "Step 4: Starting Media Service..."
$COMPOSE_CMD -f docker-compose.yml up -d media-service

echo "Waiting 30 seconds for service to start..."
sleep 30

# Check if it's up
if curl -s http://localhost:8082/actuator/health > /dev/null 2>&1; then
    echo "✓ Media Service started successfully"
else
    echo "⚠ Media Service may still be starting... checking logs:"
    $COMPOSE_CMD -f docker-compose.yml logs --tail=20 media-service
fi

echo ""

# Step 5: Run feed tests
echo "Step 5: Running Feed Flow Tests..."
echo "========================================"
echo ""

if [ -f ./test-feed-flow.sh ]; then
    bash ./test-feed-flow.sh
else
    echo "✗ test-feed-flow.sh not found!"
    echo "Testing manually..."

    # Manual test
    echo "Testing service endpoints:"
    curl -s http://localhost:8080/actuator/health && echo "  API Gateway: OK" || echo "  API Gateway: FAIL"
    curl -s http://localhost:8082/actuator/health && echo "  Media Service: OK" || echo "  Media Service: FAIL"
    curl -s http://localhost:8083/actuator/health && echo "  Feed Service: OK" || echo "  Feed Service: FAIL"
fi

echo ""
echo "========================================"
echo "✓ Rebuild and Test Complete!"
echo "========================================"

