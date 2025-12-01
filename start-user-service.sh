#!/bin/bash
echo "🚀 Starting User Service Container"
NETWORK=$(docker network ls --format "{{.Name}}" | grep -E "social.*default" | head -1)
if [ -z "$NETWORK" ]; then
    NETWORK="social-media-backend_default"
    docker network create $NETWORK 2>/dev/null || true
fi
echo "📡 Using network: $NETWORK"
docker rm -f user-service 2>/dev/null || true
docker run -d \
  --name user-service \
  --network $NETWORK \
  -p 8081:8081 \
  -e SPRING_PROFILES_ACTIVE=docker \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://postgres-user:5432/userdb \
  -e SPRING_DATASOURCE_USERNAME=postgres \
  -e SPRING_DATASOURCE_PASSWORD=postgres \
  -e EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE=http://eureka-server:8761/eureka/ \
  -e SPRING_DATA_REDIS_HOST=redis \
  -e SPRING_DATA_REDIS_PORT=6379 \
  -e APP_SECURITY_ENABLED=false \
  -e AUTH_JWT_SECRET=your-secret-key-must-be-at-least-256-bits-long-for-HS256-algorithm-to-work-properly \
  social-media-backend_user-service:latest
sleep 10
echo "Container Status:"
docker ps | grep user-service
echo ""
echo "Recent Logs:"
docker logs --tail=50 user-service
