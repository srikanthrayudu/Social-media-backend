#!/bin/bash

# Simple script to start all services locally
# This will start each service in the background with logging

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
RED='\033[0;31m'
NC='\033[0m'

LOG_DIR="$SCRIPT_DIR/logs/local"
mkdir -p "$LOG_DIR"

# Load environment variables
if [ -f "$SCRIPT_DIR/.env.local" ]; then
    echo -e "${CYAN}Loading environment variables from .env.local...${NC}"
    source "$SCRIPT_DIR/.env.local"
else
    echo -e "${YELLOW}Warning: .env.local not found, using defaults${NC}"
    export AUTH_JWT_SECRET="MySecureJwtKey2025-ChangeMeInProduction-64CharSecret12345"
    export SPRING_PROFILES_ACTIVE="default"
fi

# Services to run}

echo -e "${CYAN}Starting auth-service on port 8084...${NC}"
run_in_terminal "auth-service" "8084"
sleep 2
echo -e "${CYAN}Starting user-service on port 8081...${NC}"
run_in_terminal "user-service" "8081"
sleep 2
echo -e "${CYAN}Starting media-service on port 8082...${NC}"
run_in_terminal "media-service" "8082"
sleep 2
echo -e "${CYAN}Starting feed-service on port 8083...${NC}"
run_in_terminal "feed-service" "8083"
sleep 2
echo -e "${CYAN}Starting comment-service on port 8085...${NC}"
run_in_terminal "comment-service" "8085"
sleep 2
echo -e "${CYAN}Starting social-graph-service on port 8086...${NC}"
run_in_terminal "social-graph-service" "8086"
sleep 2
echo -e "${CYAN}Starting messaging-service on port 8087...${NC}"
run_in_terminal "messaging-service" "8087"
sleep 2
echo -e "${CYAN}Starting api-gateway on port 8080...${NC}"
run_in_terminal "api-gateway" "8080"
sleep 2
echo -e "${CYAN}Starting ml-model on port 5000...${NC}"
if command -v gnome-terminal &> /dev/null; then
    gnome-terminal -- bash -c "cd /home/srikanth-r/Desktop/social-media-backend/ml-model && python main.py; exec bash"
fi

echo -e "${GREEN}✅ All services started in separate terminal windows\033[0m"
echo -e "${YELLOW}Note: Close each terminal window to stop the respective service\033[0m"
