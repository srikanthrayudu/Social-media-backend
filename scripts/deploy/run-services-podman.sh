#!/bin/bash

# Script to run all services using Podman Compose
# Date: December 23, 2025

set -e

echo "╔════════════════════════════════════════════════════════════════╗"
echo "║     Social Media Backend - Podman Deployment Script           ║"
echo "╚════════════════════════════════════════════════════════════════╝"
echo ""

# Color codes
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Check if podman-compose is installed
if ! command -v podman-compose &> /dev/null; then
    echo -e "${RED}ERROR: podman-compose is not installed${NC}"
    echo "Install it with: pip3 install podman-compose"
    exit 1
fi

# Check if podman is running
if ! podman ps &> /dev/null; then
    echo -e "${RED}ERROR: Podman is not running or not accessible${NC}"
    exit 1
fi

echo -e "${BLUE}Podman is ready!${NC}"
echo ""

# Function to show menu
show_menu() {
    echo "Choose an option:"
    echo "1) Start all services (build if needed)"
    echo "2) Start all services (force rebuild)"
    echo "3) Stop all services"
    echo "4) Restart all services"
    echo "5) View logs (all services)"
    echo "6) View logs (specific service)"
    echo "7) Check service status"
    echo "8) Remove all containers and volumes"
    echo "9) Build JAR files first, then start services"
    echo "0) Exit"
    echo ""
    echo -n "Enter your choice: "
}

# Function to start services
start_services() {
    local rebuild=$1
    echo -e "${YELLOW}Starting services...${NC}"

    if [ "$rebuild" = "rebuild" ]; then
        echo -e "${YELLOW}Forcing rebuild of all containers...${NC}"
        podman-compose up -d --build --force-recreate
    else
        podman-compose up -d --build
    fi

    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✓ Services started successfully!${NC}"
        echo ""
        echo "Service URLs:"
        echo "  - API Gateway:         http://localhost:8080"
        echo "  - Auth Service:        http://localhost:8084"
        echo "  - User Service:        http://localhost:8081"
        echo "  - Media Service:       http://localhost:8082"
        echo "  - Feed Service:        http://localhost:8083"
        echo "  - Comment Service:     http://localhost:8085"
        echo "  - Social Graph:        http://localhost:8086"
        echo "  - Messaging Service:   http://localhost:8087"
        echo "  - ML Model:            http://localhost:5000"
        echo ""
        echo "Infrastructure:"
        echo "  - PostgreSQL Auth:     localhost:5432"
        echo "  - PostgreSQL User:     localhost:5433"
        echo "  - PostgreSQL Media:    localhost:5434"
        echo "  - MongoDB:             localhost:27017"
        echo "  - Redis:               localhost:6379"
        echo "  - RabbitMQ:            http://localhost:15672"
        echo "  - MinIO Console:       http://localhost:9001"
    else
        echo -e "${RED}✗ Failed to start services${NC}"
        exit 1
    fi
}

# Function to stop services
stop_services() {
    echo -e "${YELLOW}Stopping services...${NC}"
    podman-compose down
    echo -e "${GREEN}✓ Services stopped${NC}"
}

# Function to restart services
restart_services() {
    echo -e "${YELLOW}Restarting services...${NC}"
    podman-compose restart
    echo -e "${GREEN}✓ Services restarted${NC}"
}

# Function to view logs
view_logs() {
    local service=$1
    if [ -z "$service" ]; then
        echo -e "${YELLOW}Showing logs for all services (Ctrl+C to exit)...${NC}"
        podman-compose logs -f
    else
        echo -e "${YELLOW}Showing logs for ${service} (Ctrl+C to exit)...${NC}"
        podman-compose logs -f "$service"
    fi
}

# Function to check status
check_status() {
    echo -e "${YELLOW}Service Status:${NC}"
    echo ""
    podman-compose ps
}

# Function to remove all
remove_all() {
    echo -e "${RED}WARNING: This will remove all containers and volumes!${NC}"
    echo -n "Are you sure? (yes/no): "
    read -r confirm

    if [ "$confirm" = "yes" ]; then
        echo -e "${YELLOW}Removing all containers and volumes...${NC}"
        podman-compose down -v
        echo -e "${GREEN}✓ All containers and volumes removed${NC}"
    else
        echo "Cancelled."
    fi
}

# Function to build jars and start
build_and_start() {
    echo -e "${YELLOW}Building JAR files...${NC}"
    ./build-all-services.sh

    if [ $? -eq 0 ]; then
        echo ""
        echo -e "${GREEN}✓ JAR files built successfully${NC}"
        echo -e "${YELLOW}Starting services with Podman...${NC}"
        start_services
    else
        echo -e "${RED}✗ Failed to build JAR files${NC}"
        exit 1
    fi
}

# Main loop
while true; do
    echo ""
    show_menu
    read -r choice
    echo ""

    case $choice in
        1)
            start_services
            ;;
        2)
            start_services "rebuild"
            ;;
        3)
            stop_services
            ;;
        4)
            restart_services
            ;;
        5)
            view_logs
            ;;
        6)
            echo "Available services:"
            echo "  api-gateway, auth-service, user-service, media-service,"
            echo "  feed-service, comment-service, social-graph-service,"
            echo "  messaging-service, ml-model-v1"
            echo ""
            echo -n "Enter service name: "
            read -r service_name
            view_logs "$service_name"
            ;;
        7)
            check_status
            ;;
        8)
            remove_all
            ;;
        9)
            build_and_start
            ;;
        0)
            echo "Exiting..."
            exit 0
            ;;
        *)
            echo -e "${RED}Invalid choice. Please try again.${NC}"
            ;;
    esac
done

