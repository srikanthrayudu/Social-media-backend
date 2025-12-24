#!/bin/bash
# Verification script for redundancy removal
# Run this to verify all changes were applied correctly

echo "=================================="
echo "USER SERVICE REDUNDANCY FIX CHECK"
echo "=================================="
echo ""

cd /home/srikanth-r/Desktop/social-media-backend/user-service

# Check 1: Verify priority files are deleted
echo "✓ Checking if priority files are deleted..."
if [ -d "src/main/java/com/pm/userservice/domain/priority" ]; then
    echo "  ❌ FAIL: priority directory still exists"
    exit 1
else
    echo "  ✅ PASS: priority directory deleted"
fi

if [ -f "src/main/java/com/pm/userservice/application/service/PriorityService.java" ]; then
    echo "  ❌ FAIL: PriorityService.java still exists"
    exit 1
else
    echo "  ✅ PASS: PriorityService.java deleted"
fi

if [ -f "src/main/java/com/pm/userservice/infrastructure/repository/UserPriorityRepository.java" ]; then
    echo "  ❌ FAIL: UserPriorityRepository.java still exists"
    exit 1
else
    echo "  ✅ PASS: UserPriorityRepository.java deleted"
fi

# Check 2: Verify test file was renamed
echo ""
echo "✓ Checking test file rename..."
if [ -f "src/test/java/com/pm/userservice/CategoryWeightsIntegrationTest.java" ]; then
    echo "  ✅ PASS: CategoryWeightsIntegrationTest.java exists"
else
    echo "  ❌ FAIL: CategoryWeightsIntegrationTest.java not found"
    exit 1
fi

if [ -f "src/test/java/com/pm/userservice/PreferencesPriorityIntegrationTest.java" ]; then
    echo "  ❌ FAIL: Old test file still exists"
    exit 1
else
    echo "  ✅ PASS: Old test file removed"
fi

# Check 3: Verify migration file created
echo ""
echo "✓ Checking database migration..."
if [ -f "src/main/resources/db/migration/V3__drop_user_priority_table.sql" ]; then
    echo "  ✅ PASS: V3 migration created"
else
    echo "  ❌ FAIL: V3 migration not found"
    exit 1
fi

# Check 4: Verify DTOs updated
echo ""
echo "✓ Checking DTOs updated..."
if grep -q "PriorityResponse" src/main/java/com/pm/userservice/application/dto/UserDtos.java; then
    echo "  ❌ FAIL: PriorityResponse still in UserDtos.java"
    exit 1
else
    echo "  ✅ PASS: Priority DTOs removed from UserDtos.java"
fi

# Check 5: Verify Postman collections updated
echo ""
echo "✓ Checking Postman collections..."
if grep -q "/priority" postman/User\ Service.postman_collection.json 2>/dev/null; then
    echo "  ❌ FAIL: /priority endpoint still in User Service collection"
    exit 1
else
    echo "  ✅ PASS: User Service collection updated"
fi

# Check 6: Verify documentation created
echo ""
echo "✓ Checking documentation..."
if [ -f "../REDUNDANCY_REMOVAL_COMPLETE.md" ]; then
    echo "  ✅ PASS: Documentation created"
else
    echo "  ⚠️  WARN: Documentation not found"
fi

# Check 7: Verify user-service docs updated
echo ""
echo "✓ Checking user-service README..."
if grep -q "Legacy priority endpoints" docs/README.md 2>/dev/null; then
    echo "  ❌ FAIL: README still mentions legacy priority endpoints"
    exit 1
else
    echo "  ✅ PASS: README updated (no legacy priority mentions)"
fi

echo ""
echo "=================================="
echo "✅ ALL CHECKS PASSED!"
echo "=================================="
echo ""
echo "Next steps:"
echo "1. mvn clean compile (should succeed)"
echo "2. mvn test (should pass)"
echo "3. Apply V3 migration to database"
echo "4. Test category weights API endpoints"
echo ""

