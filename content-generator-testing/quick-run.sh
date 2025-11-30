#!/bin/bash

# Simple script to run content-generator-testing
# This handles the build and run in one step

echo "================================================"
echo "  Content Generator Testing - Quick Run"
echo "================================================"
echo ""

# Change to project directory
cd "$(dirname "$0")"

# Check Java version
echo "Checking Java version..."
JAVA_VERSION=$(java -version 2>&1 | head -1 | cut -d'"' -f2 | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt "17" ]; then
    echo "❌ Error: Java 17 or higher required"
    echo "Current version: $(java -version 2>&1 | head -1)"
    exit 1
fi
echo "✅ Java version OK"
echo ""

# Check if services are running
echo "Checking required services..."
echo "  - API Gateway (8080): $(curl -s http://localhost:8080/actuator/health > /dev/null 2>&1 && echo '✅ Running' || echo '❌ Not running')"
echo "  - Auth Service (8084): $(curl -s http://localhost:8084/actuator/health > /dev/null 2>&1 && echo '✅ Running' || echo '❌ Not running')"
echo "  - Media Service (8082): $(curl -s http://localhost:8082/actuator/health > /dev/null 2>&1 && echo '✅ Running' || echo '❌ Not running')"
echo ""
read -p "Continue anyway? (y/n) " -n 1 -r
echo ""
if [[ ! $REPLY =~ ^[Yy]$ ]]; then
    echo "Exiting..."
    echo ""
    echo "To start services, run:"
    echo "  cd /home/srikanth-r/Desktop/social-media-backend"
    echo "  docker compose up -d"
    exit 1
fi

# Build and run
echo ""
echo "Building and running..."
echo "This may take a few minutes on first run..."
echo ""

# Use Maven Spring Boot plugin for simplicity
./mvnw spring-boot:run -Dspring-boot.run.arguments="--contentgen.enabled=true --contentgen.count=5"

echo ""
echo "================================================"
echo "  Content Generator Finished"
echo "================================================"

