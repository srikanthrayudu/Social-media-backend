#!/bin/bash

# Podman Verification Test Script
# Tests all aspects of the Podman installation

set -e

echo "======================================"
echo "Podman Installation Verification"
echo "======================================"
echo ""

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

pass() {
    echo -e "${GREEN}✓${NC} $1"
}

fail() {
    echo -e "${RED}✗${NC} $1"
}

info() {
    echo -e "${YELLOW}ℹ${NC} $1"
}

# Test 1: Check if Podman is installed
echo "Test 1: Checking Podman installation..."
if command -v podman &> /dev/null; then
    VERSION=$(podman --version)
    pass "Podman is installed: $VERSION"
else
    fail "Podman is not installed"
    exit 1
fi
echo ""

# Test 2: Check if Podman Compose is installed
echo "Test 2: Checking Podman Compose installation..."
if command -v podman-compose &> /dev/null; then
    VERSION=$(podman-compose --version 2>&1 || echo "installed")
    pass "Podman Compose is installed: $VERSION"
else
    fail "Podman Compose is not installed"
    info "Install with: pip3 install podman-compose --break-system-packages"
fi
echo ""

# Test 3: Check if Buildah is installed
echo "Test 3: Checking Buildah installation..."
if command -v buildah &> /dev/null; then
    VERSION=$(buildah --version)
    pass "Buildah is installed: $VERSION"
else
    fail "Buildah is not installed"
fi
echo ""

# Test 4: Check if Skopeo is installed
echo "Test 4: Checking Skopeo installation..."
if command -v skopeo &> /dev/null; then
    VERSION=$(skopeo --version)
    pass "Skopeo is installed: $VERSION"
else
    fail "Skopeo is not installed"
fi
echo ""

# Test 5: Check configuration files
echo "Test 5: Checking configuration files..."
if [ -f /etc/containers/storage.conf ]; then
    pass "Storage configuration exists"
else
    fail "Storage configuration missing"
fi

if [ -f /etc/containers/registries.conf ]; then
    pass "Registries configuration exists"
else
    fail "Registries configuration missing"
fi

if [ -f /etc/containers/policy.json ]; then
    pass "Policy configuration exists"
else
    fail "Policy configuration missing"
fi
echo ""

# Test 6: Check rootless configuration
echo "Test 6: Checking rootless configuration..."
if grep -q "^$USER:" /etc/subuid 2>/dev/null; then
    pass "Subuid configured for $USER"
else
    fail "Subuid not configured for $USER"
fi

if grep -q "^$USER:" /etc/subgid 2>/dev/null; then
    pass "Subgid configured for $USER"
else
    fail "Subgid not configured for $USER"
fi
echo ""

# Test 7: Test Podman info
echo "Test 7: Getting Podman info..."
if podman info > /dev/null 2>&1; then
    pass "Podman info command works"
    info "Storage driver: $(podman info --format '{{.Store.GraphDriverName}}' 2>/dev/null || echo 'unknown')"
    info "Storage root: $(podman info --format '{{.Store.GraphRoot}}' 2>/dev/null || echo 'unknown')"
else
    fail "Podman info command failed"
fi
echo ""

# Test 8: Test container execution
echo "Test 8: Testing container execution..."
info "Pulling hello-world image..."
if podman pull hello-world > /dev/null 2>&1; then
    pass "Successfully pulled hello-world image"

    info "Running hello-world container..."
    if podman run --rm hello-world > /dev/null 2>&1; then
        pass "Successfully ran hello-world container"
    else
        fail "Failed to run hello-world container"
    fi
else
    fail "Failed to pull hello-world image"
fi
echo ""

# Test 9: Test network functionality
echo "Test 9: Testing network functionality..."
if podman network ls > /dev/null 2>&1; then
    pass "Network commands work"
    info "Available networks: $(podman network ls --format '{{.Name}}' | tr '\n' ', ' | sed 's/,$//')"
else
    fail "Network commands failed"
fi
echo ""

# Test 10: Test volume functionality
echo "Test 10: Testing volume functionality..."
if podman volume ls > /dev/null 2>&1; then
    pass "Volume commands work"
else
    fail "Volume commands failed"
fi
echo ""

# Test 11: Test Docker compatibility
echo "Test 11: Testing Docker compatibility..."
if command -v docker &> /dev/null; then
    if docker --version | grep -q "podman\|Podman"; then
        pass "Docker command points to Podman"
    else
        info "Docker command exists but doesn't point to Podman"
    fi
else
    info "Docker compatibility not configured (optional)"
fi
echo ""

# Test 12: Test Podman socket
echo "Test 12: Testing Podman socket..."
if systemctl is-active --quiet podman.socket 2>/dev/null; then
    pass "Podman socket is active"
elif systemctl --user is-active --quiet podman.socket 2>/dev/null; then
    pass "Podman user socket is active"
else
    info "Podman socket not active (optional)"
fi
echo ""

# Test 13: Test Alpine container
echo "Test 13: Testing Alpine Linux container..."
info "Pulling alpine image..."
if podman pull alpine:latest > /dev/null 2>&1; then
    pass "Successfully pulled alpine image"

    info "Running alpine container..."
    if podman run --rm alpine echo "Success!" > /dev/null 2>&1; then
        pass "Successfully ran alpine container"
    else
        fail "Failed to run alpine container"
    fi
else
    fail "Failed to pull alpine image"
fi
echo ""

# Test 14: Test build functionality
echo "Test 14: Testing build functionality..."
TEMP_DIR=$(mktemp -d)
cat > $TEMP_DIR/Containerfile <<EOF
FROM alpine:latest
RUN echo "Test build"
CMD ["/bin/sh"]
EOF

if podman build -t test-build:latest $TEMP_DIR > /dev/null 2>&1; then
    pass "Successfully built test image"
    podman rmi test-build:latest > /dev/null 2>&1
else
    fail "Failed to build test image"
fi
rm -rf $TEMP_DIR
echo ""

# Summary
echo "======================================"
echo "Verification Complete!"
echo "======================================"
echo ""
echo "Summary:"
echo "  - Podman: $(command -v podman &> /dev/null && echo '✓' || echo '✗')"
echo "  - Podman Compose: $(command -v podman-compose &> /dev/null && echo '✓' || echo '✗')"
echo "  - Buildah: $(command -v buildah &> /dev/null && echo '✓' || echo '✗')"
echo "  - Skopeo: $(command -v skopeo &> /dev/null && echo '✓' || echo '✗')"
echo ""
echo "Your Podman installation is ready to use!"
echo ""
echo "Next steps:"
echo "  1. Test your project: cd /home/srikanth-r/Desktop/social-media-backend"
echo "  2. Build services: ./build-all-services.sh"
echo "  3. Run with compose: podman-compose up -d"
echo ""

