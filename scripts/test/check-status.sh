#!/bin/bash

# Quick Status Check

echo "╔════════════════════════════════════════════════════════════════════╗"
echo "║                    SERVICE STATUS CHECK                            ║"
echo "╚════════════════════════════════════════════════════════════════════╝"
echo ""

echo "=== Running Containers ==="
podman ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"

echo ""
echo "=== Health Status ==="

for service in auth-service:8084 user-service:8081 media-service:8082 feed-service:8083 comment-service:8085 social-graph-service:8086 messaging-service:8087 api-gateway:8000; do
    name=${service%:*}
    port=${service#*:}
    status=$(curl -s -w "%{http_code}" -o /dev/null http://localhost:$port/actuator/health 2>/dev/null || echo "000")
    if [ "$status" = "200" ]; then
        echo "✓ $name: UP"
    else
        echo "⏳ $name: Not ready (HTTP $status)"
    fi
done

ml_status=$(curl -s -w "%{http_code}" -o /dev/null http://localhost:5000/health 2>/dev/null || echo "000")
if [ "$ml_status" = "200" ]; then
    echo "✓ ml-model-v1: UP"
else
    echo "⏳ ml-model-v1: Not ready (HTTP $ml_status)"
fi

echo ""
echo "Run 'podman logs <service-name>' to check logs if needed"

