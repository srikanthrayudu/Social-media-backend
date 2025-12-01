#!/bin/bash

echo "🧪 Testing Media Service Upload"
echo "================================"

# Test upload
cd /home/srikanth-r/Desktop/social-media-backend/content-generator-testing
echo "Starting upload test..."
timeout 90 mvn -q spring-boot:run -Dspring-boot.run.arguments="--contentgen.enabled=true --contentgen.count=1" > /tmp/upload-test.log 2>&1 &
TEST_PID=$!

# Wait for test to complete
sleep 40

# Show test results
echo ""
echo "=== Upload Test Output ==="
cat /tmp/upload-test.log | grep -E "Authentication|Uploaded|ERROR|WARN|failed|500|403|reel id" | tail -20

# Show media-service logs
echo ""
echo "=== Media-Service Logs (last 60 lines) ==="
podman logs media-service --tail 60 2>&1 | tail -40

# Cleanup
kill $TEST_PID 2>/dev/null || true
rm -f /tmp/upload-test.log

echo ""
echo "Test complete!"

