#!/bin/bash

# Comprehensive System Check - Everything Needs to be Fixed
# This script performs a complete validation of all configurations

set -e

echo "=============================================="
echo "Comprehensive System Check"
echo "=============================================="
echo ""

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

total_checks=0
passed_checks=0
failed_checks=0
warnings=0

# Function to report check
check() {
    local name=$1
    local status=$2
    local message=$3

    total_checks=$((total_checks + 1))

    if [ "$status" = "pass" ]; then
        echo -e "${GREEN}✓${NC} $name"
        [ -n "$message" ] && echo "  $message"
        passed_checks=$((passed_checks + 1))
    elif [ "$status" = "fail" ]; then
        echo -e "${RED}✗${NC} $name"
        [ -n "$message" ] && echo "  $message"
        failed_checks=$((failed_checks + 1))
    elif [ "$status" = "warn" ]; then
        echo -e "${YELLOW}⚠${NC} $name"
        [ -n "$message" ] && echo "  $message"
        warnings=$((warnings + 1))
    fi
}

cd "$(dirname "$0")"

echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e "${BLUE}1. Configuration Files${NC}"
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"

# Check 1: podman-compose2.yml exists
if [ -f "podman-compose2.yml" ]; then
    check "podman-compose2.yml exists" "pass"
else
    check "podman-compose2.yml exists" "fail" "Main compose file is missing!"
fi

# Check 2: YAML syntax valid
if python3 -c "import yaml; yaml.safe_load(open('podman-compose2.yml'))" 2>/dev/null; then
    check "YAML syntax valid" "pass"
else
    check "YAML syntax valid" "fail" "YAML syntax error in compose file"
fi

# Check 3: Podman compose can parse config
if podman-compose -f podman-compose2.yml config >/dev/null 2>&1; then
    check "Compose config valid" "pass"
else
    check "Compose config valid" "fail" "Podman-compose cannot parse the file"
fi

echo ""
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e "${BLUE}2. Dependency Flow${NC}"
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"

# Check 4: No circular dependency (auth → user)
if grep -A 15 "container_name: auth-service" podman-compose2.yml | grep -q "user-service:"; then
    check "No circular dependency (auth-service)" "fail" "auth-service should NOT depend on user-service"
else
    check "No circular dependency (auth-service)" "pass" "auth-service is independent"
fi

# Check 5: user-service depends on auth-service
if grep -A 25 "container_name: user-service" podman-compose2.yml | grep -q "auth-service:"; then
    check "user-service → auth-service" "pass" "Correct dependency order"
else
    check "user-service → auth-service" "fail" "user-service should depend on auth-service"
fi

# Check 6: media-service depends on minio
if grep -A 30 "container_name: media-service" podman-compose2.yml | grep -q "minio:"; then
    check "media-service → minio" "pass" "S3 storage dependency correct"
else
    check "media-service → minio" "fail" "media-service should depend on minio"
fi

# Check 7: feed-service depends on ml-model-v1
if grep -A 20 "container_name: feed-service" podman-compose2.yml | grep -q "ml-model-v1:"; then
    check "feed-service → ml-model-v1" "pass" "ML dependency correct"
else
    check "feed-service → ml-model-v1" "fail" "feed-service should depend on ml-model-v1"
fi

echo ""
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e "${BLUE}3. Health Checks Standardization${NC}"
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"

# Check 8: No wget in compose file
wget_count=$(grep -c "wget" podman-compose2.yml 2>/dev/null || echo "0")
if [ "$wget_count" -eq 0 ]; then
    check "No wget in compose file" "pass" "All health checks standardized"
else
    check "No wget in compose file" "fail" "Found $wget_count references to wget"
fi

# Check 9: curl in Containerfile2 files
services_with_curl=0
services_with_wget=0
for service in auth-service user-service media-service feed-service comment-service social-graph-service messaging-service; do
    if [ -f "$service/Containerfile2" ]; then
        if grep -q "install -y curl" "$service/Containerfile2"; then
            services_with_curl=$((services_with_curl + 1))
        fi
        if grep -q "install -y wget" "$service/Containerfile2"; then
            services_with_wget=$((services_with_wget + 1))
        fi
    fi
done

if [ $services_with_wget -eq 0 ]; then
    check "All Containerfile2 use curl" "pass" "$services_with_curl services use curl"
else
    check "All Containerfile2 use curl" "fail" "$services_with_wget services still use wget"
fi

echo ""
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e "${BLUE}4. JAR Files (Build Artifacts)${NC}"
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"

# Check 10: JAR files exist
jar_count=0
missing_jars=""
for service in auth-service user-service media-service feed-service comment-service social-graph-service messaging-service api-gateway; do
    if [ -f "$service/target/*.jar" ] || ls $service/target/*.jar >/dev/null 2>&1; then
        jar_count=$((jar_count + 1))
    else
        missing_jars="$missing_jars $service"
    fi
done

if [ $jar_count -eq 8 ]; then
    check "All JAR files built" "pass" "8/8 services have JAR files"
elif [ $jar_count -gt 0 ]; then
    check "All JAR files built" "warn" "$jar_count/8 services built. Missing:$missing_jars"
else
    check "All JAR files built" "fail" "No JAR files found. Run: ./build-all-services.sh"
fi

echo ""
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e "${BLUE}5. Scripts and Documentation${NC}"
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"

# Check 11: Startup scripts exist and are executable
startup_scripts=("start-compose2-staged.sh" "quick-start.sh" "rebuild-curl-services.sh")
for script in "${startup_scripts[@]}"; do
    if [ -x "$script" ]; then
        check "$script executable" "pass"
    elif [ -f "$script" ]; then
        check "$script executable" "warn" "File exists but not executable. Run: chmod +x $script"
    else
        check "$script exists" "fail" "Script not found"
    fi
done

# Check 12: Documentation exists
docs=("DEPENDENCY_FLOW_FIXED.md" "CURL_STANDARDIZATION_COMPLETE.md" "FLOW_FIX_COMPLETE.md")
for doc in "${docs[@]}"; do
    if [ -f "$doc" ]; then
        check "$doc exists" "pass"
    else
        check "$doc exists" "warn" "Documentation file missing"
    fi
done

echo ""
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e "${BLUE}6. Runtime Checks${NC}"
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"

# Check 13: Podman installed
if command -v podman >/dev/null 2>&1; then
    version=$(podman --version | awk '{print $3}')
    check "Podman installed" "pass" "Version: $version"
else
    check "Podman installed" "fail" "Podman not found. Install it first."
fi

# Check 14: Podman-compose installed
if command -v podman-compose >/dev/null 2>&1; then
    version=$(podman-compose version 2>/dev/null | head -1 || echo "unknown")
    check "Podman-compose installed" "pass" "Version: $version"
else
    check "Podman-compose installed" "fail" "Podman-compose not found."
fi

# Check 15: Check running containers (if any)
container_count=$(podman ps -q | wc -l)
if [ $container_count -gt 0 ]; then
    check "Containers running" "warn" "$container_count containers running"
else
    check "No containers running" "pass" "Clean state - ready for deployment"
fi

echo ""
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e "${BLUE}Summary${NC}"
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo ""
echo "Total Checks: $total_checks"
echo -e "${GREEN}Passed:      $passed_checks${NC}"
echo -e "${YELLOW}Warnings:    $warnings${NC}"
echo -e "${RED}Failed:      $failed_checks${NC}"
echo ""

if [ $failed_checks -eq 0 ]; then
    echo -e "${GREEN}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo -e "${GREEN}✓ ALL CRITICAL CHECKS PASSED!${NC}"
    echo -e "${GREEN}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo ""
    echo "Your system is ready for deployment!"
    echo ""
    echo "Next steps:"
    echo "  1. Deploy: ./start-compose2-staged.sh"
    echo "  2. Monitor: watch -n 2 'podman ps'"
    echo "  3. Test: curl http://localhost:8080/actuator/health"
    echo ""

    if [ $warnings -gt 0 ]; then
        echo -e "${YELLOW}Note: $warnings warning(s) detected but not critical${NC}"
    fi

    exit 0
else
    echo -e "${RED}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo -e "${RED}✗ $failed_checks CRITICAL ISSUE(S) FOUND${NC}"
    echo -e "${RED}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo ""
    echo "Please fix the issues above before deploying."
    echo ""
    exit 1
fi

