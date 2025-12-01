#!/bin/bash

# Complete Build and Deploy Script for Social Media Backend
# Excludes: frontend, ml-model-v2
# Includes: all microservices + ml-model

set -e

echo "============================================"
echo "Social Media Backend - Complete Deployment"
echo "============================================"
echo ""

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

cd /home/srikanth-r/Desktop/social-media-backend

# Step 1: Stop all existing containers
echo -e "${YELLOW}Step 1: Stopping existing containers...${NC}"
docker-compose down
echo -e "${GREEN}✅ Containers stopped${NC}"
echo ""

# Step 2: Build JAR files
echo -e "${YELLOW}Step 2: Building JAR files for all microservices...${NC}"
mvn clean package -DskipTests -pl '!ml-model-v2,!frontend'
if [ $? -ne 0 ]; then
    echo -e "${RED}❌ Maven build failed!${NC}"
    exit 1
fi
echo -e "${GREEN}✅ JAR files built successfully${NC}"
echo ""

# Step 3: Start infrastructure services
echo -e "${YELLOW}Step 3: Starting infrastructure services...${NC}"
docker-compose up -d postgres-auth postgres-user postgres-media mongodb redis rabbitmq minio
echo "Waiting for databases to be healthy (30 seconds)..."
sleep 30
echo -e "${GREEN}✅ Infrastructure services started${NC}"
echo ""

# Step 4: Build and start Eureka Server
echo -e "${YELLOW}Step 4: Building and starting Eureka Server...${NC}"
docker-compose build eureka-server
docker-compose up -d eureka-server
echo "Waiting for Eureka to start (40 seconds)..."
sleep 40
echo -e "${GREEN}✅ Eureka Server started${NC}"
echo ""

# Step 5: Build and start API Gateway
echo -e "${YELLOW}Step 5: Building and starting API Gateway...${NC}"
docker-compose build api-gateway
docker-compose up -d api-gateway
echo "Waiting for API Gateway (20 seconds)..."
sleep 20
echo -e "${GREEN}✅ API Gateway started${NC}"
echo ""

# Step 6: Build and start Auth Service
echo -e "${YELLOW}Step 6: Building and starting Auth Service...${NC}"
docker-compose build auth-service
docker-compose up -d auth-service
echo "Waiting for Auth Service (30 seconds)..."
sleep 30
echo -e "${GREEN}✅ Auth Service started${NC}"
echo ""

# Step 7: Build and start User Service
echo -e "${YELLOW}Step 7: Building and starting User Service...${NC}"
docker-compose build user-service
docker-compose up -d user-service
echo "Waiting for User Service (30 seconds)..."
sleep 30
echo -e "${GREEN}✅ User Service started${NC}"
echo ""

# Step 8: Build and start Media Service
echo -e "${YELLOW}Step 8: Building and starting Media Service...${NC}"
docker-compose build media-service
docker-compose up -d media-service
echo "Waiting for Media Service (20 seconds)..."
sleep 20
echo -e "${GREEN}✅ Media Service started${NC}"
echo ""

# Step 9: Build and start ML Model
echo -e "${YELLOW}Step 9: Building and starting ML Model...${NC}"
docker-compose build ml-model
docker-compose up -d ml-model
echo "Waiting for ML Model (20 seconds)..."
sleep 20
echo -e "${GREEN}✅ ML Model started${NC}"
echo ""

# Step 10: Build and start Feed Service
echo -e "${YELLOW}Step 10: Building and starting Feed Service...${NC}"
docker-compose build feed-service
docker-compose up -d feed-service
echo "Waiting for Feed Service (20 seconds)..."
sleep 20
echo -e "${GREEN}✅ Feed Service started${NC}"
echo ""

# Step 11: Build and start Messaging Service
echo -e "${YELLOW}Step 11: Building and starting Messaging Service...${NC}"
docker-compose build messaging-service
docker-compose up -d messaging-service
echo "Waiting for Messaging Service (20 seconds)..."
sleep 20
echo -e "${GREEN}✅ Messaging Service started${NC}"
echo ""

# Step 12: Display status
echo ""
echo "============================================"
echo -e "${BLUE}Deployment Summary${NC}"
echo "============================================"
echo ""

# Check running containers
echo -e "${YELLOW}Running Containers:${NC}"
docker ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}" | grep -E "NAME|postgres|redis|mongo|minio|rabbit|eureka|gateway|auth|user|media|feed|messaging|ml-model"
echo ""

# Check service health
echo -e "${YELLOW}Service Health Checks:${NC}"

# Eureka
EUREKA_STATUS=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8761 2>/dev/null || echo "DOWN")
if [ "$EUREKA_STATUS" = "200" ]; then
    echo -e "${GREEN}✅ Eureka Server: UP (http://localhost:8761)${NC}"
else
    echo -e "${RED}❌ Eureka Server: DOWN${NC}"
fi

# API Gateway
GATEWAY_STATUS=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/actuator/health 2>/dev/null || echo "DOWN")
if [ "$GATEWAY_STATUS" = "200" ]; then
    echo -e "${GREEN}✅ API Gateway: UP (http://localhost:8080)${NC}"
else
    echo -e "${RED}❌ API Gateway: DOWN${NC}"
fi

# Auth Service
AUTH_STATUS=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8084/actuator/health 2>/dev/null || echo "DOWN")
if [ "$AUTH_STATUS" = "200" ]; then
    echo -e "${GREEN}✅ Auth Service: UP (http://localhost:8084)${NC}"
else
    echo -e "${RED}❌ Auth Service: DOWN${NC}"
fi

# User Service
USER_STATUS=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8081/actuator/health 2>/dev/null || echo "DOWN")
if [ "$USER_STATUS" = "200" ]; then
    echo -e "${GREEN}✅ User Service: UP (http://localhost:8081)${NC}"
else
    echo -e "${RED}❌ User Service: DOWN${NC}"
fi

# Media Service
MEDIA_STATUS=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8082/actuator/health 2>/dev/null || echo "DOWN")
if [ "$MEDIA_STATUS" = "200" ]; then
    echo -e "${GREEN}✅ Media Service: UP (http://localhost:8082)${NC}"
else
    echo -e "${RED}❌ Media Service: DOWN${NC}"
fi

# Feed Service
FEED_STATUS=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8083/actuator/health 2>/dev/null || echo "DOWN")
if [ "$FEED_STATUS" = "200" ]; then
    echo -e "${GREEN}✅ Feed Service: UP (http://localhost:8083)${NC}"
else
    echo -e "${RED}❌ Feed Service: DOWN${NC}"
fi

# Messaging Service
MESSAGING_STATUS=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8087/actuator/health 2>/dev/null || echo "DOWN")
if [ "$MESSAGING_STATUS" = "200" ]; then
    echo -e "${GREEN}✅ Messaging Service: UP (http://localhost:8087)${NC}"
else
    echo -e "${RED}❌ Messaging Service: DOWN${NC}"
fi

# ML Model
ML_STATUS=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:5000/health 2>/dev/null || echo "DOWN")
if [ "$ML_STATUS" = "200" ]; then
    echo -e "${GREEN}✅ ML Model: UP (http://localhost:5000)${NC}"
else
    echo -e "${RED}❌ ML Model: DOWN${NC}"
fi

echo ""
echo "============================================"
echo -e "${BLUE}Service URLs${NC}"
echo "============================================"
echo ""
echo "Eureka Dashboard:     http://localhost:8761"
echo "API Gateway:          http://localhost:8080"
echo "Auth Service:         http://localhost:8084"
echo "User Service:         http://localhost:8081"
echo "Media Service:        http://localhost:8082"
echo "Feed Service:         http://localhost:8083"
echo "Messaging Service:    http://localhost:8087"
echo "ML Model:             http://localhost:5000"
echo ""
echo "MinIO Console:        http://localhost:9001"
echo "RabbitMQ Console:     http://localhost:15672 (guest/guest)"
echo ""
echo "============================================"
echo -e "${BLUE}API Endpoints (API v1)${NC}"
echo "============================================"
echo ""
echo "Authentication:       http://localhost:8080/api/auth/**"
echo "Users (v1):          http://localhost:8080/api/v1/users/**"
echo "Profiles (v1):       http://localhost:8080/api/v1/profiles/**"
echo "Media (v1):          http://localhost:8080/api/v1/media/**"
echo "Feed (v1):           http://localhost:8080/api/v1/feed/**"
echo "Conversations (v1):  http://localhost:8080/api/v1/conversations/**"
echo "WebSocket:           ws://localhost:8080/ws/**"
echo ""
echo "============================================"
echo -e "${BLUE}Useful Commands${NC}"
echo "============================================"
echo ""
echo "View logs:           docker logs -f <service-name>"
echo "View all logs:       docker-compose logs -f"
echo "Stop all:            docker-compose down"
echo "Restart service:     docker-compose restart <service-name>"
echo "Check status:        docker ps"
echo ""
echo "============================================"
echo -e "${GREEN}✅ Deployment Complete!${NC}"
echo "============================================"
echo ""
echo "All services are starting up. Please wait 1-2 minutes for"
echo "all services to fully register with Eureka."
echo ""
echo "Check Eureka Dashboard: http://localhost:8761"
echo "Check API Gateway Health: http://localhost:8080/actuator/health"
echo ""

