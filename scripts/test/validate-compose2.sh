#!/bin/bash
# Quick validation script for podman-compose2.yml

echo "🔍 Validating podman-compose2.yml..."
echo ""

# Check 1: File exists
if [ ! -f "podman-compose2.yml" ]; then
    echo "❌ podman-compose2.yml not found"
    exit 1
fi
echo "✅ File exists"

# Check 2: YAML syntax
if python3 -c "import yaml; yaml.safe_load(open('podman-compose2.yml'))" 2>/dev/null; then
    echo "✅ YAML syntax valid"
else
    echo "❌ YAML syntax error"
    exit 1
fi

# Check 3: All Containerfile2 exist
echo ""
echo "Checking Containerfiles..."
MISSING=0
for service in auth-service user-service media-service feed-service comment-service social-graph-service messaging-service api-gateway; do
    if [ -f "$service/Containerfile2" ]; then
        echo "  ✅ $service/Containerfile2"
    else
        echo "  ❌ MISSING: $service/Containerfile2"
        MISSING=1
    fi
done

if [ -f "ml-model-v1/Containerfile" ]; then
    echo "  ✅ ml-model-v1/Containerfile"
else
    echo "  ❌ MISSING: ml-model-v1/Containerfile"
    MISSING=1
fi

if [ $MISSING -eq 1 ]; then
    echo ""
    echo "❌ Some Containerfiles are missing"
    exit 1
fi

# Check 4: Port conflicts
echo ""
echo "Checking for port conflicts..."
PORTS_IN_USE=0
for port in 5000 5432 5433 5434 5672 6379 8000 8080 8081 8082 8083 8084 8085 8086 9000 9001 15672 27017; do
    if sudo lsof -i :$port > /dev/null 2>&1; then
        echo "  ⚠️  Port $port is in use"
        PORTS_IN_USE=1
    fi
done

if [ $PORTS_IN_USE -eq 0 ]; then
    echo "  ✅ No port conflicts"
fi

# Summary
echo ""
echo "════════════════════════════════════════════════════════════"
if [ $MISSING -eq 0 ]; then
    echo "✅ Validation PASSED - Ready to deploy!"
    echo ""
    echo "Run: ./build-and-start-compose2.sh"
else
    echo "❌ Validation FAILED - Fix issues above"
fi
echo "════════════════════════════════════════════════════════════"

