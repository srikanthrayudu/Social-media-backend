╔══════════════════════════════════════════════════════════════╗
║  🔴 ERROR: PostgreSQL Connection Refused                     ║
║  Fix Guide for user-service Startup Error                   ║
╚══════════════════════════════════════════════════════════════╝

ERROR MESSAGE:
═══════════════════════════════════════════════════════════════
Connection to localhost:5432 refused. Check that the hostname 
and port are correct and that the postmaster is accepting TCP/IP 
connections.

ROOT CAUSE:
═══════════════════════════════════════════════════════════════
PostgreSQL is NOT running on your system.

The user-service tried to connect to:
  → jdbc:postgresql://localhost:5432/userdb
  
But PostgreSQL is not listening on port 5432.

═══════════════════════════════════════════════════════════════

🔍 STEP 1: CHECK IF POSTGRESQL IS RUNNING
═══════════════════════════════════════════════════════════════

Run these commands to check:

# Check if PostgreSQL service is active
sudo systemctl status postgresql

# Check if anything is listening on port 5432
sudo ss -tlnp | grep 5432

# Check if PostgreSQL process is running
ps aux | grep postgres | grep -v grep

# Check PostgreSQL version
psql --version

EXPECTED OUTPUT (if running):
  ✓ postgresql.service - PostgreSQL RDBMS
    Active: active (exited)
  ✓ LISTEN on *:5432
  ✓ postgres processes running

═══════════════════════════════════════════════════════════════

✅ STEP 2: START POSTGRESQL
═══════════════════════════════════════════════════════════════

If PostgreSQL is installed but not running:

# Start PostgreSQL
sudo systemctl start postgresql

# Check status
sudo systemctl status postgresql

# Enable on boot (optional)
sudo systemctl enable postgresql

# Verify it's listening
sudo ss -tlnp | grep 5432

═══════════════════════════════════════════════════════════════

📦 STEP 3: INSTALL POSTGRESQL (IF NOT INSTALLED)
═══════════════════════════════════════════════════════════════

If PostgreSQL is not installed:

# Update package list
sudo apt update

# Install PostgreSQL 16
sudo apt install -y postgresql-16 postgresql-contrib-16

# Start the service
sudo systemctl start postgresql
sudo systemctl enable postgresql

# Verify installation
psql --version
sudo systemctl status postgresql

═══════════════════════════════════════════════════════════════

🔧 STEP 4: CONFIGURE POSTGRESQL
═══════════════════════════════════════════════════════════════

After PostgreSQL is running, configure it:

# 1. Set postgres user password
sudo -u postgres psql -c "ALTER USER postgres PASSWORD 'postgres';"

# 2. Create databases
sudo -u postgres psql -c "CREATE DATABASE authdb;"
sudo -u postgres psql -c "CREATE DATABASE userdb;"
sudo -u postgres psql -c "CREATE DATABASE mediadb;"

# 3. Verify databases exist
sudo -u postgres psql -c "\l" | grep -E "(authdb|userdb|mediadb)"

OR use our script:
  ./create-databases.sh

═══════════════════════════════════════════════════════════════

🔐 STEP 5: ENABLE TCP/IP CONNECTIONS
═══════════════════════════════════════════════════════════════

PostgreSQL might not be accepting TCP/IP connections.

Check postgresql.conf:

# Find config file
sudo find /etc/postgresql -name postgresql.conf

# Edit config (replace 16 with your version)
sudo nano /etc/postgresql/16/main/postgresql.conf

# Ensure this line exists and is uncommented:
listen_addresses = 'localhost'
port = 5432

Check pg_hba.conf:

# Edit pg_hba.conf
sudo nano /etc/postgresql/16/main/pg_hba.conf

# Add/ensure this line exists:
host    all             all             127.0.0.1/32            md5

# Restart PostgreSQL
sudo systemctl restart postgresql

═══════════════════════════════════════════════════════════════

✅ STEP 6: VERIFY CONNECTION
═══════════════════════════════════════════════════════════════

Test the connection manually:

# Test connection (will prompt for password: postgres)
psql -h localhost -p 5432 -U postgres -d postgres

# Or with password inline
PGPASSWORD=postgres psql -h localhost -p 5432 -U postgres -d userdb -c "SELECT 1;"

Expected output:
  ?column? 
 ----------
         1
 (1 row)

If this works, Spring Boot will also connect successfully!

═══════════════════════════════════════════════════════════════

🚀 STEP 7: RESTART USER-SERVICE
═══════════════════════════════════════════════════════════════

After PostgreSQL is running:

# Clean and rebuild
cd user-service
mvn clean package -DskipTests

# Start the service
mvn spring-boot:run

# Watch for successful connection:
# ✓ HikariPool-1 - Starting...
# ✓ HikariPool-1 - Added connection
# ✓ Started UserServiceApplication

═══════════════════════════════════════════════════════════════

📋 QUICK FIX COMMANDS (ALL IN ONE)
═══════════════════════════════════════════════════════════════

# Install and setup PostgreSQL (if not installed)
sudo apt update
sudo apt install -y postgresql-16 postgresql-contrib-16
sudo systemctl start postgresql
sudo systemctl enable postgresql

# Configure PostgreSQL
sudo -u postgres psql << EOF
ALTER USER postgres PASSWORD 'postgres';
CREATE DATABASE IF NOT EXISTS authdb;
CREATE DATABASE IF NOT EXISTS userdb;
CREATE DATABASE IF NOT EXISTS mediadb;
\l
\q
EOF

# Verify connection
PGPASSWORD=postgres psql -h localhost -p 5432 -U postgres -d userdb -c "SELECT 1;"

# If successful, restart user-service
cd user-service && mvn spring-boot:run

═══════════════════════════════════════════════════════════════

🔍 ALTERNATIVE: USE OUR VERIFICATION SCRIPT
═══════════════════════════════════════════════════════════════

We have scripts to help:

# Verify all infrastructure
./verify-connections.sh

# Create databases
./create-databases.sh

# Pre-flight check
./preflight-check.sh

═══════════════════════════════════════════════════════════════

⚠️  COMMON ISSUES & SOLUTIONS
═══════════════════════════════════════════════════════════════

Issue 1: PostgreSQL not starting
  Solution: Check logs
    sudo journalctl -u postgresql -n 50

Issue 2: Port 5432 already in use
  Solution: Find what's using it
    sudo lsof -i :5432
    sudo kill -9 <PID>
    sudo systemctl restart postgresql

Issue 3: Password authentication failed
  Solution: Reset postgres password
    sudo -u postgres psql -c "ALTER USER postgres PASSWORD 'postgres';"

Issue 4: Database doesn't exist
  Solution: Create it
    sudo -u postgres psql -c "CREATE DATABASE userdb;"

Issue 5: pg_hba.conf authentication error
  Solution: Add md5 authentication
    Edit: /etc/postgresql/16/main/pg_hba.conf
    Add: host all all 127.0.0.1/32 md5
    Restart: sudo systemctl restart postgresql

═══════════════════════════════════════════════════════════════

✅ VERIFICATION CHECKLIST
═══════════════════════════════════════════════════════════════

Before starting user-service, verify:

[ ] PostgreSQL service is active
    sudo systemctl status postgresql

[ ] PostgreSQL is listening on port 5432
    sudo ss -tlnp | grep 5432

[ ] Can connect with psql
    PGPASSWORD=postgres psql -h localhost -U postgres -d userdb -c "SELECT 1;"

[ ] Databases exist
    sudo -u postgres psql -c "\l" | grep -E "(authdb|userdb|mediadb)"

[ ] User has password set
    sudo -u postgres psql -c "\du"

If all checks pass → user-service will start successfully!

═══════════════════════════════════════════════════════════════

📞 NEXT STEPS
═══════════════════════════════════════════════════════════════

1. Start PostgreSQL:
   sudo systemctl start postgresql

2. Create databases:
   ./create-databases.sh

3. Verify connection:
   ./verify-connections.sh

4. Start user-service:
   cd user-service && mvn spring-boot:run

═══════════════════════════════════════════════════════════════

Created: December 24, 2025
Error: PostgreSQL Connection Refused (localhost:5432)
Solution: Start PostgreSQL service

