#!/bin/bash

# Step-by-Step Execution Guide for Demo Credentials Testing
# Run this script to execute all required validation steps

set -e

echo "════════════════════════════════════════════════════════════"
echo "   Demo Credentials - Complete Execution Guide"
echo "════════════════════════════════════════════════════════════"
echo ""
echo "This script will guide you through the complete process."
echo ""

# Step 1
echo "STEP 1: Start All Services"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""
echo "Run the following command:"
echo ""
echo "  cd /home/srikanth-r/Desktop/social-media-backend"
echo "  docker-compose up -d"
echo ""
read -p "Press ENTER after running the above command..."
echo ""

# Step 2
echo "STEP 2: Wait for Services to Initialize"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""
echo "Waiting 60 seconds for services to become healthy..."
echo ""
for i in {1..60}; do
    echo -ne "\rProgress: $i/60 seconds"
    sleep 1
done
echo ""
echo "✓ Wait complete"
echo ""

# Step 3
echo "STEP 3: Verify Demo User Creation"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""
echo "Run the following command to check if demo user was created:"
echo ""
echo "  docker logs auth-service 2>&1 | grep -i 'demo user created'"
echo ""
read -p "Press ENTER after checking the logs..."
echo ""

# Step 4
echo "STEP 4: Test Authentication"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""
echo "Run the following command to test login:"
echo ""
echo "  curl -X POST http://localhost:8080/api/auth/login \\"
echo "    -H 'Content-Type: application/json' \\"
echo "    -d '{\"identifier\":\"demotest\",\"password\":\"Demo@test1\"}'"
echo ""
echo "Expected: HTTP 200 with JWT token in response"
echo ""
read -p "Press ENTER after testing authentication..."
echo ""

# Step 5
echo "STEP 5: Run Content Generator Testing"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""
echo "Run the following command to start content generator:"
echo ""
echo "  cd /home/srikanth-r/Desktop/social-media-backend/content-generator-testing"
echo "  ./mvnw spring-boot:run"
echo ""
echo "Expected behavior:"
echo "  1. Authenticates with demotest/Demo@test1"
echo "  2. Receives JWT token"
echo "  3. Uploads 5 test videos through API Gateway"
echo "  4. All uploads should succeed (HTTP 200)"
echo ""
read -p "Press ENTER to see the complete command sequence..."
echo ""

# Complete command sequence
echo "════════════════════════════════════════════════════════════"
echo "   COMPLETE COMMAND SEQUENCE (Copy & Paste)"
echo "════════════════════════════════════════════════════════════"
echo ""
cat << 'EOF'
# 1. Navigate to project
cd /home/srikanth-r/Desktop/social-media-backend

# 2. Start all services
docker-compose up -d

# 3. Wait for initialization (important!)
echo "Waiting 60 seconds for services to start..."
sleep 60

# 4. Check demo user was created
docker logs auth-service 2>&1 | grep -i "demo user created"

# 5. Test authentication
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}'

# 6. Run content generator
cd content-generator-testing
./mvnw spring-boot:run

EOF

echo ""
echo "════════════════════════════════════════════════════════════"
echo "   Alternative: Use Automated Scripts"
echo "════════════════════════════════════════════════════════════"
echo ""
echo "If you prefer, you can use the automated scripts:"
echo ""
echo "  # Complete startup with validation:"
echo "  ./scripts/startup-with-demo.sh"
echo ""
echo "  # Or validate existing setup:"
echo "  ./scripts/validate-demo-credentials.sh"
echo ""
echo "  # Or run content generator directly:"
echo "  ./scripts/run-content-generator-via-gateway.sh"
echo ""
echo "════════════════════════════════════════════════════════════"
echo ""

