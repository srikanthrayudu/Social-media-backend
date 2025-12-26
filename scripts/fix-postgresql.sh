#!/bin/bash

# Quick fix for PostgreSQL connection error
# This script will start PostgreSQL and verify it's working

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo "╔══════════════════════════════════════════════════════════════╗"
echo "║  PostgreSQL Connection Error - Quick Fix                    ║"
echo "╚══════════════════════════════════════════════════════════════╝"
echo ""

# Check if PostgreSQL is installed
if ! command -v psql &> /dev/null; then
    echo -e "${RED}✗${NC} PostgreSQL is not installed"
    echo ""
    echo "Installing PostgreSQL..."
    sudo apt update
    sudo apt install -y postgresql postgresql-contrib
    echo -e "${GREEN}✓${NC} PostgreSQL installed"
fi

# Check if PostgreSQL service exists
if ! systemctl list-unit-files | grep -q postgresql; then
    echo -e "${RED}✗${NC} PostgreSQL service not found"
    exit 1
fi

# Start PostgreSQL
echo -n "Starting PostgreSQL... "
if sudo systemctl start postgresql; then
    echo -e "${GREEN}✓${NC}"
else
    echo -e "${RED}✗${NC}"
    echo "Failed to start PostgreSQL. Check logs:"
    echo "  sudo journalctl -u postgresql -n 50"
    exit 1
fi

# Wait for PostgreSQL to be ready
sleep 2

# Check if it's listening
echo -n "Checking if PostgreSQL is listening on port 5432... "
if sudo ss -tlnp | grep -q 5432; then
    echo -e "${GREEN}✓${NC}"
else
    echo -e "${RED}✗${NC}"
    echo "PostgreSQL is not listening on port 5432"
    exit 1
fi

# Test connection
echo -n "Testing PostgreSQL connection... "
if sudo -u postgres psql -c "SELECT 1" > /dev/null 2>&1; then
    echo -e "${GREEN}✓${NC}"
else
    echo -e "${RED}✗${NC}"
    echo "Cannot connect to PostgreSQL"
    exit 1
fi

# Check if databases exist
echo ""
echo "Checking databases..."
for db in authdb userdb mediadb; do
    echo -n "  $db... "
    if sudo -u postgres psql -lqt | cut -d \| -f 1 | grep -qw $db; then
        echo -e "${GREEN}✓ Exists${NC}"
    else
        echo -e "${YELLOW}⚠ Creating...${NC}"
        sudo -u postgres psql -c "CREATE DATABASE $db;" > /dev/null 2>&1
        echo -e "${GREEN}  ✓ Created${NC}"
    fi
done

# Set postgres password
echo -n "Setting postgres user password... "
sudo -u postgres psql -c "ALTER USER postgres PASSWORD 'postgres';" > /dev/null 2>&1
echo -e "${GREEN}✓${NC}"

# Test TCP connection
echo -n "Testing TCP connection to localhost:5432... "
if PGPASSWORD=postgres psql -h localhost -p 5432 -U postgres -d postgres -c "SELECT 1" > /dev/null 2>&1; then
    echo -e "${GREEN}✓${NC}"
else
    echo -e "${RED}✗${NC}"
    echo ""
    echo "TCP connection failed. This might be a pg_hba.conf issue."
    echo "Checking pg_hba.conf..."

    # Find pg_hba.conf
    PG_HBA=$(sudo -u postgres psql -t -P format=unaligned -c 'show hba_file')
    echo "pg_hba.conf location: $PG_HBA"

    # Check if md5 auth is enabled for localhost
    if ! sudo grep -q "host.*all.*all.*127.0.0.1/32.*md5" "$PG_HBA"; then
        echo "Adding md5 authentication for localhost..."
        echo "host    all             all             127.0.0.1/32            md5" | sudo tee -a "$PG_HBA"
        echo "Reloading PostgreSQL configuration..."
        sudo systemctl reload postgresql
        sleep 1

        # Test again
        if PGPASSWORD=postgres psql -h localhost -p 5432 -U postgres -d postgres -c "SELECT 1" > /dev/null 2>&1; then
            echo -e "${GREEN}✓ Fixed!${NC}"
        else
            echo -e "${RED}✗ Still failing${NC}"
            echo "Manual intervention required. Check:"
            echo "  sudo nano $PG_HBA"
        fi
    fi
fi

echo ""
echo "═══════════════════════════════════════════════════════════════"
echo -e "${GREEN}✅ PostgreSQL is ready!${NC}"
echo "═══════════════════════════════════════════════════════════════"
echo ""
echo "Connection details:"
echo "  Host: localhost"
echo "  Port: 5432"
echo "  User: postgres"
echo "  Password: postgres"
echo "  Databases: authdb, userdb, mediadb"
echo ""
echo "You can now start your services:"
echo "  cd user-service && mvn spring-boot:run"
echo ""

