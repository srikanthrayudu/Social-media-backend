# Local Development Guide

This guide shows you how to run infrastructure services in Docker while running your application services locally for faster development.

## 🎯 Overview

**Infrastructure in Docker:**
- PostgreSQL (3 instances)
- Redis
- MongoDB
- RabbitMQ
- MinIO

**Services Running Locally:**
- auth-service
- user-service
- media-service
- feed-service
- comment-service
- social-graph-service
- messaging-service
- api-gateway
- ml-model

## 🚀 Quick Start

### 1. Start Infrastructure

```bash
./run-local-dev.sh start-infra
```

This starts all infrastructure services in Docker and displays connection details.

### 2. Run Services Locally

#### Option A: Using the Script

```bash
# Run a single service
./run-local-dev.sh run-service auth-service

# Run another service (in a new terminal)
./run-local-dev.sh run-service user-service
```

#### Option B: Using Maven Directly

```bash
# In the service directory
cd auth-service
./mvnw spring-boot:run

# Or
mvn spring-boot:run
```

#### Option C: Using Your IDE

1. Open the project in IntelliJ IDEA or VS Code
2. Run the main application class
3. Make sure to use the **default** profile (not container profile)

## 📊 Infrastructure Connection Details

Once infrastructure is started, services will connect to:

| Service | Host | Port | Credentials |
|---------|------|------|-------------|
| **PostgreSQL (Auth)** | localhost | 5432 | postgres/postgres (DB: authdb) |
| **PostgreSQL (User)** | localhost | 5433 | postgres/postgres (DB: userdb) |
| **PostgreSQL (Media)** | localhost | 5434 | postgres/postgres (DB: mediadb) |
| **Redis** | localhost | 6379 | No password |
| **MongoDB** | localhost | 27017 | admin/admin123 |
| **RabbitMQ** | localhost | 5672 | guest/guest |
| **RabbitMQ UI** | localhost | 15672 | guest/guest |
| **MinIO API** | localhost | 9000 | minioadmin/minioadmin |
| **MinIO Console** | localhost | 9001 | minioadmin/minioadmin |

## ⚙️ Application Configuration

When running locally, services use the **default** profile which connects to `localhost`.

### Auth Service (Port 8084)

Uses PostgreSQL at `localhost:5432`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/authdb
spring.datasource.username=postgres
spring.datasource.password=postgres
```

### User Service (Port 8081)

Uses PostgreSQL at `localhost:5433`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5433/userdb
spring.datasource.username=postgres
spring.datasource.password=postgres
```

### Media Service (Port 8082)

Uses PostgreSQL at `localhost:5434`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5434/mediadb
spring.datasource.username=postgres
spring.datasource.password=postgres
```

### Feed Service (Port 8083)

Uses Redis only (no database):
```properties
spring.data.redis.host=localhost
spring.data.redis.port=6379
```

### Comment Service (Port 8085)

Uses MongoDB:
```properties
spring.data.mongodb.uri=mongodb://admin:admin123@localhost:27017/commentdb?authSource=admin
```

### Social Graph Service (Port 8086)

Uses MongoDB:
```properties
spring.data.mongodb.uri=mongodb://admin:admin123@localhost:27017/socialgraphdb?authSource=admin
```

### Messaging Service (Port 8087)

Uses MongoDB:
```properties
spring.data.mongodb.uri=mongodb://admin:admin123@localhost:27017/messagingdb?authSource=admin
```

### ML Model Service (Port 5000)

Python service with no database dependencies.

## 🔧 Management Commands

### Infrastructure Management

```bash
# Start infrastructure
./run-local-dev.sh start-infra

# Stop infrastructure (keeps data)
./run-local-dev.sh stop-infra

# Check status
./run-local-dev.sh status

# View logs
./run-local-dev.sh logs

# Clean everything (removes data!)
./run-local-dev.sh clean
```

### Running Services

```bash
# Run a service using the script
./run-local-dev.sh run-service <service-name>

# Example
./run-local-dev.sh run-service auth-service
```

## 📝 Typical Development Workflow

### Initial Setup

```bash
# 1. Start infrastructure
./run-local-dev.sh start-infra

# 2. Wait for services to be healthy (check status)
./run-local-dev.sh status

# 3. Open multiple terminal windows/tabs
```

### Run Services (Each in a Separate Terminal)

```bash
# Terminal 1 - Auth Service
cd auth-service && mvn spring-boot:run

# Terminal 2 - User Service
cd user-service && mvn spring-boot:run

# Terminal 3 - Media Service
cd media-service && mvn spring-boot:run

# Terminal 4 - Feed Service
cd feed-service && mvn spring-boot:run

# Terminal 5 - Comment Service
cd comment-service && mvn spring-boot:run

# Terminal 6 - Social Graph Service
cd social-graph-service && mvn spring-boot:run

# Terminal 7 - Messaging Service
cd messaging-service && mvn spring-boot:run

# Terminal 8 - ML Model
cd ml-model && python main.py

# Terminal 9 - API Gateway
cd api-gateway && mvn spring-boot:run
```

### Recommended Startup Order

1. **Infrastructure** (always first)
2. **auth-service** (core service)
3. **user-service** (depends on auth)
4. **media-service** (depends on user)
5. **ml-model** (independent)
6. **feed-service** (depends on media and ml)
7. **comment-service** (depends on user)
8. **social-graph-service** (depends on user)
9. **messaging-service** (depends on user)
10. **api-gateway** (depends on all services)

## 🐛 Troubleshooting

### Service Can't Connect to Database

**Problem:** `Connection refused` or `Unknown host`

**Solution:**
1. Check infrastructure is running: `./run-local-dev.sh status`
2. Verify you're using the **default** profile (not container)
3. Check the correct port for each database

### Wrong Database Port

**Remember:**
- Auth DB: `localhost:5432` (NOT 5433)
- User DB: `localhost:5433` (NOT 5432)
- Media DB: `localhost:5434` (NOT 5432)

### Service Already Running on Port

**Problem:** `Port 8081 is already in use`

**Solution:**
1. Check if service is already running: `lsof -i :8081`
2. Kill the process: `kill -9 <PID>`
3. Or change the port in application.properties

### MongoDB Authentication Failed

**Problem:** `Authentication failed`

**Solution:**
Use the full connection URI with auth:
```
mongodb://admin:admin123@localhost:27017/commentdb?authSource=admin
```

### MinIO Bucket Not Found

**Solution:**
1. Access MinIO Console: http://localhost:9001
2. Login: minioadmin/minioadmin
3. Create buckets: `media-files`, `post-files`

## 💡 Pro Tips

### 1. Use IDE Run Configurations

Create run configurations in your IDE for each service with:
- Main class: `*Application.java`
- Active profile: `default`
- Working directory: Service root folder

### 2. Use Tmux or Terminator

Run multiple services in split terminals:
```bash
# Install tmux
sudo apt install tmux

# Start a tmux session
tmux new -s dev

# Split windows with Ctrl+B then "
# Switch between panes with Ctrl+B then arrow keys
```

### 3. Auto-Reload During Development

Spring Boot Dev Tools is already included in your services. Changes to code will auto-reload!

### 4. Debug Mode

To debug a service:
```bash
# Run with debug enabled
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=n,address=5005"

# Then attach debugger to localhost:5005
```

### 5. Quick Database Access

```bash
# PostgreSQL
psql -h localhost -p 5432 -U postgres -d authdb
psql -h localhost -p 5433 -U postgres -d userdb
psql -h localhost -p 5434 -U postgres -d mediadb

# MongoDB
mongosh mongodb://admin:admin123@localhost:27017/commentdb?authSource=admin

# Redis
redis-cli
```

## 🧹 Cleanup

### Stop Infrastructure (Keep Data)
```bash
./run-local-dev.sh stop-infra
```

### Remove Everything (Including Data)
```bash
./run-local-dev.sh clean
```

### Clean Build Artifacts
```bash
mvn clean
```

## 🔄 Switching Between Local and Docker

### Running Locally (This Guide)
- Use: `./run-local-dev.sh start-infra`
- Profile: **default**
- Services run on host machine

### Running in Docker (Full Container)
- Use: `docker compose up -d`
- Profile: **container**
- Everything runs in containers

**Don't mix them!** Use one approach at a time.

## ✅ Verification Checklist

After starting everything, verify:

- [ ] Infrastructure running: `./run-local-dev.sh status`
- [ ] Auth service: http://localhost:8084/actuator/health
- [ ] User service: http://localhost:8081/actuator/health
- [ ] Media service: http://localhost:8082/actuator/health
- [ ] Feed service: http://localhost:8083/actuator/health
- [ ] Comment service: http://localhost:8085/actuator/health
- [ ] Social Graph: http://localhost:8086/actuator/health
- [ ] Messaging service: http://localhost:8087/actuator/health
- [ ] ML Model: http://localhost:5000/health
- [ ] API Gateway: http://localhost:8080/actuator/health

## 🎉 Benefits of This Setup

✅ **Fast Development** - No container rebuild needed
✅ **Hot Reload** - Spring Boot DevTools auto-reload on changes
✅ **Easy Debugging** - Attach debugger directly
✅ **IDE Integration** - Full IDE support
✅ **Quick Iterations** - Instant code changes
✅ **Resource Efficient** - Only infrastructure in containers

Happy coding! 🚀

