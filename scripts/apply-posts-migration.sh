#!/bin/bash

# ============================================
# Media Service - Posts Feature Migration
# Version: 3.0
# Date: December 4, 2025
# ============================================

set -e

GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo "=========================================="
echo "Media Service - Posts Feature Migration"
echo "=========================================="
echo ""

# Configuration
DB_CONTAINER="postgres-media"
DB_NAME="mediadb"
DB_USER="postgres"
MIGRATION_FILE="media-service/database-migration-posts.sql"

# Check if container is running
echo "1. Checking database container..."
if ! docker ps | grep -q "$DB_CONTAINER"; then
    echo -e "${RED}✗ Error: Container $DB_CONTAINER is not running${NC}"
    exit 1
fi
echo -e "${GREEN}✓ Container is running${NC}"
echo ""

# Check migration file
echo "2. Checking migration file..."
if [ ! -f "$MIGRATION_FILE" ]; then
    echo -e "${RED}✗ Error: Migration file not found${NC}"
    exit 1
fi
echo -e "${GREEN}✓ Migration file found${NC}"
echo ""

# Show what will be added
echo "3. Migration will add:"
echo "   - Posts table with full post support"
echo "   - Post images, hashtags, tags, categories tables"
echo "   - 15+ performance indexes"
echo "   - Database triggers and constraints"
echo "   - Public posts view"
echo ""

# Confirm
read -p "Proceed with migration? (y/n) " -n 1 -r
echo ""
if [[ ! $REPLY =~ ^[Yy]$ ]]; then
    echo -e "${YELLOW}Migration cancelled${NC}"
    exit 0
fi

# Copy and execute
echo "4. Executing migration..."
docker cp "$MIGRATION_FILE" "$DB_CONTAINER:/tmp/migration-posts.sql"
docker exec -i "$DB_CONTAINER" psql -U "$DB_USER" -d "$DB_NAME" -f /tmp/migration-posts.sql

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✓ Migration completed successfully${NC}"
else
    echo -e "${RED}✗ Migration failed${NC}"
    exit 1
fi
echo ""

# Verify
echo "5. Verifying migration..."
TABLES=$(docker exec "$DB_CONTAINER" psql -U "$DB_USER" -d "$DB_NAME" -t -c \
    "SELECT COUNT(*) FROM information_schema.tables WHERE table_name IN ('posts', 'post_images', 'post_hashtags', 'post_tags', 'post_categories');")
echo -e "   Tables created: ${GREEN}$TABLES${NC} (expected: 5)"

INDEXES=$(docker exec "$DB_CONTAINER" psql -U "$DB_USER" -d "$DB_NAME" -t -c \
    "SELECT COUNT(*) FROM pg_indexes WHERE tablename = 'posts';")
echo -e "   Indexes on posts: ${GREEN}$INDEXES${NC}"
echo ""

# Cleanup
docker exec "$DB_CONTAINER" rm /tmp/migration-posts.sql
echo -e "${GREEN}✓ Cleanup complete${NC}"
echo ""

echo "=========================================="
echo -e "${GREEN}✓ Posts Feature Ready!${NC}"
echo "=========================================="
echo ""
echo "You can now:"
echo "  - Create text posts: POST /media/posts/text"
echo "  - Create image posts: POST /media/posts"
echo "  - Get posts feed: GET /media/posts/feed"
echo "  - Get user posts: GET /media/posts/creator/{id}"
echo ""
echo "Documentation: media-service/POSTS_FEATURE_GUIDE.md"
echo ""

