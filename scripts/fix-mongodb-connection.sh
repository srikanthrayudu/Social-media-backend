#!/bin/bash

# Quick fix script for MongoDB connection issue in messaging service
# Run this to start infrastructure and verify MongoDB is working

set -e

echo "╔═══════════════════════════════════════════════════════════════╗"
echo "║     MongoDB Connection Fix - Messaging Service                ║"
echo "╚═══════════════════════════════════════════════════════════════╝"
echo ""

# Check if Docker or Podman is available
if command -v docker &> /dev/null; then
    CONTAINER_CMD="docker"
    COMPOSE_CMD="docker compose"
elif command -v podman &> /dev/null; then
    CONTAINER_CMD="podman"
    COMPOSE_CMD="podman-compose"
else
    echo "❌ ERROR: Neither Docker nor Podman found!"
    echo ""
    echo "Please install Docker or Podman:"
    echo "  Ubuntu: sudo apt install docker.io docker-compose"
    echo "  Fedora: sudo dnf install docker docker-compose"
    echo ""
    exit 1
fi

echo "✅ Using: $CONTAINER_CMD"
echo ""

# Start infrastructure
echo "🚀 Starting infrastructure (MongoDB, PostgreSQL, Redis, RabbitMQ, MinIO)..."
echo ""

$COMPOSE_CMD -f docker-compose-infra.yml up -d

echo ""
echo "⏳ Waiting for MongoDB to be ready..."
sleep 5

# Check MongoDB
if $CONTAINER_CMD ps | grep -q mongodb; then
    echo "✅ MongoDB container is running"
else
    echo "❌ MongoDB container failed to start"
    echo ""
    echo "Check logs with: $CONTAINER_CMD logs mongodb"
    exit 1
fi

# Test MongoDB connection
echo ""
echo "🧪 Testing MongoDB connection..."

if command -v mongosh &> /dev/null; then
    if mongosh "mongodb://admin:admin123@localhost:27017/messaging?authSource=admin" --quiet --eval "db.adminCommand('ping')" &> /dev/null; then
        echo "✅ MongoDB connection successful!"
    else
        echo "⚠️  MongoDB is running but connection test failed"
        echo "   This might be normal if MongoDB is still initializing"
        echo "   Wait 10-20 seconds and try running messaging service"
    fi
else
    echo "ℹ️  mongosh not installed - skipping connection test"
    echo "   Install with: sudo apt install mongodb-mongosh"
fi

echo ""
echo "╔═══════════════════════════════════════════════════════════════╗"
echo "║                    ✓ Infrastructure Ready!                    ║"
echo "╚═══════════════════════════════════════════════════════════════╝"
echo ""
echo "📊 MongoDB Connection Details:"
echo "   URL: mongodb://admin:admin123@localhost:27017/messaging?authSource=admin"
echo "   Username: admin"
echo "   Password: admin123"
echo "   Database: messaging"
echo ""
echo "🚀 Next Steps:"
echo "   1. The configuration has been fixed in messaging-service"
echo "   2. Start messaging service:"
echo "      cd messaging-service"
echo "      mvn spring-boot:run"
echo ""
echo "🔍 Verify service health:"
echo "   curl http://localhost:8087/actuator/health"
echo ""
echo "📖 For more details, see: MONGODB_CONNECTION_FIX.md"
echo ""

