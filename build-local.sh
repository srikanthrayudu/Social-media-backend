#!/bin/bash

# Local Build Script - Builds all services using local JDK and Python
# This avoids Docker Hub timeout issues by using system-installed tools

set -e

echo "=========================================="
echo "Building Services with Local JDK & Python"
echo "=========================================="
echo ""

# Check for JDK
if [ -z "$JAVA_HOME" ] || [ ! -d "$JAVA_HOME" ]; then
    # Try common locations
    if [ -d "/lib/jvm/jdk-25" ]; then
        export JAVA_HOME=/lib/jvm/jdk-25
    elif [ -d "$HOME/.sdkman/candidates/java/current" ]; then
        export JAVA_HOME=$HOME/.sdkman/candidates/java/current
    elif [ -d "/opt/jdk-25" ]; then
        export JAVA_HOME=/opt/jdk-25
    else
        echo "❌ Error: JAVA_HOME not set and JDK not found"
        echo "Please set JAVA_HOME to your JDK location"
        exit 1
    fi
fi

echo "✅ Found JDK at $JAVA_HOME"

# Check for Python
if ! command -v python3 &> /dev/null; then
    echo "❌ Error: python3 not found"
    exit 1
fi

PYTHON_VERSION=$(python3 --version)
echo "✅ Found $PYTHON_VERSION"

# Check for Maven
if ! command -v mvn &> /dev/null; then
    echo "⚠️  Maven not found. Installing..."
    sudo apt-get update -qq
    sudo apt-get install -y maven
    echo "✅ Maven installed"
fi

echo "✅ Maven version: $(mvn --version | head -1)"
echo ""

# Export variables (already set above)
export PATH=$JAVA_HOME/bin:$PATH

# Java services to build
JAVA_SERVICES="eureka-server api-gateway auth-service user-service media-service feed-service messaging-service"

echo "=========================================="
echo "Building Java Services Locally"
echo "=========================================="
echo ""

BUILD_SUCCESS=0
BUILD_FAILED=0

for service in $JAVA_SERVICES; do
    echo "📦 Building $service..."
    cd "$service"

    if [ -f "pom.xml" ]; then
        # Build with Maven using local JDK
        if mvn clean package -DskipTests -q; then
            echo "✅ $service built successfully"
            # Verify JAR was created
            if ls target/*.jar 1> /dev/null 2>&1; then
                JAR_FILE=$(ls target/*.jar | head -1)
                JAR_SIZE=$(du -h "$JAR_FILE" | cut -f1)
                echo "   → JAR: $JAR_FILE ($JAR_SIZE)"
                BUILD_SUCCESS=$((BUILD_SUCCESS + 1))
            fi
        else
            echo "❌ $service build failed"
            BUILD_FAILED=$((BUILD_FAILED + 1))
        fi
    fi

    cd ..
    echo ""
done

echo "=========================================="
echo "Building Python ML Model"
echo "=========================================="
echo ""

cd ml-model

# Install Python dependencies locally
if [ -f "requirements.txt" ]; then
    echo "📦 Installing Python dependencies..."
    if pip3 install --user -r requirements.txt -q; then
        echo "✅ Python dependencies installed"
        BUILD_SUCCESS=$((BUILD_SUCCESS + 1))
    else
        echo "⚠️  Warning: Some Python dependencies may have failed"
        BUILD_FAILED=$((BUILD_FAILED + 1))
    fi
fi

cd ..

echo ""
echo "=========================================="
echo "Build Summary"
echo "=========================================="
echo ""
echo "✅ Successful: $BUILD_SUCCESS"
if [ $BUILD_FAILED -gt 0 ]; then
    echo "❌ Failed: $BUILD_FAILED"
fi
echo ""
echo "All services built using:"
echo "  - JDK: $JAVA_HOME"
echo "  - Python: $(which python3)"
echo ""
echo "📁 JAR files created in: */target/*.jar"
echo ""
echo "Next steps:"
echo "  1. Start databases: docker compose up -d postgres-auth postgres-user postgres-media mongodb redis minio"
echo "  2. Run services locally OR"
echo "  3. Use docker compose with local build: docker compose -f docker-compose.local.yml up -d"
echo ""

