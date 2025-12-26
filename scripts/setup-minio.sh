#!/bin/bash

# MinIO Setup Script for Native Local Development
# This script installs and configures MinIO for the social media backend

set -e

# Color codes
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

echo "╔══════════════════════════════════════════════════════════════╗"
echo "║         MinIO Installation & Setup                          ║"
echo "╚══════════════════════════════════════════════════════════════╝"
echo ""

# Configuration
MINIO_VERSION="latest"
MINIO_INSTALL_DIR="/usr/local/bin"
MINIO_DATA_DIR="$HOME/minio-data"
MINIO_CONFIG_DIR="$HOME/.minio"
MINIO_PORT=9000
MINIO_CONSOLE_PORT=9001
MINIO_ROOT_USER="minioadmin"
MINIO_ROOT_PASSWORD="minioadmin"

# Check if MinIO is already installed
if command -v minio &> /dev/null; then
    echo -e "${GREEN}✓${NC} MinIO is already installed"
    minio --version
else
    echo -e "${YELLOW}→${NC} Installing MinIO..."

    # Download MinIO binary
    echo "  Downloading MinIO binary..."
    wget -q https://dl.min.io/server/minio/release/linux-amd64/minio -O /tmp/minio

    # Make it executable
    chmod +x /tmp/minio

    # Move to install directory (requires sudo)
    echo "  Installing MinIO to $MINIO_INSTALL_DIR (requires sudo)..."
    sudo mv /tmp/minio $MINIO_INSTALL_DIR/

    echo -e "${GREEN}✓${NC} MinIO installed successfully"
    minio --version
fi

# Check if MinIO Client (mc) is installed
if command -v mc &> /dev/null; then
    echo -e "${GREEN}✓${NC} MinIO Client (mc) is already installed"
else
    echo -e "${YELLOW}→${NC} Installing MinIO Client (mc)..."

    # Download mc binary
    wget -q https://dl.min.io/client/mc/release/linux-amd64/mc -O /tmp/mc

    # Make it executable
    chmod +x /tmp/mc

    # Move to install directory
    sudo mv /tmp/mc $MINIO_INSTALL_DIR/

    echo -e "${GREEN}✓${NC} MinIO Client installed successfully"
fi

# Create data directory
echo -e "${YELLOW}→${NC} Setting up MinIO data directory..."
mkdir -p "$MINIO_DATA_DIR"
echo -e "${GREEN}✓${NC} Data directory created: $MINIO_DATA_DIR"

# Create systemd service file
echo -e "${YELLOW}→${NC} Creating systemd service for MinIO..."

sudo tee /etc/systemd/system/minio.service > /dev/null <<EOF
[Unit]
Description=MinIO Object Storage
Documentation=https://docs.min.io
Wants=network-online.target
After=network-online.target

[Service]
Type=notify
WorkingDirectory=$HOME
User=$USER
Group=$USER

Environment="MINIO_ROOT_USER=$MINIO_ROOT_USER"
Environment="MINIO_ROOT_PASSWORD=$MINIO_ROOT_PASSWORD"
Environment="MINIO_VOLUMES=$MINIO_DATA_DIR"
Environment="MINIO_OPTS=--console-address :$MINIO_CONSOLE_PORT --address :$MINIO_PORT"

ExecStart=$MINIO_INSTALL_DIR/minio server \$MINIO_OPTS \$MINIO_VOLUMES

# Let systemd restart this service always
Restart=always

# Specifies the maximum file descriptor number that can be opened by this process
LimitNOFILE=65536

# Specifies the maximum number of threads this process can create
TasksMax=infinity

# Disable timeout logic and wait until process is stopped
TimeoutStopSec=infinity
SendSIGKILL=no

[Install]
WantedBy=multi-user.target
EOF

echo -e "${GREEN}✓${NC} Systemd service created"

# Reload systemd and enable MinIO
echo -e "${YELLOW}→${NC} Enabling and starting MinIO service..."
sudo systemctl daemon-reload
sudo systemctl enable minio
sudo systemctl start minio

# Wait for MinIO to start
echo -e "${YELLOW}→${NC} Waiting for MinIO to start..."
sleep 5

# Check if MinIO is running
if systemctl is-active --quiet minio; then
    echo -e "${GREEN}✓${NC} MinIO service is running"
else
    echo -e "${RED}✗${NC} MinIO service failed to start"
    echo "Check logs with: sudo journalctl -u minio -n 50"
    exit 1
fi

# Configure MinIO client
echo -e "${YELLOW}→${NC} Configuring MinIO client..."
mc alias set local http://localhost:$MINIO_PORT $MINIO_ROOT_USER $MINIO_ROOT_PASSWORD

# Create buckets for the application
echo -e "${YELLOW}→${NC} Creating application buckets..."

BUCKETS=("reels" "posts")

for bucket in "${BUCKETS[@]}"; do
    if mc ls local/$bucket &>/dev/null; then
        echo -e "  ${GREEN}✓${NC} Bucket '$bucket' already exists"
    else
        mc mb local/$bucket
        echo -e "  ${GREEN}✓${NC} Created bucket '$bucket'"
    fi
done

# Set bucket policies (public read for posts so images can be viewed)
echo -e "${YELLOW}→${NC} Setting bucket policies..."

# Make posts bucket publicly readable
mc anonymous set download local/posts

echo -e "${GREEN}✓${NC} Bucket policies configured"

# Display configuration
echo ""
echo "═══════════════════════════════════════════════════════════════"
echo -e "${BLUE}MinIO Configuration${NC}"
echo "═══════════════════════════════════════════════════════════════"
echo ""
echo "MinIO Server:      http://localhost:$MINIO_PORT"
echo "MinIO Console:     http://localhost:$MINIO_CONSOLE_PORT"
echo "Root User:         $MINIO_ROOT_USER"
echo "Root Password:     $MINIO_ROOT_PASSWORD"
echo ""
echo "Data Directory:    $MINIO_DATA_DIR"
echo ""
echo "Buckets Created:"
for bucket in "${BUCKETS[@]}"; do
    echo "  - $bucket"
done
echo ""
echo "═══════════════════════════════════════════════════════════════"
echo -e "${GREEN}✅ MinIO Setup Complete!${NC}"
echo "═══════════════════════════════════════════════════════════════"
echo ""
echo "Access MinIO Console: http://localhost:$MINIO_CONSOLE_PORT"
echo "Login with: $MINIO_ROOT_USER / $MINIO_ROOT_PASSWORD"
echo ""
echo "Service commands:"
echo "  Start:   sudo systemctl start minio"
echo "  Stop:    sudo systemctl stop minio"
echo "  Status:  sudo systemctl status minio"
echo "  Logs:    sudo journalctl -u minio -f"
echo ""

