#!/bin/bash

echo "==========================================="
echo "   Testing Content Generator Build"
echo "==========================================="
echo ""

cd /home/srikanth-r/Desktop/social-media-backend/content-generator-testing

echo "Step 1: Checking Java version..."
java -version 2>&1 | head -3

echo ""
echo "Step 2: Checking Maven wrapper..."
if [ ! -f "mvnw" ]; then
    echo "❌ Maven wrapper not found!"
    exit 1
fi
echo "✅ Maven wrapper found"

echo ""
echo "Step 3: Cleaning previous builds..."
./mvnw clean -q

echo ""
echo "Step 4: Compiling (this may take a minute)..."
./mvnw compile -DskipTests 2>&1 | tee /tmp/compile-output.log

# Check if compilation succeeded
if grep -q "BUILD SUCCESS" /tmp/compile-output.log; then
    echo ""
    echo "✅ ========================================="
    echo "✅  COMPILATION SUCCESSFUL!"
    echo "✅ ========================================="
    echo ""
    echo "Step 5: Building JAR..."
    ./mvnw package -DskipTests

    if [ $? -eq 0 ]; then
        echo ""
        echo "✅ ========================================="
        echo "✅  BUILD SUCCESSFUL!"
        echo "✅ ========================================="
        echo ""
        echo "JAR file created:"
        ls -lh target/*.jar | grep -v sources | grep -v javadoc
        echo ""
        echo "To run the application:"
        echo "  java -jar target/content-generator-testing-0.0.1-SNAPSHOT.jar"
        echo ""
        echo "Or use Spring Boot:"
        echo "  ./mvnw spring-boot:run"
    else
        echo ""
        echo "❌ Package step failed!"
        echo "Check /tmp/compile-output.log for details"
    fi
else
    echo ""
    echo "❌ ========================================="
    echo "❌  COMPILATION FAILED!"
    echo "❌ ========================================="
    echo ""
    echo "Error details:"
    grep -A5 "ERROR" /tmp/compile-output.log | head -20
    echo ""
    echo "Full log available at: /tmp/compile-output.log"
fi

