#!/bin/bash

# Port Configuration Verification Script

echo "╔════════════════════════════════════════════════════════════════════╗"
echo "║          PORT CONFIGURATION VERIFICATION                           ║"
echo "╚════════════════════════════════════════════════════════════════════╝"
echo ""

echo "Checking podman-compose2.yml port mappings..."
echo ""

echo "Expected Service Ports:"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Service                  | Expected Port | Status"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

cd "$(dirname "$0")"

# Check each service port mapping
check_port() {
    local service=$1
    local expected=$2
    local actual=$(grep -A 20 "container_name: $service" podman-compose2.yml | grep -m 1 "ports:" -A 1 | grep "\- \"" | cut -d'"' -f2)

    if [ "$actual" == "$expected:$expected" ]; then
        echo "$service$(printf '%*s' $((24-${#service})) '') | $expected        | ✅ OK"
    else
        echo "$service$(printf '%*s' $((24-${#service})) '') | $expected        | ❌ WRONG ($actual)"
    fi
}

check_port "auth-service" "8084"
check_port "user-service" "8081"
check_port "media-service" "8082"
check_port "feed-service" "8083"
check_port "comment-service" "8085"
check_port "social-graph-service" "8086"
check_port "messaging-service" "8087"
check_port "api-gateway" "8000"
check_port "ml-model-v1" "5000"

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

echo "Checking API Gateway service URLs..."
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

grep -A 20 "api-gateway:" podman-compose2.yml | grep "_SERVICE_URL:" | while read line; do
    echo "$line"
done

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

# Check if fixes were applied
auth_port=$(grep -A 20 "container_name: auth-service" podman-compose2.yml | grep -m 1 "ports:" -A 1 | grep "\- \"" | cut -d'"' -f2)

if [ "$auth_port" == "8084:8084" ]; then
    echo "✅ Port fixes have been applied!"
    echo ""
    echo "Next step: Run './fix-ports-and-restart.sh' to restart services"
else
    echo "❌ Port fixes NOT applied yet!"
    echo ""
    echo "The fixes are ready but you need to restart services."
    echo "Run: ./fix-ports-and-restart.sh"
fi

echo ""

