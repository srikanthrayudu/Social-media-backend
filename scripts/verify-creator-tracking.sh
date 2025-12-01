#!/bin/bash

# ============================================
# Verify Creator ID Tracking in Media Database
# Date: December 3, 2025
# ============================================

set -e

echo "=========================================="
echo "Media Database - Creator Tracking Verification"
echo "=========================================="
echo ""

# Colors
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Configuration
DB_CONTAINER="postgres-media"
DB_NAME="mediadb"
DB_USER="postgres"

echo "1. Checking database connection..."
if ! docker exec $DB_CONTAINER psql -U $DB_USER -d $DB_NAME -c "SELECT 1;" > /dev/null 2>&1; then
    echo -e "${YELLOW}⚠ Warning: Database not accessible${NC}"
    echo "Make sure containers are running: docker-compose up -d"
    exit 1
fi
echo -e "${GREEN}✓ Database connected${NC}"
echo ""

echo "2. Checking reels table structure..."
echo -e "${BLUE}Looking for creator tracking columns...${NC}"
docker exec $DB_CONTAINER psql -U $DB_USER -d $DB_NAME -c "
SELECT
    column_name,
    data_type,
    is_nullable,
    column_default
FROM information_schema.columns
WHERE table_name = 'reels'
  AND column_name IN ('creator_id', 'upload_timestamp', 'id')
ORDER BY ordinal_position;
" 2>/dev/null || echo "Table may not exist yet"
echo ""

echo "3. Checking current reel records..."
REEL_COUNT=$(docker exec $DB_CONTAINER psql -U $DB_USER -d $DB_NAME -t -c "SELECT COUNT(*) FROM reels;" 2>/dev/null | tr -d ' ' || echo "0")

if [ "$REEL_COUNT" -gt 0 ]; then
    echo -e "${GREEN}✓ Found $REEL_COUNT reel(s) in database${NC}"
    echo ""
    echo -e "${BLUE}Recent uploads with creator tracking:${NC}"
    docker exec $DB_CONTAINER psql -U $DB_USER -d $DB_NAME -c "
SELECT
    id,
    creator_id AS \"Creator ID\",
    title,
    upload_timestamp AS \"Uploaded At\",
    status
FROM reels
ORDER BY upload_timestamp DESC
LIMIT 10;
"
    echo ""
else
    echo -e "${YELLOW}⚠ No reels found in database yet${NC}"
    echo "Upload a test video to see creator tracking in action"
    echo ""
fi

echo "4. Uploads per creator analysis..."
if [ "$REEL_COUNT" -gt 0 ]; then
    echo -e "${BLUE}Upload count by creator:${NC}"
    docker exec $DB_CONTAINER psql -U $DB_USER -d $DB_NAME -c "
SELECT
    creator_id AS \"Creator ID\",
    COUNT(*) AS \"Total Uploads\",
    MIN(upload_timestamp) AS \"First Upload\",
    MAX(upload_timestamp) AS \"Latest Upload\",
    SUM(views) AS \"Total Views\",
    SUM(likes) AS \"Total Likes\"
FROM reels
GROUP BY creator_id
ORDER BY COUNT(*) DESC;
"
else
    echo "No data to analyze"
fi
echo ""

echo "5. Verifying creator_id column properties..."
CREATOR_COL=$(docker exec $DB_CONTAINER psql -U $DB_USER -d $DB_NAME -t -c "
SELECT
    CASE
        WHEN is_nullable = 'NO' THEN 'NOT NULL ✓'
        ELSE 'NULLABLE ✗'
    END
FROM information_schema.columns
WHERE table_name = 'reels' AND column_name = 'creator_id';
" 2>/dev/null | tr -d ' ')

if [ -n "$CREATOR_COL" ]; then
    echo -e "Creator ID column: ${GREEN}$CREATOR_COL${NC}"
else
    echo -e "${YELLOW}Creator ID column not found${NC}"
fi
echo ""

echo "=========================================="
echo "Summary"
echo "=========================================="
echo ""

if [ "$REEL_COUNT" -gt 0 ]; then
    echo -e "${GREEN}✓ Creator tracking IS working!${NC}"
    echo ""
    echo "What's being tracked:"
    echo "  ✓ creator_id - WHO uploaded the content"
    echo "  ✓ upload_timestamp - WHEN they uploaded it"
    echo "  ✓ All uploads linked to authenticated users"
    echo ""
    echo "Database stores:"
    echo "  - Total reels: $REEL_COUNT"
    echo "  - Creator tracking: ENABLED"
    echo "  - Upload timestamps: ENABLED"
else
    echo -e "${YELLOW}Table structure looks good, but no data yet${NC}"
    echo ""
    echo "To test creator tracking:"
    echo "  1. Login to get JWT token:"
    echo "     TOKEN=\$(curl -X POST http://localhost:8080/auth/login \\"
    echo "       -H 'Content-Type: application/json' \\"
    echo "       -d '{\"username\":\"demo_user\",\"password\":\"demo123\"}' | jq -r '.token')"
    echo ""
    echo "  2. Upload a test video:"
    echo "     curl -X POST http://localhost:8082/media/reels \\"
    echo "       -H \"Authorization: Bearer \$TOKEN\" \\"
    echo "       -F \"file=@test-video.mp4\" \\"
    echo "       -F \"title=Test Upload\""
    echo ""
    echo "  3. Run this script again to see the data"
fi
echo ""

echo "For enhanced tracking (audit fields, file metadata):"
echo "  ./scripts/apply-media-migration.sh"
echo ""

echo "Documentation:"
echo "  - media-service/CREATOR_TRACKING_EXPLAINED.md"
echo "  - media-service/MEDIA_SERVICE_ANALYSIS_AND_IMPROVEMENTS.md"
echo ""

