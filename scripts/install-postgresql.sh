#!/bin/bash

# PostgreSQL Installation and Setup Script
# This will install PostgreSQL, start it, and create required databases

set -e

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

echo "╔══════════════════════════════════════════════════════════════╗"
echo "║  PostgreSQL Installation & Setup for Social Media Backend   ║"
echo "╚══════════════════════════════════════════════════════════════╝"
echo ""

# Check if running as root
if [ "$EUID" -eq 0 ]; then
    echo -e "${RED}Please run this script as a normal user (not root)${NC}"
    echo "The script will use sudo when needed"
    exit 1
fi

# Check if PostgreSQL is already installed
echo "Checking if PostgreSQL is installed..."
if command -v psql &> /dev/null; then
    echo -e "${GREEN}✓${NC} PostgreSQL is already installed"
    psql --version
else
    echo -e "${YELLOW}→${NC} PostgreSQL not found. Installing..."

    # Update package list
    echo "Updating package list..."
    sudo apt update

    # Install PostgreSQL
    echo "Installing PostgreSQL and PostgreSQL contrib..."
    sudo apt install -y postgresql postgresql-contrib

    echo -e "${GREEN}✓${NC} PostgreSQL installed successfully"
    psql --version
fi

echo ""
echo "═══════════════════════════════════════════════════════════════"
echo "Starting PostgreSQL service..."
echo "═══════════════════════════════════════════════════════════════"

# Start PostgreSQL service
sudo systemctl start postgresql

# Enable PostgreSQL to start on boot
sudo systemctl enable postgresql

# Wait for PostgreSQL to be ready
echo "Waiting for PostgreSQL to start..."
sleep 3

# Check if PostgreSQL is running
if sudo systemctl is-active --quiet postgresql; then
    echo -e "${GREEN}✓${NC} PostgreSQL service is running"
else
    echo -e "${RED}✗${NC} PostgreSQL service failed to start"
    echo "Checking logs..."
    sudo journalctl -u postgresql -n 20 --no-pager
    exit 1
fi

# Check if listening on port 5432
echo -n "Checking if PostgreSQL is listening on port 5432... "
if sudo ss -tlnp | grep -q 5432; then
    echo -e "${GREEN}✓${NC}"
else
    echo -e "${RED}✗${NC}"
    echo "PostgreSQL is not listening on port 5432"
    echo "This might be a configuration issue"
    exit 1
fi

echo ""
echo "═══════════════════════════════════════════════════════════════"
echo "Setting up PostgreSQL for the application..."
echo "═══════════════════════════════════════════════════════════════"

# Set postgres user password
echo -n "Setting postgres user password... "
sudo -u postgres psql -c "ALTER USER postgres PASSWORD 'postgres';" > /dev/null 2>&1
echo -e "${GREEN}✓${NC}"

# Create databases
echo "Creating databases..."
for db in authdb userdb mediadb; do
    echo -n "  Creating $db... "
    if sudo -u postgres psql -lqt | cut -d \| -f 1 | grep -qw "$db"; then
        echo -e "${YELLOW}Already exists${NC}"
    else
        sudo -u postgres psql -c "CREATE DATABASE $db;" > /dev/null 2>&1
        echo -e "${GREEN}✓ Created${NC}"
    fi
done

# List databases
echo ""
echo "Current databases:"
sudo -u postgres psql -c "\l" | grep -E "(authdb|userdb|mediadb)" | awk '{print "  ✓ " $1}'

echo ""
echo "═══════════════════════════════════════════════════════════════"
echo "Configuring PostgreSQL for TCP/IP connections..."
echo "═══════════════════════════════════════════════════════════════"

# Find PostgreSQL version and config directory
PG_VERSION=$(psql --version | awk '{print $3}' | cut -d. -f1)
PG_CONFIG_DIR="/etc/postgresql/$PG_VERSION/main"

if [ -d "$PG_CONFIG_DIR" ]; then
    echo "PostgreSQL version: $PG_VERSION"
    echo "Config directory: $PG_CONFIG_DIR"

    # Check and update pg_hba.conf for md5 authentication
    PG_HBA="$PG_CONFIG_DIR/pg_hba.conf"

    echo -n "Checking pg_hba.conf for localhost md5 authentication... "
    if sudo grep -q "^host.*all.*all.*127.0.0.1/32.*md5" "$PG_HBA"; then
        echo -e "${GREEN}✓ Already configured${NC}"
    else
        echo -e "${YELLOW}Adding configuration...${NC}"
        echo "host    all             all             127.0.0.1/32            md5" | sudo tee -a "$PG_HBA" > /dev/null
        echo -e "${GREEN}✓ Added${NC}"

        # Reload PostgreSQL
        echo "Reloading PostgreSQL configuration..."
        sudo systemctl reload postgresql
        sleep 1
    fi
else
    echo -e "${YELLOW}⚠ Could not find PostgreSQL config directory${NC}"
    echo "Using default configuration"
fi

echo ""
echo "═══════════════════════════════════════════════════════════════"
echo "Testing PostgreSQL connection..."
echo "═══════════════════════════════════════════════════════════════"

# Test connection with password
echo -n "Testing connection to localhost:5432... "
if PGPASSWORD=postgres psql -h localhost -p 5432 -U postgres -d postgres -c "SELECT 1" > /dev/null 2>&1; then
    echo -e "${GREEN}✓ Success${NC}"
else
    echo -e "${RED}✗ Failed${NC}"
    echo ""
    echo "Connection test failed. Trying to diagnose..."

    # Try without specifying host (unix socket)
    if sudo -u postgres psql -c "SELECT 1" > /dev/null 2>&1; then
        echo "✓ Unix socket connection works"
        echo "✗ TCP/IP connection does not work"
        echo ""
        echo "This is likely a pg_hba.conf configuration issue."
        echo "Please check: $PG_HBA"
    else
        echo "✗ Even unix socket connection failed"
        echo "This is a more serious PostgreSQL configuration issue."
    fi

    exit 1
fi

# Test connection to each database
echo ""
echo "Testing connections to application databases..."
for db in authdb userdb mediadb; do
    echo -n "  Testing $db... "
    if PGPASSWORD=postgres psql -h localhost -p 5432 -U postgres -d "$db" -c "SELECT 1" > /dev/null 2>&1; then
        echo -e "${GREEN}✓${NC}"
    else
        echo -e "${RED}✗${NC}"
    fi
done

echo ""
echo "═══════════════════════════════════════════════════════════════"
echo -e "${GREEN}✅ PostgreSQL Setup Complete!${NC}"
echo "═══════════════════════════════════════════════════════════════"
echo ""
echo "PostgreSQL Configuration:"
echo "  Host: localhost"
echo "  Port: 5432"
echo "  Username: postgres"
echo "  Password: postgres"
echo ""
echo "Databases created:"
echo "  ✓ authdb (for auth-service)"
echo "  ✓ userdb (for user-service)"
echo "  ✓ mediadb (for media-service)"
echo ""
echo "PostgreSQL service status:"
sudo systemctl status postgresql --no-pager -l | head -5
echo ""
echo "You can now start your microservices:"
echo "  cd auth-service && mvn spring-boot:run"
echo "  cd user-service && mvn spring-boot:run"
echo "  cd media-service && mvn spring-boot:run"
echo ""
echo "Or start all services:"
echo "  ./run-all-native.sh"
echo ""

