# 🚀 Quick Start - Application Configuration

## One-Line Setup

```bash
./setup-local-infra.sh && cd auth-service && mvn spring-boot:run
```

---

## 📋 Service Startup Order (Recommended)

```bash
# Terminal 1 - Infrastructure
./setup-local-infra.sh

# Terminal 2 - Auth Service (run first - others depend on it)
cd auth-service && mvn spring-boot:run

# Terminal 3 - User Service (run second - others depend on it)
cd user-service && mvn spring-boot:run

# Terminal 4+ - Other services (any order)
cd media-service && mvn spring-boot:run
cd feed-service && mvn spring-boot:run
cd messaging-service && mvn spring-boot:run
cd comment-service && mvn spring-boot:run
cd social-graph-service && mvn spring-boot:run

# Last - API Gateway
cd api-gateway && mvn spring-boot:run -Dspring-boot.run.profiles=local
```

---

## 🔌 Connection Strings (Copy-Paste Ready)

### PostgreSQL
```bash
# Auth DB
jdbc:postgresql://localhost:5432/authdb
# Username: postgres, Password: postgres

# User DB
jdbc:postgresql://localhost:5433/userdb
# Username: postgres, Password: postgres

# Media DB
jdbc:postgresql://localhost:5434/mediadb
# Username: postgres, Password: postgres
```

### MongoDB
```bash
# Comment Service
mongodb://admin:admin123@localhost:27017/commentdb?authSource=admin

# Social Graph Service
mongodb://admin:admin123@localhost:27017/socialgraphdb?authSource=admin

# Messaging Service
mongodb://admin:admin123@localhost:27017/messaging?authSource=admin
```

### Redis
```bash
localhost:6379
# No authentication required
```

### RabbitMQ
```bash
# AMQP
localhost:5672
# Username: guest, Password: guest

# Management UI
http://localhost:15672
# Username: guest, Password: guest
```

---

## 🌐 Service URLs

| Service | URL | Status Check |
|---------|-----|--------------|
| API Gateway | http://localhost:8080 | http://localhost:8080/actuator/health |
| Auth Service | http://localhost:8084 | http://localhost:8084/actuator/health |
| User Service | http://localhost:8081 | http://localhost:8081/actuator/health |
| Media Service | http://localhost:8082 | http://localhost:8082/actuator/health |
| Feed Service | http://localhost:8083 | http://localhost:8083/actuator/health |
| Comment Service | http://localhost:8085 | http://localhost:8085/actuator/health |
| Social Graph | http://localhost:8086 | http://localhost:8086/actuator/health |
| Messaging | http://localhost:8087 | http://localhost:8087/actuator/health |
| ML Model | http://localhost:5000 | http://localhost:5000/health |

---

## 🧪 Quick Tests

```bash
# Test all health endpoints
for port in 8080 8081 8082 8083 8084 8085 8086 8087; do
  echo "Testing port $port..."
  curl -s http://localhost:$port/actuator/health | grep -q UP && echo "✅ $port OK" || echo "❌ $port FAIL"
done

# Test databases
psql -h localhost -p 5432 -U postgres -d authdb -c "SELECT 1"
mongosh --quiet --eval "db.adminCommand('ping')" "mongodb://admin:admin123@localhost:27017/commentdb?authSource=admin"
redis-cli ping
```

---

## 🔑 Common Environment Variables

```bash
# JWT Secret (same for all services)
export AUTH_JWT_SECRET=MySecureJwtKey2025-ChangeMeInProduction-64CharSecret12345

# Webhook Secrets
export AUTH_WEBHOOK_SECRET=default-webhook-secret-change-me-in-production
export USER_SYNC_WEBHOOK_SECRET=default-webhook-secret-change-me

# Database (if needed to override)
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/authdb
export SPRING_DATASOURCE_USERNAME=postgres
export SPRING_DATASOURCE_PASSWORD=postgres
```

---

## 🛠️ Troubleshooting

### Service won't start?
```bash
# Check if infrastructure is running
./setup-local-infra.sh status

# Check if port is already in use
sudo lsof -i :8084  # Replace with your service port

# View infrastructure logs
./setup-local-infra.sh logs
```

### Can't connect to database?
```bash
# Test PostgreSQL
telnet localhost 5432

# Test MongoDB
mongosh "mongodb://admin:admin123@localhost:27017" --eval "db.adminCommand('ping')"

# Test Redis
redis-cli ping
```

### JWT Token errors?
Make sure all services use the same secret:
```bash
grep -r "AUTH_JWT_SECRET" */src/main/resources/application*.properties
# Should all show: MySecureJwtKey2025-ChangeMeInProduction-64CharSecret12345
```

---

## 📖 Full Documentation

- [APPLICATION_CONFIG_GUIDE.md](APPLICATION_CONFIG_GUIDE.md) - Complete config guide
- [INFRASTRUCTURE_SETUP_GUIDE.md](INFRASTRUCTURE_SETUP_GUIDE.md) - Infrastructure setup
- [NETWORK_CONFIGURATION.md](NETWORK_CONFIGURATION.md) - Network details
- [CONFIG_FIX_SUMMARY.md](CONFIG_FIX_SUMMARY.md) - What was fixed

---

**💡 Pro Tip:** Use your IDE's run configurations to start all services with one click!

**Last Updated:** December 24, 2025

