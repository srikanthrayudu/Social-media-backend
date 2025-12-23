#!/bin/bash

echo "=========================================="
echo "Social Graph Service - Module Verification"
echo "=========================================="
echo ""

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Navigate to project root
cd /home/srikanth-r/Desktop/social-media-backend

echo "1. Checking if social-graph-service is in parent POM..."
if grep -q "<module>social-graph-service</module>" pom.xml; then
    echo -e "${GREEN}✅ social-graph-service is registered as a module${NC}"
else
    echo -e "${RED}❌ social-graph-service NOT found in parent POM${NC}"
    exit 1
fi

echo ""
echo "2. Checking social-graph-service pom.xml configuration..."
cd social-graph-service

if grep -q "spring-boot-starter-parent" pom.xml; then
    echo -e "${GREEN}✅ Spring Boot parent configured${NC}"
else
    echo -e "${RED}❌ Spring Boot parent NOT configured${NC}"
    exit 1
fi

if grep -q "<version>3.2.1</version>" pom.xml; then
    echo -e "${GREEN}✅ Using Spring Boot 3.2.1 (correct version)${NC}"
else
    echo -e "${YELLOW}⚠️  Spring Boot version may be incorrect${NC}"
fi

if grep -q "<java.version>21</java.version>" pom.xml; then
    echo -e "${GREEN}✅ Using Java 21 (correct version)${NC}"
else
    echo -e "${YELLOW}⚠️  Java version may be incorrect${NC}"
fi

echo ""
echo "3. Checking Java installation..."
if command -v java &> /dev/null; then
    java_version=$(java -version 2>&1 | head -1)
    echo -e "${GREEN}✅ Java installed: $java_version${NC}"
else
    echo -e "${RED}❌ Java NOT installed${NC}"
    exit 1
fi

echo ""
echo "4. Checking Maven installation..."
if command -v mvn &> /dev/null; then
    mvn_version=$(mvn -version 2>&1 | head -1)
    echo -e "${GREEN}✅ Maven installed: $mvn_version${NC}"
else
    echo -e "${RED}❌ Maven NOT installed${NC}"
    exit 1
fi

echo ""
echo "5. Checking source files..."
java_files=$(find src/main/java -name "*.java" 2>/dev/null | wc -l)
if [ $java_files -gt 0 ]; then
    echo -e "${GREEN}✅ Found $java_files Java source files${NC}"
else
    echo -e "${RED}❌ No Java source files found${NC}"
    exit 1
fi

echo ""
echo "6. Testing module compilation..."
echo "   Running: mvn clean compile -q"
if mvn clean compile -q -DskipTests 2>&1 | grep -q "BUILD SUCCESS"; then
    echo -e "${GREEN}✅ Module compiles successfully${NC}"
else
    echo -e "${RED}❌ Compilation failed${NC}"
    echo "   Run 'mvn clean compile' to see detailed errors"
    exit 1
fi

echo ""
echo "7. Verifying module in reactor build..."
cd ..
echo "   Checking reactor build order..."
if mvn validate -q 2>&1 | grep -q "social-graph-service"; then
    echo -e "${GREEN}✅ Module recognized in reactor build${NC}"
else
    echo -e "${YELLOW}⚠️  Module may not be in reactor build${NC}"
fi

echo ""
echo "=========================================="
echo -e "${GREEN}✅ Social Graph Service Module Configuration: VERIFIED${NC}"
echo "=========================================="
echo ""
echo "Module is ready! You can now:"
echo ""
echo "  • Build from root:"
echo "    cd /home/srikanth-r/Desktop/social-media-backend"
echo "    mvn clean install"
echo ""
echo "  • Build only social-graph-service:"
echo "    mvn clean install -pl social-graph-service"
echo ""
echo "  • Run the service:"
echo "    cd social-graph-service"
echo "    mvn spring-boot:run"
echo ""
echo "  • Check health:"
echo "    curl http://localhost:8083/actuator/health"
echo ""

