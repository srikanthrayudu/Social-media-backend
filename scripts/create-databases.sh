#!/bin/bash

# Simple Database Setup for Native Local Development
# Run this to create all required databases

echo "Creating PostgreSQL databases..."
sudo -u postgres psql <<'EOF'
-- Create databases
SELECT 'CREATE DATABASE authdb' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'authdb')\gexec
SELECT 'CREATE DATABASE userdb' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'userdb')\gexec
SELECT 'CREATE DATABASE mediadb' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'mediadb')\gexec

-- Grant privileges
GRANT ALL PRIVILEGES ON DATABASE authdb TO postgres;
GRANT ALL PRIVILEGES ON DATABASE userdb TO postgres;
GRANT ALL PRIVILEGES ON DATABASE mediadb TO postgres;

-- Show created databases
\l
EOF

echo ""
echo "PostgreSQL databases created successfully!"
echo ""
echo "Creating MongoDB databases..."

# Check if mongosh or mongo is available
if command -v mongosh &> /dev/null; then
    MONGO_CMD="mongosh"
else
    MONGO_CMD="mongo"
fi

$MONGO_CMD --quiet <<'EOF'
use admin

// Create or authenticate admin user
try {
  db.createUser({
    user: 'admin',
    pwd: 'admin123',
    roles: ['root']
  })
  print("Admin user created")
} catch(e) {
  db.auth('admin', 'admin123')
  print("Admin user already exists")
}

// Create application databases
use commentdb
db.createCollection('comments')
print("Created commentdb")

use messaging
db.createCollection('messages')
print("Created messaging database")

use social_graph
db.createCollection('relationships')
print("Created social_graph database")

// Show databases
use admin
db.adminCommand('listDatabases')
EOF

echo ""
echo "MongoDB databases created successfully!"
echo ""
echo "✓ Setup complete!"
echo ""
echo "Connection Details:"
echo "==================="
echo "PostgreSQL:"
echo "  - authdb:   jdbc:postgresql://localhost:5432/authdb"
echo "  - userdb:   jdbc:postgresql://localhost:5432/userdb"
echo "  - mediadb:  jdbc:postgresql://localhost:5432/mediadb"
echo "  - User: postgres, Password: postgres"
echo ""
echo "MongoDB:"
echo "  - URI: mongodb://admin:admin123@localhost:27017/?authSource=admin"
echo "  - Databases: commentdb, messaging, social_graph"
echo ""
echo "RabbitMQ:"
echo "  - AMQP: localhost:5672"
echo "  - Management: http://localhost:15672"
echo "  - User: guest, Password: guest"
echo ""
echo "Next Steps:"
echo "==========="
echo "1. Build services: mvn clean install -DskipTests"
echo "2. Run services: ./run-all-native.sh"
echo ""

