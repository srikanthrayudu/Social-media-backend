#!/bin/bash

echo "=========================================="
echo "🚀 Starting Comment Service"
echo "=========================================="
echo ""

# Navigate to comment service directory
cd "$(dirname "$0")"

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "❌ Java is not installed!"
    echo "   Install Java 21: sudo apt install openjdk-21-jdk"
    exit 1
fi

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "❌ Maven is not installed!"
    echo "   Install Maven: sudo apt install maven"
    exit 1
fi

echo "✅ Java version:"
java -version 2>&1 | head -1

echo ""
echo "✅ Maven version:"
mvn -version 2>&1 | head -1

echo ""
echo "📦 Building the service..."
echo "   This may take a few minutes on first run..."
echo ""

# Build the service
if mvn clean package -DskipTests -q; then
    echo "✅ Build successful!"
else
    echo "❌ Build failed. Run 'mvn clean package' to see detailed errors."
    exit 1
fi

echo ""
echo "🚀 Starting Comment Service on port 8085..."
echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Service will start in a few seconds..."
echo ""
echo "📌 API Endpoints:"
echo "   POST   http://localhost:8085/api/v1/comments"
echo "   GET    http://localhost:8085/api/v1/posts/{postId}/comments"
echo "   GET    http://localhost:8085/api/v1/comments/{id}"
echo "   PUT    http://localhost:8085/api/v1/comments/{id}"
echo "   DELETE http://localhost:8085/api/v1/comments/{id}"
echo ""
echo "📊 Monitoring:"
echo "   Health: http://localhost:8085/actuator/health"
echo "   Info:   http://localhost:8085/actuator/info"
echo ""
echo "🛑 To stop: Press Ctrl+C"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

# Run the service
mvn spring-boot:run

