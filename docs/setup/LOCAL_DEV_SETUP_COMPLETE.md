# ✅ Local Development Setup Complete

## 🎯 What Was Set Up

I've configured your project to run **infrastructure in Docker** while running **services locally** for faster development.

## 📦 Files Created

### 1. **docker-compose-infra.yml**
Infrastructure-only Docker Compose file with:
- PostgreSQL (3 instances for auth, user, media)
- Redis
- MongoDB
- RabbitMQ
- MinIO (S3-compatible storage)

### 2. **run-local-dev.sh**
Management script with commands:
- `./run-local-dev.sh start-infra` - Start infrastructure
- `./run-local-dev.sh stop-infra` - Stop infrastructure
- `./run-local-dev.sh status` - Check status
- `./run-local-dev.sh logs` - View logs
- `./run-local-dev.sh clean` - Remove everything
- `./run-local-dev.sh run-service <name>` - Run a service locally

### 3. **LOCAL_DEVELOPMENT_GUIDE.md**
Complete guide with:
- How to start infrastructure
- How to run services locally
- Connection details for all infrastructure
- Troubleshooting tips
- Pro tips for development

## 🔧 Configuration Changes Made

### Fixed Database Port Configurations

**user-service/src/main/resources/application.properties:**
```properties
# Changed from localhost:5432 to localhost:5433
spring.datasource.url=jdbc:postgresql://localhost:5433/userdb
```

**media-service/src/main/resources/application.properties:**
```properties
# Changed from localhost:5432 to localhost:5434
spring.datasource.url=jdbc:postgresql://localhost:5434/mediadb
```

**Why?** Each PostgreSQL instance runs on a different host port:
- Auth DB: `localhost:5432`
- User DB: `localhost:5433`
- Media DB: `localhost:5434`

## 🚀 How to Use

### Step 1: Start Infrastructure

```bash
# Using the script
./run-local-dev.sh start-infra

# OR manually with docker compose
docker compose -f docker-compose-infra.yml up -d
```

**Note:** Make sure Docker is installed and running:
```bash
# Check Docker status
systemctl status docker

# Start Docker if needed
sudo systemctl start docker
```

### Step 2: Run Services Locally

#### Option A: Using Your IDE (Recommended)

1. Open IntelliJ IDEA or VS Code
2. Open any service (e.g., auth-service)
3. Run the main Application class
4. Make sure to use **default** profile (NOT container)

#### Option B: Using Maven

```bash
# In separate terminal windows
cd auth-service && mvn spring-boot:run
cd user-service && mvn spring-boot:run
cd media-service && mvn spring-boot:run
cd feed-service && mvn spring-boot:run
# ... and so on
```

#### Option C: Using the Script

```bash
# In separate terminal windows
./run-local-dev.sh run-service auth-service
./run-local-dev.sh run-service user-service
# ... and so on
```

### Step 3: Test the Setup

```bash
# Check infrastructure is running
./run-local-dev.sh status

# Check services are running
curl http://localhost:8084/actuator/health  # auth-service
curl http://localhost:8081/actuator/health  # user-service
curl http://localhost:8082/actuator/health  # media-service
```

## 📊 Infrastructure Connection Details

Once infrastructure is running, your local services will connect to:

| Service | Host | Port | Database | Credentials |
|---------|------|------|----------|-------------|
| PostgreSQL (Auth) | localhost | 5432 | authdb | postgres/postgres |
| PostgreSQL (User) | localhost | 5433 | userdb | postgres/postgres |
| PostgreSQL (Media) | localhost | 5434 | mediadb | postgres/postgres |
| Redis | localhost | 6379 | - | No password |
| MongoDB | localhost | 27017 | - | admin/admin123 |
| RabbitMQ | localhost | 5672 | - | guest/guest |
| RabbitMQ UI | localhost | 15672 | - | guest/guest |
| MinIO API | localhost | 9000 | - | minioadmin/minioadmin |
| MinIO Console | localhost | 9001 | - | minioadmin/minioadmin |

## 🎨 Service Ports

Your application services will run on these ports locally:

| Service | Port | Profile |
|---------|------|---------|
| api-gateway | 8080 | default |
| auth-service | 8084 | default |
| user-service | 8081 | default |
| media-service | 8082 | default |
| feed-service | 8083 | default |
| comment-service | 8085 | default |
| social-graph-service | 8086 | default |
| messaging-service | 8087 | default |
| ml-model | 5000 | - |

## 🔑 Key Points

### ✅ Benefits of This Setup

1. **Fast Development** - No need to rebuild containers
2. **Hot Reload** - Spring Boot DevTools auto-reloads on code changes
3. **Easy Debugging** - Attach debugger directly to local process
4. **IDE Integration** - Full support for breakpoints, step-through debugging
5. **Quick Iterations** - See changes immediately
6. **Lower Resource Usage** - Only infrastructure in containers

### ⚠️ Important Notes

1. **Always use 'default' profile** when running locally
2. **Don't mix Docker and local** - Run either all in Docker OR infrastructure in Docker + services locally
3. **Start infrastructure first** before running any service
4. **Port conflicts** - Make sure no other service is using these ports

## 🐛 Troubleshooting

### Docker Not Running

**Problem:** Commands fail with "Cannot connect to Docker daemon"

**Solution:**
```bash
# Start Docker service
sudo systemctl start docker

# Enable Docker to start on boot
sudo systemctl enable docker

# Add your user to docker group (logout/login required)
sudo usermod -aG docker $USER
```

### Port Already in Use

**Problem:** Service fails with "Port 8081 already in use"

**Solution:**
```bash
# Find what's using the port
lsof -i :8081

# Kill the process
kill -9 <PID>
```

### Can't Connect to Database

**Problem:** Service can't connect to PostgreSQL

**Solution:**
1. Check infrastructure is running: `./run-local-dev.sh status`
2. Verify correct port in application.properties:
   - auth-service: `localhost:5432`
   - user-service: `localhost:5433`
   - media-service: `localhost:5434`

### Wrong Profile

**Problem:** Service tries to connect to `postgres-auth:5432` instead of `localhost:5432`

**Solution:**
- Make sure `SPRING_PROFILES_ACTIVE=default` (not "container")
- Check your IDE run configuration

## 📚 Documentation Files

- **LOCAL_DEVELOPMENT_GUIDE.md** - Complete development guide
- **DOCKER_SETUP_SUMMARY.md** - Docker configuration explained
- **COMPLETE_DOCKER_ANALYSIS.md** - Port and networking analysis

## 🎯 Quick Reference Commands

```bash
# Start everything
./run-local-dev.sh start-infra

# Check status
./run-local-dev.sh status

# View logs
./run-local-dev.sh logs

# Stop everything (keeps data)
./run-local-dev.sh stop-infra

# Remove everything (deletes data)
./run-local-dev.sh clean

# Run a service
cd auth-service && mvn spring-boot:run
```

## 🔄 Switching Between Modes

### Local Development (This Setup)
```bash
# Start infrastructure only
./run-local-dev.sh start-infra

# Run services with Maven/IDE
cd auth-service && mvn spring-boot:run
```

### Full Docker Mode
```bash
# Stop local infrastructure first
./run-local-dev.sh stop-infra

# Run everything in Docker
docker compose up -d
```

**Important:** Don't run both at the same time!

## ✅ Verification Checklist

After setup, verify:

- [ ] Docker is installed and running
- [ ] Infrastructure started: `./run-local-dev.sh status`
- [ ] Can connect to databases:
  - [ ] `psql -h localhost -p 5432 -U postgres -d authdb`
  - [ ] `psql -h localhost -p 5433 -U postgres -d userdb`
  - [ ] `psql -h localhost -p 5434 -U postgres -d mediadb`
- [ ] Can access Redis: `redis-cli ping`
- [ ] Can access MongoDB: `mongosh mongodb://admin:admin123@localhost:27017`
- [ ] Services start locally without errors
- [ ] Health endpoints respond:
  - [ ] http://localhost:8084/actuator/health
  - [ ] http://localhost:8081/actuator/health
  - [ ] http://localhost:8082/actuator/health

## 🎉 You're All Set!

Everything is configured for local development. Just start the infrastructure and run your services locally for a fast, efficient development experience.

**Next Steps:**
1. Start infrastructure: `./run-local-dev.sh start-infra`
2. Open your IDE
3. Run the services you need
4. Start coding! 🚀

Happy coding! 💻

