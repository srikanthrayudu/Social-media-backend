#!/bin/bash

# Script to build JAR files for all services
# Date: December 23, 2025

set -e  # Exit on error

echo "=============================================="
echo "Building JAR files for all services"
echo "=============================================="
echo ""

# Color codes for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Base directory
BASE_DIR="/home/srikanth-r/Desktop/social-media-backend"

# List of services with Maven projects
SERVICES=(
    "api-gateway"
    "auth-service"
    "comment-service"
    "content-generator-testing"
    "content-viewer-testing"
    "feed-service"
    "media-service"
    "messaging-service"
    "social-graph-service"
    "user-service"
)

# Track build results
SUCCESS_COUNT=0
FAIL_COUNT=0
FAILED_SERVICES=()

# Function to build a service
build_service() {
    local service=$1
    local service_dir="${BASE_DIR}/${service}"

    echo -e "${YELLOW}Building: ${service}${NC}"
    echo "----------------------------------------------"

    if [ ! -d "$service_dir" ]; then
        echo -e "${RED}ERROR: Directory not found: ${service_dir}${NC}"
        FAIL_COUNT=$((FAIL_COUNT + 1))
        FAILED_SERVICES+=("$service (directory not found)")
        return 1
    fi

    if [ ! -f "${service_dir}/pom.xml" ]; then
        echo -e "${RED}ERROR: pom.xml not found in ${service_dir}${NC}"
        FAIL_COUNT=$((FAIL_COUNT + 1))
        FAILED_SERVICES+=("$service (no pom.xml)")
        return 1
    fi

    cd "$service_dir"

    # Clean and build using Maven wrapper or system Maven
    if [ -f "./mvnw" ]; then
        echo "Using Maven wrapper..."
        chmod +x ./mvnw
        ./mvnw clean package -DskipTests
    else
        echo "Using system Maven..."
        mvn clean package -DskipTests
    fi

    if [ $? -eq 0 ]; then
        echo -e "${GREEN}SUCCESS: ${service} built successfully${NC}"
        SUCCESS_COUNT=$((SUCCESS_COUNT + 1))

        # Show JAR file location
        if [ -d "${service_dir}/target" ]; then
            JAR_FILE=$(find "${service_dir}/target" -name "*.jar" -not -name "*-sources.jar" -not -name "*-javadoc.jar" | head -1)
            if [ -n "$JAR_FILE" ]; then
                echo -e "${GREEN}JAR file: ${JAR_FILE}${NC}"
            fi
        fi
    else
        echo -e "${RED}FAILED: ${service} build failed${NC}"
        FAIL_COUNT=$((FAIL_COUNT + 1))
        FAILED_SERVICES+=("$service")
    fi

    echo ""
    cd "$BASE_DIR"
}

# Build all services
for service in "${SERVICES[@]}"; do
    build_service "$service"
done

# Summary
echo "=============================================="
echo "Build Summary"
echo "=============================================="
echo -e "${GREEN}Successful builds: ${SUCCESS_COUNT}${NC}"
echo -e "${RED}Failed builds: ${FAIL_COUNT}${NC}"

if [ ${FAIL_COUNT} -gt 0 ]; then
    echo ""
    echo "Failed services:"
    for failed in "${FAILED_SERVICES[@]}"; do
        echo -e "${RED}  - ${failed}${NC}"
    done
fi

echo ""
echo "=============================================="
echo "JAR files location:"
echo "=============================================="
for service in "${SERVICES[@]}"; do
    if [ -d "${BASE_DIR}/${service}/target" ]; then
        JAR_FILES=$(find "${BASE_DIR}/${service}/target" -name "*.jar" -not -name "*-sources.jar" -not -name "*-javadoc.jar" 2>/dev/null)
        if [ -n "$JAR_FILES" ]; then
            echo ""
            echo "${service}:"
            echo "$JAR_FILES" | while read jar; do
                SIZE=$(du -h "$jar" | cut -f1)
                echo "  - $(basename $jar) (${SIZE})"
                echo "    Path: $jar"
            done
        fi
    fi
done

echo ""
echo "=============================================="
echo "Build process completed!"
echo "=============================================="

exit 0

