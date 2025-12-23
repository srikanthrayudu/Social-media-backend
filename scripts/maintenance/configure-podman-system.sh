#!/bin/bash
# ╔════════════════════════════════════════════════════════════════╗
# ║     Configure Podman to Run Independently (No Docker)         ║
# ╚════════════════════════════════════════════════════════════════╝
#
# This script:
# 1. Removes/disables Docker interference
# 2. Configures Podman to use native compose
# 3. Resets Podman's database to fix readonly issues
# 4. Sets up proper permissions

set -e

echo "════════════════════════════════════════════════════════════"
echo "  Configuring Podman for Independent Operation"
echo "════════════════════════════════════════════════════════════"
echo ""

# Step 1: Check what's installed
echo "📋 Step 1: Checking installed tools..."
echo ""

PODMAN_INSTALLED=false
DOCKER_INSTALLED=false
DOCKER_COMPOSE_INSTALLED=false

if command -v podman &> /dev/null; then
    PODMAN_INSTALLED=true
    PODMAN_VERSION=$(podman --version 2>/dev/null || echo "unknown")
    echo "  ✅ Podman: $PODMAN_VERSION"
else
    echo "  ❌ Podman: Not installed"
fi

if command -v docker &> /dev/null; then
    DOCKER_INSTALLED=true
    DOCKER_VERSION=$(docker --version 2>/dev/null || echo "unknown")
    echo "  ⚠️  Docker: $DOCKER_VERSION (will be disabled for Podman)"
else
    echo "  ✅ Docker: Not installed (good!)"
fi

if command -v docker-compose &> /dev/null; then
    DOCKER_COMPOSE_INSTALLED=true
    DC_VERSION=$(docker-compose --version 2>/dev/null || echo "unknown")
    echo "  ⚠️  docker-compose: $DC_VERSION (will be bypassed)"
else
    echo "  ✅ docker-compose: Not installed (good!)"
fi

echo ""

# Step 2: Install Podman if needed
if [ "$PODMAN_INSTALLED" = false ]; then
    echo "📦 Step 2: Installing Podman..."
    echo ""
    echo "Run these commands to install Podman:"
    echo ""
    echo "  sudo apt-get update"
    echo "  sudo apt-get install -y podman"
    echo ""
    echo "After installation, run this script again."
    exit 1
fi

# Step 3: Check Podman compose plugin
echo "🔌 Step 2: Checking Podman compose plugin..."
echo ""

if podman compose version &> /dev/null; then
    echo "  ✅ Podman native compose is available"
else
    echo "  ⚠️  Podman native compose not available"
    echo "  Installing podman-compose plugin..."

    # Check if we can install it
    if command -v pip3 &> /dev/null; then
        echo "  Installing via pip3..."
        pip3 install --user podman-compose || true
    else
        echo "  Please install: sudo apt-get install -y podman-compose"
    fi
fi

echo ""

# Step 4: Stop all Docker services to prevent interference
if [ "$DOCKER_INSTALLED" = true ]; then
    echo "🛑 Step 3: Disabling Docker interference..."
    echo ""

    # Stop Docker service if running
    if systemctl is-active --quiet docker 2>/dev/null; then
        echo "  Stopping Docker service..."
        sudo systemctl stop docker 2>/dev/null || true
        echo "  Disabling Docker service from auto-start..."
        sudo systemctl disable docker 2>/dev/null || true
    fi

    # Stop Docker socket
    if systemctl is-active --quiet docker.socket 2>/dev/null; then
        echo "  Stopping Docker socket..."
        sudo systemctl stop docker.socket 2>/dev/null || true
        sudo systemctl disable docker.socket 2>/dev/null || true
    fi

    echo "  ✅ Docker services disabled"
    echo ""
fi

# Step 5: Reset Podman database (fix readonly issue)
echo "🔄 Step 4: Resetting Podman database..."
echo ""

# Stop all Podman containers
echo "  Stopping all containers..."
podman stop -a 2>/dev/null || true

# Remove all containers
echo "  Removing all containers..."
podman rm -af 2>/dev/null || true

# Find and reset Podman database
PODMAN_DB_PATHS=(
    "$HOME/.local/share/containers/storage/libpod/bolt_state.db"
    "$HOME/.local/share/containers/storage/db.sql"
    "/var/lib/containers/storage/libpod/bolt_state.db"
    "/var/lib/containers/storage/db.sql"
)

for DB_PATH in "${PODMAN_DB_PATHS[@]}"; do
    if [ -f "$DB_PATH" ]; then
        echo "  Resetting database: $DB_PATH"
        rm -f "$DB_PATH"
        rm -f "${DB_PATH}-shm"
        rm -f "${DB_PATH}-wal"
        rm -f "${DB_PATH}.lock"
    fi
done

echo "  ✅ Database reset complete"
echo ""

# Step 6: Configure Podman to use native compose
echo "⚙️  Step 5: Configuring Podman..."
echo ""

# Create user config directory if it doesn't exist
mkdir -p "$HOME/.config/containers"

# Create containers.conf to disable docker-compose fallback
cat > "$HOME/.config/containers/containers.conf" <<'EOF'
[engine]
# Use Podman's native compose implementation
compose_providers = ["podman-compose", "$PODMAN"]
compose_warning_logs = false

# Runtime configuration
runtime = "crun"
events_logger = "journald"
cgroup_manager = "systemd"

[containers]
# Network configuration
netns = "private"
userns = "host"
ipcns = "private"
pidns = "private"
cgroupns = "host"

# No Docker compatibility socket
default_sysctls = []
EOF

echo "  ✅ Created $HOME/.config/containers/containers.conf"

# Create storage.conf for proper permissions
cat > "$HOME/.config/containers/storage.conf" <<EOF
[storage]
driver = "overlay"
runroot = "$HOME/.local/share/containers/storage/run"
graphroot = "$HOME/.local/share/containers/storage"

[storage.options]
# Enable automatic permissions fix
mount_program = "/usr/bin/fuse-overlayfs"

[storage.options.overlay]
mount_program = "/usr/bin/fuse-overlayfs"
mountopt = "nodev,metacopy=on"
EOF

echo "  ✅ Created $HOME/.config/containers/storage.conf"

# Set proper permissions on storage directory
if [ -d "$HOME/.local/share/containers" ]; then
    echo "  Setting proper permissions..."
    chmod -R u+rwX "$HOME/.local/share/containers" 2>/dev/null || true
fi

echo ""

# Step 7: Verify configuration
echo "✅ Step 6: Verifying Podman configuration..."
echo ""

# Test Podman
if podman info > /dev/null 2>&1; then
    echo "  ✅ Podman is working correctly"
else
    echo "  ❌ Podman test failed"
    exit 1
fi

# Test compose
if podman compose version > /dev/null 2>&1; then
    echo "  ✅ Podman compose is working"
    COMPOSE_PROVIDER=$(podman compose version 2>&1 | head -1)
    echo "     Provider: $COMPOSE_PROVIDER"
else
    echo "  ⚠️  Podman compose not available"
    echo "     You can still use: podman-compose command"
fi

echo ""
echo "════════════════════════════════════════════════════════════"
echo "✅ Configuration Complete!"
echo "════════════════════════════════════════════════════════════"
echo ""
echo "📋 Podman is now configured to run independently"
echo ""
echo "🔧 Changes made:"
echo "   1. Docker services disabled (no interference)"
echo "   2. Podman database reset (fixed readonly issue)"
echo "   3. Podman configured to use native compose"
echo "   4. Proper permissions set"
echo ""
echo "📋 Usage:"
echo "   Use native Podman compose:"
echo "     podman compose -f podman-compose.yml up -d"
echo ""
echo "   Or use the wrapper (if available):"
echo "     podman-compose -f podman-compose.yml up -d"
echo ""
echo "🔄 If you need to reset again, just run this script again."
echo ""

