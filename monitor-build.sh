#!/bin/bash

echo "🔍 Monitoring JAR Build Progress..."
echo ""

services=("api-gateway" "auth-service" "user-service" "media-service" "feed-service" "messaging-service")

while true; do
    clear
    echo "=========================================="
    echo " JAR Build Status"
    echo "=========================================="
    echo ""

    all_done=true

    for service in "${services[@]}"; do
        jar_file="/home/srikanth-r/Desktop/social-media-backend/$service/target/$service-0.0.1-SNAPSHOT.jar"

        if [ -f "$jar_file" ]; then
            size=$(ls -lh "$jar_file" | awk '{print $5}')
            age=$(stat -c %y "$jar_file" | cut -d' ' -f2 | cut -d. -f1)
            echo "✅ $service - $size (built at $age)"
        else
            echo "⏳ $service - building..."
            all_done=false
        fi
    done

    echo ""
    echo "=========================================="

    if [ "$all_done" = true ]; then
        echo "✅ All JAR files built successfully!"
        echo ""
        echo "Next steps:"
        echo "  1. Build images: ./podman-build.sh"
        echo "  2. Start services: ./podman-up.sh"
        break
    fi

    echo "Checking again in 5 seconds..."
    sleep 5
done

