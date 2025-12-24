#!/bin/bash

# Media Service Startup Script with MinIO Connection
# This script starts the media service with proper MinIO configuration

set -e

# Color codes
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  Media Service Startup (Local)${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

# Get the directory where the script is located
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
cd "$SCRIPT_DIR"

# Check if MinIO is running
echo -e "${BLUE}Checking MinIO status...${NC}"
if curl -s http://localhost:9000/minio/health/live > /dev/null 2>&1; then
    echo -e "${GREEN}✓ MinIO is running${NC}"
else
    echo -e "${YELLOW}⚠ MinIO is not running${NC}"
    echo -e "${BLUE}Starting MinIO...${NC}"

    if command -v docker-compose &> /dev/null; then
        docker-compose up -d minio
    elif command -v podman-compose &> /dev/null; then
        podman-compose up -d minio
    else
        echo -e "${RED}❌ Cannot start MinIO. Please run: ./setup-minio-local.sh${NC}"
        exit 1
    fi

    echo -e "${BLUE}Waiting for MinIO to be ready...${NC}"
    sleep 5
fi

# Check if PostgreSQL is running
echo -e "${BLUE}Checking PostgreSQL status...${NC}"
if pg_isready -h localhost -p 5432 > /dev/null 2>&1; then
    echo -e "${GREEN}✓ PostgreSQL is running${NC}"
else
    echo -e "${YELLOW}⚠ PostgreSQL is not running on port 5432${NC}"
    echo -e "${BLUE}Starting PostgreSQL...${NC}"

    if command -v docker-compose &> /dev/null; then
        docker-compose up -d postgres-media
    elif command -v podman-compose &> /dev/null; then
        podman-compose up -d postgres-media
    else
        echo -e "${RED}❌ Cannot start PostgreSQL${NC}"
        exit 1
    fi

    echo -e "${BLUE}Waiting for PostgreSQL to be ready...${NC}"
    sleep 5
fi

# Check if Redis is running
echo -e "${BLUE}Checking Redis status...${NC}"
if redis-cli -h localhost -p 6379 ping > /dev/null 2>&1; then
    echo -e "${GREEN}✓ Redis is running${NC}"
else
    echo -e "${YELLOW}⚠ Redis is not running${NC}"
    echo -e "${BLUE}Starting Redis...${NC}"

    if command -v docker-compose &> /dev/null; then
        docker-compose up -d redis
    elif command -v podman-compose &> /dev/null; then
        podman-compose up -d redis
    fi
fi

# Export environment variables for MinIO
echo ""
echo -e "${BLUE}Setting environment variables...${NC}"
export MEDIA_S3_SIMULATE=false
export MEDIA_S3_ENDPOINT=http://localhost:9000
export MEDIA_S3_ACCESS_KEY=minioadmin
export MEDIA_S3_SECRET_KEY=minioadmin
export MEDIA_S3_BUCKET_NAME=reels
export MEDIA_S3_POSTS_BUCKET_NAME=posts
export MEDIA_S3_REGION=us-east-1

# Database configuration
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/mediadb
export SPRING_DATASOURCE_USERNAME=postgres
export SPRING_DATASOURCE_PASSWORD=postgres

# Redis configuration
export REDIS_HOST=localhost
export REDIS_PORT=6379

# RabbitMQ configuration (if needed)
export RABBITMQ_HOST=${RABBITMQ_HOST:-localhost}
export RABBITMQ_PORT=${RABBITMQ_PORT:-5672}
export RABBITMQ_USERNAME=${RABBITMQ_USERNAME:-guest}
export RABBITMQ_PASSWORD=${RABBITMQ_PASSWORD:-guest}

# JWT Configuration
export AUTH_JWT_SECRET=${AUTH_JWT_SECRET:-MySecureJwtKey2025-ChangeMeInProduction-64CharSecret12345}

# User Service URL
export USER_SERVICE_URL=${USER_SERVICE_URL:-http://localhost:8081}

echo -e "${GREEN}✓ Environment variables set${NC}"

# Display configuration
echo ""
echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  Configuration${NC}"
echo -e "${BLUE}========================================${NC}"
echo -e "${GREEN}Service Port:     8082${NC}"
echo -e "${GREEN}MinIO Endpoint:   $MEDIA_S3_ENDPOINT${NC}"
echo -e "${GREEN}MinIO Access Key: $MEDIA_S3_ACCESS_KEY${NC}"
echo -e "${GREEN}Buckets:          $MEDIA_S3_BUCKET_NAME, $MEDIA_S3_POSTS_BUCKET_NAME${NC}"
echo -e "${GREEN}Database:         $SPRING_DATASOURCE_URL${NC}"
echo -e "${GREEN}Redis:            $REDIS_HOST:$REDIS_PORT${NC}"
echo ""

# Navigate to media service directory
if [ ! -d "media-service" ]; then
    echo -e "${RED}❌ media-service directory not found${NC}"
    exit 1
fi

cd media-service

# Check if pom.xml exists
if [ ! -f "pom.xml" ]; then
    echo -e "${RED}❌ pom.xml not found in media-service directory${NC}"
    exit 1
fi

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  Starting Media Service${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""
echo -e "${GREEN}Service will be available at:${NC}"
echo -e "${GREEN}  http://localhost:8082${NC}"
echo -e "${GREEN}  http://localhost:8082/actuator/health${NC}"
echo -e "${GREEN}  http://localhost:8082/swagger-ui.html${NC}"
echo ""
echo -e "${GREEN}MinIO Console:${NC}"
echo -e "${GREEN}  http://localhost:9001 (minioadmin / minioadmin)${NC}"
echo ""
echo -e "${YELLOW}Press Ctrl+C to stop the service${NC}"
echo ""

# Start the service
mvn spring-boot:run

