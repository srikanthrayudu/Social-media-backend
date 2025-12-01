#!/bin/bash

# Complete Build and Deploy Script for Social Media Backend (Podman)
# Excludes: frontend, ml-model-v2
# Includes: all microservices + ml-model

set -e

echo "============================================"
echo "Social Media Backend - Complete Deployment (Podman)"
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
podman-compose -f podman-compose.yml down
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
podman-compose -f podman-compose.yml up -d postgres-auth postgres-user postgres-media mongodb redis rabbitmq minio
echo "Waiting for databases to be healthy (30 seconds)..."
sleep 30
echo -e "${GREEN}✅ Infrastructure services started${NC}"
echo ""

# Step 4: Build and start Eureka Server
echo -e "${YELLOW}Step 4: Building and starting Eureka Server...${NC}"
podman-compose -f podman-compose.yml build eureka-server
podman-compose -f podman-compose.yml up -d eureka-server
echo "Waiting for Eureka to start (40 seconds)..."
sleep 40
echo -e "${GREEN}✅ Eureka Server started${NC}"
echo ""

# Step 5: Build and start API Gateway
echo -e "${YELLOW}Step 5: Building and starting API Gateway...${NC}"
podman-compose -f podman-compose.yml build api-gateway
podman-compose -f podman-compose.yml up -d api-gateway
echo "Waiting for API Gateway to start (30 seconds)..."
sleep 30
echo -e "${GREEN}✅ API Gateway started${NC}"
echo ""

# Step 6: Build and start Auth Service
echo -e "${YELLOW}Step 6: Building and starting Auth Service...${NC}"
podman-compose -f podman-compose.yml build auth-service
podman-compose -f podman-compose.yml up -d auth-service
echo "Waiting for Auth Service (20 seconds)..."
sleep 20
echo -e "${GREEN}✅ Auth Service started${NC}"
echo ""

# Step 7: Build and start User Service
echo -e "${YELLOW}Step 7: Building and starting User Service...${NC}"
podman-compose -f podman-compose.yml build user-service
podman-compose -f podman-compose.yml up -d user-service
echo "Waiting for User Service (20 seconds)..."
sleep 20
echo -e "${GREEN}✅ User Service started${NC}"
echo ""

# Step 8: Build and start Media Service
echo -e "${YELLOW}Step 8: Building and starting Media Service...${NC}"
podman-compose -f podman-compose.yml build media-service
podman-compose -f podman-compose.yml up -d media-service
echo "Waiting for Media Service (20 seconds)..."
sleep 20
echo -e "${GREEN}✅ Media Service started${NC}"
echo ""

# Step 9: Build and start ML Model
echo -e "${YELLOW}Step 9: Building and starting ML Model...${NC}"
podman-compose -f podman-compose.yml build ml-model
podman-compose -f podman-compose.yml up -d ml-model
echo "Waiting for ML Model (20 seconds)..."
sleep 20
echo -e "${GREEN}✅ ML Model started${NC}"
echo ""

# Step 10: Build and start Feed Service
echo -e "${YELLOW}Step 10: Building and starting Feed Service...${NC}"
podman-compose -f podman-compose.yml build feed-service
podman-compose -f podman-compose.yml up -d feed-service
echo "Waiting for Feed Service (20 seconds)..."
sleep 20
echo -e "${GREEN}✅ Feed Service started${NC}"
echo ""

# Step 11: Build and start Messaging Service
echo -e "${YELLOW}Step 11: Building and starting Messaging Service...${NC}"
podman-compose -f podman-compose.yml build messaging-service
podman-compose -f podman-compose.yml up -d messaging-service
echo "Waiting for Messaging Service (20 seconds)..."
sleep 20
echo -e "${GREEN}✅ Messaging Service started${NC}"
echo ""

echo -e "${GREEN}======================================${NC}"
echo -e "${GREEN}🎉 DEPLOYMENT COMPLETE! 🎉${NC}"
echo -e "${GREEN}======================================${NC}"
echo ""
echo "Services Status:"
podman ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"
echo ""
echo "Health Checks:"
echo "  Eureka Server:     http://localhost:8761"
echo "  API Gateway:       http://localhost:8080/actuator/health"
echo "  Auth Service:      http://localhost:8084/actuator/health"
echo "  User Service:      http://localhost:8081/actuator/health"
echo "  Media Service:     http://localhost:8082/actuator/health"
echo "  Feed Service:      http://localhost:8083/actuator/health"
echo "  Messaging Service: http://localhost:8087/actuator/health"
echo "  ML Model:          http://localhost:5000/health"
echo ""
echo "MinIO Console: http://localhost:9001 (minioadmin/minioadmin)"
echo "RabbitMQ Console: http://localhost:15672 (guest/guest)"
echo ""
echo -e "${YELLOW}To view logs: podman logs -f <container-name>${NC}"
echo -e "${YELLOW}To view all logs: podman-compose -f podman-compose.yml logs -f${NC}"
echo -e "${YELLOW}To stop all: podman-compose -f podman-compose.yml down${NC}"
echo ""

