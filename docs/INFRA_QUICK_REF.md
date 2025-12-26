# Infrastructure Setup - Quick Reference Card

## 🎯 One-Line Quick Start

```bash
./setup-local-infra.sh
```

That's it! All infrastructure will be running and ready for local development.

---

## 📋 Common Commands

| Command | What It Does |
|---------|--------------|
| `./setup-local-infra.sh` | Start all infrastructure |
| `./setup-local-infra.sh status` | Check health of all services |
| `./setup-local-infra.sh logs` | View all logs |
| `./setup-local-infra.sh logs redis` | View logs for specific service |
| `./setup-local-infra.sh stop` | Stop all infrastructure |
| `./setup-local-infra.sh restart` | Restart all infrastructure |
| `./setup-local-infra.sh clean` | ⚠️ Stop and delete all data |

---

## 🔌 Connection Details (Copy-Paste Ready)

### PostgreSQL Connections
```bash
# Auth Service DB
Host: localhost
Port: 5432
Database: authdb
User: postgres
Password: postgres

# User Service DB
Host: localhost
Port: 5433
Database: userdb
User: postgres
Password: postgres

# Media Service DB
Host: localhost
Port: 5434
Database: mediadb
User: postgres
Password: postgres
```

### MongoDB
```bash
Host: localhost
Port: 27017
User: admin
Password: admin123
Connection String: mongodb://admin:admin123@localhost:27017
```

### Redis
```bash
Host: localhost
Port: 6379
# No authentication required
```

### RabbitMQ
```bash
# AMQP Connection
Host: localhost
Port: 5672
User: guest
Password: guest

# Management UI
URL: http://localhost:15672
User: guest
Password: guest
```

### MinIO (S3)
```bash
# API Endpoint
URL: http://localhost:9000
Access Key: minioadmin
Secret Key: minioadmin

# Web Console
URL: http://localhost:9001
Access Key: minioadmin
Secret Key: minioadmin
```

---

## 🚀 Running Services After Infrastructure

### Option 1: Maven
```bash
cd auth-service
mvn spring-boot:run
```

### Option 2: Helper Script
```bash
./run-local-dev.sh run-service auth-service
```

### Option 3: IDE
Just run the main application class from IntelliJ IDEA

---

## 📊 Service Ports

| Service | Port |
|---------|------|
| api-gateway | 8080 |
| user-service | 8081 |
| media-service | 8082 |
| feed-service | 8083 |
| auth-service | 8084 |
| comment-service | 8085 |
| social-graph-service | 8086 |
| messaging-service | 8087 |
| ml-model | 5000 |

---

## 🔧 Troubleshooting

### Check if a service is running
```bash
./setup-local-infra.sh status
```

### View logs for debugging
```bash
./setup-local-infra.sh logs redis
./setup-local-infra.sh logs postgres-auth
```

### Complete reset
```bash
./setup-local-infra.sh clean
./setup-local-infra.sh start
```

### Check if a port is in use
```bash
sudo lsof -i :5432  # PostgreSQL
sudo lsof -i :6379  # Redis
sudo lsof -i :27017 # MongoDB
```

---

## 📖 Full Documentation

For complete details, see: [INFRASTRUCTURE_SETUP_GUIDE.md](INFRASTRUCTURE_SETUP_GUIDE.md)

---

**💡 Tip:** Bookmark this file for quick reference during development!

