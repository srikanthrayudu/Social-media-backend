#!/bin/bash

# Staged startup script for podman-compose.yml
# This starts services in stages with correct dependency flow

set -e

echo "=============================================="
echo "Starting Podman Compose 2 - Staged Deployment"
echo "With Correct Dependency Flow"
echo "=============================================="
echo ""

cd "$(dirname "$0")"

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Function to check if a container is healthy or running
check_container() {
    local container=$1
    local status=$(podman inspect --format='{{.State.Health.Status}}' "$container" 2>/dev/null || echo "none")

    if [ "$status" = "healthy" ]; then
        return 0
    elif [ "$status" = "none" ]; then
        # No healthcheck, check if running
        local running=$(podman inspect --format='{{.State.Running}}' "$container" 2>/dev/null || echo "false")
        if [ "$running" = "true" ]; then
            return 0
        fi
    fi
    return 1
}

# Function to wait for containers
wait_for_containers() {
    local containers=("$@")
    local max_wait=180
    local waited=0

    echo -e "${YELLOW}Waiting for containers: ${containers[*]}${NC}"

    while [ $waited -lt $max_wait ]; do
        local all_ready=true

        for container in "${containers[@]}"; do
            if ! check_container "$container"; then
                all_ready=false
                break
            fi
        done

        if [ "$all_ready" = true ]; then
            echo -e "${GREEN}✓ All containers ready${NC}"
            return 0
        fi

        sleep 5
        waited=$((waited + 5))
        echo -n "."
    done

    echo -e "\n${RED}⨯ Timeout waiting for containers${NC}"
    return 1
}

# Stage 1: Start infrastructure services (foundation layer)
echo -e "${YELLOW}Stage 1: Starting Infrastructure Services...${NC}"
echo "  - PostgreSQL databases (auth, user, media)"
echo "  - Redis cache"
echo "  - MinIO S3 storage"
echo "  - MongoDB"
echo "  - RabbitMQ message broker"
echo ""
podman-compose -f podman-compose.yml up -d \
    postgres-auth \
    postgres-user \
    postgres-media \
    redis \
    minio \
    mongodb \
    rabbitmq

wait_for_containers postgres-auth postgres-user postgres-media redis minio mongodb rabbitmq

# Stage 2: Start ML Model v1 (independent service)
echo -e "\n${YELLOW}Stage 2: Starting ML Model v1 Service...${NC}"
echo "  - ml-model-v1 (Java/Spring Boot recommendation engine)"
echo ""
podman-compose -f podman-compose.yml up -d --build ml-model-v1

echo "Waiting for ML model to start (30s)..."
sleep 30

# Stage 3: Start Core Services (auth-service FIRST, then user-service)
echo -e "\n${YELLOW}Stage 3: Starting Core Services...${NC}"
echo "  - auth-service (JWT provider - NO circular dependencies)"
echo ""
podman-compose -f podman-compose.yml up -d --build auth-service

echo "Waiting for auth-service (40s)..."
sleep 40

echo "  - user-service (depends on auth-service)"
echo ""
podman-compose -f podman-compose.yml up -d --build user-service

echo "Waiting for user-service (40s)..."
sleep 40

# Stage 4: Start Secondary Services (all depend on user-service)
echo -e "\n${YELLOW}Stage 4: Starting Secondary Services...${NC}"
echo "  - media-service (requires MinIO S3 storage)"
echo "  - comment-service (MongoDB)"
echo "  - social-graph-service (MongoDB)"
echo "  - messaging-service (MongoDB)"
echo ""
podman-compose -f podman-compose.yml up -d --build \
    media-service \
    comment-service \
    social-graph-service \
    messaging-service

echo "Waiting for secondary services (60s)..."
sleep 60

# Stage 5: Start Feed Service (depends on user, media, ml-model-v1)
echo -e "\n${YELLOW}Stage 5: Starting Feed Service...${NC}"
echo "  - feed-service (requires user, media, and ML model)"
echo ""
podman-compose -f podman-compose.yml up -d --build feed-service

echo "Waiting for feed service (40s)..."
sleep 40

# Stage 6: Start API Gateway (depends on ALL services)
echo -e "\n${YELLOW}Stage 6: Starting API Gateway...${NC}"
echo "  - api-gateway (entry point for all requests)"
echo ""
podman-compose -f podman-compose.yml up -d --build api-gateway

echo "Waiting for API Gateway (30s)..."
sleep 30

# Show status
echo -e "\n${GREEN}=============================================="
echo "Deployment Complete!"
echo "==============================================${NC}"
echo ""
echo "Container Status:"
podman ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}" | head -20

echo ""
echo -e "${GREEN}Startup Order Summary:${NC}"
echo "  Stage 1: ✓ Infrastructure (postgres, redis, minio, mongodb, rabbitmq)"
echo "  Stage 2: ✓ ML Model v1"
echo "  Stage 3: ✓ Core Services (auth → user)"
echo "  Stage 4: ✓ Secondary Services (media, comment, social-graph, messaging)"
echo "  Stage 5: ✓ Feed Service"
echo "  Stage 6: ✓ API Gateway"
echo ""
echo -e "${YELLOW}Service URLs:${NC}"
echo "  API Gateway:     http://localhost:8080"
echo "  Auth Service:    http://localhost:8084"
echo "  User Service:    http://localhost:8081"
echo "  Media Service:   http://localhost:8082"
echo "  Feed Service:    http://localhost:8083"
echo "  Comment Service: http://localhost:8085"
echo "  Social Graph:    http://localhost:8086"
echo "  Messaging:       http://localhost:8087"
echo "  ML Model v1:     http://localhost:5000"
echo "  MinIO Console:   http://localhost:9001"
echo "  RabbitMQ:        http://localhost:15672"
echo ""
echo -e "${YELLOW}To view logs:${NC}"
echo "  podman logs -f <service-name>"
echo ""
echo -e "${YELLOW}To check health:${NC}"
echo "  podman ps -a"

