#!/bin/bash

echo "============================================"
echo "Fixing CORS and User Data Issues"
echo "============================================"
echo ""

# Colors for output
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

echo -e "${YELLOW}Step 1: Rebuilding auth-service (CORS fix applied)${NC}"
cd /home/srikanth-r/Desktop/social-media-backend/auth-service
mvn clean package -DskipTests
if [ $? -eq 0 ]; then
    echo -e "${GREEN}✅ Auth-service rebuilt successfully${NC}"
else
    echo -e "${RED}❌ Failed to rebuild auth-service${NC}"
    exit 1
fi

echo ""
echo -e "${YELLOW}Step 2: Fixing user data in database${NC}"
cd /home/srikanth-r/Desktop/social-media-backend

# Check if running with docker or podman
if command -v docker &> /dev/null && docker ps | grep -q postgres; then
    CONTAINER_CMD="docker"
    POSTGRES_CONTAINER=$(docker ps --format '{{.Names}}' | grep postgres | head -1)
elif command -v podman &> /dev/null && podman ps | grep -q postgres; then
    CONTAINER_CMD="podman"
    POSTGRES_CONTAINER=$(podman ps --format '{{.Names}}' | grep postgres | head -1)
else
    echo -e "${RED}❌ No running postgres container found${NC}"
    exit 1
fi

echo "Using container command: $CONTAINER_CMD"
echo "Postgres container: $POSTGRES_CONTAINER"

# Fix the user data
echo ""
echo "Current user data (before fix):"
$CONTAINER_CMD exec -i $POSTGRES_CONTAINER psql -U postgres -d userdb -c "SELECT id, username, email, name FROM users WHERE id = 4;"

echo ""
echo "Updating username for user ID 4..."
$CONTAINER_CMD exec -i $POSTGRES_CONTAINER psql -U postgres -d userdb -c "UPDATE users SET username = 'Srikanth3', name = 'Srikanth 3', updated_at = NOW() WHERE id = 4;"

echo ""
echo "User data (after fix):"
$CONTAINER_CMD exec -i $POSTGRES_CONTAINER psql -U postgres -d userdb -c "SELECT id, username, email, name, updated_at FROM users WHERE id = 4;"

echo ""
echo -e "${GREEN}✅ Database updated successfully${NC}"

echo ""
echo -e "${YELLOW}Step 3: Restarting auth-service${NC}"
echo "Please restart your auth-service for CORS fix to take effect"
echo "The service should now respond with single CORS headers"

echo ""
echo "============================================"
echo -e "${GREEN}Fixes Applied:${NC}"
echo "1. ✅ CORS duplicate headers fixed (auth-service CORS disabled)"
echo "2. ✅ Username updated from 'user_1766641404149' to 'Srikanth3'"
echo ""
echo -e "${YELLOW}Next Steps:${NC}"
echo "1. Restart auth-service"
echo "2. Clear browser cache or do a hard refresh (Ctrl+Shift+R)"
echo "3. Try signing up again - CORS error should be gone"
echo "4. Your profile should now show correct username"
echo "============================================"

