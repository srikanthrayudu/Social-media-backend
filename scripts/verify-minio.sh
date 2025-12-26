#!/bin/bash

# MinIO Verification and Setup Script
# Verifies MinIO connection and creates required buckets

set -e

# Color codes
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

echo "╔══════════════════════════════════════════════════════════════╗"
echo "║         MinIO Connection Verification                        ║"
echo "╚══════════════════════════════════════════════════════════════╝"
echo ""

# MinIO Configuration (must match application.properties)
MINIO_ENDPOINT="http://localhost:9000"
MINIO_ACCESS_KEY="minioadmin"
MINIO_SECRET_KEY="minioadmin"
MINIO_CONSOLE="http://localhost:9001"

# Check if MinIO server is running
echo -n "Checking MinIO server... "
if curl -sf "$MINIO_ENDPOINT/minio/health/live" > /dev/null 2>&1; then
    echo -e "${GREEN}✓ Running${NC}"
else
    echo -e "${RED}✗ Not running${NC}"
    echo ""
    echo "MinIO is not running. Please start it with one of these methods:"
    echo "  1. systemctl start minio"
    echo "  2. minio server /path/to/data"
    echo ""
    exit 1
fi

# Check if MinIO client (mc) is installed
if ! command -v mc &> /dev/null; then
    echo -e "${YELLOW}⚠${NC} MinIO client (mc) not installed"
    echo ""
    echo "Installing MinIO client..."
    wget -q https://dl.min.io/client/mc/release/linux-amd64/mc -O /tmp/mc
    chmod +x /tmp/mc
    sudo mv /tmp/mc /usr/local/bin/
    echo -e "${GREEN}✓${NC} MinIO client installed"
fi

# Configure MinIO client alias
echo -n "Configuring MinIO client... "
mc alias set local "$MINIO_ENDPOINT" "$MINIO_ACCESS_KEY" "$MINIO_SECRET_KEY" > /dev/null 2>&1
if [ $? -eq 0 ]; then
    echo -e "${GREEN}✓ Connected${NC}"
else
    echo -e "${RED}✗ Failed${NC}"
    echo ""
    echo "Could not connect to MinIO. Please check:"
    echo "  - MinIO is running on $MINIO_ENDPOINT"
    echo "  - Credentials are correct (Access Key: $MINIO_ACCESS_KEY)"
    exit 1
fi

# Required buckets (must match application.properties)
BUCKETS=("reels" "posts")

echo ""
echo "Creating/verifying buckets..."
for bucket in "${BUCKETS[@]}"; do
    echo -n "  Bucket '$bucket'... "
    if mc ls local/$bucket &>/dev/null; then
        echo -e "${GREEN}✓ Exists${NC}"
    else
        if mc mb local/$bucket &>/dev/null; then
            echo -e "${GREEN}✓ Created${NC}"
        else
            echo -e "${RED}✗ Failed to create${NC}"
        fi
    fi
done

# Set public read policy for posts bucket (so images can be viewed publicly)
echo ""
echo "Setting bucket policies..."
echo -n "  posts (public read)... "
if mc anonymous set download local/posts &>/dev/null; then
    echo -e "${GREEN}✓ Set${NC}"
else
    echo -e "${YELLOW}⚠ Failed${NC}"
fi

# Display bucket list
echo ""
echo "═══════════════════════════════════════════════════════════════"
echo "Current Buckets:"
echo "═══════════════════════════════════════════════════════════════"
mc ls local/ 2>/dev/null | awk '{print "  " $5}'

# Display configuration summary
echo ""
echo "═══════════════════════════════════════════════════════════════"
echo -e "${BLUE}MinIO Configuration Summary${NC}"
echo "═══════════════════════════════════════════════════════════════"
echo ""
echo "Server Endpoint:   $MINIO_ENDPOINT"
echo "Console UI:        $MINIO_CONSOLE"
echo "Access Key:        $MINIO_ACCESS_KEY"
echo "Secret Key:        $MINIO_SECRET_KEY"
echo ""
echo "Buckets:"
for bucket in "${BUCKETS[@]}"; do
    echo "  - $bucket"
done
echo ""
echo "Application Properties Configuration:"
echo "  media.s3.endpoint=$MINIO_ENDPOINT"
echo "  media.s3.access-key=$MINIO_ACCESS_KEY"
echo "  media.s3.secret-key=$MINIO_SECRET_KEY"
echo "  media.s3.bucket-name=reels (for video content)"
echo "  media.s3.posts-bucket-name=posts (for images)"
echo ""
echo "═══════════════════════════════════════════════════════════════"
echo -e "${GREEN}✅ MinIO is ready!${NC}"
echo "═══════════════════════════════════════════════════════════════"
echo ""
echo "Access MinIO Console: $MINIO_CONSOLE"
echo "Login with: $MINIO_ACCESS_KEY / $MINIO_SECRET_KEY"
echo ""

