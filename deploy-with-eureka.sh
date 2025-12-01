#!/bin/bash

set -e

echo "========================================="
echo "  DEPLOYMENT WITH EUREKA FIXES"
echo "========================================="
echo ""

# Colors
GREEN='\033[0;32m'
BLUE='\033[0;34m'
NC='\033[0m'

# Stop existing containers
echo -e "${BLUE}[1/4]${NC} Stopping existing containers..."
podman-compose down 2>/dev/null || true
echo "Done"
echo ""

# Build and start infrastructure services first
echo -e "${BLUE}[2/4]${NC} Starting infrastructure services..."
podman-compose up -d postgres-auth postgres-media postgres-user redis mongodb minio rabbitmq
echo "Waiting for infrastructure to be healthy..."
sleep 20
echo "Done"
echo ""

# Build application images
echo -e "${BLUE}[3/4]${NC} Building application service images..."
for service in eureka-server api-gateway auth-service user-service media-service feed-service messaging-service ml-model; do
    echo "Building $service..."
    podman build -t "social-media-backend-$service:latest" "./$service" -f "./$service/Dockerfile" 2>&1 | grep -E "(STEP|Successfully tagged|Error)" || true
done
echo "Done"
echo ""

# Start all services
echo -e "${BLUE}[4/4]${NC} Starting all services with podman-compose..."
podman-compose up -d
echo "Done"
echo ""

# Wait for services
echo "Waiting for services to start..."
sleep 15

# Show status
echo ""
echo "========================================="
echo -e "${GREEN}  DEPLOYMENT COMPLETE${NC}"
echo "========================================="
echo ""
echo "Service Status:"
podman-compose ps
echo ""
echo "Important URLs:"
echo "  - Eureka Dashboard: http://localhost:8761"
echo "  - API Gateway: http://localhost:8080"
echo "  - Auth Service: http://localhost:8084"
echo "  - User Service: http://localhost:8081"
echo "  - Media Service: http://localhost:8082"
echo "  - Feed Service: http://localhost:8083"
echo "  - Messaging Service: http://localhost:8087"
echo "  - ML Model: http://localhost:5000"
echo ""
echo "To view logs: podman-compose logs -f <service-name>"
echo "To stop all: podman-compose down"
echo ""

