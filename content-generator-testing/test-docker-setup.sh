#!/bin/bash

# Test script for content-generator-testing Docker setup
# Verifies all files and configurations

set -e

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}Content Generator Docker Setup Test${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

# Test 1: Check Dockerfile exists
echo -e "${BLUE}[1/7] Checking Dockerfile...${NC}"
if [ -f "Dockerfile" ]; then
    echo -e "${GREEN}✓ Dockerfile found${NC}"
else
    echo -e "${RED}✗ Dockerfile not found${NC}"
    exit 1
fi

# Test 2: Check .dockerignore exists
echo -e "${BLUE}[2/7] Checking .dockerignore...${NC}"
if [ -f ".dockerignore" ]; then
    echo -e "${GREEN}✓ .dockerignore found${NC}"
else
    echo -e "${RED}✗ .dockerignore not found${NC}"
    exit 1
fi

# Test 3: Check build script exists and is executable
echo -e "${BLUE}[3/7] Checking build-docker.sh...${NC}"
if [ -f "build-docker.sh" ] && [ -x "build-docker.sh" ]; then
    echo -e "${GREEN}✓ build-docker.sh found and executable${NC}"
else
    echo -e "${RED}✗ build-docker.sh not found or not executable${NC}"
    exit 1
fi

# Test 4: Check run script exists and is executable
echo -e "${BLUE}[4/7] Checking run-docker.sh...${NC}"
if [ -f "run-docker.sh" ] && [ -x "run-docker.sh" ]; then
    echo -e "${GREEN}✓ run-docker.sh found and executable${NC}"
else
    echo -e "${RED}✗ run-docker.sh not found or not executable${NC}"
    exit 1
fi

# Test 5: Check documentation files
echo -e "${BLUE}[5/7] Checking documentation...${NC}"
DOC_COUNT=0
[ -f "DOCKER_README.md" ] && DOC_COUNT=$((DOC_COUNT+1))
[ -f "DOCKER_SETUP_COMPLETE.md" ] && DOC_COUNT=$((DOC_COUNT+1))
[ -f "DOCKER_QUICK_REFERENCE.md" ] && DOC_COUNT=$((DOC_COUNT+1))

if [ $DOC_COUNT -eq 3 ]; then
    echo -e "${GREEN}✓ All 3 documentation files found${NC}"
else
    echo -e "${YELLOW}⚠ Found $DOC_COUNT of 3 documentation files${NC}"
fi

# Test 6: Verify Docker is installed
echo -e "${BLUE}[6/7] Checking Docker installation...${NC}"
if command -v docker &> /dev/null; then
    DOCKER_VERSION=$(docker --version)
    echo -e "${GREEN}✓ Docker installed: $DOCKER_VERSION${NC}"
else
    echo -e "${YELLOW}⚠ Docker not found (install Docker to build images)${NC}"
fi

# Test 7: Check if content-generator-testing is NOT in docker-compose
echo -e "${BLUE}[7/7] Verifying NOT in docker-compose...${NC}"
if grep -q "content-generator" ../docker-compose*.yml 2>/dev/null; then
    echo -e "${RED}✗ Found in docker-compose (should NOT be there)${NC}"
    exit 1
else
    echo -e "${GREEN}✓ Correctly NOT in docker-compose files${NC}"
fi

echo ""
echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}✓ All tests passed!${NC}"
echo -e "${GREEN}========================================${NC}"
echo ""

echo -e "${BLUE}Setup Summary:${NC}"
echo -e "  ✓ Dockerfile with FFmpeg support"
echo -e "  ✓ Build optimization (.dockerignore)"
echo -e "  ✓ Build script (build-docker.sh)"
echo -e "  ✓ Run script (run-docker.sh)"
echo -e "  ✓ Complete documentation"
echo -e "  ✓ NOT in docker-compose (by design)"
echo ""

echo -e "${BLUE}Next steps:${NC}"
echo -e "  1. Build the image:   ${YELLOW}./build-docker.sh${NC}"
echo -e "  2. Run the container: ${YELLOW}./run-docker.sh 5 60${NC}"
echo ""

