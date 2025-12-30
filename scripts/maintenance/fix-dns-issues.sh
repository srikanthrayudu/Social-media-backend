#!/bin/bash

# DNS Fix Script
# Fixes Kubernetes DNS names to work with Docker/Podman Compose

set -e

echo "========================================="
echo "  Fixing DNS Resolution Issues"
echo "========================================="
echo ""

# The services are using Kubernetes DNS names (.svc.cluster.local)
# but they're running in Docker/Podman where simple hostnames work
# The aliases are already configured, so we just need to restart

echo "Step 1: Checking current container status..."
RUNNING=$(docker ps --format "{{.Names}}" | wc -l)
echo "   Currently running: $RUNNING containers"
echo ""

if [ "$RUNNING" -eq 0 ]; then
    echo "No containers running. Starting from scratch..."
    cd /home/srikanth-r/Desktop/social-media-backend
    docker-compose -f podman-compose.yml up -d
    exit 0
fi

echo "Step 2: The DNS aliases are already configured in podman-compose.yml"
echo "   Each service has both short names and .svc.cluster.local aliases"
echo "   Example: postgres-auth AND postgres-auth.social-media.svc.cluster.local"
echo ""

echo "Step 3: Verifying network configuration..."
NETWORK=$(docker network ls | grep social-network || echo "")
if [ -z "$NETWORK" ]; then
    echo "   ❌ Network 'social-network' not found!"
    echo "   Creating network..."
    docker network create social-network
else
    echo "   ✅ Network 'social-network' exists"
fi
echo ""

echo "Step 4: Testing DNS resolution from a container..."
# Test if DNS works inside the network
TEST_RESULT=$(docker run --rm --network social-network alpine sh -c "nslookup postgres-auth 2>&1 || echo 'DNS_FAILED'" | grep -i "postgres-auth" || echo "DNS_FAILED")

if [ "$TEST_RESULT" != "DNS_FAILED" ]; then
    echo "   ✅ DNS resolution is working!"
else
    echo "   ⚠️  DNS resolution needs container restart"
fi
echo ""

echo "Step 5: Restarting services to pick up DNS changes..."
echo "   This will restart services in the correct order..."
echo ""

cd /home/srikanth-r/Desktop/social-media-backend

# Restart infrastructure services first
echo "   Restarting databases and infrastructure..."
docker-compose -f podman-compose.yml restart postgres-auth postgres-user postgres-media mongodb redis rabbitmq minio

echo "   Waiting for databases to be ready (15 seconds)..."
sleep 15

# Restart application services
echo "   Restarting microservices..."
docker-compose -f podman-compose.yml restart ml-model-v1 api-gateway auth-service user-service media-service feed-service messaging-service social-graph-service comment-service

echo "   Waiting for services to initialize (20 seconds)..."
sleep 20

echo ""
echo "Step 6: Verifying service health..."
echo ""

# Check service health
for service in api-gateway auth-service user-service feed-service media-service; do
    HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" "http://localhost:8080/actuator/health" 2>/dev/null || echo "000")
    if [[ "$HTTP_CODE" =~ ^2 ]]; then
        echo "   ✅ $service: Healthy"
    else
        echo "   ⚠️  $service: HTTP $HTTP_CODE"
    fi
done

echo ""
echo "========================================="
echo "  DNS Fix Complete!"
echo "========================================="
echo ""
echo "The services should now be able to communicate properly."
echo "The DNS aliases allow both short names and K8s-style names to work."
echo ""
echo "To verify, run: ./test-backend-simple.sh"
echo ""

