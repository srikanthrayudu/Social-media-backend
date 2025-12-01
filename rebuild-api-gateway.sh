#!/bin/bash

set -e

echo "=== Rebuilding API Gateway ==="

# Stop and remove old container
echo "Stopping old container..."
podman stop api-gateway 2>/dev/null || true
podman rm api-gateway 2>/dev/null || true

# Rebuild JAR
echo "Building JAR..."
cd /home/srikanth-r/Desktop/social-media-backend/api-gateway
mvn clean package -DskipTests -q

# Rebuild image
echo "Building image..."
cd /home/srikanth-r/Desktop/social-media-backend
podman-compose build api-gateway

# Start container
echo "Starting container..."
podman-compose up -d api-gateway

echo "=== Done! ==="
echo "Check logs with: podman logs -f api-gateway"

