#!/bin/bash

# MinIO Local Setup and Connection Script for Media Service
# This script sets up MinIO locally and configures the media service to connect to it

set -e

# Color codes
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  MinIO Local Setup for Media Service${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

# Function to check if MinIO is running
check_minio_running() {
    echo -e "${BLUE}Checking if MinIO is running...${NC}"
    if curl -s http://localhost:9000/minio/health/live > /dev/null 2>&1; then
        echo -e "${GREEN}✓ MinIO is running${NC}"
        return 0
    else
        echo -e "${YELLOW}⚠ MinIO is not running${NC}"
        return 1
    fi
}

# Function to start MinIO with Docker/Podman
start_minio() {
    echo -e "${BLUE}Starting MinIO...${NC}"

    # Check if docker-compose or podman-compose is available
    if command -v docker-compose &> /dev/null; then
        echo -e "${BLUE}Using docker-compose...${NC}"
        docker-compose up -d minio
    elif command -v podman-compose &> /dev/null; then
        echo -e "${BLUE}Using podman-compose...${NC}"
        podman-compose up -d minio
    elif command -v docker &> /dev/null; then
        echo -e "${BLUE}Using docker...${NC}"
        docker compose up -d minio
    elif command -v podman &> /dev/null; then
        echo -e "${BLUE}Using podman...${NC}"
        podman compose up -d minio
    else
        echo -e "${RED}❌ Neither Docker nor Podman found${NC}"
        echo -e "${YELLOW}Please install Docker or Podman to run MinIO${NC}"
        exit 1
    fi

    echo -e "${BLUE}Waiting for MinIO to be ready...${NC}"
    sleep 5

    # Wait for MinIO to be healthy
    max_attempts=30
    attempt=0
    while [ $attempt -lt $max_attempts ]; do
        if curl -s http://localhost:9000/minio/health/live > /dev/null 2>&1; then
            echo -e "${GREEN}✓ MinIO is ready!${NC}"
            return 0
        fi
        attempt=$((attempt + 1))
        echo -n "."
        sleep 1
    done

    echo -e "${RED}❌ MinIO failed to start${NC}"
    return 1
}

# Function to create buckets
create_buckets() {
    echo -e "${BLUE}Creating MinIO buckets...${NC}"

    # Check if mc (MinIO Client) is installed
    if ! command -v mc &> /dev/null; then
        echo -e "${YELLOW}⚠ MinIO Client (mc) not found. Buckets will be created by the media service.${NC}"
        return 0
    fi

    # Configure mc
    mc alias set local http://localhost:9000 minioadmin minioadmin > /dev/null 2>&1 || true

    # Create buckets
    buckets=("reels" "posts" "media-files" "post-files")
    for bucket in "${buckets[@]}"; do
        if mc ls local/$bucket > /dev/null 2>&1; then
            echo -e "${GREEN}✓ Bucket '$bucket' already exists${NC}"
        else
            mc mb local/$bucket > /dev/null 2>&1 || true
            echo -e "${GREEN}✓ Created bucket '$bucket'${NC}"
        fi

        # Set public read policy (for development only)
        mc anonymous set download local/$bucket > /dev/null 2>&1 || true
    done
}

# Function to verify connection
verify_connection() {
    echo -e "${BLUE}Verifying MinIO connection...${NC}"

    # Test endpoint
    if curl -s http://localhost:9000/minio/health/live > /dev/null 2>&1; then
        echo -e "${GREEN}✓ MinIO API endpoint: http://localhost:9000${NC}"
    else
        echo -e "${RED}❌ Cannot connect to MinIO API${NC}"
        return 1
    fi

    # Test console
    if curl -s http://localhost:9001 > /dev/null 2>&1; then
        echo -e "${GREEN}✓ MinIO Console: http://localhost:9001${NC}"
    else
        echo -e "${YELLOW}⚠ MinIO Console not accessible${NC}"
    fi
}

# Function to display connection info
display_info() {
    echo ""
    echo -e "${BLUE}========================================${NC}"
    echo -e "${BLUE}  MinIO Connection Information${NC}"
    echo -e "${BLUE}========================================${NC}"
    echo -e "${GREEN}API Endpoint:     http://localhost:9000${NC}"
    echo -e "${GREEN}Console UI:       http://localhost:9001${NC}"
    echo -e "${GREEN}Access Key:       minioadmin${NC}"
    echo -e "${GREEN}Secret Key:       minioadmin${NC}"
    echo -e "${GREEN}Region:           us-east-1${NC}"
    echo -e "${GREEN}Buckets:          reels, posts, media-files, post-files${NC}"
    echo ""
    echo -e "${BLUE}========================================${NC}"
    echo -e "${BLUE}  Environment Variables for Media Service${NC}"
    echo -e "${BLUE}========================================${NC}"
    echo -e "${YELLOW}export MEDIA_S3_SIMULATE=false${NC}"
    echo -e "${YELLOW}export MEDIA_S3_ENDPOINT=http://localhost:9000${NC}"
    echo -e "${YELLOW}export MEDIA_S3_ACCESS_KEY=minioadmin${NC}"
    echo -e "${YELLOW}export MEDIA_S3_SECRET_KEY=minioadmin${NC}"
    echo -e "${YELLOW}export MEDIA_S3_BUCKET_NAME=reels${NC}"
    echo -e "${YELLOW}export MEDIA_S3_POSTS_BUCKET_NAME=posts${NC}"
    echo -e "${YELLOW}export MEDIA_S3_REGION=us-east-1${NC}"
    echo ""
    echo -e "${BLUE}========================================${NC}"
    echo -e "${BLUE}  Next Steps${NC}"
    echo -e "${BLUE}========================================${NC}"
    echo -e "1. Open MinIO Console: ${GREEN}http://localhost:9001${NC}"
    echo -e "2. Login with: ${GREEN}minioadmin / minioadmin${NC}"
    echo -e "3. Start media service with: ${GREEN}cd media-service && mvn spring-boot:run${NC}"
    echo -e "4. Or use the helper script: ${GREEN}./start-media-service-local.sh${NC}"
    echo ""
}

# Main execution
main() {
    if check_minio_running; then
        echo -e "${GREEN}MinIO is already running!${NC}"
    else
        start_minio || exit 1
    fi

    create_buckets
    verify_connection || exit 1
    display_info

    echo -e "${GREEN}========================================${NC}"
    echo -e "${GREEN}  MinIO Setup Complete! ✓${NC}"
    echo -e "${GREEN}========================================${NC}"
}

main

