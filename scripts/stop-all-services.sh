#!/bin/bash

# Social Media Backend - Stop All Services Script
# This script stops all running microservices

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
LOG_DIR="$SCRIPT_DIR/logs"

echo -e "${BLUE}╔══════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║  Stopping All Services                                       ║${NC}"
echo -e "${BLUE}╚══════════════════════════════════════════════════════════════╝${NC}"
echo ""

# Stop services by PID files
if [ -d "$LOG_DIR" ]; then
    echo -e "${YELLOW}Stopping microservices...${NC}"
    for pid_file in "$LOG_DIR"/*.pid; do
        if [ -f "$pid_file" ]; then
            service_name=$(basename "$pid_file" .pid)
            pid=$(cat "$pid_file")

            if kill -0 "$pid" 2>/dev/null; then
                echo -n "  Stopping $service_name (PID: $pid)... "
                kill "$pid" 2>/dev/null
                sleep 1

                # Force kill if still running
                if kill -0 "$pid" 2>/dev/null; then
                    kill -9 "$pid" 2>/dev/null
                fi

                echo -e "${GREEN}✓${NC}"
                rm "$pid_file"
            else
                echo -e "  ${YELLOW}⚠${NC} $service_name not running (stale PID file)"
                rm "$pid_file"
            fi
        fi
    done
fi

# Kill any remaining Spring Boot processes
echo ""
echo -e "${YELLOW}Checking for remaining Spring Boot processes...${NC}"
SPRING_PIDS=$(pgrep -f "spring-boot:run" || true)
if [ ! -z "$SPRING_PIDS" ]; then
    echo "  Found remaining processes: $SPRING_PIDS"
    echo -n "  Killing... "
    kill $SPRING_PIDS 2>/dev/null || true
    sleep 1
    echo -e "${GREEN}✓${NC}"
else
    echo "  No remaining Spring Boot processes"
fi

# Kill any remaining Java processes for our services
echo ""
echo -e "${YELLOW}Checking for service processes...${NC}"
for service in auth-service user-service media-service feed-service comment-service messaging-service social-graph-service api-gateway; do
    SERVICE_PID=$(pgrep -f "$service" | grep -v $$ || true)
    if [ ! -z "$SERVICE_PID" ]; then
        echo -n "  Killing $service (PID: $SERVICE_PID)... "
        kill $SERVICE_PID 2>/dev/null || true
        echo -e "${GREEN}✓${NC}"
    fi
done

# Check ports
echo ""
echo -e "${YELLOW}Checking service ports...${NC}"
for port in 8080 8081 8082 8083 8084 8085 8086 8087; do
    if lsof -Pi :$port -sTCP:LISTEN -t >/dev/null 2>&1; then
        echo -e "  ${RED}✗${NC} Port $port still in use"
        PID=$(lsof -Pi :$port -sTCP:LISTEN -t)
        echo "    Killing process $PID..."
        kill -9 $PID 2>/dev/null || true
    else
        echo -e "  ${GREEN}✓${NC} Port $port free"
    fi
done

echo ""
echo -e "${GREEN}✅ All services stopped${NC}"
echo ""
echo "To start services again:"
echo "  ./start-all-services.sh"
echo ""

