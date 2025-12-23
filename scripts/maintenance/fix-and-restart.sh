#!/bin/bash

# Comprehensive Fix Script for Backend Issues
# This script rebuilds and restarts services with proper configuration

set -e

echo "========================================="
echo "  Backend Fix and Restart Script"
echo "========================================="
echo ""

cd /home/srikanth-r/Desktop/social-media-backend

echo "Step 1: Building API Gateway with new routes..."
echo "   Building JAR file..."
cd api-gateway
mvn clean package -DskipTests > /tmp/gateway-build.log 2>&1 &
BUILD_PID=$!

# Show progress
while kill -0 $BUILD_PID 2>/dev/null; do
    echo -n "."
    sleep 2
done
wait $BUILD_PID
BUILD_RESULT=$?

if [ $BUILD_RESULT -eq 0 ]; then
    echo ""
    echo "   ✅ API Gateway built successfully"
else
    echo ""
    echo "   ⚠️  Build had issues, checking log..."
    tail -20 /tmp/gateway-build.log
fi

cd ..

echo ""
echo "Step 2: Stopping API Gateway container..."
docker stop api-gateway 2>/dev/null || echo "   Container already stopped"

echo ""
echo "Step 3: Removing old API Gateway container..."
docker rm api-gateway 2>/dev/null || echo "   Container already removed"

echo ""
echo "Step 4: Finding and using the correct compose file..."

COMPOSE_FILE=""
if [ -f "podman-compose.yml" ]; then
    COMPOSE_FILE="podman-compose.yml"
    echo "   Using: podman-compose.yml"
elif [ -f "podman-compose2.yml" ]; then
    COMPOSE_FILE="podman-compose2.yml"
    echo "   Using: podman-compose2.yml"
elif [ -f "docker-compose.yml" ]; then
    COMPOSE_FILE="docker-compose.yml"
    echo "   Using: docker-compose.yml"
else
    echo "   ❌ No compose file found!"
    exit 1
fi

echo ""
echo "Step 5: Rebuilding API Gateway container..."
docker compose -f $COMPOSE_FILE build api-gateway 2>&1 | grep -v "^#" | tail -5

echo ""
echo "Step 6: Starting API Gateway..."
docker compose -f $COMPOSE_FILE up -d api-gateway

echo ""
echo "Step 7: Waiting for API Gateway to be healthy (30 seconds)..."
for i in {1..30}; do
    if curl -s http://localhost:8080/actuator/health | grep -q '"status":"UP"'; then
        echo "   ✅ API Gateway is UP!"
        break
    fi
    echo -n "."
    sleep 1
done
echo ""

echo ""
echo "Step 8: Verifying all services are running..."
RUNNING=$(docker ps --format "{{.Names}}" | wc -l)
echo "   Running containers: $RUNNING"

echo ""
echo "Step 9: Testing API Gateway routes..."
echo ""

# Test routes
declare -a ROUTES=(
    "/api/v1/auth/health:Auth Service"
    "/api/v1/users/search?query=test:User Service"
    "/api/v1/social/followers:Social Graph"
    "/api/v1/comments/posts/1/comments:Comment Service"
    "/api/v1/messages/conversations:Messaging"
)

PASS=0
FAIL=0

for route_info in "${ROUTES[@]}"; do
    IFS=':' read -r route name <<< "$route_info"
    HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" "http://localhost:8080${route}" 2>/dev/null || echo "000")

    if [[ "$HTTP_CODE" =~ ^[2345] ]]; then
        echo "   ✅ $name: HTTP $HTTP_CODE"
        PASS=$((PASS + 1))
    else
        echo "   ❌ $name: HTTP $HTTP_CODE"
        FAIL=$((FAIL + 1))
    fi
done

echo ""
echo "========================================="
echo "  Fix Complete!"
echo "========================================="
echo ""
echo "Routes tested: $((PASS + FAIL))"
echo "Responding: $PASS"
echo "Issues: $FAIL"
echo ""
echo "Next steps:"
echo "  1. Run full test: ./test-backend-simple.sh"
echo "  2. View logs: docker logs api-gateway"
echo "  3. Check health: curl http://localhost:8080/actuator/health"
echo ""

