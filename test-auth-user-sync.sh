#!/bin/bash

# Test Auth-Service and User-Service Integration
# This script tests the automatic sync between auth-service and user-service

set -e

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Configuration
AUTH_SERVICE_URL="${AUTH_SERVICE_URL:-http://localhost:8080}"
USER_SERVICE_URL="${USER_SERVICE_URL:-http://localhost:8081}"

# Generate random test user
RANDOM_ID=$RANDOM
TEST_USERNAME="testuser${RANDOM_ID}"
TEST_EMAIL="test${RANDOM_ID}@example.com"
TEST_PASSWORD="SecurePass123!"

echo -e "${YELLOW}========================================${NC}"
echo -e "${YELLOW}Auth-User Service Integration Test${NC}"
echo -e "${YELLOW}========================================${NC}"
echo ""

# Step 1: Register a new user
echo -e "${YELLOW}Step 1: Registering new user...${NC}"
echo "Username: $TEST_USERNAME"
echo "Email: $TEST_EMAIL"
echo ""

REGISTER_RESPONSE=$(curl -s -X POST "${AUTH_SERVICE_URL}/api/auth/register" \
  -H "Content-Type: application/json" \
  -d "{
    \"username\": \"${TEST_USERNAME}\",
    \"email\": \"${TEST_EMAIL}\",
    \"password\": \"${TEST_PASSWORD}\"
  }")

echo "Response: $REGISTER_RESPONSE"
echo ""

# Extract user ID
USER_ID=$(echo $REGISTER_RESPONSE | grep -o '"id":[0-9]*' | grep -o '[0-9]*')

if [ -z "$USER_ID" ]; then
  echo -e "${RED}❌ Failed to register user${NC}"
  exit 1
fi

echo -e "${GREEN}✅ User registered successfully with ID: $USER_ID${NC}"
echo ""

# Wait for sync to complete
echo -e "${YELLOW}Waiting 2 seconds for sync to complete...${NC}"
sleep 2
echo ""

# Step 2: Verify user exists in user-service
echo -e "${YELLOW}Step 2: Verifying user in user-service...${NC}"

USER_PROFILE=$(curl -s "${USER_SERVICE_URL}/users/${USER_ID}")
if echo "$USER_PROFILE" | grep -q "\"id\":${USER_ID}"; then
  echo -e "${GREEN}✅ User profile found in user-service${NC}"
  echo "Profile: $USER_PROFILE"
else
  echo -e "${RED}❌ User profile NOT found in user-service${NC}"
  echo "Response: $USER_PROFILE"
  exit 1
fi
echo ""

# Step 3: Verify user preferences initialized
echo -e "${YELLOW}Step 3: Verifying user preferences...${NC}"

USER_PREFS=$(curl -s "${USER_SERVICE_URL}/users/${USER_ID}/preferences")
if echo "$USER_PREFS" | grep -q "\"userId\":${USER_ID}"; then
  echo -e "${GREEN}✅ User preferences initialized${NC}"

  # Check default values
  if echo "$USER_PREFS" | grep -q '"language":"en"'; then
    echo -e "${GREEN}  ✓ Default language: en${NC}"
  fi
  if echo "$USER_PREFS" | grep -q '"notificationsEnabled":true'; then
    echo -e "${GREEN}  ✓ Notifications enabled: true${NC}"
  fi
  if echo "$USER_PREFS" | grep -q '"theme":"light"'; then
    echo -e "${GREEN}  ✓ Default theme: light${NC}"
  fi
else
  echo -e "${RED}❌ User preferences NOT found${NC}"
  echo "Response: $USER_PREFS"
  exit 1
fi
echo ""

# Step 4: Verify user settings initialized
echo -e "${YELLOW}Step 4: Verifying user settings...${NC}"

USER_SETTINGS=$(curl -s "${USER_SERVICE_URL}/settings/${USER_ID}")
if echo "$USER_SETTINGS" | grep -q "\"userId\":${USER_ID}"; then
  echo -e "${GREEN}✅ User settings initialized${NC}"

  # Check some default values
  if echo "$USER_SETTINGS" | grep -q '"privateAccount":false'; then
    echo -e "${GREEN}  ✓ Private account: false${NC}"
  fi
  if echo "$USER_SETTINGS" | grep -q '"pushNotificationsEnabled":true'; then
    echo -e "${GREEN}  ✓ Push notifications: true${NC}"
  fi
  if echo "$USER_SETTINGS" | grep -q '"theme":"LIGHT"'; then
    echo -e "${GREEN}  ✓ Default theme: LIGHT${NC}"
  fi
else
  echo -e "${RED}❌ User settings NOT found${NC}"
  echo "Response: $USER_SETTINGS"
  exit 1
fi
echo ""

# Step 5: Verify user priority (should be empty initially)
echo -e "${YELLOW}Step 5: Verifying user priority...${NC}"

USER_PRIORITY=$(curl -s "${USER_SERVICE_URL}/users/${USER_ID}/priority")
if echo "$USER_PRIORITY" | grep -q "\"userId\":${USER_ID}"; then
  echo -e "${GREEN}✅ User priority initialized (empty)${NC}"
  if echo "$USER_PRIORITY" | grep -q '"priorities":\[\]'; then
    echo -e "${GREEN}  ✓ Priority list is empty (will be populated as user interacts)${NC}"
  fi
else
  echo -e "${RED}❌ User priority NOT found${NC}"
  echo "Response: $USER_PRIORITY"
  exit 1
fi
echo ""

# Step 6: Verify user can login
echo -e "${YELLOW}Step 6: Testing login...${NC}"

LOGIN_RESPONSE=$(curl -s -X POST "${AUTH_SERVICE_URL}/api/auth/login" \
  -H "Content-Type: application/json" \
  -d "{
    \"identifier\": \"${TEST_USERNAME}\",
    \"password\": \"${TEST_PASSWORD}\"
  }")

if echo "$LOGIN_RESPONSE" | grep -q '"token"'; then
  echo -e "${GREEN}✅ User can login successfully${NC}"
  TOKEN=$(echo $LOGIN_RESPONSE | grep -o '"token":"[^"]*' | cut -d'"' -f4)
  echo "Token: ${TOKEN:0:50}..."
else
  echo -e "${RED}❌ Login failed${NC}"
  echo "Response: $LOGIN_RESPONSE"
  exit 1
fi
echo ""

# Summary
echo -e "${YELLOW}========================================${NC}"
echo -e "${GREEN}✅ ALL TESTS PASSED!${NC}"
echo -e "${YELLOW}========================================${NC}"
echo ""
echo "Summary:"
echo "- User registered in auth-service: ✓"
echo "- User synced to user-service: ✓"
echo "- User profile created: ✓"
echo "- User preferences initialized: ✓"
echo "- User settings initialized: ✓"
echo "- User priority initialized: ✓"
echo "- User can login: ✓"
echo ""
echo -e "${GREEN}Integration working perfectly!${NC}"
echo ""
echo "Test User Details:"
echo "  ID: $USER_ID"
echo "  Username: $TEST_USERNAME"
echo "  Email: $TEST_EMAIL"

