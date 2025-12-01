#!/bin/bash
echo "🔧 Rebuilding and Restarting User Service"
echo "=========================================="
echo ""
cd /home/srikanth-r/Desktop/social-media-backend
echo "📦 Step 1: Building JAR..."
cd user-service
./mvnw clean package -DskipTests
BUILD_STATUS=$?
if [ $BUILD_STATUS -ne 0 ]; then
    echo "❌ Build failed!"
    exit 1
fi
echo "✅ JAR built successfully"
echo ""
cd ..
echo "🐳 Step 2: Stopping old container..."
docker-compose stop user-service
docker-compose rm -f user-service
echo ""
echo "🔨 Step 3: Rebuilding Docker image..."
docker-compose build --no-cache user-service
echo ""
echo "🚀 Step 4: Starting user-service..."
docker-compose up -d user-service
echo ""
echo "⏳ Waiting for service to start..."
sleep 10
echo ""
echo "📊 Container Status:"
docker-compose ps user-service
echo ""
echo "📋 Recent Logs:"
docker-compose logs --tail=50 user-service
echo ""
echo "✅ Done! Check logs above for any errors."
echo ""
echo "To follow logs: docker-compose logs -f user-service"
echo "To check health: curl http://localhost:8082/actuator/health"
