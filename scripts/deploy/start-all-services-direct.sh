#!/bin/bash

# Start all services using plain podman commands
# This bypasses podman-compose dependency issues

cd /home/srikanth-r/Desktop/social-media-backend

echo "🚀 Starting all application services..."
echo ""

# Check if network exists
podman network exists social-network || podman network create social-network

# Auth Service
echo "Starting auth-service..."
podman run -d --name auth-service \
  --network social-network \
  -p 8084:8084 \
  -e SPRING_PROFILES_ACTIVE=container \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://postgres-auth:5432/authdb \
  -e SPRING_DATASOURCE_USERNAME=postgres \
  -e SPRING_DATASOURCE_PASSWORD=postgres \
  -e REDIS_HOST=redis \
  -e REDIS_PORT=6379 \
  -e RABBITMQ_HOST=rabbitmq \
  -e RABBITMQ_PORT=5672 \
  -e RABBITMQ_USERNAME=guest \
  -e RABBITMQ_PASSWORD=guest \
  -e AUTH_JWT_SECRET=a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ \
  -e USER_SERVICE_URL=http://user-service:8081 \
  --restart unless-stopped \
  localhost/social-media-backend_auth-service:latest

# User Service
echo "Starting user-service..."
podman run -d --name user-service \
  --network social-network \
  -p 8081:8081 \
  -e SPRING_PROFILES_ACTIVE=container \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://postgres-user:5432/userdb \
  -e SPRING_DATASOURCE_USERNAME=postgres \
  -e SPRING_DATASOURCE_PASSWORD=postgres \
  -e REDIS_HOST=redis \
  -e REDIS_PORT=6379 \
  -e RABBITMQ_HOST=rabbitmq \
  -e RABBITMQ_PORT=5672 \
  -e RABBITMQ_USERNAME=guest \
  -e RABBITMQ_PASSWORD=guest \
  -e AUTH_JWT_SECRET=a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ \
  -e AUTH_SERVICE_URL=http://auth-service:8084 \
  --restart unless-stopped \
  localhost/social-media-backend_user-service:latest

# Media Service
echo "Starting media-service..."
podman run -d --name media-service \
  --network social-network \
  -p 8082:8082 \
  -e SPRING_PROFILES_ACTIVE=container \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://postgres-media:5432/mediadb \
  -e SPRING_DATASOURCE_USERNAME=postgres \
  -e SPRING_DATASOURCE_PASSWORD=postgres \
  -e REDIS_HOST=redis \
  -e REDIS_PORT=6379 \
  -e RABBITMQ_HOST=rabbitmq \
  -e RABBITMQ_PORT=5672 \
  -e RABBITMQ_USERNAME=guest \
  -e RABBITMQ_PASSWORD=guest \
  -e AUTH_JWT_SECRET=a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ \
  -e USER_SERVICE_URL=http://user-service:8081 \
  -e MEDIA_S3_SIMULATE=false \
  -e MEDIA_S3_ENDPOINT=http://minio:9000 \
  -e MEDIA_S3_ACCESS_KEY=minioadmin \
  -e MEDIA_S3_SECRET_KEY=minioadmin \
  -e MEDIA_S3_BUCKET_NAME=media-files \
  -e MEDIA_S3_POSTS_BUCKET_NAME=post-files \
  -e MEDIA_S3_REGION=us-east-1 \
  --restart unless-stopped \
  localhost/social-media-backend_media-service:latest

# Feed Service
echo "Starting feed-service..."
podman run -d --name feed-service \
  --network social-network \
  -p 8083:8083 \
  -e SPRING_PROFILES_ACTIVE=container \
  -e REDIS_HOST=redis \
  -e REDIS_PORT=6379 \
  -e RABBITMQ_HOST=rabbitmq \
  -e RABBITMQ_PORT=5672 \
  -e RABBITMQ_USERNAME=guest \
  -e RABBITMQ_PASSWORD=guest \
  -e AUTH_JWT_SECRET=a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ \
  -e FEED_USER_BASE_URL=http://user-service:8081 \
  -e FEED_MEDIA_BASE_URL=http://media-service:8082 \
  -e FEED_ML_BASE_URL=http://ml-model-v1:5000 \
  --restart unless-stopped \
  localhost/social-media-backend_feed-service:latest

# Comment Service
echo "Starting comment-service..."
podman run -d --name comment-service \
  --network social-network \
  -p 8085:8085 \
  -e SPRING_PROFILES_ACTIVE=container \
  -e SPRING_DATA_MONGODB_URI=mongodb://admin:admin123@mongodb:27017/commentdb?authSource=admin \
  -e REDIS_HOST=redis \
  -e REDIS_PORT=6379 \
  -e RABBITMQ_HOST=rabbitmq \
  -e RABBITMQ_PORT=5672 \
  -e RABBITMQ_USERNAME=guest \
  -e RABBITMQ_PASSWORD=guest \
  -e AUTH_JWT_SECRET=a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ \
  -e USER_SERVICE_URL=http://user-service:8081 \
  --restart unless-stopped \
  localhost/social-media-backend_comment-service:latest

# Social Graph Service
echo "Starting social-graph-service..."
podman run -d --name social-graph-service \
  --network social-network \
  -p 8086:8086 \
  -e SPRING_PROFILES_ACTIVE=container \
  -e SPRING_DATA_MONGODB_URI=mongodb://admin:admin123@mongodb:27017/socialgraphdb?authSource=admin \
  -e REDIS_HOST=redis \
  -e REDIS_PORT=6379 \
  -e RABBITMQ_HOST=rabbitmq \
  -e RABBITMQ_PORT=5672 \
  -e RABBITMQ_USERNAME=guest \
  -e RABBITMQ_PASSWORD=guest \
  -e AUTH_JWT_SECRET=a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ \
  -e USER_SERVICE_URL=http://user-service:8081 \
  --restart unless-stopped \
  localhost/social-media-backend_social-graph-service:latest

# Messaging Service
echo "Starting messaging-service..."
podman run -d --name messaging-service \
  --network social-network \
  -p 8087:8087 \
  -e SPRING_PROFILES_ACTIVE=container \
  -e SPRING_DATA_MONGODB_URI=mongodb://admin:admin123@mongodb:27017/messagingdb?authSource=admin \
  -e REDIS_HOST=redis \
  -e REDIS_PORT=6379 \
  -e RABBITMQ_HOST=rabbitmq \
  -e RABBITMQ_PORT=5672 \
  -e RABBITMQ_USERNAME=guest \
  -e RABBITMQ_PASSWORD=guest \
  -e AUTH_JWT_SECRET=a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ \
  -e USER_SERVICE_URL=http://user-service:8081 \
  --restart unless-stopped \
  localhost/social-media-backend_messaging-service:latest

# API Gateway
echo "Starting api-gateway..."
podman run -d --name api-gateway \
  --network social-network \
  -p 8000:8000 \
  -e SPRING_PROFILES_ACTIVE=container \
  -e AUTH_JWT_SECRET=a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ \
  -e AUTH_SERVICE_URL=http://auth-service:8084 \
  -e USER_SERVICE_URL=http://user-service:8081 \
  -e MEDIA_SERVICE_URL=http://media-service:8082 \
  -e FEED_SERVICE_URL=http://feed-service:8083 \
  -e COMMENT_SERVICE_URL=http://comment-service:8085 \
  -e SOCIAL_GRAPH_SERVICE_URL=http://social-graph-service:8086 \
  -e MESSAGING_SERVICE_URL=http://messaging-service:8087 \
  --restart unless-stopped \
  localhost/social-media-backend_api-gateway:latest

echo ""
echo "✅ All services started!"
echo ""
echo "Waiting 60 seconds for services to initialize..."
sleep 60

echo ""
echo "=== Container Status ==="
podman ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}" | grep -E "NAME|service|gateway|model|postgres|redis|mongo|minio|rabbit"

echo ""
echo "=== Health Checks ==="
echo -n "Auth Service (8084): "
curl -s http://localhost:8084/actuator/health 2>/dev/null | grep -o '"status":"[^"]*"' || echo "NOT READY"

echo -n "User Service (8081): "
curl -s http://localhost:8081/actuator/health 2>/dev/null | grep -o '"status":"[^"]*"' || echo "NOT READY"

echo -n "Media Service (8082): "
curl -s http://localhost:8082/actuator/health 2>/dev/null | grep -o '"status":"[^"]*"' || echo "NOT READY"

echo -n "Feed Service (8083): "
curl -s http://localhost:8083/actuator/health 2>/dev/null | grep -o '"status":"[^"]*"' || echo "NOT READY"

echo -n "Comment Service (8085): "
curl -s http://localhost:8085/actuator/health 2>/dev/null | grep -o '"status":"[^"]*"' || echo "NOT READY"

echo -n "Social Graph (8086): "
curl -s http://localhost:8086/actuator/health 2>/dev/null | grep -o '"status":"[^"]*"' || echo "NOT READY"

echo -n "Messaging (8087): "
curl -s http://localhost:8087/actuator/health 2>/dev/null | grep -o '"status":"[^"]*"' || echo "NOT READY"

echo -n "API Gateway (8000): "
curl -s http://localhost:8000/actuator/health 2>/dev/null | grep -o '"status":"[^"]*"' || echo "NOT READY"

echo ""
echo ""
echo "🎉 Setup complete! All services should be running."
echo ""
echo "If any service shows 'NOT READY', wait a bit longer and check again."
echo "Use 'podman logs <service-name>' to check logs if needed."

