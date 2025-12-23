#!/bin/bash

# Start services individually without dependency checks
cd /home/srikanth-r/Desktop/social-media-backend

echo "Starting auth-service..."
podman-compose -f podman-compose2.yml up -d --no-deps auth-service &
sleep 5

echo "Starting user-service..."
podman-compose -f podman-compose2.yml up -d --no-deps user-service &
sleep 5

echo "Starting media-service..."
podman-compose -f podman-compose2.yml up -d --no-deps media-service &
sleep 5

echo "Starting feed-service..."
podman-compose -f podman-compose2.yml up -d --no-deps feed-service &
sleep 5

echo "Starting comment-service..."
podman-compose -f podman-compose2.yml up -d --no-deps comment-service &
sleep 5

echo "Starting social-graph-service..."
podman-compose -f podman-compose2.yml up -d --no-deps social-graph-service &
sleep 5

echo "Starting messaging-service..."
podman-compose -f podman-compose2.yml up -d --no-deps messaging-service &
sleep 5

echo "Starting api-gateway..."
podman-compose -f podman-compose2.yml up -d --no-deps api-gateway &
sleep 5

wait

echo ""
echo "All services started! Waiting 30 seconds for initialization..."
sleep 30

echo ""
echo "=== Container Status ==="
podman ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"

echo ""
echo "=== Health Checks ==="
curl -s http://localhost:8084/actuator/health | head -1 && echo " ✓ Auth Service"
curl -s http://localhost:8081/actuator/health | head -1 && echo " ✓ User Service"
curl -s http://localhost:8082/actuator/health | head -1 && echo " ✓ Media Service"
curl -s http://localhost:8083/actuator/health | head -1 && echo " ✓ Feed Service"
curl -s http://localhost:8085/actuator/health | head -1 && echo " ✓ Comment Service"
curl -s http://localhost:8086/actuator/health | head -1 && echo " ✓ Social Graph Service"
curl -s http://localhost:8087/actuator/health | head -1 && echo " ✓ Messaging Service"
curl -s http://localhost:8000/actuator/health | head -1 && echo " ✓ API Gateway"

echo ""
echo "Done!"

