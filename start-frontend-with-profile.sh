#!/bin/bash

# Quick Start Script for Frontend Profile Integration
# This script starts the necessary services to test the profile page

set -e

echo "======================================"
echo "Starting Frontend with User Service"
echo "======================================"
echo ""

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo -e "${YELLOW}Step 1: Starting API Gateway${NC}"
echo "Building and running API Gateway..."
cd /home/srikanth-r/Desktop/social-media-backend/api-gateway

# Check if already running
if lsof -Pi :8080 -sTCP:LISTEN -t >/dev/null 2>&1 ; then
    echo "API Gateway is already running on port 8080"
    echo "Stopping it first..."
    kill $(lsof -t -i:8080) 2>/dev/null || true
    sleep 2
fi

# Build and run
echo "Building API Gateway..."
mvn clean package -DskipTests > /tmp/api-gateway-build.log 2>&1

echo "Starting API Gateway in background..."
nohup java -jar target/*.jar --spring.profiles.active=default > /tmp/api-gateway.log 2>&1 &
API_GATEWAY_PID=$!
echo "API Gateway started with PID: $API_GATEWAY_PID"
echo ""

# Wait for API Gateway to be ready
echo "Waiting for API Gateway to start..."
for i in {1..30}; do
    if curl -s http://localhost:8080/actuator/health > /dev/null 2>&1; then
        echo -e "${GREEN}✓ API Gateway is ready${NC}"
        break
    fi
    echo -n "."
    sleep 2
done
echo ""

echo -e "${YELLOW}Step 2: Starting Frontend${NC}"
echo "Building and running Frontend..."
cd /home/srikanth-r/Desktop/social-media-backend/frontend

# Check if already running
if lsof -Pi :8090 -sTCP:LISTEN -t >/dev/null 2>&1 ; then
    echo "Frontend is already running on port 8090"
    echo "Stopping it first..."
    kill $(lsof -t -i:8090) 2>/dev/null || true
    sleep 2
fi

# Build frontend
echo "Building Frontend (this may take a few minutes)..."
mvn clean package -DskipTests > /tmp/frontend-build.log 2>&1

echo "Starting Frontend in background..."
nohup java -jar target/*.jar --spring.profiles.active=default > /tmp/frontend.log 2>&1 &
FRONTEND_PID=$!
echo "Frontend started with PID: $FRONTEND_PID"
echo ""

# Wait for Frontend to be ready
echo "Waiting for Frontend to start (this may take a minute)..."
for i in {1..60}; do
    if curl -s http://localhost:8090 > /dev/null 2>&1; then
        echo -e "${GREEN}✓ Frontend is ready${NC}"
        break
    fi
    echo -n "."
    sleep 2
done
echo ""

echo "======================================"
echo -e "${GREEN}Services Started Successfully!${NC}"
echo "======================================"
echo ""
echo "Service Status:"
echo "  Eureka Server:  http://localhost:8761"
echo "  API Gateway:    http://localhost:8080 (PID: $API_GATEWAY_PID)"
echo "  User Service:   http://localhost:8081"
echo "  Frontend:       http://localhost:8090 (PID: $FRONTEND_PID)"
echo ""
echo "To view logs:"
echo "  API Gateway: tail -f /tmp/api-gateway.log"
echo "  Frontend:    tail -f /tmp/frontend.log"
echo ""
echo "To stop services:"
echo "  kill $API_GATEWAY_PID $FRONTEND_PID"
echo ""
echo -e "${GREEN}Now open your browser and go to: http://localhost:8090${NC}"
echo ""
echo "Login with:"
echo "  Username: demotest"
echo "  Password: Demo@test1"
echo ""
echo "Then navigate to the Profile page!"
echo ""

