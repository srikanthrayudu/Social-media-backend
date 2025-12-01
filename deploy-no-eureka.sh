#!/bin/bash

# Build and Deploy Script - No Eureka Version
# Run this to start all services with Podman

set -e

echo "======================================================================"
echo "  Social Media Backend - Build & Deploy (No Eureka)"
echo "======================================================================"
echo ""

# Change to project directory
cd "$(dirname "$0")"

echo "📍 Working Directory: $(pwd)"
echo ""

# Step 1: Stop any existing containers
echo "🛑 Step 1: Stopping existing containers..."
podman-compose -f podman-compose.yml down 2>/dev/null || true
echo "✅ Stopped"
echo ""

# Step 2: Build containers
echo "🔨 Step 2: Building containers (this may take 5-10 minutes)..."
echo "   Building images for all services..."
podman-compose -f podman-compose.yml build
echo "✅ Build complete"
echo ""

# Step 3: Start services
echo "🚀 Step 3: Starting all services..."
podman-compose -f podman-compose.yml up -d
echo "✅ Services started"
echo ""

# Step 4: Wait for services to initialize
echo "⏳ Step 4: Waiting for services to initialize (30 seconds)..."
sleep 30
echo "✅ Wait complete"
echo ""

# Step 5: Check status
echo "📊 Step 5: Checking service status..."
echo ""
podman-compose -f podman-compose.yml ps
echo ""

# Step 6: Health checks
echo "🏥 Step 6: Running health checks..."
echo ""

check_health() {
    SERVICE=$1
    URL=$2
    echo -n "  ├─ $SERVICE: "
    if curl -s -f "$URL" > /dev/null 2>&1; then
        echo "✅ Healthy"
    else
        echo "⚠️  Not ready yet (may need more time)"
    fi
}

check_health "API Gateway   " "http://localhost:8080/actuator/health"
check_health "Auth Service  " "http://localhost:8084/actuator/health"
check_health "User Service  " "http://localhost:8081/actuator/health"
check_health "Media Service " "http://localhost:8082/actuator/health"
check_health "Feed Service  " "http://localhost:8083/actuator/health"
check_health "Messaging Svc " "http://localhost:8087/actuator/health"
check_health "ML Model      " "http://localhost:5000/health"

echo ""
echo "======================================================================"
echo "  ✅ DEPLOYMENT COMPLETE"
echo "======================================================================"
echo ""
echo "🌐 Access Points:"
echo "   • API Gateway:        http://localhost:8080"
echo "   • MinIO Console:      http://localhost:9001"
echo "   • RabbitMQ Console:   http://localhost:15672"
echo ""
echo "📋 Useful Commands:"
echo "   • View logs:          podman-compose logs -f"
echo "   • View status:        podman-compose ps"
echo "   • Stop services:      podman-compose down"
echo "   • Restart service:    podman-compose restart <service-name>"
echo ""
echo "📚 Documentation:"
echo "   • BUILD_AND_DEPLOY_NO_EUREKA.md"
echo "   • EUREKA_REMOVAL_COMPLETE.md"
echo ""
echo "======================================================================"

