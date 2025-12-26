# 🖥️ Native Local Development Guide (No Docker)

This guide shows you how to run the entire social media backend **natively on your laptop** without Docker or containers. All infrastructure (PostgreSQL, MongoDB, RabbitMQ, Redis, MinIO) runs directly on your system.

---

## ✅ Prerequisites

You must have these installed and running on your laptop:

### Required:
- ✅ **PostgreSQL 16** - Database for auth, user, and media services
- ✅ **MongoDB 7** - Database for comments and messaging
- ✅ **RabbitMQ** - Message queue for async processing
- ✅ **Java 17+** - Runtime for Spring Boot services
- ✅ **Maven 3.8+** - Build tool

### Optional but Recommended:
- ⚙️ **Redis** - Caching layer (improves performance)
- ⚙️ **MinIO** - S3-compatible storage (or use simulated S3)
- ⚙️ **Python 3.9+** - For ML model service
- ⚙️ **tmux** - Terminal multiplexer (best way to run all services)

---

## 🚀 Quick Start (3 Steps)

### Step 1: Setup Infrastructure
```bash
./setup-native-local.sh
```

This will:
- ✅ Check all prerequisites are installed
- ✅ Create PostgreSQL databases: `authdb`, `userdb`, `mediadb`
- ✅ Create MongoDB databases: `commentdb`, `messaging`, `social_graph`
- ✅ Verify RabbitMQ and Redis are running
- ✅ Show you the connection details

### Step 2: Build All Services
```bash
mvn clean install -DskipTests
```

This builds all Spring Boot microservices (takes 2-5 minutes).

### Step 3: Run All Services
```bash
./run-all-native.sh
```

This starts all services in a tmux session!

**That's it!** 🎉

---

## 📋 Detailed Setup Instructions

### 1️⃣ Install Infrastructure Services

#### PostgreSQL
```bash
# Install
sudo apt install postgresql postgresql-contrib

# Start service
sudo systemctl start postgresql
sudo systemctl enable postgresql

# Verify
sudo -u postgres psql -c '\l'
```

#### MongoDB
```bash
# Install (Ubuntu/Debian)
wget -qO - https://www.mongodb.org/static/pgp/server-7.0.asc | sudo apt-key add -
echo "deb [ arch=amd64,arm64 ] https://repo.mongodb.org/apt/ubuntu $(lsb_release -cs)/mongodb-org/7.0 multiverse" | sudo tee /etc/apt/sources.list.d/mongodb-org-7.0.list
sudo apt update
sudo apt install -y mongodb-org

# Start service
sudo systemctl start mongod
sudo systemctl enable mongod

# Verify
mongosh --eval "db.adminCommand('ping')"
```

#### RabbitMQ
```bash
# Install
sudo apt install rabbitmq-server

# Start service
sudo systemctl start rabbitmq-server
sudo systemctl enable rabbitmq-server

# Enable management plugin
sudo rabbitmq-plugins enable rabbitmq_management

# Verify
sudo rabbitmqctl status
```

#### Redis (Optional)
```bash
# Install
sudo apt install redis-server

# Start service
sudo systemctl start redis
sudo systemctl enable redis

# Verify
redis-cli ping
```

### 2️⃣ Setup Databases

Run the setup script:
```bash
./setup-native-local.sh
```

Or manually:

**PostgreSQL:**
```sql
sudo -u postgres psql <<EOF
CREATE DATABASE authdb;
CREATE DATABASE userdb;
CREATE DATABASE mediadb;
GRANT ALL PRIVILEGES ON DATABASE authdb TO postgres;
GRANT ALL PRIVILEGES ON DATABASE userdb TO postgres;
GRANT ALL PRIVILEGES ON DATABASE mediadb TO postgres;
EOF
```

**MongoDB:**
```bash
mongosh <<EOF
use admin
db.createUser({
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
```

### 3️⃣ Verify Infrastructure Status

```bash
./setup-native-local.sh status
```

This shows you the status of all services.

---

## 🏃 Running Services

### Option 1: Tmux (Recommended)

**Best for:** Managing all services in one terminal

```bash
./run-all-native.sh
```

**Tmux Keyboard Shortcuts:**
- `Ctrl+B` then `W` - List all service windows
- `Ctrl+B` then `N` - Next service
- `Ctrl+B` then `P` - Previous service
- `Ctrl+B` then `0-9` - Jump to specific service
- `Ctrl+B` then `D` - Detach (services keep running)
- `tmux attach -t social-backend-native` - Reattach later

**Stop all services:**
```bash
tmux kill-session -t social-backend-native
```

### Option 2: Background Mode

**Best for:** Running services in the background

```bash
./run-all-native.sh --bg
```

**View logs:**
```bash
# All services
tail -f logs/native/*.log

# Single service
tail -f logs/native/auth-service.log
```

**Stop services:**
```bash
# Get PIDs
cat logs/native/pids.txt

# Kill all
pkill -f 'spring-boot:run'
```

### Option 3: Separate Terminals

**Best for:** Debugging individual services

```bash
# Get commands
./run-all-native.sh --separate

# Then run each in a separate terminal:
cd auth-service && mvn spring-boot:run -Dspring-boot.run.profiles=native
cd user-service && mvn spring-boot:run -Dspring-boot.run.profiles=native
cd media-service && mvn spring-boot:run -Dspring-boot.run.profiles=native
# ... etc
```

### Option 4: Using Your IDE (IntelliJ IDEA)

1. Open the project in IntelliJ
2. For each service:
   - Open the main Application class
   - Edit Run Configuration
   - Add VM options: `-Dspring.profiles.active=native`
   - Click Run

---

## 🌐 Service URLs

Once all services are running:

| Service | URL | Description |
|---------|-----|-------------|
| **API Gateway** | http://localhost:8080 | Main entry point |
| Auth Service | http://localhost:8084 | Authentication & JWT |
| User Service | http://localhost:8081 | User profiles |
| Media Service | http://localhost:8082 | Media uploads |
| Feed Service | http://localhost:8083 | Content feed |
| Comment Service | http://localhost:8085 | Comments |
| Social Graph | http://localhost:8086 | Follow/Following |
| Messaging | http://localhost:8087 | Direct messages |
| ML Model | http://localhost:5000 | Ranking model |

### Infrastructure UIs

| Service | URL | Credentials |
|---------|-----|-------------|
| **RabbitMQ Management** | http://localhost:15672 | guest / guest |
| **MinIO Console** | http://localhost:9001 | minioadmin / minioadmin |

---

## 🔧 Configuration Details

### Database Connections

All services now use the **same PostgreSQL instance** on port 5432:

**Auth Service:**
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/authdb
spring.datasource.username=postgres
spring.datasource.password=postgres
```

**User Service:**
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/userdb
spring.datasource.username=postgres
spring.datasource.password=postgres
```

**Media Service:**
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/mediadb
spring.datasource.username=postgres
spring.datasource.password=postgres
```

**Comment Service:**
```properties
spring.data.mongodb.uri=mongodb://admin:admin123@localhost:27017/commentdb?authSource=admin
```

**Messaging Service:**
```properties
spring.data.mongodb.uri=mongodb://admin:admin123@localhost:27017/messaging?authSource=admin
```

**Social Graph Service:**
```properties
spring.data.mongodb.uri=mongodb://admin:admin123@localhost:27017/social_graph?authSource=admin
```

### Using Native Profile

All services now have an `application-native.properties` profile that configures them for native local development.

To use it:
```bash
# Maven
mvn spring-boot:run -Dspring-boot.run.profiles=native

# Java
java -jar -Dspring.profiles.active=native target/service.jar

# IDE
Add VM option: -Dspring.profiles.active=native
```

---

## 🧪 Testing the Setup

### 1. Check Infrastructure
```bash
./setup-native-local.sh status
```

### 2. Check Service Health
```bash
# Wait 30 seconds for services to start, then:
curl http://localhost:8084/actuator/health  # Auth
curl http://localhost:8081/actuator/health  # User
curl http://localhost:8082/actuator/health  # Media
curl http://localhost:8085/actuator/health  # Comment
```

### 3. Test Complete Flow
```bash
# Register a user
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "Test@1234"
  }'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "Test@1234"
  }'
```

---

## 🛠️ Troubleshooting

### Services Won't Start

**Check if ports are in use:**
```bash
netstat -tuln | grep -E '(8080|8081|8082|8083|8084|8085|8086|8087|5000)'
```

**Kill processes on ports:**
```bash
sudo fuser -k 8080/tcp
sudo fuser -k 8081/tcp
# ... etc
```

### Database Connection Errors

**PostgreSQL:**
```bash
# Check if running
sudo systemctl status postgresql

# Restart
sudo systemctl restart postgresql

# Check databases exist
sudo -u postgres psql -c '\l' | grep -E '(authdb|userdb|mediadb)'
```

**MongoDB:**
```bash
# Check if running
sudo systemctl status mongod

# Restart
sudo systemctl restart mongod

# Check databases
mongosh --eval "db.adminCommand('listDatabases')"
```

### RabbitMQ Issues

```bash
# Check status
sudo rabbitmqctl status

# Restart
sudo systemctl restart rabbitmq-server

# Reset (WARNING: deletes data)
sudo rabbitmqctl stop_app
sudo rabbitmqctl reset
sudo rabbitmqctl start_app
```

### Redis Issues

```bash
# Check if running
redis-cli ping

# Restart
sudo systemctl restart redis

# View logs
sudo journalctl -u redis -f
```

### Build Failures

```bash
# Clean and rebuild
mvn clean install -DskipTests

# If still failing, clear Maven cache
rm -rf ~/.m2/repository/com/pm/*
mvn clean install -DskipTests
```

### View Service Logs

If running in background:
```bash
tail -f logs/native/auth-service.log
tail -f logs/native/user-service.log
# etc.
```

If running in tmux:
```bash
# Attach to tmux
tmux attach -t social-backend-native

# Navigate to service window
Ctrl+B then W
```

---

## 🧹 Cleanup

### Stop All Services
```bash
# If running in tmux
tmux kill-session -t social-backend-native

# If running in background
pkill -f 'spring-boot:run'
pkill -f 'python3 main.py'
```

### Delete All Data
```bash
./setup-native-local.sh clean
```

This will:
- Drop all PostgreSQL databases
- Drop all MongoDB databases
- Keep infrastructure services running

### Stop Infrastructure
```bash
sudo systemctl stop postgresql
sudo systemctl stop mongod
sudo systemctl stop rabbitmq-server
sudo systemctl stop redis
```

---

## 📊 Performance Tips

### 1. Use Redis for Caching
Make sure Redis is running:
```bash
sudo systemctl start redis
redis-cli ping
```

### 2. Increase PostgreSQL Connection Pool
Edit `/etc/postgresql/16/main/postgresql.conf`:
```
max_connections = 200
shared_buffers = 256MB
```

Then restart:
```bash
sudo systemctl restart postgresql
```

### 3. Increase Java Heap Size
When running services:
```bash
export MAVEN_OPTS="-Xmx2g -Xms1g"
mvn spring-boot:run -Dspring-boot.run.profiles=native
```

### 4. Use Production Mode
Disable debug logging:
```properties
logging.level.root=WARN
logging.level.com.pm=INFO
spring.jpa.show-sql=false
```

---

## 📚 Additional Resources

### Useful Commands

**Check all Java processes:**
```bash
jps -l
```

**Monitor service resource usage:**
```bash
htop
# Or
top -p $(pgrep -d',' -f 'spring-boot:run')
```

**Database CLI access:**
```bash
# PostgreSQL
sudo -u postgres psql -d authdb

# MongoDB
mongosh mongodb://admin:admin123@localhost:27017/commentdb?authSource=admin
```

**Check logs in real-time:**
```bash
# System logs
sudo journalctl -f

# Specific service
sudo journalctl -u postgresql -f
sudo journalctl -u mongod -f
sudo journalctl -u rabbitmq-server -f
```

---

## 🆘 Getting Help

### Check Status Script
```bash
./setup-native-local.sh status
```

### Common Issues Document
See `TROUBLESHOOTING.md` for more details.

### Check Documentation
- `LOCAL_DEVELOPMENT_GUIDE.md` - Docker-based local dev
- `QUICK_START.md` - Quick reference
- `README.md` - Project overview

---

## 🎯 Summary

**Setup (one time):**
```bash
./setup-native-local.sh
mvn clean install -DskipTests
```

**Run (every time):**
```bash
./run-all-native.sh
```

**Access:**
- API Gateway: http://localhost:8080
- RabbitMQ UI: http://localhost:15672

**Stop:**
```bash
tmux kill-session -t social-backend-native
```

That's it! You're running everything natively without Docker! 🚀

