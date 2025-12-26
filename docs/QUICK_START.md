# Quick Reference - Social Media Backend

## 🚀 Getting Started

### Option 1: Local Development (FASTEST) ⚡
```bash
# Start infrastructure only
./setup-local-infra.sh

# Run services locally in IDE or with Maven
cd auth-service && mvn spring-boot:run
```
📖 See [INFRASTRUCTURE_SETUP_GUIDE.md](INFRASTRUCTURE_SETUP_GUIDE.md)

### Option 2: Run Services Locally (Interactive Menu)
```bash
# Start infrastructure in Docker
./run-local-dev.sh start-infra

# Run services locally (interactive menu)
./run-services-local.sh
```

### Option 3: Run Everything in Docker (One Command)
```bash
./build-and-run.sh
```

## 🚀 Quick Start (Docker Mode)

```bash
./build-and-run.sh
```

That's it! This will:
- ✅ Build all JARs locally
- ✅ Create lightweight container images
- ✅ Start all services

## 📝 Common Commands

### Start Services
```bash
./build-and-run.sh                    # Build JARs + Start containers (RECOMMENDED)
podman-compose up --build             # Build everything in containers (slower)
podman-compose -f podman-compose2.yml up -d   # Start only (JARs must exist)
```

### Stop Services
```bash
./stop-all.sh                         # Stop all services
./stop-all.sh --clean                 # Stop + cleanup everything
podman-compose -f podman-compose2.yml down    # Stop (manual)
```

### Rebuild Single Service
```bash
./rebuild-service.sh auth-service     # Rebuild just one service
./rebuild-service.sh user-service
```

### View Logs
```bash
# All services
podman-compose -f podman-compose2.yml logs -f

# Specific service
podman-compose -f podman-compose2.yml logs -f auth-service
podman-compose -f podman-compose2.yml logs -f user-service

# Last 100 lines
podman-compose -f podman-compose2.yml logs --tail=100 -f
```

### Check Status
```bash
podman-compose -f podman-compose2.yml ps
podman ps -a
```

### Restart Services
```bash
# All services
podman-compose -f podman-compose2.yml restart

# Single service
podman-compose -f podman-compose2.yml restart auth-service
```

## 🌐 Service URLs

| Service | URL | Port |
|---------|-----|------|
| **API Gateway** | http://localhost:8080 | 8080 |
| Auth Service | http://localhost:8084 | 8084 |
| User Service | http://localhost:8081 | 8081 |
| Media Service | http://localhost:8082 | 8082 |
| Feed Service | http://localhost:8083 | 8083 |
| Comment Service | http://localhost:8085 | 8085 |
| Social Graph | http://localhost:8086 | 8086 |
| Messaging | http://localhost:8087 | 8087 |
| ML Model | http://localhost:5000 | 5000 |
| **MinIO Console** | http://localhost:9001 | 9001 |
| **RabbitMQ Console** | http://localhost:15672 | 15672 |

### Default Credentials
- **MinIO**: minioadmin / minioadmin
- **RabbitMQ**: guest / guest
- **MongoDB**: admin / admin123
- **PostgreSQL**: postgres / postgres

## 💻 Local Development (Recommended for Development)

### Start Infrastructure Only
```bash
./run-local-dev.sh start-infra
```

### Run Services Locally - Interactive Menu
```bash
./run-services-local.sh
```

**Menu Options:**
1. Run a single service (select from list)
2. Run all services in tmux (recommended)
3. Generate script to run all in separate terminals
4. Check infrastructure status
5. List service ports

### Manual Commands
```bash
# Run individual services
cd auth-service && mvn spring-boot:run
cd user-service && mvn spring-boot:run
cd media-service && mvn spring-boot:run
# etc...

# Or use the helper script
./run-local-dev.sh run-service auth-service
```

### Benefits of Local Development
✅ **Fast iterations** - No container rebuild (saves 30-60s per change)
✅ **Hot reload** - Spring Boot DevTools auto-reloads on save
✅ **Easy debugging** - Attach debugger directly
✅ **IDE support** - Full breakpoint support

## 🔧 Development Workflow (Docker Mode)

### 1. Make Code Changes
Edit your code in any service (e.g., `auth-service/src/main/java/...`)

### 2. Rebuild & Test
```bash
# Quick rebuild of changed service
./rebuild-service.sh auth-service

# View logs to verify
podman-compose -f podman-compose2.yml logs -f auth-service
```

### 3. Test Changes
```bash
# Health check
curl http://localhost:8084/actuator/health

# API test via gateway
curl http://localhost:8080/api/auth/health
```

## 🗂️ File Structure

```
social-media-backend/
├── build-and-run.sh           # ⭐ Main build script
├── rebuild-service.sh         # Rebuild single service
├── stop-all.sh                # Stop and cleanup
├── podman-compose.yml         # Full build in containers
├── podman-compose2.yml        # Runtime-only (faster)
├── BUILD_AND_RUN_GUIDE.md     # Detailed documentation
│
├── auth-service/
│   ├── Containerfile          # Multi-stage build
│   ├── Containerfile2         # Runtime-only
│   └── target/                # Built JAR here
│
├── user-service/
├── media-service/
├── feed-service/
├── comment-service/
├── social-graph-service/
├── messaging-service/
├── api-gateway/
└── ml-model/
```

## 🐛 Troubleshooting

### Services Won't Start
```bash
# Check logs
podman-compose -f podman-compose2.yml logs

# Rebuild everything
./stop-all.sh --clean
./build-and-run.sh
```

### Port Already in Use
```bash
# Find what's using the port
sudo lsof -i :8080

# Or kill all related containers
podman stop $(podman ps -aq)
```

### JAR File Not Found
```bash
# Build JARs manually
mvn clean package -DskipTests

# Or use the automated script
./build-and-run.sh
```

### Database Issues
```bash
# Reset databases
./stop-all.sh --clean

# Restart fresh
./build-and-run.sh
```

## 📚 More Information

- **Full Guide**: See [BUILD_AND_RUN_GUIDE.md](BUILD_AND_RUN_GUIDE.md)
- **Documentation**: See [DOCUMENTATION_INDEX.md](DOCUMENTATION_INDEX.md)
- **Architecture**: See `docs/` folder

## 🔄 Comparison: Which Approach?

| Approach | Speed | Image Size | Best For |
|----------|-------|------------|----------|
| **./build-and-run.sh** | ⚡⚡⚡ Fast | Small | **Most cases** ✅ |
| podman-compose.yml | 🐌 Slow | Large | Testing isolation |
| podman-compose2.yml | ⚡⚡ Medium | Small | CI/CD |

**Recommendation**: Use `./build-and-run.sh` for 99% of cases!

## 💡 Tips

1. **First time setup**: Just run `./build-and-run.sh`
2. **Daily development**: Use `./rebuild-service.sh <service>` for quick iterations
3. **End of day**: Run `./stop-all.sh` to save resources
4. **Fresh start**: Run `./stop-all.sh --clean` then `./build-and-run.sh`
5. **Check health**: Visit http://localhost:8080/actuator/health

---

**Need help?** Check [BUILD_AND_RUN_GUIDE.md](BUILD_AND_RUN_GUIDE.md) for detailed documentation.

