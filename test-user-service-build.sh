#!/bin/bash
cd /home/srikanth-r/Desktop/social-media-backend/user-service
echo "Building user-service..."
./mvnw clean package -DskipTests
echo "Build exit code: $?"
ls -lh target/*.jar 2>/dev/null || echo "No JAR found"

