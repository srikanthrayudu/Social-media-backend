#!/bin/bash

echo "========================================="
echo "   Documentation & Docker Cleanup"
echo "========================================="
echo ""

cd /home/srikanth-r/Desktop/social-media-backend

# Create archive directory for old docs
mkdir -p archive/old-docs
mkdir -p docs/archive

echo "Step 1: Archiving old/duplicate documentation..."

# Move old status reports and fix documentation to archive
mv -f API_GATEWAY_FIX_COMPLETE.md archive/old-docs/ 2>/dev/null
mv -f API_GATEWAY_FIX_SUMMARY.md archive/old-docs/ 2>/dev/null
mv -f API_GATEWAY_UNHEALTHY_FIX.md archive/old-docs/ 2>/dev/null
mv -f AUTH_EVENT_PROPAGATION_COMPLETE.md archive/old-docs/ 2>/dev/null
mv -f AUTH_MESSAGING_INTEGRATION_FINAL.md archive/old-docs/ 2>/dev/null
mv -f AUTH_MESSAGING_WEBHOOK_ANALYSIS.md archive/old-docs/ 2>/dev/null
mv -f AUTH_SERVICE_COMPLETE_SUMMARY.md archive/old-docs/ 2>/dev/null
mv -f AUTH_SERVICE_FINAL_REPORT.md archive/old-docs/ 2>/dev/null
mv -f AUTH_USER_SERVICE_BUILD_FIXES.md archive/old-docs/ 2>/dev/null
mv -f AUTH_USER_SERVICE_SYNC_COMPLETE.md archive/old-docs/ 2>/dev/null
mv -f AUTH_USER_SERVICE_SYNC_IMPLEMENTATION.md archive/old-docs/ 2>/dev/null
mv -f AUTH_USER_SYNC_DEPLOYED.md archive/old-docs/ 2>/dev/null
mv -f AUTH_USER_SYNC_FIX_COMPLETE.md archive/old-docs/ 2>/dev/null
mv -f AUTH_USER_SYNC_GAPS_ANALYSIS.md archive/old-docs/ 2>/dev/null
mv -f AUTH_USER_SYNC_GAPS_FIXED.md archive/old-docs/ 2>/dev/null
mv -f AUTH_USER_SYNC_INDEX.md archive/old-docs/ 2>/dev/null
mv -f AUTH_USER_SYNC_QUICK_REFERENCE.md archive/old-docs/ 2>/dev/null
mv -f AUTHENTICATION_STATUS_REPORT.md archive/old-docs/ 2>/dev/null
mv -f AUTHENTICATION_TEST_SUMMARY.md archive/old-docs/ 2>/dev/null
mv -f BACKEND_EVENT_DRIVEN_SYNC.md archive/old-docs/ 2>/dev/null
mv -f BACKEND_FIX_USER_SERVICE_SYNC.md archive/old-docs/ 2>/dev/null
mv -f BACKEND_QUICK_FIX.md archive/old-docs/ 2>/dev/null
mv -f BACKEND_USER_SYNC_ENDPOINT.md archive/old-docs/ 2>/dev/null
mv -f BUILD_AND_DEPLOYMENT_COMPLETE.md archive/old-docs/ 2>/dev/null
mv -f BUILD_AND_RUN_STATUS.md archive/old-docs/ 2>/dev/null
mv -f COMPLETE_BUILD_STATUS_REPORT.md archive/old-docs/ 2>/dev/null
mv -f COMPLETE_FIX_SUMMARY.md archive/old-docs/ 2>/dev/null
mv -f COMPLETE_MIGRATION_AND_GAPS_INDEX.md archive/old-docs/ 2>/dev/null
mv -f COMPLETE_SERVICE_COMMUNICATION_DOCS.md archive/old-docs/ 2>/dev/null
mv -f COMPLETE_WORK_SESSION_INDEX.md archive/old-docs/ 2>/dev/null
mv -f DOCKER_BUILD_COMPLETE.md archive/old-docs/ 2>/dev/null
mv -f DOCKER_TIMEOUT_QUICK_FIX.md archive/old-docs/ 2>/dev/null
mv -f DOCKER_TIMEOUT_SOLUTION_COMPLETE.md archive/old-docs/ 2>/dev/null
mv -f ALL_GAPS_COMPLETE.md archive/old-docs/ 2>/dev/null
mv -f ALL_SERVICES_FINAL_SUMMARY.md archive/old-docs/ 2>/dev/null
mv -f API_GATEWAY_ENDPOINT_ISSUES_RESOLVED.md archive/old-docs/ 2>/dev/null
mv -f GAP3_COMPLETE_AUTH_EVENTS.md archive/old-docs/ 2>/dev/null
mv -f GRPC_QUICK_START.md archive/old-docs/ 2>/dev/null
mv -f GRPC_REMOVAL_COMPLETE.md archive/old-docs/ 2>/dev/null
mv -f HEALTHCHECK_FIX_SUMMARY.md archive/old-docs/ 2>/dev/null
mv -f JWT_SECRET_MISMATCH_RESOLVED.md archive/old-docs/ 2>/dev/null
mv -f JWT_SECURITY_CHECKLIST.md archive/old-docs/ 2>/dev/null
mv -f JWT_SECURITY_COMPLETE_SUMMARY.md archive/old-docs/ 2>/dev/null
mv -f JWT_SECURITY_IMPLEMENTATION_COMPLETE.md archive/old-docs/ 2>/dev/null
mv -f JWT_VERIFICATION_ANALYSIS.md archive/old-docs/ 2>/dev/null
mv -f JWT_VERIFICATION_FIX_GUIDE.md archive/old-docs/ 2>/dev/null
mv -f LOCAL_BUILD_SOLUTION.md archive/old-docs/ 2>/dev/null
mv -f MESSAGING_COMPLETE_SUMMARY.md archive/old-docs/ 2>/dev/null
mv -f MESSAGING_DEPLOYMENT_CHECKLIST.md archive/old-docs/ 2>/dev/null
mv -f MICROSERVICES_COMMUNICATION_IMPROVEMENTS.md archive/old-docs/ 2>/dev/null
mv -f MICROSERVICES_SYNC_GAP_ANALYSIS.md archive/old-docs/ 2>/dev/null
mv -f MICROSERVICES_SYNC_INDEX.md archive/old-docs/ 2>/dev/null
mv -f ML_MODEL_SYNC_CHECKLIST.md archive/old-docs/ 2>/dev/null
mv -f POSTMAN_COLLECTION_UPDATE_SUMMARY.md archive/old-docs/ 2>/dev/null
mv -f SERVICE_COMMUNICATION_FINAL.md archive/old-docs/ 2>/dev/null
mv -f SERVICE_SYNC_STATUS_REPORT.md archive/old-docs/ 2>/dev/null
mv -f SYNC_CHECK_SUMMARY.md archive/old-docs/ 2>/dev/null
mv -f USER_SERVICE_AI_AGENT_SUMMARY.md archive/old-docs/ 2>/dev/null
mv -f USER_SERVICE_SYNC_README.md archive/old-docs/ 2>/dev/null
mv -f USER_UPDATE_ENDPOINT_FIX.md archive/old-docs/ 2>/dev/null
mv -f VAADIN_FRONTEND_LOMBOK_REMOVAL.md archive/old-docs/ 2>/dev/null
mv -f VAADIN_FRONTEND_SETUP.md archive/old-docs/ 2>/dev/null
mv -f WEBHOOK_IMPLEMENTATION_COMPLETE.md archive/old-docs/ 2>/dev/null
mv -f WEBHOOK_STRATEGY.md archive/old-docs/ 2>/dev/null
mv -f WINDOWS_FRONTEND_INTEGRATION.md archive/old-docs/ 2>/dev/null
mv -f FINAL_COMPLETION_CHECKLIST.md archive/old-docs/ 2>/dev/null
mv -f FRONTEND_RUNNING_STATUS.md archive/old-docs/ 2>/dev/null

# Move temporary fix scripts
mv -f fix-api-gateway.sh archive/old-docs/ 2>/dev/null
mv -f fix-api-gateway-health.sh archive/old-docs/ 2>/dev/null
mv -f fix-now.sh archive/old-docs/ 2>/dev/null
mv -f verify-api-gateway.sh archive/old-docs/ 2>/dev/null
mv -f README_FIX_API_GATEWAY.txt archive/old-docs/ 2>/dev/null

# Move old HTML files
mv -f auth-user-sync-flow.html archive/old-docs/ 2>/dev/null

echo "Step 2: Removing unused docker-compose files..."

# Keep only docker-compose.yml, remove all variants
rm -f docker-compose.local.yml
rm -f docker-compose.infra-only.yml
rm -f docker-compose.localbuild.yml
rm -f docker-compose.localjdk.yml

echo "Step 3: Removing unused Dockerfile variants..."

# Remove Dockerfile.local.template if it exists
rm -f Dockerfile.local.template

# Check each service for Dockerfile.local and remove them
for service in api-gateway auth-service eureka-server feed-service media-service messaging-service user-service ml-model; do
    if [ -d "$service" ]; then
        rm -f "$service/Dockerfile.local" 2>/dev/null
        rm -f "$service/Dockerfile.prod" 2>/dev/null
        rm -f "$service/Dockerfile.old" 2>/dev/null
    fi
done

echo "Step 4: Removing build logs and temporary files..."

rm -f build.log 2>/dev/null
rm -f build-local.out 2>/dev/null
rm -f docker-build.log 2>/dev/null
rm -f nohup.out 2>/dev/null

echo ""
echo "========================================="
echo "   Cleanup Complete!"
echo "========================================="
echo ""
echo "Kept important documentation:"
echo "  - README.md (main documentation)"
echo "  - ARCHITECTURE.md"
echo "  - API_REFERENCE.md"
echo "  - DOCKER_DEPLOYMENT.md"
echo "  - GETTING_STARTED.md"
echo "  - docs/ (technical documentation)"
echo ""
echo "Kept Docker files:"
echo "  - docker-compose.yml (build locally, run in Docker)"
echo "  - */Dockerfile (one per service)"
echo ""
echo "Archived files moved to:"
echo "  - archive/old-docs/"
echo ""

