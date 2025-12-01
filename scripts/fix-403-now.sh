#!/bin/bash

echo "╔════════════════════════════════════════════════════════════╗"
echo "║   IMMEDIATE FIX: Insert Demo User to User-Service         ║"
echo "╚════════════════════════════════════════════════════════════╝"
echo ""

cd /home/srikanth-r/Desktop/social-media-backend

echo "Step 1: Inserting demo user into user-service database..."
podman exec -i postgres-user psql -U postgres -d userdb < scripts/insert-demo-user.sql

echo ""
echo "Step 2: Verifying user exists..."
podman exec postgres-user psql -U postgres -d userdb -c "SELECT id, username, email, name FROM users WHERE id=1;"

echo ""
echo "Step 3: Running content-generator..."
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

cd content-generator-testing
./mvnw spring-boot:run

