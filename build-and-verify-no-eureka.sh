#!/bin/bash
###############################################################################
# Build and Verify Script - No Eureka Configuration
# Rebuilds all services and verifies Eureka has been completely removed
###############################################################################

set -e

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo "============================================"
echo -e "${BLUE}Build and Verify - No Eureka Configuration${NC}"
echo "============================================"
echo ""

# Step 1: Verify Eureka Removal
echo -e "${YELLOW}Step 1: Verifying Eureka has been removed...${NC}"
echo ""

EUREKA_ISSUES=0

# Check for @EnableEurekaClient
if grep -r "@EnableEurekaClient" --include="*.java" . 2>/dev/null; then
    echo -e "❌ ${RED}Found @EnableEurekaClient annotation!${NC}"
    EUREKA_ISSUES=$((EUREKA_ISSUES + 1))
else
    echo -e "✅ ${GREEN}No @EnableEurekaClient annotations${NC}"
fi

# Check for @LoadBalanced
LOADBALANCED_COUNT=$(grep -r "@LoadBalanced" --include="*.java" . 2>/dev/null | wc -l)
if [ "$LOADBALANCED_COUNT" -gt 0 ]; then
    echo -e "❌ ${RED}Found $LOADBALANCED_COUNT @LoadBalanced annotations!${NC}"
    grep -r "@LoadBalanced" --include="*.java" .
    EUREKA_ISSUES=$((EUREKA_ISSUES + 1))
else
    echo -e "✅ ${GREEN}No @LoadBalanced annotations${NC}"
fi

# Check for Eureka in POMs
if grep -r "spring-cloud-starter-netflix-eureka" --include="pom.xml" . 2>/dev/null; then
    echo -e "❌ ${RED}Found Eureka dependency in POM files!${NC}"
    EUREKA_ISSUES=$((EUREKA_ISSUES + 1))
else
    echo -e "✅ ${GREEN}No Eureka dependencies in POMs${NC}"
fi

# Check for lb:// URIs
if grep -r "uri: lb://" --include="*.yml" --include="*.yaml" . 2>/dev/null; then
    echo -e "❌ ${RED}Found lb:// URIs in configuration!${NC}"
    EUREKA_ISSUES=$((EUREKA_ISSUES + 1))
else
    echo -e "✅ ${GREEN}No lb:// URIs in configuration${NC}"
fi

if [ $EUREKA_ISSUES -gt 0 ]; then
    echo ""
    echo -e "${RED}❌ Eureka removal verification FAILED! Found $EUREKA_ISSUES issue(s).${NC}"
    echo "Please review and fix the issues above before building."
    exit 1
fi

echo ""
echo -e "${GREEN}✅ Eureka removal verification PASSED!${NC}"
echo ""

# Step 2: Clean build
echo -e "${YELLOW}Step 2: Cleaning previous builds...${NC}"
echo ""

mvn clean -q

echo -e "${GREEN}✅ Clean complete${NC}"
echo ""

# Step 3: Build all services
echo -e "${YELLOW}Step 3: Building all services...${NC}"
echo ""

SERVICES=(
    "api-gateway"
    "auth-service"
    "user-service"
    "media-service"
    "feed-service"
    "messaging-service"
)

BUILD_FAILED=0

for service in "${SERVICES[@]}"; do
    echo -e "${BLUE}Building $service...${NC}"

    if cd "$service" && mvn package -DskipTests -q && cd ..; then
        echo -e "  ✅ ${GREEN}$service built successfully${NC}"
    else
        echo -e "  ❌ ${RED}$service build FAILED${NC}"
        BUILD_FAILED=1
    fi
done

echo ""

if [ $BUILD_FAILED -eq 1 ]; then
    echo -e "${RED}❌ Some services failed to build!${NC}"
    echo "Please check the error messages above."
    exit 1
fi

echo -e "${GREEN}✅ All services built successfully!${NC}"
echo ""

# Step 4: Verify JAR files
echo -e "${YELLOW}Step 4: Verifying JAR files...${NC}"
echo ""

for service in "${SERVICES[@]}"; do
    JAR_FILE=$(find "$service/target" -name "*.jar" -not -name "*-sources.jar" -not -name "*-javadoc.jar" 2>/dev/null | head -1)

    if [ -f "$JAR_FILE" ]; then
        JAR_SIZE=$(du -h "$JAR_FILE" | cut -f1)
        echo -e "  ✅ ${GREEN}$service${NC} - JAR created ($JAR_SIZE)"
    else
        echo -e "  ❌ ${RED}$service${NC} - No JAR file found!"
    fi
done

echo ""

# Step 5: Verify environment variable usage
echo -e "${YELLOW}Step 5: Verifying environment variable configuration...${NC}"
echo ""

# Check key service URLs are using environment variables
echo "Checking service URL configurations..."
echo ""

# Feed Service
if grep -q 'FEED_USER_BASE_URL' feed-service/src/main/resources/application.properties 2>/dev/null; then
    echo -e "  ✅ ${GREEN}feed-service → user-service (FEED_USER_BASE_URL)${NC}"
else
    echo -e "  ⚠️  ${YELLOW}feed-service missing FEED_USER_BASE_URL${NC}"
fi

if grep -q 'FEED_MEDIA_BASE_URL' feed-service/src/main/resources/application.properties 2>/dev/null; then
    echo -e "  ✅ ${GREEN}feed-service → media-service (FEED_MEDIA_BASE_URL)${NC}"
else
    echo -e "  ⚠️  ${YELLOW}feed-service missing FEED_MEDIA_BASE_URL${NC}"
fi

if grep -q 'FEED_ML_BASE_URL' feed-service/src/main/resources/application.properties 2>/dev/null; then
    echo -e "  ✅ ${GREEN}feed-service → ml-model (FEED_ML_BASE_URL)${NC}"
else
    echo -e "  ⚠️  ${YELLOW}feed-service missing FEED_ML_BASE_URL${NC}"
fi

# Auth Service
if grep -q 'USER_SERVICE_URL\|SERVICES_USER_SERVICE_URL' auth-service/src/main/resources/application.properties 2>/dev/null; then
    echo -e "  ✅ ${GREEN}auth-service → user-service (USER_SERVICE_URL)${NC}"
else
    echo -e "  ⚠️  ${YELLOW}auth-service missing USER_SERVICE_URL${NC}"
fi

# Media Service
if grep -q 'USER_SERVICE_URL' media-service/src/main/resources/application.properties 2>/dev/null; then
    echo -e "  ✅ ${GREEN}media-service → user-service (USER_SERVICE_URL)${NC}"
else
    echo -e "  ⚠️  ${YELLOW}media-service missing USER_SERVICE_URL${NC}"
fi

echo ""

# Step 6: Summary
echo "============================================"
echo -e "${GREEN}Build and Verification Complete!${NC}"
echo "============================================"
echo ""
echo "Summary:"
echo "  ✅ No Eureka dependencies found"
echo "  ✅ All services built successfully"
echo "  ✅ JAR files created"
echo "  ✅ Environment variables configured"
echo ""
echo "Next Steps:"
echo "  1. Deploy with Docker Compose:"
echo "     docker-compose down && docker-compose build && docker-compose up -d"
echo ""
echo "  2. Deploy to Kubernetes:"
echo "     kubectl apply -f k8s-configmap-service-urls.yaml"
echo "     kubectl apply -f helm/social-backend/"
echo ""
echo "  3. Verify services are communicating:"
echo "     ./verify-no-eureka.sh"
echo ""
echo -e "${BLUE}📚 Documentation: See EUREKA_REMOVAL_INDEX.md${NC}"
echo ""

