#!/bin/bash

# Build all JARs and images

cd /home/srikanth-r/Desktop/social-media-backend

echo "Building all services..."

for service in user-service media-service feed-service comment-service social-graph-service messaging-service api-gateway; do
    echo ""
    echo "=== Building $service ==="
    cd $service
    echo "  Building JAR..."
    ./mvnw clean package -DskipTests -q
    echo "  Building image..."
    podman build -f Containerfile2 -t social-media-backend_${service}:latest . -q
    echo "  ✓ $service done"
    cd ..
done

echo ""
echo "✓ All services built!"
echo ""
echo "Starting services..."
podman-compose -f podman-compose2.yml up -d

echo ""
echo "Waiting 60 seconds..."
sleep 60

echo ""
podman ps --format "table {{.Names}}\t{{.Status}}"

