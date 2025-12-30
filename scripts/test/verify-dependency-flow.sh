#!/bin/bash

# Verify Dependency Flow Fixes

echo "=============================================="
echo "Verifying Dependency Flow Fixes"
echo "=============================================="
echo ""

cd "$(dirname "$0")"

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

check_pass=0
check_fail=0

echo "Checking podman-compose2.yml for correct dependencies..."
echo ""

# Check 1: Auth-service should NOT depend on user-service
echo -n "1. Checking auth-service has no circular dependency... "
if grep -A 15 "container_name: auth-service" podman-compose2.yml | grep -q "user-service:"; then
    echo -e "${RED}FAIL${NC}"
    echo "   ❌ auth-service still depends on user-service (circular dependency)"
    check_fail=$((check_fail + 1))
else
    echo -e "${GREEN}PASS${NC}"
    echo "   ✅ auth-service is independent (no user-service dependency)"
    check_pass=$((check_pass + 1))
fi

# Check 2: Feed-service should depend on ml-model-v1
echo -n "2. Checking feed-service depends on ml-model-v1... "
if grep -A 20 "container_name: feed-service" podman-compose2.yml | grep -q "ml-model-v1:"; then
    echo -e "${GREEN}PASS${NC}"
    echo "   ✅ feed-service correctly depends on ml-model-v1"
    check_pass=$((check_pass + 1))
else
    echo -e "${RED}FAIL${NC}"
    echo "   ❌ feed-service missing ml-model-v1 dependency"
    check_fail=$((check_fail + 1))
fi

# Check 3: Media-service should depend on minio
echo -n "3. Checking media-service depends on minio... "
if grep -A 30 "container_name: media-service" podman-compose2.yml | grep -q "minio:"; then
    echo -e "${GREEN}PASS${NC}"
    echo "   ✅ media-service correctly depends on minio"
    check_pass=$((check_pass + 1))
else
    echo -e "${RED}FAIL${NC}"
    echo "   ❌ media-service missing minio dependency"
    check_fail=$((check_fail + 1))
fi

# Check 4: User-service should depend on auth-service
echo -n "4. Checking user-service depends on auth-service... "
if grep -A 25 "container_name: user-service" podman-compose2.yml | grep -q "auth-service:"; then
    echo -e "${GREEN}PASS${NC}"
    echo "   ✅ user-service correctly depends on auth-service"
    check_pass=$((check_pass + 1))
else
    echo -e "${RED}FAIL${NC}"
    echo "   ❌ user-service missing auth-service dependency"
    check_fail=$((check_fail + 1))
fi

# Check 5: All services use curl (not wget)
echo -n "5. Checking all services use curl for health checks... "
wget_count=$(grep -c "wget" podman-compose2.yml || true)
if [ "$wget_count" -eq 0 ]; then
    echo -e "${GREEN}PASS${NC}"
    echo "   ✅ All services standardized on curl"
    check_pass=$((check_pass + 1))
else
    echo -e "${RED}FAIL${NC}"
    echo "   ❌ Found $wget_count references to wget"
    check_fail=$((check_fail + 1))
fi

# Summary
echo ""
echo "=============================================="
echo "Verification Summary"
echo "=============================================="
echo -e "Passed: ${GREEN}$check_pass${NC}"
echo -e "Failed: ${RED}$check_fail${NC}"
echo ""

if [ $check_fail -eq 0 ]; then
    echo -e "${GREEN}✓ All dependency flow checks passed!${NC}"
    echo ""
    echo "Your compose file is ready with:"
    echo "  ✅ No circular dependencies"
    echo "  ✅ MinIO before media-service"
    echo "  ✅ ML model before feed-service"
    echo "  ✅ Correct startup order"
    echo "  ✅ Standardized health checks (curl)"
    echo ""
    echo "Ready to deploy:"
    echo "  ./start-compose2-staged.sh"
    exit 0
else
    echo -e "${RED}✗ Some checks failed - please review${NC}"
    exit 1
fi

