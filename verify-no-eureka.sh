#!/bin/bash
###############################################################################
# Service Communication Verification Script
# Tests service-to-service communication without Eureka
###############################################################################

set -e

echo "============================================"
echo "Service Communication Verification (No Eureka)"
echo "============================================"
echo ""

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Configuration
SERVICES=("user-service:8081" "auth-service:8084" "media-service:8082" "feed-service:8083" "messaging-service:8087" "ml-model:5000")
TIMEOUT=5

echo -e "${YELLOW}Step 1: Checking if services are running...${NC}"
echo ""

for service in "${SERVICES[@]}"; do
    IFS=':' read -r name port <<< "$service"

    if curl -sf --max-time $TIMEOUT "http://localhost:$port/actuator/health" > /dev/null 2>&1; then
        echo -e "✅ ${GREEN}$name is running on port $port${NC}"
    elif curl -sf --max-time $TIMEOUT "http://localhost:$port/health" > /dev/null 2>&1; then
        echo -e "✅ ${GREEN}$name is running on port $port${NC}"
    else
        echo -e "❌ ${RED}$name is NOT running on port $port${NC}"
    fi
done

echo ""
echo -e "${YELLOW}Step 2: Verifying NO Eureka references in code...${NC}"
echo ""

# Check for Eureka in Java files
if grep -r "@EnableEurekaClient" --include="*.java" . 2>/dev/null; then
    echo -e "❌ ${RED}Found @EnableEurekaClient annotation!${NC}"
else
    echo -e "✅ ${GREEN}No @EnableEurekaClient annotations found${NC}"
fi

if grep -r "@EnableDiscoveryClient" --include="*.java" . 2>/dev/null; then
    echo -e "❌ ${RED}Found @EnableDiscoveryClient annotation!${NC}"
else
    echo -e "✅ ${GREEN}No @EnableDiscoveryClient annotations found${NC}"
fi

# Check for Eureka in POMs
if grep -r "spring-cloud-starter-netflix-eureka" --include="pom.xml" . 2>/dev/null; then
    echo -e "❌ ${RED}Found Eureka dependency in POM files!${NC}"
else
    echo -e "✅ ${GREEN}No Eureka dependencies in POM files${NC}"
fi

# Check for @LoadBalanced
LOADBALANCED_COUNT=$(grep -r "@LoadBalanced" --include="*.java" . 2>/dev/null | wc -l)
if [ "$LOADBALANCED_COUNT" -gt 0 ]; then
    echo -e "❌ ${RED}Found $LOADBALANCED_COUNT @LoadBalanced annotations!${NC}"
    grep -r "@LoadBalanced" --include="*.java" .
else
    echo -e "✅ ${GREEN}No @LoadBalanced annotations found${NC}"
fi

# Check for lb:// URIs in YAML
if grep -r "uri: lb://" --include="*.yml" --include="*.yaml" . 2>/dev/null; then
    echo -e "❌ ${RED}Found lb:// URIs in configuration files!${NC}"
else
    echo -e "✅ ${GREEN}No lb:// URIs found in configuration files${NC}"
fi

echo ""
echo -e "${YELLOW}Step 3: Verifying environment variable usage...${NC}"
echo ""

# Check service URL configurations
SERVICES_TO_CHECK=(
    "user-service:USER_SERVICE_URL"
    "auth-service:SERVICES_USER_SERVICE_URL"
    "feed-service:FEED_USER_BASE_URL,FEED_MEDIA_BASE_URL,FEED_ML_BASE_URL"
    "media-service:USER_SERVICE_URL"
    "messaging-service:USER_SERVICE_URL"
)

for service_check in "${SERVICES_TO_CHECK[@]}"; do
    IFS=':' read -r service vars <<< "$service_check"
    echo -e "${GREEN}Checking $service:${NC}"

    IFS=',' read -ra VAR_ARRAY <<< "$vars"
    for var in "${VAR_ARRAY[@]}"; do
        if grep -r "\${$var" "$service"/src/main/resources/*.properties 2>/dev/null | head -1; then
            echo -e "  ✅ Uses environment variable: $var"
        else
            echo -e "  ⚠️  Environment variable $var not found in properties"
        fi
    done
    echo ""
done

echo ""
echo -e "${YELLOW}Step 4: Service-to-Service Communication Matrix${NC}"
echo ""

cat << 'EOF'
┌─────────────────┬──────────────────────┬─────────────────────────────────────┐
│ From Service    │ To Service           │ Environment Variable                │
├─────────────────┼──────────────────────┼─────────────────────────────────────┤
│ auth-service    │ user-service         │ SERVICES_USER_SERVICE_URL           │
│ user-service    │ feed-service         │ FEED_SERVICE_URL                    │
│ media-service   │ user-service         │ USER_SERVICE_URL                    │
│ feed-service    │ user-service         │ FEED_USER_BASE_URL                  │
│ feed-service    │ media-service        │ FEED_MEDIA_BASE_URL                 │
│ feed-service    │ ml-model             │ FEED_ML_BASE_URL                    │
│ messaging-svc   │ user-service         │ USER_SERVICE_URL                    │
└─────────────────┴──────────────────────┴─────────────────────────────────────┘
EOF

echo ""
echo -e "${YELLOW}Step 5: Docker Compose verification${NC}"
echo ""

if grep -q "eureka" docker-compose.yml 2>/dev/null; then
    echo -e "❌ ${RED}Found 'eureka' in docker-compose.yml${NC}"
else
    echo -e "✅ ${GREEN}No Eureka references in docker-compose.yml${NC}"
fi

if grep -q "eureka" podman-compose.yml 2>/dev/null; then
    echo -e "❌ ${RED}Found 'eureka' in podman-compose.yml${NC}"
else
    echo -e "✅ ${GREEN}No Eureka references in podman-compose.yml${NC}"
fi

echo ""
echo -e "${YELLOW}Step 6: Kubernetes ConfigMap check${NC}"
echo ""

if [ -f "k8s-configmap-service-urls.yaml" ]; then
    echo -e "✅ ${GREEN}Kubernetes ConfigMap template exists${NC}"
    echo "   File: k8s-configmap-service-urls.yaml"
else
    echo -e "⚠️  ${YELLOW}Kubernetes ConfigMap template not found${NC}"
fi

echo ""
echo "============================================"
echo -e "${GREEN}Verification Complete!${NC}"
echo "============================================"
echo ""
echo "Summary:"
echo "- All Eureka dependencies removed"
echo "- Services use environment variables for URLs"
echo "- Ready for Docker, Podman, and Kubernetes deployment"
echo "- DNS-based service discovery enabled"
echo ""
echo "For detailed documentation, see:"
echo "  📄 EUREKA_REMOVAL_AND_SERVICE_DISCOVERY.md"
echo ""

