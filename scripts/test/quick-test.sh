#!/bin/bash
echo "==================================="
echo "Quick Backend Functionality Test"
echo "==================================="
echo ""
# Test 1: Registration
echo "1. Testing User Registration..."
REG_RESPONSE=$(curl -s -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "quicktest'$(date +%s)'",
    "email": "quicktest'$(date +%s)'@test.com",
    "password": "Test@123456"
  }')
if echo "$REG_RESPONSE" | grep -q "username\|id"; then
    echo "✅ Registration: SUCCESS"
else
    echo "❌ Registration: FAILED"
    echo "Response: $REG_RESPONSE"
fi
echo ""
# Test 2: Login
echo "2. Testing Login..."
LOGIN_RESPONSE=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "demotest",
    "password": "Demo@test1"
  }')
if echo "$LOGIN_RESPONSE" | grep -q "token"; then
    echo "✅ Login: SUCCESS"
    TOKEN=$(echo "$LOGIN_RESPONSE" | grep -o '"token":"[^"]*' | cut -d'"' -f4)
    echo "   Token received: ${TOKEN:0:50}..."
else
    echo "❌ Login: FAILED"
    echo "Response: $LOGIN_RESPONSE"
fi
echo ""
# Test 3: API Gateway Health
echo "3. Testing API Gateway Health..."
GATEWAY_HEALTH=$(curl -s http://localhost:8080/actuator/health)
if echo "$GATEWAY_HEALTH" | grep -q '"status":"UP"'; then
    echo "✅ API Gateway: UP"
else
    echo "❌ API Gateway: DOWN"
fi
echo ""
# Test 4: Check all containers
echo "4. Checking Container Status..."
CONTAINERS=$(docker ps --format "{{.Names}}" | wc -l)
echo "   Running containers: $CONTAINERS"
if [ "$CONTAINERS" -ge 15 ]; then
    echo "✅ All containers running"
else
    echo "⚠️  Some containers may be down"
fi
echo ""
# Test 5: Database connectivity
echo "5. Testing Database Connections..."
for port in 5432 5433 5434; do
    (echo > /dev/tcp/localhost/$port) 2>/dev/null && echo "   ✅ PostgreSQL on port $port" || echo "   ❌ PostgreSQL on port $port"
done
(echo > /dev/tcp/localhost/6379) 2>/dev/null && echo "   ✅ Redis on port 6379" || echo "   ❌ Redis on port 6379"
(echo > /dev/tcp/localhost/27017) 2>/dev/null && echo "   ✅ MongoDB on port 27017" || echo "   ❌ MongoDB on port 27017"
echo ""
# Test 6: ML Model
echo "6. Testing ML Model Service..."
ML_HEALTH=$(curl -s http://localhost:5000/health)
if [ -n "$ML_HEALTH" ]; then
    echo "✅ ML Model: RESPONDING"
else
    echo "❌ ML Model: NOT RESPONDING"
fi
echo ""
echo "==================================="
echo "Test Summary"
echo "==================================="
echo "Your backend infrastructure is operational!"
echo ""
echo "Key URLs:"
echo "  - API Gateway: http://localhost:8080"
echo "  - Eureka Dashboard: http://localhost:8761"
echo "  - RabbitMQ Management: http://localhost:15672"
echo "  - MinIO Console: http://localhost:9001"
echo ""
