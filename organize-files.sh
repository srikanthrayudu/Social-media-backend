#!/bin/bash
# File Organization Script for Social Media Backend
# This script organizes documentation, scripts, and configuration files
set -e
echo "╔════════════════════════════════════════════════════════════════╗"
echo "║          Organizing Project Files & Documentation             ║"
echo "╚════════════════════════════════════════════════════════════════╝"
echo ""
BASE_DIR="."
# Create organized directory structure
echo "📁 Creating directory structure..."
mkdir -p docs/archive
mkdir -p docs/configuration
mkdir -p docs/setup
mkdir -p docs/troubleshooting
mkdir -p scripts/legacy
mkdir -p config
# Move Documentation Files
echo ""
echo "📄 Organizing documentation files..."
# Configuration Documentation
mv -f APPLICATION_CONFIG_GUIDE.md docs/configuration/ 2>/dev/null || true
mv -f APPLICATION_PROPERTIES_VERIFIED.md docs/configuration/ 2>/dev/null || true
mv -f CONFIG_CONSOLIDATION_COMPLETE.txt docs/archive/ 2>/dev/null || true
mv -f CONFIG_CONSOLIDATION_SUMMARY.txt docs/archive/ 2>/dev/null || true
mv -f CONFIG_FIX_SUMMARY.md docs/configuration/ 2>/dev/null || true
mv -f CONFIG_QUICK_START.md docs/configuration/ 2>/dev/null || true
mv -f HOW_TO_VERIFY_ACTIVE_CONFIG.md docs/configuration/ 2>/dev/null || true
mv -f LOCAL_CONFIG_FINAL_REPORT.txt docs/archive/ 2>/dev/null || true
mv -f LOCAL_CONFIG_VERIFIED.txt docs/archive/ 2>/dev/null || true
mv -f VERIFY_CONFIG_QUICK_GUIDE.txt docs/configuration/ 2>/dev/null || true
# Setup & Build Documentation
mv -f BUILD_AND_RUN_GUIDE.md docs/setup/ 2>/dev/null || true
mv -f INFRASTRUCTURE_SETUP_GUIDE.md docs/setup/ 2>/dev/null || true
mv -f LOCAL_DEVELOPMENT_GUIDE.md docs/setup/ 2>/dev/null || true
mv -f LOCAL_DEV_SETUP_COMPLETE.md docs/setup/ 2>/dev/null || true
mv -f NATIVE_LOCAL_GUIDE.md docs/setup/ 2>/dev/null || true
mv -f RUN_SERVICES_LOCALLY.md docs/setup/ 2>/dev/null || true
mv -f STARTUP_SCRIPT_GUIDE.md docs/setup/ 2>/dev/null || true
# Infrastructure Documentation
mv -f COMPLETE_DOCKER_ANALYSIS.md docs/archive/ 2>/dev/null || true
mv -f CONTAINER_NETWORKING_EXPLAINED.md docs/configuration/ 2>/dev/null || true
mv -f DOCKER_SETUP_SUMMARY.md docs/archive/ 2>/dev/null || true
mv -f DOCKERFILE_SUMMARY.md docs/archive/ 2>/dev/null || true
mv -f MINIO_CONFIGURATION.md docs/configuration/ 2>/dev/null || true
mv -f MONGODB_CONNECTION_FIX.md docs/troubleshooting/ 2>/dev/null || true
mv -f NETWORK_CONFIGURATION.md docs/configuration/ 2>/dev/null || true
mv -f NETWORK_FIX_QUICKREF.md docs/troubleshooting/ 2>/dev/null || true
mv -f NETWORK_FIX_SUMMARY.md docs/troubleshooting/ 2>/dev/null || true
mv -f PORT_ALLOCATION.md docs/configuration/ 2>/dev/null || true
mv -f RABBITMQ_CONFIGURATION.md docs/configuration/ 2>/dev/null || true
# Troubleshooting Documentation
mv -f FIX_POSTGRESQL_CONNECTION_ERROR.md docs/troubleshooting/ 2>/dev/null || true
mv -f JWT_SECRET_FIX.md docs/troubleshooting/ 2>/dev/null || true
mv -f SERVICES_STAY_RUNNING_FIX.md docs/troubleshooting/ 2>/dev/null || true
mv -f TROUBLESHOOTING.md docs/troubleshooting/ 2>/dev/null || true
mv -f LOG_ANALYSIS_SUMMARY.txt docs/archive/ 2>/dev/null || true
mv -f LOG_ANALYSIS_USER_SERVICE.md docs/archive/ 2>/dev/null || true
# Quick Reference Files
mv -f INFRA_QUICK_REF.md docs/ 2>/dev/null || true
mv -f QUICK_REFERENCE.md docs/ 2>/dev/null || true
mv -f QUICK_START.md docs/ 2>/dev/null || true
# Status Files (Archive)
mv -f CONNECTIONS_READY.txt docs/archive/ 2>/dev/null || true
mv -f FINAL_SOLUTION_SUMMARY.txt docs/archive/ 2>/dev/null || true
mv -f LOCAL_INFRASTRUCTURE_CHECKLIST.txt docs/archive/ 2>/dev/null || true
mv -f LOCAL_INFRASTRUCTURE_VERIFICATION.txt docs/archive/ 2>/dev/null || true
mv -f MINIO_FINAL_SUMMARY.txt docs/archive/ 2>/dev/null || true
mv -f MINIO_READY.txt docs/archive/ 2>/dev/null || true
mv -f NATIVE_SETUP_CARD.txt docs/archive/ 2>/dev/null || true
mv -f POSTGRESQL_ERROR_RESOLVED.txt docs/archive/ 2>/dev/null || true
mv -f POSTGRESQL_NOW_RUNNING.txt docs/archive/ 2>/dev/null || true
mv -f QUICK_START_CARD.txt docs/archive/ 2>/dev/null || true
mv -f QUICK_START_SCRIPTS.txt docs/archive/ 2>/dev/null || true
mv -f SETUP_COMPLETE.txt docs/archive/ 2>/dev/null || true
mv -f INSTALL_POSTGRESQL_REQUIRED.txt docs/archive/ 2>/dev/null || true
# Move Scripts to scripts directory
echo ""
echo "🔧 Organizing scripts..."
# Setup scripts
mv -f setup-local-infra.sh scripts/ 2>/dev/null || true
mv -f setup-minio.sh scripts/ 2>/dev/null || true
mv -f setup-native-local.sh scripts/ 2>/dev/null || true
mv -f install-postgresql.sh scripts/ 2>/dev/null || true
# Fix scripts
mv -f fix-mongodb-connection.sh scripts/ 2>/dev/null || true
mv -f fix-postgresql.sh scripts/ 2>/dev/null || true
# Database scripts
mv -f create-databases.sh scripts/ 2>/dev/null || true
# Diagnostic scripts
mv -f diagnose-docker.sh scripts/ 2>/dev/null || true
mv -f check-active-config.sh scripts/ 2>/dev/null || true
mv -f preflight-check.sh scripts/ 2>/dev/null || true
# Test scripts
mv -f test-app-connections.sh scripts/ 2>/dev/null || true
mv -f test-network-isolation.sh scripts/ 2>/dev/null || true
mv -f verify-connections.sh scripts/ 2>/dev/null || true
mv -f verify-minio.sh scripts/ 2>/dev/null || true
# Service management scripts
mv -f rebuild-service.sh scripts/ 2>/dev/null || true
mv -f reload-idea-modules.sh scripts/ 2>/dev/null || true
mv -f run-all-native.sh scripts/ 2>/dev/null || true
mv -f run-local-dev.sh scripts/ 2>/dev/null || true
mv -f run-services-local.sh scripts/ 2>/dev/null || true
mv -f start-all-local-bg.sh scripts/ 2>/dev/null || true
mv -f start-all-local.sh scripts/ 2>/dev/null || true
mv -f start-all-services.sh scripts/ 2>/dev/null || true
mv -f start-services-simple.sh scripts/ 2>/dev/null || true
mv -f stop-all-services.sh scripts/ 2>/dev/null || true
mv -f stop-all.sh scripts/ 2>/dev/null || true
# Move compose files to config directory
echo ""
echo "⚙️  Organizing configuration files..."
mv -f docker-compose-infra.yml config/ 2>/dev/null || true
mv -f k8s-configmap-service-urls.yaml config/ 2>/dev/null || true
# Keep these in root (actively used)
# - build-and-run.sh (main build script)
# - docker-compose.yml (main compose file)
# - podman-compose.yml (main podman compose)
# - podman-compose2.yml (alternative compose)
# - pom.xml (Maven parent)
# - README.md (main readme)
echo ""
echo "✅ File organization complete!"
echo ""
echo "📁 New structure:"
echo "   docs/"
echo "   ├── archive/           - Old status files and logs"
echo "   ├── configuration/     - Configuration guides"
echo "   ├── setup/             - Setup and deployment guides"
echo "   ├── troubleshooting/   - Troubleshooting guides"
echo "   └── *.md               - Quick reference docs"
echo ""
echo "   scripts/"
echo "   ├── setup, fix, test scripts"
echo "   └── service management scripts"
echo ""
echo "   config/"
echo "   └── Additional compose files and configs"
echo ""
echo "   Root directory:"
echo "   ├── build-and-run.sh"
echo "   ├── docker-compose.yml"
echo "   ├── podman-compose.yml"
echo "   ├── podman-compose2.yml"
echo "   ├── pom.xml"
echo "   └── README.md"
echo ""
