#!/bin/bash

################################################################################
# Native Local Infrastructure Setup Script
#
# This script sets up databases and configures services to run natively on
# your laptop WITHOUT Docker/containers.
#
# Prerequisites:
#   - PostgreSQL installed and running
#   - MongoDB installed and running
#   - RabbitMQ installed and running
#   - Redis installed and running
#   - MinIO (optional, can simulate S3)
#
# Usage:
#   ./setup-native-local.sh          # Setup databases
#   ./setup-native-local.sh status   # Check status
#   ./setup-native-local.sh clean    # Drop all databases
################################################################################

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
BOLD='\033[1m'
NC='\033[0m' # No Color

print_header() {
    echo -e "${BLUE}${BOLD}"
    echo "╔═══════════════════════════════════════════════════════════════╗"
    echo "║   Native Local Setup - Social Media Backend (No Docker)      ║"
    echo "╚═══════════════════════════════════════════════════════════════╝"
    echo -e "${NC}"
}

print_section() {
    echo -e "${CYAN}${BOLD}▶ $1${NC}"
}

print_success() {
    echo -e "${GREEN}✓ $1${NC}"
}

print_warning() {
    echo -e "${YELLOW}⚠ $1${NC}"
}

print_error() {
    echo -e "${RED}✗ $1${NC}"
}

print_info() {
    echo -e "${BLUE}ℹ $1${NC}"
}

################################################################################
# Check Prerequisites
################################################################################

check_prerequisites() {
    print_section "Checking prerequisites..."

    local all_good=true

    # Check PostgreSQL
    if command -v psql &> /dev/null; then
        if sudo -u postgres psql -c '\l' &> /dev/null 2>&1; then
            print_success "PostgreSQL is installed and running"
        else
            print_error "PostgreSQL is installed but not running"
            echo "  Start it with: sudo systemctl start postgresql"
            all_good=false
        fi
    else
        print_error "PostgreSQL is not installed"
        echo "  Install with: sudo apt install postgresql postgresql-contrib"
        all_good=false
    fi

    # Check MongoDB
    if command -v mongosh &> /dev/null || command -v mongo &> /dev/null; then
        if pgrep -x mongod > /dev/null; then
            print_success "MongoDB is installed and running"
        else
            print_error "MongoDB is installed but not running"
            echo "  Start it with: sudo systemctl start mongod"
            all_good=false
        fi
    else
        print_error "MongoDB is not installed"
        echo "  Install from: https://www.mongodb.com/docs/manual/installation/"
        all_good=false
    fi

    # Check RabbitMQ
    if command -v rabbitmqctl &> /dev/null; then
        if sudo rabbitmqctl status &> /dev/null 2>&1; then
            print_success "RabbitMQ is installed and running"
        else
            print_error "RabbitMQ is installed but not running"
            echo "  Start it with: sudo systemctl start rabbitmq-server"
            all_good=false
        fi
    else
        print_error "RabbitMQ is not installed"
        echo "  Install with: sudo apt install rabbitmq-server"
        all_good=false
    fi

    # Check Redis (optional but recommended)
    if command -v redis-cli &> /dev/null; then
        if redis-cli ping &> /dev/null 2>&1; then
            print_success "Redis is installed and running"
        else
            print_warning "Redis is installed but not running"
            echo "  Start it with: sudo systemctl start redis"
        fi
    else
        print_warning "Redis is not installed (optional)"
        echo "  Install with: sudo apt install redis-server"
    fi

    # Check Java
    if command -v java &> /dev/null; then
        print_success "Java is installed ($(java -version 2>&1 | head -n 1))"
    else
        print_error "Java is not installed"
        echo "  Install JDK 17 or later"
        all_good=false
    fi

    # Check Maven
    if command -v mvn &> /dev/null; then
        print_success "Maven is installed"
    else
        print_error "Maven is not installed"
        echo "  Install with: sudo apt install maven"
        all_good=false
    fi

    echo ""

    if [ "$all_good" = false ]; then
        print_error "Please install missing prerequisites and try again"
        exit 1
    fi
}

################################################################################
# Setup PostgreSQL Databases
################################################################################

setup_postgres() {
    print_section "Setting up PostgreSQL databases..."

    # Create databases
    sudo -u postgres psql <<EOF
-- Create authdb (port 5432 - default)
SELECT 'CREATE DATABASE authdb' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'authdb')\gexec

-- Create userdb
SELECT 'CREATE DATABASE userdb' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'userdb')\gexec

-- Create mediadb
SELECT 'CREATE DATABASE mediadb' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'mediadb')\gexec

-- Grant all privileges to postgres user
GRANT ALL PRIVILEGES ON DATABASE authdb TO postgres;
GRANT ALL PRIVILEGES ON DATABASE userdb TO postgres;
GRANT ALL PRIVILEGES ON DATABASE mediadb TO postgres;
EOF

    print_success "PostgreSQL databases created: authdb, userdb, mediadb"
    print_info "All using default PostgreSQL port 5432"
    print_info "Username: postgres, Password: postgres"
    echo ""
}

################################################################################
# Setup MongoDB Databases
################################################################################

setup_mongodb() {
    print_section "Setting up MongoDB databases..."

    # Use mongosh if available, otherwise mongo
    MONGO_CMD="mongosh"
    if ! command -v mongosh &> /dev/null; then
        MONGO_CMD="mongo"
    fi

    # Create MongoDB databases and user
    $MONGO_CMD --quiet <<EOF
use admin
db.auth('admin', 'admin123') || db.createUser({
  user: 'admin',
  pwd: 'admin123',
  roles: ['root']
})

use commentdb
db.createCollection('comments')

use messaging
db.createCollection('messages')

use social_graph
db.createCollection('relationships')
EOF

    print_success "MongoDB databases created: commentdb, messaging, social_graph"
    print_info "Connection: mongodb://admin:admin123@localhost:27017"
    echo ""
}

################################################################################
# Setup Redis
################################################################################

setup_redis() {
    print_section "Setting up Redis..."

    if redis-cli ping &> /dev/null 2>&1; then
        print_success "Redis is ready on localhost:6379"
    else
        print_warning "Redis is not running. Start it with: sudo systemctl start redis"
    fi
    echo ""
}

################################################################################
# Setup RabbitMQ
################################################################################

setup_rabbitmq() {
    print_section "Setting up RabbitMQ..."

    # Enable management plugin if not already enabled
    sudo rabbitmq-plugins enable rabbitmq_management &> /dev/null || true

    print_success "RabbitMQ is ready"
    print_info "AMQP: localhost:5672"
    print_info "Management UI: http://localhost:15672"
    print_info "Username: guest, Password: guest"
    echo ""
}

################################################################################
# Update Application Configurations
################################################################################

update_configs() {
    print_section "Updating application configurations for native local run..."

    # Note: Since all databases are on default ports, most configs should work
    print_info "Auth Service: Uses PostgreSQL on localhost:5432 (authdb)"
    print_info "User Service: Configuration needs update for port 5432"
    print_info "Media Service: Configuration needs update for port 5432"
    print_info "Comment Service: Uses MongoDB on localhost:27017 (commentdb)"
    print_info "Messaging Service: Uses MongoDB on localhost:27017 (messaging)"
    print_info "Social Graph Service: Needs MongoDB configuration"

    echo ""
    print_warning "You need to update service configurations:"
    echo "  - user-service: Change PostgreSQL port from 5433 to 5432"
    echo "  - media-service: Change PostgreSQL port from 5434 to 5432"
    echo "  - social-graph-service: Add MongoDB configuration"
    echo ""
}

################################################################################
# Show Status
################################################################################

show_status() {
    print_header
    print_section "Infrastructure Status"

    echo ""
    echo -e "${BOLD}PostgreSQL:${NC}"
    if sudo -u postgres psql -c '\l' | grep -E "(authdb|userdb|mediadb)" &> /dev/null; then
        print_success "Running and databases exist"
        sudo -u postgres psql -c '\l' | grep -E "(authdb|userdb|mediadb)" | awk '{print "  - "$1}'
    else
        print_error "Not accessible or databases missing"
    fi

    echo ""
    echo -e "${BOLD}MongoDB:${NC}"
    MONGO_CMD="mongosh"
    if ! command -v mongosh &> /dev/null; then
        MONGO_CMD="mongo"
    fi
    if $MONGO_CMD --quiet --eval "db.adminCommand('ping')" &> /dev/null; then
        print_success "Running"
        $MONGO_CMD --quiet --eval "db.adminCommand('listDatabases')" | grep -E "(commentdb|messaging|social_graph)" | awk '{print "  - "$1}' || echo "  (No app databases yet)"
    else
        print_error "Not accessible"
    fi

    echo ""
    echo -e "${BOLD}Redis:${NC}"
    if redis-cli ping &> /dev/null 2>&1; then
        print_success "Running on localhost:6379"
    else
        print_warning "Not running"
    fi

    echo ""
    echo -e "${BOLD}RabbitMQ:${NC}"
    if sudo rabbitmqctl status &> /dev/null 2>&1; then
        print_success "Running on localhost:5672"
        print_info "Management UI: http://localhost:15672"
    else
        print_error "Not running"
    fi

    echo ""
}

################################################################################
# Clean Everything
################################################################################

clean_all() {
    print_section "Cleaning all databases..."

    read -p "This will DELETE all data. Are you sure? (yes/no): " confirm
    if [ "$confirm" != "yes" ]; then
        print_info "Cancelled"
        exit 0
    fi

    # Drop PostgreSQL databases
    sudo -u postgres psql <<EOF
DROP DATABASE IF EXISTS authdb;
DROP DATABASE IF EXISTS userdb;
DROP DATABASE IF EXISTS mediadb;
EOF
    print_success "PostgreSQL databases dropped"

    # Drop MongoDB databases
    MONGO_CMD="mongosh"
    if ! command -v mongosh &> /dev/null; then
        MONGO_CMD="mongo"
    fi

    $MONGO_CMD --quiet <<EOF
use commentdb
db.dropDatabase()
use messaging
db.dropDatabase()
use social_graph
db.dropDatabase()
EOF
    print_success "MongoDB databases dropped"

    echo ""
    print_success "All databases cleaned!"
}

################################################################################
# Main
################################################################################

main() {
    case "${1:-setup}" in
        setup|start)
            print_header
            check_prerequisites
            setup_postgres
            setup_mongodb
            setup_redis
            setup_rabbitmq
            update_configs

            print_success "Native local infrastructure setup complete!"
            echo ""
            print_info "Next steps:"
            echo "  1. Update service configurations (see warnings above)"
            echo "  2. Build services: mvn clean install -DskipTests"
            echo "  3. Run services: ./run-all-native.sh"
            ;;
        status)
            show_status
            ;;
        clean)
            clean_all
            ;;
        help|--help|-h)
            echo "Usage: $0 [command]"
            echo ""
            echo "Commands:"
            echo "  setup, start  - Setup databases and infrastructure"
            echo "  status        - Show status of all services"
            echo "  clean         - Drop all databases"
            echo "  help          - Show this help"
            ;;
        *)
            print_error "Unknown command: $1"
            echo "Run '$0 help' for usage"
            exit 1
            ;;
    esac
}

main "$@"

