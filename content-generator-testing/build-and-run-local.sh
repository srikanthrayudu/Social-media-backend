#!/bin/bash

echo "========================================="
echo "   Content Generator Testing - Build & Run"
echo "========================================="
echo ""

cd /home/srikanth-r/Desktop/social-media-backend/content-generator-testing

echo "Step 1: Checking prerequisites..."
if [ ! -f "pom.xml" ]; then
    echo "❌ pom.xml not found!"
    exit 1
fi

echo "✅ Found pom.xml"
echo ""

echo "Step 2: Building the application..."
echo "This may take a few minutes on first run..."
./mvnw clean package -DskipTests

if [ $? -ne 0 ]; then
    echo ""
    echo "❌ Build failed!"
    exit 1
fi

echo ""
echo "✅ Build successful!"
echo ""

echo "Step 3: Finding the JAR file..."
JAR_FILE=$(find target -name "*.jar" -not -name "*-sources.jar" | head -1)

if [ -z "$JAR_FILE" ]; then
    echo "❌ No JAR file found in target directory!"
    exit 1
fi

echo "✅ Found JAR: $JAR_FILE"
echo ""

echo "Step 4: Running the application..."
echo ""
echo "========================================="
echo "   Application Starting..."
echo "========================================="
echo ""

java -jar "$JAR_FILE"

# Alternative: Use Maven Spring Boot plugin
# ./mvnw spring-boot:run

