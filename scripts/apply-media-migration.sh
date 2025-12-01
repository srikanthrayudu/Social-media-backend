#!/bin/bash

# ============================================
# Media Service Database Migration Script
# Version: 2.0
# Date: December 3, 2025
# ============================================

set -e  # Exit on error

echo "=========================================="
echo "Media Service Database Migration"
echo "=========================================="
echo ""

# Configuration
DB_CONTAINER="postgres-media"
DB_NAME="mediadb"
DB_USER="postgres"
MIGRATION_FILE="media-service/database-migration-v2.sql"

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Check if container is running
echo "1. Checking if database container is running..."
if ! docker ps | grep -q "$DB_CONTAINER"; then
    echo -e "${RED}✗ Error: Container $DB_CONTAINER is not running${NC}"
    echo "  Please start the services with: docker-compose up -d"
    exit 1
fi
echo -e "${GREEN}✓ Container is running${NC}"
echo ""

# Check if migration file exists
echo "2. Checking migration file..."
if [ ! -f "$MIGRATION_FILE" ]; then
    echo -e "${RED}✗ Error: Migration file not found: $MIGRATION_FILE${NC}"
    exit 1
fi
echo -e "${GREEN}✓ Migration file found${NC}"
echo ""

# Backup existing database (optional)
echo "3. Creating backup (optional)..."
read -p "Do you want to create a backup first? (y/n) " -n 1 -r
echo ""
if [[ $REPLY =~ ^[Yy]$ ]]; then
    BACKUP_FILE="mediadb_backup_$(date +%Y%m%d_%H%M%S).sql"
    echo "   Creating backup: $BACKUP_FILE"
    docker exec $DB_CONTAINER pg_dump -U $DB_USER $DB_NAME > "$BACKUP_FILE"
    echo -e "${GREEN}✓ Backup created: $BACKUP_FILE${NC}"
else
    echo "   Skipping backup"
fi
echo ""

# Show what will be changed
echo "4. Migration will add:"
echo "   - 16 new columns to 'reels' table"
echo "   - 11 performance indexes"
echo "   - 10 new tables (comments, reactions, playlists, etc.)"
echo "   - Database triggers and functions"
echo ""

# Confirm migration
read -p "Do you want to proceed with the migration? (y/n) " -n 1 -r
echo ""
if [[ ! $REPLY =~ ^[Yy]$ ]]; then
    echo -e "${YELLOW}Migration cancelled${NC}"
    exit 0
fi
echo ""

# Copy migration file to container
echo "5. Copying migration file to container..."
docker cp "$MIGRATION_FILE" "$DB_CONTAINER:/tmp/migration-v2.sql"
echo -e "${GREEN}✓ File copied${NC}"
echo ""

# Execute migration
echo "6. Executing migration..."
docker exec -i $DB_CONTAINER psql -U $DB_USER -d $DB_NAME -f /tmp/migration-v2.sql
if [ $? -eq 0 ]; then
    echo -e "${GREEN}✓ Migration completed successfully${NC}"
else
    echo -e "${RED}✗ Migration failed${NC}"
    exit 1
fi
echo ""

# Verify migration
echo "7. Verifying migration..."

echo "   Checking tables..."
TABLES=$(docker exec $DB_CONTAINER psql -U $DB_USER -d $DB_NAME -t -c "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'public';")
echo -e "   Total tables: ${GREEN}$TABLES${NC}"

echo "   Checking indexes on 'reels' table..."
INDEXES=$(docker exec $DB_CONTAINER psql -U $DB_USER -d $DB_NAME -t -c "SELECT COUNT(*) FROM pg_indexes WHERE tablename = 'reels';")
echo -e "   Total indexes: ${GREEN}$INDEXES${NC}"

echo "   Checking new tables..."
NEW_TABLES=$(docker exec $DB_CONTAINER psql -U $DB_USER -d $DB_NAME -t -c "SELECT table_name FROM information_schema.tables WHERE table_schema = 'public' AND table_name IN ('reel_comments', 'reel_reactions', 'reel_views', 'playlists', 'content_reports') ORDER BY table_name;")
if [ -n "$NEW_TABLES" ]; then
    echo -e "${GREEN}✓ New tables created:${NC}"
    echo "$NEW_TABLES" | while read -r table; do
        if [ -n "$table" ]; then
            echo "     - $table"
        fi
    done
else
    echo -e "${YELLOW}⚠ Warning: Could not verify new tables${NC}"
fi

echo ""

# Cleanup
echo "8. Cleaning up..."
docker exec $DB_CONTAINER rm /tmp/migration-v2.sql
echo -e "${GREEN}✓ Temporary files removed${NC}"
echo ""

# Summary
echo "=========================================="
echo -e "${GREEN}✓ Migration completed successfully!${NC}"
echo "=========================================="
echo ""
echo "Next steps:"
echo "1. Review MEDIA_SERVICE_ANALYSIS_AND_IMPROVEMENTS.md"
echo "2. Update Java entities to use new columns (Phase 2)"
echo "3. Implement new features (comments, reactions, etc.)"
echo "4. Test upload functionality with new schema"
echo ""
echo "Documentation:"
echo "- Full Analysis: media-service/MEDIA_SERVICE_ANALYSIS_AND_IMPROVEMENTS.md"
echo "- Quick Reference: media-service/QUICK_REFERENCE.md"
echo "- Migration SQL: media-service/database-migration-v2.sql"
echo ""

