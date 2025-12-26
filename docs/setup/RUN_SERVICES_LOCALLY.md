# 🚀 Running Services Locally - Complete Guide

This guide shows you **3 different ways** to run your services locally for development.

---

## 📋 Prerequisites

1. **Infrastructure must be running in Docker:**
   ```bash
   ./run-local-dev.sh start-infra
   ```

2. **Services must be built:**
   ```bash
   mvn clean package -DskipTests
   ```

---

## 🎯 Method 1: Interactive Menu (Recommended)

The easiest way to get started!

```bash
./run-services-local.sh
```

**Features:**
- 📋 Interactive menu with options
- 🔍 Check infrastructure status
- 📊 List service ports
- 🚀 Run single service or all services

**Menu Options:**

```
1) Run a single service - Select from a list
2) Run all services in tmux - All in one terminal (BEST!)
3) Generate script - Creates script for separate terminals
4) Check infrastructure status - Verify Docker services
5) List service ports - See all ports
6) Exit
```

### Using Tmux (Option 2 - Highly Recommended!)

```bash
./run-services-local.sh
# Choose option 2
```

**Tmux Keyboard Shortcuts:**
- `Ctrl+B` then `N` - Next window (service)
- `Ctrl+B` then `P` - Previous window
- `Ctrl+B` then `W` - List all windows
- `Ctrl+B` then `0-9` - Jump to window number
- `Ctrl+B` then `D` - Detach (services keep running!)
- `tmux attach -t social-backend` - Re-attach later

**Install tmux if needed:**
```bash
sudo apt install tmux
```

---

## 🎯 Method 2: One Command (Background)

Start all services in the background with logging:

```bash
./start-all-local.sh
```

**Features:**
- ✅ Starts all services automatically
- 📝 Logs to `logs/local/` directory
- 🛑 Press `Ctrl+C` to stop all services
- 🔄 Auto-starts infrastructure if needed

**View Logs:**
```bash
# All services
tail -f logs/local/*.log

# Specific service
tail -f logs/local/auth-service.log
tail -f logs/local/user-service.log
```

**Check if services are running:**
```bash
ps aux | grep spring-boot
```

---

## 🎯 Method 3: Manual (Full Control)

Run each service in a separate terminal window.

### Terminal 1: Infrastructure Status
```bash
./run-local-dev.sh status
```

### Terminal 2: Auth Service
```bash
cd auth-service
SPRING_PROFILES_ACTIVE=default ./mvnw spring-boot:run
```

### Terminal 3: User Service
```bash
cd user-service
SPRING_PROFILES_ACTIVE=default ./mvnw spring-boot:run
```

### Terminal 4: Media Service
```bash
cd media-service
SPRING_PROFILES_ACTIVE=default ./mvnw spring-boot:run
```

### Terminal 5: Feed Service
```bash
cd feed-service
SPRING_PROFILES_ACTIVE=default ./mvnw spring-boot:run
```

### Terminal 6: Comment Service
```bash
cd comment-service
SPRING_PROFILES_ACTIVE=default ./mvnw spring-boot:run
```

### Terminal 7: Social Graph Service
```bash
cd social-graph-service
SPRING_PROFILES_ACTIVE=default ./mvnw spring-boot:run
```

### Terminal 8: Messaging Service
```bash
cd messaging-service
SPRING_PROFILES_ACTIVE=default ./mvnw spring-boot:run
```

### Terminal 9: API Gateway
```bash
cd api-gateway
SPRING_PROFILES_ACTIVE=default ./mvnw spring-boot:run
```

### Terminal 10: ML Model
```bash
cd ml-model
python main.py
```

---

## 🔍 Verification

After starting services, verify they're running:

```bash
# Check health endpoints
curl http://localhost:8084/actuator/health  # auth-service
curl http://localhost:8081/actuator/health  # user-service
curl http://localhost:8082/actuator/health  # media-service
curl http://localhost:8083/actuator/health  # feed-service
curl http://localhost:8085/actuator/health  # comment-service
curl http://localhost:8086/actuator/health  # social-graph-service
curl http://localhost:8087/actuator/health  # messaging-service
curl http://localhost:8080/actuator/health  # api-gateway
curl http://localhost:5000/health           # ml-model
```

**Expected response:**
```json
{"status":"UP"}
```

---

## 📊 Service Ports Reference

| Service | Port | URL |
|---------|------|-----|
| **API Gateway** | 8080 | http://localhost:8080 |
| Auth Service | 8084 | http://localhost:8084 |
| User Service | 8081 | http://localhost:8081 |
| Media Service | 8082 | http://localhost:8082 |
| Feed Service | 8083 | http://localhost:8083 |
| Comment Service | 8085 | http://localhost:8085 |
| Social Graph | 8086 | http://localhost:8086 |
| Messaging | 8087 | http://localhost:8087 |
| ML Model | 5000 | http://localhost:5000 |

---

## 🛠️ Using Your IDE

### IntelliJ IDEA

1. **Open the project**
2. **Navigate to a service** (e.g., `auth-service`)
3. **Find the main class** (`AuthServiceApplication.java`)
4. **Right-click** → **Run 'AuthServiceApplication'**
5. **Edit Run Configuration:**
   - Environment variables: `SPRING_PROFILES_ACTIVE=default`
   - Working directory: `$MODULE_DIR$`

**Create Run Configuration for All Services:**
1. Run → Edit Configurations
2. Add Application
3. Main class: `com.pm.authservice.AuthServiceApplication`
4. Environment: `SPRING_PROFILES_ACTIVE=default`
5. Repeat for each service

### VS Code

1. **Install Java Extension Pack**
2. **Open the project**
3. **Create `.vscode/launch.json`:**

```json
{
  "version": "0.2.0",
  "configurations": [
    {
      "type": "java",
      "name": "Auth Service",
      "request": "launch",
      "mainClass": "com.pm.authservice.AuthServiceApplication",
      "projectName": "auth-service",
      "env": {
        "SPRING_PROFILES_ACTIVE": "default"
      }
    },
    {
      "type": "java",
      "name": "User Service",
      "request": "launch",
      "mainClass": "com.pm.userservice.UserServiceApplication",
      "projectName": "user-service",
      "env": {
        "SPRING_PROFILES_ACTIVE": "default"
      }
    }
    // Add more services...
  ]
}
```

4. **Press F5** to run

---

## 🐛 Troubleshooting

### Port Already in Use

**Problem:** `Port 8081 is already in use`

**Solution:**
```bash
# Find what's using the port
lsof -i :8081

# Kill the process
kill -9 <PID>

# Or kill all Java processes
pkill -9 java
```

### Infrastructure Not Running

**Problem:** `Connection refused` to database

**Solution:**
```bash
# Check infrastructure
./run-local-dev.sh status

# Start if not running
./run-local-dev.sh start-infra
```

### Wrong Profile

**Problem:** Service tries to connect to `postgres-auth:5432` instead of `localhost:5432`

**Solution:**
Make sure `SPRING_PROFILES_ACTIVE=default` is set!

```bash
# Set environment variable
export SPRING_PROFILES_ACTIVE=default

# Then run service
cd auth-service && mvn spring-boot:run
```

### Service Won't Start

**Problem:** Service fails to start

**Solution:**
```bash
# Clean and rebuild
cd <service-name>
mvn clean package -DskipTests

# Check logs
tail -f logs/local/<service-name>.log
```

---

## 💡 Development Tips

### 1. Hot Reload
Spring Boot DevTools auto-reloads on code changes!
- Make a change
- Save the file
- Service auto-restarts in ~5 seconds

### 2. Debug Mode
Run with debug enabled:
```bash
cd auth-service
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=n,address=5005"
```
Then attach your debugger to `localhost:5005`

### 3. Custom Port
Override port for a service:
```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=9999
```

### 4. Watch Logs in Real-time
```bash
# If using start-all-local.sh
tail -f logs/local/*.log

# Or use multitail
sudo apt install multitail
multitail logs/local/*.log
```

---

## 🔄 Recommended Workflow

### Daily Development:

1. **Start infrastructure** (once per day):
   ```bash
   ./run-local-dev.sh start-infra
   ```

2. **Start services** (using tmux):
   ```bash
   ./run-services-local.sh
   # Choose option 2 (tmux)
   ```

3. **Develop:**
   - Edit code in your IDE
   - Save files
   - Services auto-reload
   - Test changes immediately

4. **Stop for the day:**
   - If using tmux: `Ctrl+B` then `D` (detach, services keep running)
   - Or `Ctrl+C` in each terminal to stop

### End of Week Cleanup:
```bash
# Stop infrastructure
./run-local-dev.sh stop-infra

# Or clean everything
./run-local-dev.sh clean
```

---

## ✅ Comparison: Which Method?

| Method | Pros | Cons | Best For |
|--------|------|------|----------|
| **Interactive Menu** | Easy, flexible | Requires tmux | Most developers ✅ |
| **One Command** | Simple, logged | Background processes | Quick testing |
| **Manual** | Full control | Tedious | Debugging specific service |
| **IDE** | Best debugging | Setup per service | Professional dev |

**Recommendation:** Use **Interactive Menu with Tmux** (Method 1, Option 2)

---

## 📚 Additional Resources

- **QUICK_START.md** - Overall quick start guide
- **LOCAL_DEVELOPMENT_GUIDE.md** - Detailed local dev guide
- **LOCAL_DEV_SETUP_COMPLETE.md** - Setup completion guide
- **QUICK_START_CARD.txt** - Quick reference card

---

## 🎉 You're Ready!

Choose your method and start coding! All methods work great - pick the one that fits your workflow.

**Quick commands:**
```bash
# Method 1: Interactive
./run-services-local.sh

# Method 2: One command
./start-all-local.sh

# Method 3: Manual
cd auth-service && mvn spring-boot:run
```

Happy coding! 🚀💻

