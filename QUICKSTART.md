# 🚀 Quick Start Guide

Get the Social Media Backend up and running in 5 minutes!

---

## Option 1: One-Command Setup (Recommended for New Developers)

```bash
./scripts/dev-setup.sh
```

This will:
- ✅ Check prerequisites
- ✅ Build all services
- ✅ Start infrastructure
- ✅ Start all microservices
- ✅ Create demo user
- ✅ Run health check

---

## Option 2: Docker Compose Only

```bash
# Start all services
docker-compose up -d

# Wait 30-60 seconds, then create demo user
./scripts/startup-with-demo.sh --skip-compose

# Verify everything is running
./scripts/health-check.sh
```

---

## Option 3: Manual Step-by-Step

```bash
# 1. Start infrastructure
docker-compose up -d postgres-auth postgres-user postgres-media postgres-feed postgres-messaging redis rabbitmq minio

# 2. Wait 10 seconds for databases
sleep 10

# 3. Start Eureka Server
docker-compose up -d eureka-server

# 4. Wait 15 seconds for Eureka
sleep 15

# 5. Start all services
docker-compose up -d

# 6. Create demo user
./scripts/startup-with-demo.sh --skip-compose

# 7. Check health
./scripts/health-check.sh
```

---

## 🧪 Test It Works

```bash
# Run E2E tests
./scripts/test-e2e.sh

# Or test manually:
curl -X POST http://localhost:8080/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"demo_user","password":"demo123"}'
```

---

## 📍 Access Points

| Service | URL | Credentials |
|---------|-----|-------------|
| API Gateway | http://localhost:8080 | - |
| Eureka Dashboard | http://localhost:8761 | - |
| RabbitMQ Console | http://localhost:15672 | guest / guest |
| MinIO Console | http://localhost:9001 | minioadmin / minioadmin |

---

## 🔑 Demo Credentials

```
Username: demo_user
Password: demo123
Email:    demo_user@example.com
```

---

## 🛠️ Common Commands

```bash
# View logs
docker-compose logs -f

# Restart a service
docker-compose restart media-service

# Stop all services
docker-compose down

# Start services
docker-compose up -d

# Check health
./scripts/health-check.sh

# Run tests
./scripts/test-e2e.sh
```

---

## 🆘 Troubleshooting

### Services not starting?

```bash
# Check Docker is running
docker ps

# Check logs
docker-compose logs -f

# Restart everything
docker-compose down
docker-compose up -d
```

### Demo user not working?

```bash
# Recreate demo user
./scripts/startup-with-demo.sh --skip-compose
```

### Ports already in use?

```bash
# Stop conflicting services
sudo lsof -i :8080  # Check what's using port 8080
# Kill the process or change ports in docker-compose.yml
```

---

## 📚 Next Steps

1. Read the [README.md](README.md) for full documentation
2. Check [docs/active/](docs/active/) for guides
3. Run health checks: `./scripts/health-check.sh`
4. Run tests: `./scripts/test-e2e.sh`

---

**Happy coding! 🎉**

