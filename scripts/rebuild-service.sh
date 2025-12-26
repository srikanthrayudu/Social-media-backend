#!/bin/bash
fi
  exit 1
  echo "❌ Failed to restart service"
else
  echo "📝 View logs: podman-compose -f podman-compose2.yml logs -f $SERVICE"
  echo ""
  podman-compose -f podman-compose2.yml ps | grep -E "NAME|$SERVICE"
  echo "📊 Service status:"
  echo ""
  echo "✅ $SERVICE rebuilt and restarted successfully!"
  echo ""
if [ $? -eq 0 ]; then

podman-compose -f podman-compose2.yml up -d "$SERVICE"
echo "🔄 Step 3: Restarting service..."
echo ""

fi
  exit 1
  echo "❌ Failed to build container image"
if [ $? -ne 0 ]; then

podman-compose -f podman-compose2.yml build "$SERVICE"
echo "🐳 Step 2: Rebuilding container image..."
echo ""
# Step 2: Rebuild container

cd ..

fi
  exit 1
  echo "   ❌ Failed to build JAR"
else
  fi
    echo "   📄 $(basename $jar_file) ($jar_size)"
    jar_size=$(du -h "$jar_file" | cut -f1)
  if [ -n "$jar_file" ]; then
  jar_file=$(ls target/*.jar 2>/dev/null | head -1)
  echo "   ✅ JAR built successfully"
if [ $? -eq 0 ]; then

mvn clean package -DskipTests -q

fi
  exit 1
  echo "❌ Error: pom.xml not found in $SERVICE"
if [ ! -f "pom.xml" ]; then

cd "$SERVICE"
echo "📦 Step 1: Building JAR for $SERVICE..."
echo ""
# Step 1: Build JAR

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "🔨 Rebuilding $SERVICE..."

SERVICE=$1

fi
  exit 1
  echo "  - api-gateway"
  echo "  - messaging-service"
  echo "  - social-graph-service"
  echo "  - comment-service"
  echo "  - feed-service"
  echo "  - media-service"
  echo "  - user-service"
  echo "  - auth-service"
  echo "Available services:"
  echo ""
  echo "Usage: $0 <service-name>"
if [ $# -eq 0 ]; then

set -e

# Usage: ./rebuild-service.sh <service-name>
# Script to rebuild only specific services


