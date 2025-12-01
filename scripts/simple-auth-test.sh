#!/bin/bash

# Simple Direct Authentication Test
echo "=== Demo Credentials Authentication Test ==="
echo ""
echo "Credentials:"
echo "  Username: demotest"
echo "  Password: Demo@test1"
echo ""

# Test 1: Check services
echo "1. Checking if Docker services are running..."
if docker ps > /dev/null 2>&1; then
    CONTAINERS=$(docker ps --format "{{.Names}}" | grep -E "auth-service|api-gateway" | wc -l)
    echo "   Found $CONTAINERS key service(s) running"
else
    echo "   Docker not responding"
fi
echo ""

# Test 2: Check database
echo "2. Checking if demo user exists in database..."
DB_CHECK=$(docker exec postgres-auth psql -U postgres -d authdb -t -c \
    "SELECT COUNT(*) FROM app_users WHERE username='demotest';" 2>/dev/null | tr -d ' ')

if [ "$DB_CHECK" = "1" ]; then
    echo "   ✓ Demo user EXISTS in database"
    docker exec postgres-auth psql -U postgres -d authdb -c \
        "SELECT id, username, email FROM app_users WHERE username='demotest';"
else
    echo "   ✗ Demo user NOT found (count: $DB_CHECK)"
    echo "   Creating user..."
    curl -s -X POST http://localhost:8080/api/auth/register \
      -H "Content-Type: application/json" \
      -d '{"username":"demotest","email":"demotest@example.com","password":"Demo@test1"}' \
      > /tmp/register-response.json
    echo "   Register response saved to /tmp/register-response.json"
fi
echo ""

# Test 3: Test login
echo "3. Testing login authentication..."
echo "   POST http://localhost:8080/api/auth/login"
echo ""

curl -v -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}' \
  > /tmp/login-response.json 2>&1

echo ""
echo "   Response saved to /tmp/login-response.json"
echo ""

# Show result
if grep -q "HTTP.*200" /tmp/login-response.json; then
    echo "   ✓ Authentication SUCCESSFUL (HTTP 200)"
    echo ""
    echo "   JWT Token:"
    grep -o '"token":"[^"]*' /tmp/login-response.json | cut -d'"' -f4 | tee /tmp/demo-jwt-token.txt
    echo ""
    echo "   Token saved to: /tmp/demo-jwt-token.txt"
elif grep -q "HTTP.*401" /tmp/login-response.json; then
    echo "   ✗ Authentication FAILED (HTTP 401)"
    echo ""
    echo "   Response body:"
    tail -5 /tmp/login-response.json
else
    echo "   ? Status unclear. Check /tmp/login-response.json"
fi

echo ""
echo "=== Test Complete ==="
echo ""
echo "Files created:"
echo "  - /tmp/login-response.json (full response)"
echo "  - /tmp/demo-jwt-token.txt (JWT token if successful)"
echo ""

