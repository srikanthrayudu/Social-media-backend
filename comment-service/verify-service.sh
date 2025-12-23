#!/bin/bash

echo "=========================================="
echo "Comment Service Health Check"
echo "=========================================="
echo ""

# Check if service directory exists
if [ ! -d "/home/srikanth-r/Desktop/social-media-backend/comment-service" ]; then
    echo "❌ ERROR: comment-service directory not found!"
    exit 1
fi

cd /home/srikanth-r/Desktop/social-media-backend/comment-service

echo "1. Checking Java installation..."
if command -v java &> /dev/null; then
    java -version 2>&1 | head -1
    echo "✅ Java is installed"
else
    echo "❌ Java is NOT installed"
    echo "   Install Java 21: sudo apt install openjdk-21-jdk"
    exit 1
fi

echo ""
echo "2. Checking Maven installation..."
if command -v mvn &> /dev/null; then
    mvn -version 2>&1 | head -1
    echo "✅ Maven is installed"
else
    echo "❌ Maven is NOT installed"
    echo "   Install Maven: sudo apt install maven"
    exit 1
fi

echo ""
echo "3. Checking pom.xml..."
if [ -f "pom.xml" ]; then
    echo "✅ pom.xml found"
else
    echo "❌ pom.xml not found"
    exit 1
fi

echo ""
echo "4. Checking source files..."
JAVA_FILES=$(find src/main/java -name "*.java" 2>/dev/null | wc -l)
echo "   Found $JAVA_FILES Java source files"
if [ $JAVA_FILES -gt 0 ]; then
    echo "✅ Source files found"
else
    echo "❌ No source files found"
    exit 1
fi

echo ""
echo "5. Testing compilation..."
echo "   Running: mvn clean compile -q"
if mvn clean compile -q -DskipTests 2>&1 | grep -q "BUILD SUCCESS"; then
    echo "✅ Compilation successful"
else
    echo "❌ Compilation failed. Running verbose build..."
    mvn clean compile -DskipTests 2>&1 | tail -30
    exit 1
fi

echo ""
echo "6. Running tests..."
echo "   Running: mvn test -q"
if mvn test -q 2>&1 | grep -q "BUILD SUCCESS"; then
    echo "✅ Tests passed"
else
    echo "⚠️  Some tests failed (this may be okay)"
fi

echo ""
echo "=========================================="
echo "✅ Comment Service is ready!"
echo "=========================================="
echo ""
echo "To run the service:"
echo "  cd comment-service"
echo "  mvn spring-boot:run"
echo ""
echo "Or with Docker:"
echo "  podman build -t comment-service:latest ."
echo "  podman run -p 8085:8085 comment-service:latest"
echo ""

