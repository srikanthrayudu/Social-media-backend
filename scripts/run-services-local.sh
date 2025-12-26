#!/bin/bash

# Run Services Locally Script
# This script helps you run all services locally after starting infrastructure in Docker

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
NC='\033[0m'

# Service list
SERVICES=(
    "auth-service:8084"
    "user-service:8081"
    "media-service:8082"
    "feed-service:8083"
    "comment-service:8085"
    "social-graph-service:8086"
    "messaging-service:8087"
    "api-gateway:8080"
)

ML_SERVICE="ml-model:5000"

echo -e "${BLUE}╔══════════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║         Run Services Locally - Interactive Manager              ║${NC}"
echo -e "${BLUE}╚══════════════════════════════════════════════════════════════════╝${NC}"
echo ""

# Check if infrastructure is running
check_infrastructure() {
    echo -e "${CYAN}Checking infrastructure status...${NC}"

    if ! command -v docker &> /dev/null && ! command -v podman &> /dev/null; then
        echo -e "${RED}❌ Neither docker nor podman found!${NC}"
        exit 1
    fi

    # Check if postgres is accessible
    if ! nc -z localhost 5432 2>/dev/null; then
        echo -e "${YELLOW}⚠️  Infrastructure not running!${NC}"
        echo -e "${YELLOW}Starting infrastructure...${NC}"
        ./run-local-dev.sh start-infra
        sleep 5
    else
        echo -e "${GREEN}✅ Infrastructure is running${NC}"
    fi
    echo ""
}

# Check if port is in use
check_port() {
    local port=$1
    if lsof -Pi :$port -sTCP:LISTEN -t >/dev/null 2>&1; then
        return 0
    else
        return 1
    fi
}

# Run a single service
run_single_service() {
    local service=$1
    local port=$2

    if [ ! -d "$service" ]; then
        echo -e "${RED}❌ Service directory not found: $service${NC}"
        return 1
    fi

    cd "$service"

    echo -e "${GREEN}Starting $service on port $port...${NC}"
    echo -e "${CYAN}Press Ctrl+C to stop${NC}"
    echo ""

    # Set environment for local development
    export SPRING_PROFILES_ACTIVE=default

    if [ -f "pom.xml" ]; then
        ./mvnw spring-boot:run
    elif [ -f "main.py" ]; then
        python main.py
    else
        echo -e "${RED}❌ Don't know how to run this service${NC}"
        return 1
    fi
}

# Run all services in tmux
run_all_services_tmux() {
    if ! command -v tmux &> /dev/null; then
        echo -e "${RED}❌ tmux not installed!${NC}"
        echo -e "${YELLOW}Install with: sudo apt install tmux${NC}"
        exit 1
    fi

    local session_name="social-backend"

    # Kill existing session if any
    tmux kill-session -t $session_name 2>/dev/null || true

    # Create new session
    tmux new-session -d -s $session_name -n "infra"
    tmux send-keys -t $session_name:infra "./run-local-dev.sh status" C-m

    # Create windows for each service
    local window_num=1
    for service_port in "${SERVICES[@]}"; do
        local service="${service_port%:*}"
        local port="${service_port#*:}"

        tmux new-window -t $session_name:$window_num -n "$service"
        tmux send-keys -t $session_name:$window_num "cd $SCRIPT_DIR/$service && SPRING_PROFILES_ACTIVE=default ./mvnw spring-boot:run" C-m
        window_num=$((window_num + 1))
    done

    # ML Model service
    tmux new-window -t $session_name:$window_num -n "ml-model"
    tmux send-keys -t $session_name:$window_num "cd $SCRIPT_DIR/ml-model && python main.py" C-m

    # Attach to session
    echo -e "${GREEN}✅ All services started in tmux session '$session_name'${NC}"
    echo ""
    echo -e "${YELLOW}Tmux Commands:${NC}"
    echo "  Ctrl+B then N     - Next window"
    echo "  Ctrl+B then P     - Previous window"
    echo "  Ctrl+B then W     - List windows"
    echo "  Ctrl+B then D     - Detach (services keep running)"
    echo "  tmux attach -t $session_name - Re-attach later"
    echo ""
    echo -e "${CYAN}Attaching to tmux session...${NC}"
    sleep 2
    tmux attach -t $session_name
}

# Generate shell script to run all services
generate_run_all_script() {
    local script_file="$SCRIPT_DIR/start-all-local.sh"

    cat > "$script_file" << 'SCRIPT_START'
#!/bin/bash

# Auto-generated script to start all services locally
# Run each service in a new terminal window

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
NC='\033[0m'

echo -e "${GREEN}Starting all services locally...${NC}"
echo ""

# Function to run service in new terminal
run_in_terminal() {
    local service=$1
    local port=$2

    if command -v gnome-terminal &> /dev/null; then
        gnome-terminal -- bash -c "cd $SCRIPT_DIR/$service && echo 'Starting $service on port $port...' && SPRING_PROFILES_ACTIVE=default ./mvnw spring-boot:run; exec bash"
    elif command -v xterm &> /dev/null; then
        xterm -e "cd $SCRIPT_DIR/$service && SPRING_PROFILES_ACTIVE=default ./mvnw spring-boot:run" &
    elif command -v konsole &> /dev/null; then
        konsole -e "cd $SCRIPT_DIR/$service && SPRING_PROFILES_ACTIVE=default ./mvnw spring-boot:run" &
    else
        echo -e "${YELLOW}⚠️  No terminal emulator found. Run manually:${NC}"
        echo "  cd $service && mvn spring-boot:run"
    fi
}

SCRIPT_START

    # Add service commands
    for service_port in "${SERVICES[@]}"; do
        local service="${service_port%:*}"
        local port="${service_port#*:}"
        echo "echo -e \"\${CYAN}Starting $service on port $port...\${NC}\"" >> "$script_file"
        echo "run_in_terminal \"$service\" \"$port\"" >> "$script_file"
        echo "sleep 2" >> "$script_file"
    done

    # Add ML model
    echo "echo -e \"\${CYAN}Starting ml-model on port 5000...\${NC}\"" >> "$script_file"
    echo "if command -v gnome-terminal &> /dev/null; then" >> "$script_file"
    echo "    gnome-terminal -- bash -c \"cd $SCRIPT_DIR/ml-model && python main.py; exec bash\"" >> "$script_file"
    echo "fi" >> "$script_file"

    echo "" >> "$script_file"
    echo "echo -e \"\${GREEN}✅ All services started in separate terminal windows${NC}\"" >> "$script_file"
    echo "echo -e \"\${YELLOW}Note: Close each terminal window to stop the respective service${NC}\"" >> "$script_file"

    chmod +x "$script_file"

    echo -e "${GREEN}✅ Generated script: $script_file${NC}"
    echo -e "${CYAN}Run it with: ./start-all-local.sh${NC}"
}

# Show menu
show_menu() {
    echo -e "${YELLOW}What would you like to do?${NC}"
    echo ""
    echo "  1) Run a single service"
    echo "  2) Run all services in tmux (recommended)"
    echo "  3) Generate script to run all services in separate terminals"
    echo "  4) Check infrastructure status"
    echo "  5) List service ports"
    echo "  6) Exit"
    echo ""
    read -p "Enter choice [1-6]: " choice

    case $choice in
        1)
            echo ""
            echo -e "${YELLOW}Available services:${NC}"
            local i=1
            for service_port in "${SERVICES[@]}"; do
                echo "  $i) ${service_port%:*} (port ${service_port#*:})"
                i=$((i + 1))
            done
            echo "  $i) ml-model (port 5000)"
            echo ""
            read -p "Enter service number: " service_num

            if [ "$service_num" -eq "$i" ]; then
                run_single_service "ml-model" "5000"
            elif [ "$service_num" -ge 1 ] && [ "$service_num" -lt "$i" ]; then
                local selected="${SERVICES[$((service_num - 1))]}"
                run_single_service "${selected%:*}" "${selected#*:}"
            else
                echo -e "${RED}Invalid choice${NC}"
            fi
            ;;
        2)
            run_all_services_tmux
            ;;
        3)
            generate_run_all_script
            ;;
        4)
            ./run-local-dev.sh status
            ;;
        5)
            echo ""
            echo -e "${CYAN}Service Ports:${NC}"
            for service_port in "${SERVICES[@]}"; do
                local service="${service_port%:*}"
                local port="${service_port#*:}"
                printf "  %-25s http://localhost:%s\n" "$service" "$port"
            done
            printf "  %-25s http://localhost:5000\n" "ml-model"
            echo ""
            ;;
        6)
            echo -e "${GREEN}Goodbye!${NC}"
            exit 0
            ;;
        *)
            echo -e "${RED}Invalid choice${NC}"
            ;;
    esac
}

# Main
main() {
    check_infrastructure

    while true; do
        show_menu
        echo ""
        read -p "Press Enter to continue..."
        echo ""
    done
}

# Run main if not sourced
if [ "${BASH_SOURCE[0]}" == "${0}" ]; then
    main
fi

