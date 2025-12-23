#!/bin/bash

# Script to run individual JAR files directly in Podman containers
# This bypasses the Containerfile build process and runs JARs directly
# Date: December 23, 2025

set -e

BASE_DIR="/home/srikanth-r/Desktop/social-media-backend"

# Color codes
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

echo "╔════════════════════════════════════════════════════════════════╗"
echo "║     Run Services with JAR files in Podman Containers          ║"
echo "╚════════════════════════════════════════════════════════════════╝"
echo ""

# Create a custom network if it doesn't exist
echo -e "${YELLOW}Setting up Podman network...${NC}"
podman network exists social-network 2>/dev/null || podman network create social-network
echo -e "${GREEN}✓ Network ready${NC}"
echo ""

# Function to run a service
run_service() {
    local service_name=$1
    local jar_path=$2
    local port=$3
    local env_vars=$4

    echo -e "${YELLOW}Starting ${service_name}...${NC}"

    # Check if JAR exists
    if [ ! -f "$jar_path" ]; then
        echo -e "${RED}ERROR: JAR file not found: ${jar_path}${NC}"
        echo "Please run ./build-all-services.sh first"
        return 1
    fi

    # Stop and remove existing container
    podman stop "$service_name" 2>/dev/null || true
    podman rm "$service_name" 2>/dev/null || true

    # Run the container with the JAR file
    podman run -d \
        --name "$service_name" \
        --network social-network \
        --network-alias "${service_name}.social-media.svc.cluster.local" \
        -p "0.0.0.0:${port}:${port}" \
        -v "${jar_path}:/app/application.jar:ro" \
        $env_vars \
        docker.io/library/eclipse-temurin:21-jre \
        java -jar /app/application.jar

    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✓ ${service_name} started on port ${port}${NC}"
    else
        echo -e "${RED}✗ Failed to start ${service_name}${NC}"
    fi
    echo ""
}

# Function to start infrastructure services
start_infrastructure() {
    echo -e "${BLUE}=== Starting Infrastructure Services ===${NC}"
    echo ""

    # PostgreSQL for Auth
    echo -e "${YELLOW}Starting PostgreSQL (Auth)...${NC}"
    podman stop postgres-auth 2>/dev/null || true
    podman rm postgres-auth 2>/dev/null || true
    podman run -d \
        --name postgres-auth \
        --network social-network \
        --network-alias postgres-auth.social-media.svc.cluster.local \
        -p 5432:5432 \
        -e POSTGRES_DB=authdb \
        -e POSTGRES_USER=postgres \
        -e POSTGRES_PASSWORD=postgres \
        docker.io/library/postgres:16-alpine
    echo -e "${GREEN}✓ PostgreSQL Auth started${NC}"
    echo ""

    # PostgreSQL for User
    echo -e "${YELLOW}Starting PostgreSQL (User)...${NC}"
    podman stop postgres-user 2>/dev/null || true
    podman rm postgres-user 2>/dev/null || true
    podman run -d \
        --name postgres-user \
        --network social-network \
        --network-alias postgres-user.social-media.svc.cluster.local \
        -p 5433:5432 \
        -e POSTGRES_DB=userdb \
        -e POSTGRES_USER=postgres \
        -e POSTGRES_PASSWORD=postgres \
        docker.io/library/postgres:16-alpine
    echo -e "${GREEN}✓ PostgreSQL User started${NC}"
    echo ""

    # PostgreSQL for Media
    echo -e "${YELLOW}Starting PostgreSQL (Media)...${NC}"
    podman stop postgres-media 2>/dev/null || true
    podman rm postgres-media 2>/dev/null || true
    podman run -d \
        --name postgres-media \
        --network social-network \
        --network-alias postgres-media.social-media.svc.cluster.local \
        -p 5434:5432 \
        -e POSTGRES_DB=mediadb \
        -e POSTGRES_USER=postgres \
        -e POSTGRES_PASSWORD=postgres \
        docker.io/library/postgres:16-alpine
    echo -e "${GREEN}✓ PostgreSQL Media started${NC}"
    echo ""

    # MongoDB
    echo -e "${YELLOW}Starting MongoDB...${NC}"
    podman stop mongodb 2>/dev/null || true
    podman rm mongodb 2>/dev/null || true
    podman run -d \
        --name mongodb \
        --network social-network \
        --network-alias mongodb.social-media.svc.cluster.local \
        -p 27017:27017 \
        docker.io/library/mongo:7-jammy
    echo -e "${GREEN}✓ MongoDB started${NC}"
    echo ""

    # Redis
    echo -e "${YELLOW}Starting Redis...${NC}"
    podman stop redis 2>/dev/null || true
    podman rm redis 2>/dev/null || true
    podman run -d \
        --name redis \
        --network social-network \
        --network-alias redis.social-media.svc.cluster.local \
        -p 6379:6379 \
        docker.io/library/redis:7-alpine
    echo -e "${GREEN}✓ Redis started${NC}"
    echo ""

    # RabbitMQ
    echo -e "${YELLOW}Starting RabbitMQ...${NC}"
    podman stop rabbitmq 2>/dev/null || true
    podman rm rabbitmq 2>/dev/null || true
    podman run -d \
        --name rabbitmq \
        --network social-network \
        --network-alias rabbitmq.social-media.svc.cluster.local \
        -p 5672:5672 \
        -p 15672:15672 \
        docker.io/library/rabbitmq:3-management-alpine
    echo -e "${GREEN}✓ RabbitMQ started${NC}"
    echo ""

    # MinIO
    echo -e "${YELLOW}Starting MinIO...${NC}"
    podman stop minio 2>/dev/null || true
    podman rm minio 2>/dev/null || true
    podman run -d \
        --name minio \
        --network social-network \
        --network-alias minio.social-media.svc.cluster.local \
        -p 9000:9000 \
        -p 9001:9001 \
        -e MINIO_ROOT_USER=minioadmin \
        -e MINIO_ROOT_PASSWORD=minioadmin \
        docker.io/minio/minio:latest \
        server /data --console-address ":9001"
    echo -e "${GREEN}✓ MinIO started${NC}"
    echo ""

    echo -e "${GREEN}Waiting 10 seconds for infrastructure to initialize...${NC}"
    sleep 10
}

# Function to start application services
start_application_services() {
    echo -e "${BLUE}=== Starting Application Services ===${NC}"
    echo ""

    # Common environment variables
    JWT_SECRET="a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    AUTH_WEBHOOK_SECRET="production-auth-webhook-secret-2025"
    USER_SYNC_WEBHOOK_SECRET="production-user-sync-webhook-secret-2025"

    # API Gateway
    run_service "api-gateway" \
        "${BASE_DIR}/api-gateway/target/api-gateway-0.0.1-SNAPSHOT.jar" \
        "8080" \
        "-e SPRING_PROFILES_ACTIVE=container \
         -e JWT_SECRET=${JWT_SECRET} \
         -e REDIS_HOST=redis.social-media.svc.cluster.local \
         -e REDIS_PORT=6379"

    # User Service
    run_service "user-service" \
        "${BASE_DIR}/user-service/target/user-service-0.0.1-SNAPSHOT.jar" \
        "8081" \
        "-e SPRING_PROFILES_ACTIVE=container \
         -e SPRING_DATASOURCE_URL=jdbc:postgresql://postgres-user.social-media.svc.cluster.local:5432/userdb \
         -e SPRING_DATASOURCE_USERNAME=postgres \
         -e SPRING_DATASOURCE_PASSWORD=postgres \
         -e AUTH_JWT_SECRET=${JWT_SECRET} \
         -e AUTH_WEBHOOK_SECRET=${AUTH_WEBHOOK_SECRET} \
         -e USER_SYNC_WEBHOOK_SECRET=${USER_SYNC_WEBHOOK_SECRET}"

    sleep 5

    # Auth Service
    run_service "auth-service" \
        "${BASE_DIR}/auth-service/target/auth-service-0.0.1-SNAPSHOT.jar" \
        "8084" \
        "-e SPRING_PROFILES_ACTIVE=container \
         -e SPRING_DATASOURCE_URL=jdbc:postgresql://postgres-auth.social-media.svc.cluster.local:5432/authdb \
         -e SPRING_DATASOURCE_USERNAME=postgres \
         -e SPRING_DATASOURCE_PASSWORD=postgres \
         -e AUTH_JWT_SECRET=${JWT_SECRET} \
         -e SERVICES_USER_SERVICE_URL=http://user-service.social-media.svc.cluster.local:8081 \
         -e AUTH_WEBHOOK_SECRET=${AUTH_WEBHOOK_SECRET}"

    sleep 5

    # Media Service
    run_service "media-service" \
        "${BASE_DIR}/media-service/target/media-service-0.0.1-SNAPSHOT.jar" \
        "8082" \
        "-e SPRING_PROFILES_ACTIVE=container \
         -e SPRING_DATASOURCE_URL=jdbc:postgresql://postgres-media.social-media.svc.cluster.local:5432/mediadb \
         -e SPRING_DATASOURCE_USERNAME=postgres \
         -e SPRING_DATASOURCE_PASSWORD=postgres \
         -e AUTH_JWT_SECRET=${JWT_SECRET} \
         -e MEDIA_S3_ENDPOINT=http://minio.social-media.svc.cluster.local:9000 \
         -e MEDIA_S3_ACCESS_KEY=minioadmin \
         -e MEDIA_S3_SECRET_KEY=minioadmin"

    # Feed Service
    run_service "feed-service" \
        "${BASE_DIR}/feed-service/target/feed-service-0.0.1-SNAPSHOT.jar" \
        "8083" \
        "-e SPRING_PROFILES_ACTIVE=container \
         -e AUTH_JWT_SECRET=${JWT_SECRET} \
         -e FEED_USER_BASE_URL=http://user-service.social-media.svc.cluster.local:8081 \
         -e FEED_MEDIA_BASE_URL=http://media-service.social-media.svc.cluster.local:8082"

    # Comment Service
    run_service "comment-service" \
        "${BASE_DIR}/comment-service/target/comment-service-0.0.1-SNAPSHOT.jar" \
        "8085" \
        "-e SPRING_PROFILES_ACTIVE=container \
         -e SERVER_PORT=8085 \
         -e AUTH_JWT_SECRET=${JWT_SECRET} \
         -e USER_SERVICE_URL=http://user-service.social-media.svc.cluster.local:8081 \
         -e MEDIA_SERVICE_URL=http://media-service.social-media.svc.cluster.local:8082"

    # Social Graph Service
    run_service "social-graph-service" \
        "${BASE_DIR}/social-graph-service/target/social-graph-service-0.0.1-SNAPSHOT.jar" \
        "8086" \
        "-e SPRING_PROFILES_ACTIVE=container \
         -e SPRING_REDIS_HOST=redis.social-media.svc.cluster.local \
         -e SPRING_REDIS_PORT=6379 \
         -e AUTH_JWT_SECRET=${JWT_SECRET} \
         -e USER_SERVICE_URL=http://user-service.social-media.svc.cluster.local:8081"

    # Messaging Service
    run_service "messaging-service" \
        "${BASE_DIR}/messaging-service/target/messaging-service-0.0.1-SNAPSHOT.jar" \
        "8087" \
        "-e SPRING_PROFILES_ACTIVE=container \
         -e SPRING_DATA_MONGODB_URI=mongodb://mongodb.social-media.svc.cluster.local:27017/messaging \
         -e SPRING_REDIS_HOST=redis.social-media.svc.cluster.local \
         -e SPRING_REDIS_PORT=6379 \
         -e AUTH_JWT_SECRET=${JWT_SECRET} \
         -e USER_SERVICE_URL=http://user-service.social-media.svc.cluster.local:8081"
}

# Function to show status
show_status() {
    echo ""
    echo -e "${BLUE}=== Container Status ===${NC}"
    podman ps --filter network=social-network --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"
}

# Function to stop all
stop_all() {
    echo -e "${YELLOW}Stopping all services...${NC}"
    podman stop $(podman ps -q --filter network=social-network) 2>/dev/null || true
    podman rm $(podman ps -aq --filter network=social-network) 2>/dev/null || true
    echo -e "${GREEN}✓ All services stopped${NC}"
}

# Main script
case "${1:-start}" in
    start)
        start_infrastructure
        start_application_services
        show_status
        echo ""
        echo -e "${GREEN}╔════════════════════════════════════════════════════════════════╗${NC}"
        echo -e "${GREEN}║  All services started successfully!                            ║${NC}"
        echo -e "${GREEN}╚════════════════════════════════════════════════════════════════╝${NC}"
        echo ""
        echo "Service URLs:"
        echo "  - API Gateway:         http://localhost:8080"
        echo "  - Auth Service:        http://localhost:8084"
        echo "  - User Service:        http://localhost:8081"
        echo "  - Media Service:       http://localhost:8082"
        echo "  - Feed Service:        http://localhost:8083"
        echo "  - Comment Service:     http://localhost:8085"
        echo "  - Social Graph:        http://localhost:8086"
        echo "  - Messaging Service:   http://localhost:8087"
        echo ""
        echo "View logs: podman logs -f <service-name>"
        echo "Stop all: ./run-jars-in-podman.sh stop"
        ;;
    stop)
        stop_all
        ;;
    status)
        show_status
        ;;
    *)
        echo "Usage: $0 {start|stop|status}"
        exit 1
        ;;
esac

