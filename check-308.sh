#!/bin/bash

# Quick HTTP 308 Check and Fix

echo "============================================"
echo "HTTP 308 Quick Diagnosis"
echo "============================================"
echo ""

# 1. Check if services are running
echo "1. Checking services..."
if ! pgrep -f "spring-boot:run" > /dev/null; then
    echo "   ✗ Services are NOT running"
    echo ""
    echo "   Start services first:"
    echo "   ./run-local-complete.sh start"
    echo ""
    exit 1
fi
echo "   ✓ Services are running"
echo ""

# 2. Test API Gateway
echo "2. Testing API Gateway (port 8080)..."
if lsof -i :8080 -sTCP:LISTEN >/dev/null 2>&1; then
    echo "   ✓ Port 8080 is listening"

    # Test HTTP response
    RESPONSE=$(curl -s -w "\n%{http_code}" http://localhost:8080/actuator/health 2>&1)
    CODE=$(echo "$RESPONSE" | tail -1)

    echo "   HTTP Status: $CODE"

    if [ "$CODE" = "308" ]; then
        echo "   ✗ HTTP 308 Permanent Redirect detected!"
        echo ""
        echo "   This means Spring Security is forcing HTTPS."
        echo ""
        echo "   Fix: Edit api-gateway/src/main/java/.../SecurityConfig.java"
        echo "   Remove: .requiresChannel().anyRequest().requiresSecure()"
        echo ""
        echo "   Then rebuild:"
        echo "   mvn clean install -DskipTests"
        echo "   ./run-local-complete.sh stop-services"
        echo "   ./run-local-complete.sh services"

    elif [ "$CODE" = "200" ]; then
        echo "   ✓ API Gateway responding correctly!"
        curl -s http://localhost:8080/actuator/health | jq . 2>/dev/null

    else
        echo "   ! Unexpected status: HTTP $CODE"
        echo "   Response:"
        echo "$RESPONSE" | head -n -1
    fi
else
    echo "   ✗ Port 8080 is NOT listening"
    echo "   Check logs: tail -f logs/local/api-gateway.log"
fi

echo ""

# 3. Test Auth Service
echo "3. Testing Auth Service (port 8084)..."
if lsof -i :8084 -sTCP:LISTEN >/dev/null 2>&1; then
    AUTH_CODE=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8084/actuator/health)
    echo "   HTTP Status: $AUTH_CODE"

    if [ "$AUTH_CODE" = "308" ]; then
        echo "   ✗ Auth Service also returning HTTP 308"
    elif [ "$AUTH_CODE" = "200" ]; then
        echo "   ✓ Auth Service OK"
    fi
else
    echo "   ! Port 8084 not listening"
fi

echo ""
echo "============================================"
echo ""
echo "Full guide: cat HTTP_308_FIX_GUIDE.md"
echo "Detailed troubleshooting: ./troubleshoot-308.sh"
echo ""

