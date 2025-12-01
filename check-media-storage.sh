#!/bin/bash

echo "=========================================="
echo "📦 Media Storage Analysis"
echo "=========================================="
echo ""

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

echo -e "${BLUE}1. Checking PostgreSQL Media Database${NC}"
echo "-------------------------------------------"
docker exec postgres-media psql -U postgres -d mediadb -c "SELECT COUNT(*) as total_reels FROM reels;" 2>&1

echo ""
echo -e "${BLUE}2. Sample Reel Data${NC}"
echo "-------------------------------------------"
docker exec postgres-media psql -U postgres -d mediadb -c "\
SELECT id, title,
       SUBSTRING(media_url, 1, 60) || '...' as media_path,
       status
FROM reels
ORDER BY id DESC
LIMIT 5;" 2>&1

echo ""
echo -e "${BLUE}3. Checking MinIO Storage${NC}"
echo "-------------------------------------------"
echo "MinIO data directory:"
docker exec minio ls -lh /data/ 2>&1

echo ""
echo "Checking for buckets:"
docker exec minio sh -c "ls -la /data/ | grep -v minio.sys" 2>&1

echo ""
echo "Total files in MinIO:"
docker exec minio find /data -type f 2>&1 | wc -l

echo ""
echo -e "${BLUE}4. Checking Media-Service Storage${NC}"
echo "-------------------------------------------"
echo "Media-service mounts:"
docker inspect media-service --format='{{range .Mounts}}{{.Type}}: {{.Source}} -> {{.Destination}}{{"\n"}}{{end}}' 2>&1

echo ""
echo "Checking /data/media directory in media-service:"
docker exec media-service sh -c "ls -lah /data/media 2>&1 || echo 'Directory does not exist'"

echo ""
echo "Files in media-service /data:"
docker exec media-service sh -c "find /data -type f 2>/dev/null | head -10 || echo 'No files or directory not accessible'"

echo ""
echo -e "${BLUE}5. Storage Configuration${NC}"
echo "-------------------------------------------"
echo "From docker-compose environment:"
docker exec media-service sh -c "env | grep -i 's3\|storage\|minio'" 2>&1

echo ""
echo -e "${BLUE}6. Recent Media Service Logs${NC}"
echo "-------------------------------------------"
docker logs media-service 2>&1 | grep -i "storage\|upload\|s3\|bucket" | tail -20

echo ""
echo "=========================================="
echo "✅ Analysis Complete"
echo "=========================================="

