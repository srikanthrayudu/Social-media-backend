#!/bin/bash
# Quick command to run content-generator-testing after permanent sync setup

echo "╔══════════════════════════════════════════════════════════════╗"
echo "║         Running Content-Generator Testing                   ║"
echo "╚══════════════════════════════════════════════════════════════╝"
echo ""

# Check if services are healthy
echo "Checking service health..."
if ! docker ps | grep -q "auth-service.*healthy"; then
    echo "❌ Auth-service is not healthy. Please wait or restart services."
    exit 1
fi

if ! docker ps | grep -q "user-service.*healthy"; then
    echo "❌ User-service is not healthy. Please wait or restart services."
    exit 1
fi

if ! docker ps | grep -q "media-service.*healthy"; then
    echo "❌ Media-service is not healthy. Please wait or restart services."
    exit 1
fi

echo "✓ All services are healthy"
echo ""

# Test authentication
echo "Testing authentication..."
AUTH_TEST=$(curl -s -w "\n%{http_code}" -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}' 2>/dev/null)

HTTP_CODE=$(echo "$AUTH_TEST" | tail -n1)

if [ "$HTTP_CODE" = "200" ]; then
    echo "✓ Authentication successful"
else
    echo "❌ Authentication failed (HTTP $HTTP_CODE)"
    echo "Please check auth-service logs: docker logs auth-service"
    exit 1
fi

echo ""

# Test user exists
echo "Testing user existence..."
USER_EXISTS=$(curl -s http://localhost:8081/users/1/exists 2>/dev/null || echo "ERROR")

if [ "$USER_EXISTS" = "true" ]; then
    echo "✓ User exists in user-service"
elif [ "$USER_EXISTS" = "ERROR" ] || [ -z "$USER_EXISTS" ]; then
    echo "⚠️  User-service not responding yet, waiting 10 more seconds..."
    sleep 10
    USER_EXISTS=$(curl -s http://localhost:8081/users/1/exists 2>/dev/null || echo "ERROR")
    if [ "$USER_EXISTS" = "true" ]; then
        echo "✓ User exists in user-service"
    else
        echo "⚠️  User validation endpoint still not responding"
        echo "Will proceed anyway - media-service may cache the result"
    fi
else
    echo "❌ User does not exist (returned: $USER_EXISTS)"
    exit 1
fi

echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Starting Content-Generator Testing..."
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

cd /home/srikanth-r/Desktop/social-media-backend/content-generator-testing
./mvnw spring-boot:run

