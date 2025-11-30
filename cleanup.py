#!/usr/bin/env python3
"""
Documentation and Docker file cleanup script
Moves old documentation to archive and removes unused Docker files
"""

import os
import shutil
from pathlib import Path

# Base directory
BASE_DIR = Path("/home/srikanth-r/Desktop/social-media-backend")
ARCHIVE_DIR = BASE_DIR / "archive" / "old-docs"

# Files to archive (move to archive/old-docs/)
FILES_TO_ARCHIVE = [
    "API_GATEWAY_FIX_COMPLETE.md",
    "API_GATEWAY_FIX_SUMMARY.md",
    "API_GATEWAY_UNHEALTHY_FIX.md",
    "AUTH_EVENT_PROPAGATION_COMPLETE.md",
    "AUTH_MESSAGING_INTEGRATION_FINAL.md",
    "AUTH_MESSAGING_WEBHOOK_ANALYSIS.md",
    "AUTH_SERVICE_COMPLETE_SUMMARY.md",
    "AUTH_SERVICE_FINAL_REPORT.md",
    "AUTH_USER_SERVICE_BUILD_FIXES.md",
    "AUTH_USER_SERVICE_SYNC_COMPLETE.md",
    "AUTH_USER_SERVICE_SYNC_IMPLEMENTATION.md",
    "AUTH_USER_SYNC_DEPLOYED.md",
    "AUTH_USER_SYNC_FIX_COMPLETE.md",
    "AUTH_USER_SYNC_GAPS_ANALYSIS.md",
    "AUTH_USER_SYNC_GAPS_FIXED.md",
    "AUTH_USER_SYNC_INDEX.md",
    "AUTH_USER_SYNC_QUICK_REFERENCE.md",
    "AUTHENTICATION_STATUS_REPORT.md",
    "AUTHENTICATION_TEST_SUMMARY.md",
    "BACKEND_EVENT_DRIVEN_SYNC.md",
    "BACKEND_FIX_USER_SERVICE_SYNC.md",
    "BACKEND_QUICK_FIX.md",
    "BACKEND_USER_SYNC_ENDPOINT.md",
    "BUILD_AND_DEPLOYMENT_COMPLETE.md",
    "BUILD_AND_RUN_STATUS.md",
    "COMPLETE_BUILD_STATUS_REPORT.md",
    "COMPLETE_FIX_SUMMARY.md",
    "COMPLETE_MIGRATION_AND_GAPS_INDEX.md",
    "COMPLETE_SERVICE_COMMUNICATION_DOCS.md",
    "COMPLETE_WORK_SESSION_INDEX.md",
    "DOCKER_BUILD_COMPLETE.md",
    "DOCKER_TIMEOUT_QUICK_FIX.md",
    "DOCKER_TIMEOUT_SOLUTION_COMPLETE.md",
    "DOCKER_SETUP_COMPLETE.md",
    "DOCKER_WITH_REDIS_MINIO.md",
    "ALL_GAPS_COMPLETE.md",
    "ALL_SERVICES_FINAL_SUMMARY.md",
    "API_GATEWAY_ENDPOINT_ISSUES_RESOLVED.md",
    "GAP3_COMPLETE_AUTH_EVENTS.md",
    "GRPC_QUICK_START.md",
    "GRPC_REMOVAL_COMPLETE.md",
    "GRPC_REMOVAL_SUCCESS.md",
    "GRPC_TO_WEBHOOK_MIGRATION.md",
    "HEALTHCHECK_FIX_MESSAGING_SERVICE.md",
    "HEALTHCHECK_FIX_SUMMARY.md",
    "JWT_SECRET_MISMATCH_RESOLVED.md",
    "JWT_SECURITY_CHECKLIST.md",
    "JWT_SECURITY_COMPLETE_SUMMARY.md",
    "JWT_SECURITY_IMPLEMENTATION_COMPLETE.md",
    "JWT_VERIFICATION_ANALYSIS.md",
    "JWT_VERIFICATION_FIX_GUIDE.md",
    "LOCAL_BUILD_SOLUTION.md",
    "LOCAL_DEV_SETUP_COMPLETE.md",
    "LOCAL_DEV_QUICK_REFERENCE.md",
    "MEDIA_SERVICE_FIX_COMPLETE.md",
    "MEDIA_SERVICE_UPGRADE_COMPLETE.md",
    "MESSAGING_COMPLETE_SUMMARY.md",
    "MESSAGING_DEPLOYMENT_CHECKLIST.md",
    "MICROSERVICES_COMMUNICATION_IMPROVEMENTS.md",
    "MICROSERVICES_SYNC_GAP_ANALYSIS.md",
    "MICROSERVICES_SYNC_INDEX.md",
    "ML_MODEL_SYNC_CHECKLIST.md",
    "ML_MODEL_FEED_SERVICE_SYNC.md",
    "POSTMAN_COLLECTION_UPDATE_SUMMARY.md",
    "SERVICE_COMMUNICATION_FINAL.md",
    "SERVICE_SYNC_STATUS_REPORT.md",
    "SYNC_CHECK_SUMMARY.md",
    "USER_SERVICE_AI_AGENT_SUMMARY.md",
    "USER_SERVICE_SYNC_README.md",
    "USER_UPDATE_ENDPOINT_FIX.md",
    "USER_SERVICE_FRONTEND_INTEGRATION.md",
    "VAADIN_FRONTEND_LOMBOK_REMOVAL.md",
    "VAADIN_FRONTEND_SETUP.md",
    "WEBHOOK_IMPLEMENTATION_COMPLETE.md",
    "WEBHOOK_STRATEGY.md",
    "WINDOWS_FRONTEND_INTEGRATION.md",
    "FINAL_COMPLETION_CHECKLIST.md",
    "FINAL_INTER_SERVICE_ANALYSIS.md",
    "FRONTEND_RUNNING_STATUS.md",
    "FRONTEND_READY_NO_MORE_401.md",
    "IMPLEMENTATION_STATUS.md",
    "IMPLEMENTATION_STATUS_UPDATED.md",
    "CONTAINER_ORCHESTRATION_CHECKLIST.md",
    "CONTAINER_ORCHESTRATION_IMPLEMENTATION_SUMMARY.md",
    "CONTAINER_ORCHESTRATION_QUICK_START.md",
    "FEED_DEFAULT_100_MAX_200.md",
    "FEED_DEFAULT_100_REELS.md",
    "FEED_SERVICE_100_REELS_UPDATE.md",
    "CATEGORY_WEIGHTS_DUPLICATION_FIX.md",
    "CONTENT_GENERATOR_REUSE_VIDEO_URL.md",
    "MLMODEL_MEDIA_FEED_COMMUNICATION.md",
    "STORY_HIGHLIGHTS_EXPLANATION.md",
    # Temporary fix files
    "fix-api-gateway.sh",
    "fix-api-gateway-health.sh",
    "fix-now.sh",
    "verify-api-gateway.sh",
    "README_FIX_API_GATEWAY.txt",
    "FIX_API_GATEWAY_NOW.md",
    "QUICK_FIX_API_GATEWAY.md",
    "auth-user-sync-flow.html",
    "er-diagram-viewer.html",
    "export-er-diagram.sh",
]

# Files to delete completely
FILES_TO_DELETE = [
    "build.log",
    "build-local.out",
    "docker-build.log",
    "nohup.out",
    "BATCH_PROCESSING_SUMMARY.txt",
    "MEDIA_SERVICE_FINAL_SUMMARY.txt",
    "FRONTEND_DOCS_SUMMARY.txt",
    "dbms.pdf",
    "dbms.pdf:Zone.Identifier",
    # Docker compose variants
    "docker-compose.local.yml",
    "docker-compose.infra-only.yml",
    "docker-compose.localbuild.yml",
    "docker-compose.localjdk.yml",
    "Dockerfile.local.template",
]

def main():
    print("=" * 60)
    print("Documentation and Docker Cleanup")
    print("=" * 60)
    print()

    # Create archive directory
    ARCHIVE_DIR.mkdir(parents=True, exist_ok=True)
    print(f"✅ Created archive directory: {ARCHIVE_DIR}")
    print()

    # Archive files
    print("📦 Archiving old documentation...")
    archived_count = 0
    for filename in FILES_TO_ARCHIVE:
        src = BASE_DIR / filename
        if src.exists():
            dst = ARCHIVE_DIR / filename
            try:
                shutil.move(str(src), str(dst))
                print(f"  ✓ Archived: {filename}")
                archived_count += 1
            except Exception as e:
                print(f"  ✗ Error archiving {filename}: {e}")

    print(f"\n📦 Archived {archived_count} files")
    print()

    # Delete files
    print("🗑️  Deleting temporary files...")
    deleted_count = 0
    for filename in FILES_TO_DELETE:
        file_path = BASE_DIR / filename
        if file_path.exists():
            try:
                file_path.unlink()
                print(f"  ✓ Deleted: {filename}")
                deleted_count += 1
            except Exception as e:
                print(f"  ✗ Error deleting {filename}: {e}")

    print(f"\n🗑️  Deleted {deleted_count} files")
    print()

    # Remove Dockerfile variants from services
    print("🐳 Cleaning up Dockerfile variants...")
    services = ["api-gateway", "auth-service", "eureka-server", "feed-service",
                "media-service", "messaging-service", "user-service", "ml-model", "frontend"]

    dockerfile_variants = ["Dockerfile.local", "Dockerfile.prod", "Dockerfile.old", "Dockerfile.bak"]
    removed_count = 0

    for service in services:
        service_dir = BASE_DIR / service
        if service_dir.exists():
            for variant in dockerfile_variants:
                variant_path = service_dir / variant
                if variant_path.exists():
                    try:
                        variant_path.unlink()
                        print(f"  ✓ Removed: {service}/{variant}")
                        removed_count += 1
                    except Exception as e:
                        print(f"  ✗ Error removing {service}/{variant}: {e}")

    print(f"\n🐳 Removed {removed_count} Dockerfile variants")
    print()

    # Summary
    print("=" * 60)
    print("✅ Cleanup Complete!")
    print("=" * 60)
    print()
    print(f"📦 Archived: {archived_count} documentation files")
    print(f"🗑️  Deleted: {deleted_count} temporary files")
    print(f"🐳 Removed: {removed_count} Dockerfile variants")
    print()
    print("Kept documentation:")
    print("  ✓ README.md")
    print("  ✓ ARCHITECTURE.md")
    print("  ✓ API_REFERENCE.md")
    print("  ✓ DOCKER_DEPLOYMENT.md")
    print("  ✓ GETTING_STARTED.md")
    print("  ✓ docs/ (technical documentation)")
    print()
    print("Kept Docker config:")
    print("  ✓ docker-compose.yml (build locally, run in Docker)")
    print("  ✓ */Dockerfile (one per service)")
    print()
    print(f"Archived files location: {ARCHIVE_DIR}")
    print()

if __name__ == "__main__":
    main()

