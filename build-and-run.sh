#!/bin/bash

# Build and Run Script for podman-compose2.yml
# This script builds JARs locally, then creates containers with Containerfile2

set -e  # Exit on error

echo "╔════════════════════════════════════════════════════════════════╗"
echo "║     Build JARs Locally & Run with podman-compose2.yml         ║"
echo "╚════════════════════════════════════════════════════════════════╝"
echo ""

# Define all Java services
JAVA_SERVICES=(
  "auth-service"
  "user-service"
  "media-service"
  "feed-service"
  "comment-service"
  "social-graph-service"
  "messaging-service"
  "api-gateway"
)

# Step 0: Cleanup existing podman resources
echo "🧹 Step 0: Cleaning up existing podman resources..."
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

# Show current disk usage before cleanup
echo "📊 Disk usage before cleanup:"
podman system df 2>/dev/null || true
echo ""

# Stop and remove containers from both compose files
echo "🛑 Stopping and removing compose containers..."
podman-compose -f podman-compose2.yml down -v 2>/dev/null || true
podman-compose down -v 2>/dev/null || true

# Kill all running containers (force stop)
echo "🛑 Force stopping all running containers..."
podman kill $(podman ps -q) 2>/dev/null || true

# Remove all containers (running and stopped)
echo "🗑️  Removing all containers..."
podman rm -a -f 2>/dev/null || true

# Remove all images
echo "🗑️  Removing all images..."
podman rmi -a -f 2>/dev/null || true

# Remove all volumes
echo "🗑️  Removing all volumes..."
podman volume rm -a -f 2>/dev/null || true

# Remove all networks (except default ones)
echo "🗑️  Removing all networks..."
podman network rm $(podman network ls -q) 2>/dev/null || true

# Clear build cache
echo "🗑️  Clearing build cache..."
podman builder prune -a -f 2>/dev/null || true

# System prune with all options
echo "🗑️  Running system prune..."
podman system prune -a -f --volumes 2>/dev/null || true

# NUCLEAR OPTION: Reset entire Podman storage
echo "💥 Resetting entire Podman system (NUCLEAR OPTION)..."
podman system reset -f 2>/dev/null || true

# Clear Maven target directories for Java services
echo "🗑️  Clearing Maven build cache..."
for service in "${JAVA_SERVICES[@]}"; do
  if [ -d "$service/target" ]; then
    rm -rf "$service/target"
    echo "   Cleared $service/target"
  fi
done

echo ""
echo "✅ Complete cleanup finished!"
echo ""

# Show disk space after cleanup
echo "📊 Disk usage after cleanup:"
podman system df 2>/dev/null || true
echo ""

# Step 1: Build all JAR files
echo "🔨 Step 1: Building JAR files locally..."
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

for service in "${JAVA_SERVICES[@]}"; do
  echo ""
  echo "📦 Building $service..."
  cd "$service"

  # Check if pom.xml exists
  if [ ! -f "pom.xml" ]; then
    echo "⚠️  Warning: pom.xml not found in $service, skipping..."
    cd ..
    continue
  fi

  # Build with Maven
  mvn clean package -DskipTests -q

  if [ $? -eq 0 ]; then
    echo "   ✅ $service JAR built successfully"
    # Show the JAR file created
    jar_file=$(ls target/*.jar 2>/dev/null | head -1)
    if [ -n "$jar_file" ]; then
      jar_size=$(du -h "$jar_file" | cut -f1)
      echo "   📄 $(basename $jar_file) ($jar_size)"
    fi
  else
    echo "   ❌ Failed to build $service"
    cd ..
    exit 1
  fi

  cd ..
done

echo ""
echo "✅ All JAR files built successfully!"
echo ""

# Step 2: Build container images (with no cache)
echo "🐳 Step 2: Building container images with podman-compose2.yml..."
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

# Use --no-cache to force fresh builds
podman-compose -f podman-compose2.yml build --no-cache

if [ $?  -eq 0 ]; then
  echo ""
  echo "✅ All container images built successfully!"
  echo ""
else
  echo ""
  echo "❌ Failed to build container images"
  exit 1
fi

# Step 3: Start containers
echo "🚀 Step 3: Starting containers..."
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

podman-compose -f podman-compose2.yml up -d

if [ $? -eq 0 ]; then
  echo ""
  echo "✅ All containers started successfully!"
  echo ""
  echo "📊 Container Status:"
  echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
  podman-compose -f podman-compose2.yml ps
  echo ""
  echo "📝 Useful commands:"
  echo "   View logs:        podman-compose -f podman-compose2.yml logs -f [service-name]"
  echo "   Stop services:    podman-compose -f podman-compose2.yml down"
  echo "   Restart service:  podman-compose -f podman-compose2.yml restart [service-name]"
  echo "   View all logs:    podman-compose -f podman-compose2.yml logs -f"
  echo ""
  echo "🌐 Service URLs:"
  echo "   API Gateway:       http://localhost:8080"
  echo "   Auth Service:      http://localhost:8084"
  echo "   User Service:      http://localhost:8081"
  echo "   Media Service:     http://localhost:8082"
  echo "   Feed Service:      http://localhost:8083"
  echo "   Comment Service:   http://localhost:8085"
  echo "   Social Graph:      http://localhost:8086"
  echo "   Messaging:         http://localhost:8087"
  echo "   ML Model:          http://localhost:5000"
  echo "   MinIO Console:    http://localhost:9001"
  echo "   RabbitMQ:         http://localhost:15672"
  echo ""
else
  echo ""
  echo "❌ Failed to start containers"
  exit 1
fi
