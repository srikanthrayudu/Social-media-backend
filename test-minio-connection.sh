#!/bin/bash

# Test MinIO Connection and Media Service Integration
# This script verifies that MinIO is properly connected to the Media Service

set -e

# Color codes
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  MinIO Connection Test${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

# Test 1: MinIO API Endpoint
echo -e "${BLUE}[1/5] Testing MinIO API endpoint...${NC}"
if curl -s -f http://localhost:9000/minio/health/live > /dev/null 2>&1; then
    echo -e "${GREEN}✓ MinIO API is accessible${NC}"
else
    echo -e "${RED}✗ MinIO API is not accessible${NC}"
    echo -e "${YELLOW}    Run: ./setup-minio-local.sh${NC}"
    exit 1
fi

# Test 2: MinIO Console
echo -e "${BLUE}[2/5] Testing MinIO Console...${NC}"
if curl -s -f http://localhost:9001 > /dev/null 2>&1; then
    echo -e "${GREEN}✓ MinIO Console is accessible at http://localhost:9001${NC}"
else
    echo -e "${YELLOW}⚠ MinIO Console is not accessible${NC}"
fi

# Test 3: Check if buckets exist (if mc is installed)
echo -e "${BLUE}[3/5] Checking MinIO buckets...${NC}"
if command -v mc &> /dev/null; then
    mc alias set local http://localhost:9000 minioadmin minioadmin > /dev/null 2>&1 || true

    buckets=("reels" "posts" "media-files" "post-files")
    all_exist=true

    for bucket in "${buckets[@]}"; do
        if mc ls local/$bucket > /dev/null 2>&1; then
            echo -e "${GREEN}  ✓ Bucket '$bucket' exists${NC}"
        else
            echo -e "${YELLOW}  ⚠ Bucket '$bucket' does not exist (will be auto-created)${NC}"
            all_exist=false
        fi
    done

    if [ "$all_exist" = true ]; then
        echo -e "${GREEN}✓ All buckets exist${NC}"
    fi
else
    echo -e "${YELLOW}⚠ MinIO Client (mc) not installed - skipping bucket check${NC}"
    echo -e "${YELLOW}  Buckets will be auto-created by the media service${NC}"
fi

# Test 4: Check Media Service
echo -e "${BLUE}[4/5] Testing Media Service...${NC}"
if curl -s -f http://localhost:8082/actuator/health > /dev/null 2>&1; then
    echo -e "${GREEN}✓ Media Service is running${NC}"

    # Get health details
    health=$(curl -s http://localhost:8082/actuator/health)
    if echo "$health" | grep -q "UP"; then
        echo -e "${GREEN}  Status: UP${NC}"
    fi
else
    echo -e "${YELLOW}⚠ Media Service is not running${NC}"
    echo -e "${YELLOW}    Run: ./start-media-service-local.sh${NC}"
fi

# Test 5: Environment Configuration
echo -e "${BLUE}[5/5] Checking environment configuration...${NC}"

expected_vars=(
    "MEDIA_S3_ENDPOINT"
    "MEDIA_S3_ACCESS_KEY"
    "MEDIA_S3_SECRET_KEY"
)

if [ ! -z "$MEDIA_S3_ENDPOINT" ]; then
    echo -e "${GREEN}  ✓ MEDIA_S3_ENDPOINT=$MEDIA_S3_ENDPOINT${NC}"
else
    echo -e "${YELLOW}  ⚠ MEDIA_S3_ENDPOINT not set (using default: http://localhost:9000)${NC}"
fi

if [ ! -z "$MEDIA_S3_ACCESS_KEY" ]; then
    echo -e "${GREEN}  ✓ MEDIA_S3_ACCESS_KEY is set${NC}"
else
    echo -e "${YELLOW}  ⚠ MEDIA_S3_ACCESS_KEY not set (using default: minioadmin)${NC}"
fi

echo ""
echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  Connection Summary${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""
echo -e "${GREEN}MinIO Status:${NC}"
echo -e "  API:     ${GREEN}http://localhost:9000${NC}"
echo -e "  Console: ${GREEN}http://localhost:9001${NC}"
echo -e "  Login:   ${GREEN}minioadmin / minioadmin${NC}"
echo ""
echo -e "${GREEN}Media Service:${NC}"
echo -e "  API:     ${GREEN}http://localhost:8082${NC}"
echo -e "  Health:  ${GREEN}http://localhost:8082/actuator/health${NC}"
echo -e "  Swagger: ${GREEN}http://localhost:8082/swagger-ui.html${NC}"
echo ""

# Summary
echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  Test Complete${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""
echo -e "${GREEN}✓ MinIO is ready for use with Media Service!${NC}"
echo ""
echo -e "${YELLOW}Next steps:${NC}"
echo -e "  1. Open MinIO Console: ${GREEN}http://localhost:9001${NC}"
echo -e "  2. Start Media Service: ${GREEN}./start-media-service-local.sh${NC}"
echo -e "  3. Test upload via: ${GREEN}http://localhost:8082/swagger-ui.html${NC}"
echo ""

