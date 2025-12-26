#!/bin/bash

# Diagnostic script to check Docker configuration and connectivity

echo "================================"
echo "Docker Services Diagnostic Tool"
echo "================================"
echo ""

# Check if containers are running
echo "📊 Container Status:"
docker compose ps
echo ""

# Check user-service environment
echo "🔍 User Service Environment Variables:"
docker compose exec -T user-service env | grep -E "SPRING_|POSTGRES" || echo "Service not running"
echo ""

# Check auth-service environment
echo "🔍 Auth Service Environment Variables:"
docker compose exec -T auth-service env | grep -E "SPRING_|POSTGRES" || echo "Service not running"
echo ""

# Check database connectivity from user-service
echo "🔗 Testing database connectivity from user-service:"
echo "   Pinging postgres-user..."
docker compose exec -T user-service ping -c 2 postgres-user 2>/dev/null || echo "Cannot ping"
echo ""

# List databases in postgres-user
echo "📚 Databases in postgres-user:"
docker compose exec -T postgres-user psql -U postgres -c "\l" 2>/dev/null || echo "Cannot connect"
echo ""

# List databases in postgres-auth
echo "📚 Databases in postgres-auth:"
docker compose exec -T postgres-auth psql -U postgres -c "\l" 2>/dev/null || echo "Cannot connect"
echo ""

# Check recent logs for connection attempts
echo "📋 Recent user-service database connection logs:"
docker compose logs user-service --tail=20 | grep -i "database\|datasource\|connection" || echo "No relevant logs"
echo ""

echo "================================"
echo "Diagnostic Complete"
echo "================================"

