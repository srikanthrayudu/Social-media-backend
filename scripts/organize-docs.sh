#!/bin/bash

# ============================================
# Documentation Organization Script
# Moves old documentation to archive
# Keeps only active docs in root
# ============================================

set -e

echo "=========================================="
echo "Organizing Documentation"
echo "=========================================="
echo ""

cd /home/srikanth-r/Desktop/social-media-backend

# Create directories
mkdir -p docs/archive
mkdir -p docs/active

# Move old/completed fix documentation to archive
echo "Moving historical fix documentation to archive..."
mv 403_ERROR_FINAL_DIAGNOSIS.md docs/archive/ 2>/dev/null || true
mv FIX_401_ERROR.md docs/archive/ 2>/dev/null || true
mv FIX_403_AND_MESSAGING_COMPLETE.md docs/archive/ 2>/dev/null || true
mv FIX_403_COMPLETE_SUMMARY.md docs/archive/ 2>/dev/null || true
mv FIX_403_PARAMETER_MISMATCH.md docs/archive/ 2>/dev/null || true
mv IMMEDIATE_FIX_401.md docs/archive/ 2>/dev/null || true
mv SOLUTION_401_UNAUTHORIZED.md docs/archive/ 2>/dev/null || true
mv PASSWORD_UPDATE_FIXED.md docs/archive/ 2>/dev/null || true
mv USER_SERVICE_BUILD_FIX.md docs/archive/ 2>/dev/null || true
mv USER_SERVICE_MANUAL_FIX.md docs/archive/ 2>/dev/null || true
mv USER_SERVICE_SECURITY_FIX.md docs/archive/ 2>/dev/null || true
mv SCRIPTS_PATH_FIX.md docs/archive/ 2>/dev/null || true

# Move completed implementation docs to archive
echo "Moving completed implementation docs to archive..."
mv AUTH_MEDIA_REBUILD_COMPLETE.md docs/archive/ 2>/dev/null || true
mv BUILD_AND_DEPLOYMENT_COMPLETE.md docs/archive/ 2>/dev/null || true
mv DOCKER_REBUILD_COMPLETE.md docs/archive/ 2>/dev/null || true
mv DOCS_REORGANIZATION_COMPLETE.md docs/archive/ 2>/dev/null || true
mv DOCUMENTATION_REORGANIZED.md docs/archive/ 2>/dev/null || true
mv FINAL_SOLUTION_COMPLETE.md docs/archive/ 2>/dev/null || true
mv FINAL_FIX_RUN_NOW.md docs/archive/ 2>/dev/null || true
mv FINAL_DOCUMENTATION_SUMMARY.md docs/archive/ 2>/dev/null || true

# Move old credential docs to archive
echo "Moving old credential documentation to archive..."
mv CREDENTIALS_FINAL_VERIFICATION.md docs/archive/ 2>/dev/null || true
mv CREDENTIALS_UPDATE_SUMMARY.md docs/archive/ 2>/dev/null || true
mv DEMO_CREDENTIALS_CONFIG_VERIFIED.md docs/archive/ 2>/dev/null || true
mv DEMO_CREDENTIALS_IMPLEMENTATION_COMPLETE.md docs/archive/ 2>/dev/null || true
mv DEMO_CREDENTIALS_STARTUP.md docs/archive/ 2>/dev/null || true
mv VERIFY_DEMO_USER.md docs/archive/ 2>/dev/null || true

# Move old sync/deployment docs to archive
echo "Moving old sync/deployment docs to archive..."
mv PERMANENT_AUTOMATIC_SYNC_SOLUTION.md docs/archive/ 2>/dev/null || true
mv PERMANENT_FIX_SUMMARY.md docs/archive/ 2>/dev/null || true
mv PERMANENT_SOLUTION_DEMO_USER.md docs/archive/ 2>/dev/null || true
mv PERMANENT_SOLUTION_EXECUTION_SUMMARY.md docs/archive/ 2>/dev/null || true
mv USER_SYNC_IMPLEMENTATION_SUMMARY.md docs/archive/ 2>/dev/null || true
mv COMPLETE_REBUILD_DEPLOY_GUIDE.md docs/archive/ 2>/dev/null || true
mv EXECUTION_CHECKLIST.md docs/archive/ 2>/dev/null || true

# Move active/current documentation to docs/active
echo "Moving current documentation to docs/active..."
mv AUTHENTICATION_TESTING_GUIDE.md docs/active/ 2>/dev/null || true
mv DEMO_CREDENTIALS.md docs/active/ 2>/dev/null || true
mv DEMO_CREDENTIALS_QUICK_REF.md docs/active/ 2>/dev/null || true
mv MICROSERVICES_SYNC_COMPLETE_GUIDE.md docs/active/ 2>/dev/null || true
mv MICROSERVICES_VALIDATION_ANALYSIS.md docs/active/ 2>/dev/null || true
mv PERMANENT_SYNC_QUICK_REF.md docs/active/ 2>/dev/null || true
mv RUNNING_WITH_USER_SYNC.md docs/active/ 2>/dev/null || true
mv MEDIA_SERVICE_COMPLETE_ANALYSIS.md docs/active/ 2>/dev/null || true
mv UPLOAD_SECURITY_FIX_COMPLETE.md docs/active/ 2>/dev/null || true
mv CREATOR_TRACKING_CONFIRMED.md docs/active/ 2>/dev/null || true

echo ""
echo "✓ Documentation organized!"
echo ""
echo "Structure:"
echo "  docs/archive/  - Historical fixes and completed work"
echo "  docs/active/   - Current guides and references"
echo "  Root directory - Only README.md and essential files"
echo ""

