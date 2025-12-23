#!/bin/bash

cd /home/srikanth-r/Desktop/social-media-backend

echo "Starting services with podman-compose2.yml..."
podman-compose -f podman-compose2.yml up -d 2>&1

echo ""
echo "Waiting 45 seconds for services to start..."
sleep 45

echo ""
echo "=== Container Status ==="
podman ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"

echo ""
echo "=== Checking Health Endpoints ==="
echo "Auth Service (8084):"
curl -s http://localhost:8084/actuator/health || echo "NOT RESPONDING"

echo ""
echo "User Service (8081):"
curl -s http://localhost:8081/actuator/health || echo "NOT RESPONDING"

echo ""
echo "Media Service (8082):"
curl -s http://localhost:8082/actuator/health || echo "NOT RESPONDING"

echo ""
echo "Feed Service (8083):"
curl -s http://localhost:8083/actuator/health || echo "NOT RESPONDING"

echo ""
echo "Comment Service (8085):"
curl -s http://localhost:8085/actuator/health || echo "NOT RESPONDING"

echo ""
echo "Social Graph Service (8086):"
curl -s http://localhost:8086/actuator/health || echo "NOT RESPONDING"

echo ""
echo "Messaging Service (8087):"
curl -s http://localhost:8087/actuator/health || echo "NOT RESPONDING"

echo ""
echo "API Gateway (8000):"
curl -s http://localhost:8000/actuator/health || echo "NOT RESPONDING"

echo ""
echo "ML Model (5000):"
curl -s http://localhost:5000/health || echo "NOT RESPONDING"

echo ""
echo "=== Done ==="

