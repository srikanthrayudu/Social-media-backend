# MongoDB Connection Fix for Messaging Service

## ✅ Issue Fixed

**Problem:** Messaging service couldn't connect to MongoDB due to:
1. Missing authentication credentials in connection string
2. Infrastructure (MongoDB) not running

## 🔧 Fix Applied

### Configuration Update

**File:** `messaging-service/src/main/resources/application.properties`

**Before:**
```properties
spring.data.mongodb.uri=mongodb://localhost:27017/messaging
```

**After:**
```properties
spring.data.mongodb.uri=mongodb://admin:admin123@localhost:27017/messaging?authSource=admin
```

### What Changed:
- ✅ Added username: `admin`
- ✅ Added password: `admin123`
- ✅ Added `authSource=admin` parameter (required for authentication)

---

## 🚀 How to Start MongoDB

### Option 1: Using the Setup Script (Recommended)

```bash
./setup-local-infra.sh
```

This starts all infrastructure including:
- MongoDB (port 27017)
- PostgreSQL (3 instances)
- Redis
- RabbitMQ
- MinIO

### Option 2: Using Docker Compose Directly

```bash
docker compose -f docker-compose-infra.yml up -d
```

### Option 3: Using Podman

```bash
podman-compose -f docker-compose-infra.yml up -d
```

### Option 4: Start Only MongoDB

If you only need MongoDB:

```bash
docker run -d \
  --name mongodb \
  -p 27017:27017 \
  -e MONGO_INITDB_ROOT_USERNAME=admin \
  -e MONGO_INITDB_ROOT_PASSWORD=admin123 \
  mongo:7-jammy
```

---

## 🧪 Test MongoDB Connection

### From Command Line

```bash
# Test if MongoDB is running
mongosh "mongodb://admin:admin123@localhost:27017/messaging?authSource=admin"

# Or check if port is open
nc -zv localhost 27017

# Or use telnet
telnet localhost 27017
```

### From Application

The messaging service should now connect automatically when MongoDB is running.

**Health Check:**
```bash
curl http://localhost:8087/actuator/health
```

Expected response when MongoDB is connected:
```json
{
  "status": "UP",
  "components": {
    "mongo": {
      "status": "UP"
    }
  }
}
```

---

## 📋 Complete Startup Sequence

### Step 1: Start Infrastructure

```bash
./setup-local-infra.sh
```

Wait for MongoDB to be ready (usually 10-30 seconds).

### Step 2: Verify MongoDB is Running

```bash
# Check container status
docker ps | grep mongodb

# Test connection
mongosh "mongodb://admin:admin123@localhost:27017" --eval "db.adminCommand('ping')"
```

### Step 3: Start Messaging Service

```bash
cd messaging-service
mvn spring-boot:run
```

---

## 🔍 Troubleshooting

### MongoDB Not Starting?

**Check if Docker/Podman is installed:**
```bash
docker --version
# or
podman --version
```

**Install Docker if needed:**
```bash
# Ubuntu/Debian
sudo apt update
sudo apt install docker.io docker-compose
sudo systemctl start docker
sudo usermod -aG docker $USER
# Log out and log back in
```

**Install Podman if needed:**
```bash
# Ubuntu/Debian
sudo apt update
sudo apt install podman podman-compose
```

### MongoDB Container Exits Immediately?

**Check logs:**
```bash
docker logs mongodb
# or
./setup-local-infra.sh logs mongodb
```

**Common issues:**
- Port 27017 already in use
- Insufficient disk space
- Permission issues with data directory

### Connection Still Failing?

**Verify connection string in application.properties:**
```bash
grep mongodb messaging-service/src/main/resources/application.properties
```

Should show:
```
spring.data.mongodb.uri=mongodb://admin:admin123@localhost:27017/messaging?authSource=admin
```

**Check if service can reach MongoDB:**
```bash
# From host machine
telnet localhost 27017

# If telnet connects (type Ctrl+], then quit), MongoDB is accessible
```

**Enable detailed logging:**

Add to `application.properties`:
```properties
logging.level.org.springframework.data.mongodb=DEBUG
logging.level.org.mongodb.driver=DEBUG
```

Then restart the service and check logs for detailed error messages.

### Authentication Failed?

**Wrong credentials:** Verify in docker-compose-infra.yml:
```bash
grep -A 3 "MONGO_INITDB" docker-compose-infra.yml
```

Should show:
```yaml
MONGO_INITDB_ROOT_USERNAME: admin
MONGO_INITDB_ROOT_PASSWORD: admin123
```

**Database doesn't exist:** MongoDB will create it automatically on first connection.

**Missing authSource:** Ensure connection string includes `?authSource=admin`

---

## 🔑 MongoDB Credentials

**Default credentials (configured in docker-compose-infra.yml):**
- Username: `admin`
- Password: `admin123`
- Auth Database: `admin`

**Databases used by services:**
- Messaging Service: `messaging`
- Comment Service: `commentdb`
- Social Graph Service: `socialgraphdb`

---

## 📊 All MongoDB Connection Strings

### Messaging Service
```properties
mongodb://admin:admin123@localhost:27017/messaging?authSource=admin
```

### Comment Service
```properties
mongodb://admin:admin123@localhost:27017/commentdb?authSource=admin
```

### Social Graph Service
```properties
mongodb://admin:admin123@localhost:27017/socialgraphdb?authSource=admin
```

---

## ✅ Verification Steps

### 1. Infrastructure is running
```bash
./setup-local-infra.sh status
```

### 2. MongoDB is accessible
```bash
mongosh "mongodb://admin:admin123@localhost:27017" --eval "db.adminCommand('ping')"
```

### 3. Messaging service configuration is correct
```bash
grep mongodb messaging-service/src/main/resources/application.properties
```

### 4. Service can connect
```bash
cd messaging-service && mvn spring-boot:run
# Watch for successful MongoDB connection in logs
```

### 5. Health check passes
```bash
curl http://localhost:8087/actuator/health
```

---

## 🎯 Quick Fix Summary

**If messaging service won't connect to MongoDB:**

1. ✅ **Fixed:** Updated connection string to include authentication
2. 🚀 **Start MongoDB:** `./setup-local-infra.sh`
3. 🧪 **Test:** `mongosh "mongodb://admin:admin123@localhost:27017"`
4. ▶️ **Run Service:** `cd messaging-service && mvn spring-boot:run`

---

**Status:** ✅ Configuration Fixed  
**Last Updated:** December 24, 2025

## Related Files Updated

- ✅ `messaging-service/src/main/resources/application.properties` - Added authentication
- ℹ️ `comment-service/src/main/resources/application.properties` - Already has authentication
- ℹ️ `social-graph-service/src/main/resources/application.yml` - Already has authentication

