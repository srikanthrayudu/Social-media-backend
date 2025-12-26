╔══════════════════════════════════════════════════════════════╗
║  Docker-Compose Style Startup Script - User Guide           ║
╚══════════════════════════════════════════════════════════════╝

📋 OVERVIEW
═══════════════════════════════════════════════════════════════

I've created a script that works like "docker-compose up" but for
native local deployment. It handles all infrastructure and services
startup in the correct order with proper error handling.

═══════════════════════════════════════════════════════════════

🚀 QUICK START
═══════════════════════════════════════════════════════════════

Start all services:
  ./start-all-services.sh

Stop all services:
  ./stop-all-services.sh

That's it! The script handles everything automatically.

═══════════════════════════════════════════════════════════════

📊 WHAT THE SCRIPT DOES
═══════════════════════════════════════════════════════════════

STEP 1: Start Infrastructure (Automatic)
───────────────────────────────────────────────────────────────
  ✓ PostgreSQL (port 5432)
    - Creates databases: authdb, userdb, mediadb
  ✓ MongoDB (port 27017)
    - Creates databases: commentdb, messaging, socialgraphdb
  ✓ Redis (port 6379)
  ✓ RabbitMQ (port 5672)
  ✓ MinIO (port 9000)

STEP 2: Build All Services (Automatic)
───────────────────────────────────────────────────────────────
  ✓ mvn clean install -DskipTests
  ✓ Shows progress with dots
  ✓ Logs to: logs/build.log

STEP 3: Start Services in Order (Automatic)
───────────────────────────────────────────────────────────────
  1. auth-service (8084)      - Critical
  2. user-service (8081)      - Critical
  3. media-service (8082)     - Optional
  4. comment-service (8085)   - Optional
  5. feed-service (8083)      - Optional
  6. social-graph-service (8086) - Optional
  7. messaging-service (8087) - Optional
  8. api-gateway (8080)       - Optional

Each service waits for health check before continuing.

STEP 4: Verify & Report (Automatic)
───────────────────────────────────────────────────────────────
  ✓ Checks health of all services
  ✓ Shows summary of what's UP/DOWN
  ✓ Provides access URLs
  ✓ Keeps monitoring

═══════════════════════════════════════════════════════════════

⏱️  STARTUP TIME
═══════════════════════════════════════════════════════════════

Expected total time: 3-5 minutes

Breakdown:
  - Infrastructure: 30-60 seconds
  - Build: 1-2 minutes
  - Services: 1-2 minutes
  - Total: ~3-5 minutes

═══════════════════════════════════════════════════════════════

📁 LOGS & OUTPUT
═══════════════════════════════════════════════════════════════

All logs are saved to: logs/

Files created:
  logs/build.log              - Maven build output
  logs/auth-service.log       - Auth service logs
  logs/user-service.log       - User service logs
  logs/media-service.log      - Media service logs
  logs/feed-service.log       - Feed service logs
  logs/comment-service.log    - Comment service logs
  logs/messaging-service.log  - Messaging service logs
  logs/social-graph-service.log - Social graph logs
  logs/api-gateway.log        - API Gateway logs
  logs/*.pid                  - Process ID files

View logs in real-time:
  tail -f logs/auth-service.log
  tail -f logs/user-service.log
  tail -f logs/api-gateway.log

═══════════════════════════════════════════════════════════════

🎯 USAGE EXAMPLES
═══════════════════════════════════════════════════════════════

Example 1: Start Everything
───────────────────────────────────────────────────────────────
./start-all-services.sh

Output:
  ╔══════════════════════════════════════════════════════════╗
  ║  STEP 1: Starting Infrastructure Services               ║
  ╚══════════════════════════════════════════════════════════╝
  
  1.1 PostgreSQL
    Checking PostgreSQL... ✓ Running
    Waiting for PostgreSQL on port 5432... ✓ Ready (2s)
    Creating databases...
      ✓ authdb exists
      ✓ userdb exists
      ✓ mediadb exists
  
  1.2 MongoDB
    Checking MongoDB... ✓ Running
    Waiting for MongoDB on port 27017... ✓ Ready (1s)
    Creating MongoDB databases...
      ✓ MongoDB databases ready
  
  [... continues ...]

Example 2: Stop Everything
───────────────────────────────────────────────────────────────
./stop-all-services.sh

Output:
  ╔══════════════════════════════════════════════════════════╗
  ║  Stopping All Services                                   ║
  ╚══════════════════════════════════════════════════════════╝
  
  Stopping microservices...
    Stopping auth-service (PID: 12345)... ✓
    Stopping user-service (PID: 12346)... ✓
    [... continues ...]
  
  ✅ All services stopped

Example 3: Restart Specific Service
───────────────────────────────────────────────────────────────
# Stop all
./stop-all-services.sh

# Edit code
nano user-service/src/main/java/...

# Start all again
./start-all-services.sh

═══════════════════════════════════════════════════════════════

🔧 TROUBLESHOOTING
═══════════════════════════════════════════════════════════════

Problem: Build fails
───────────────────────────────────────────────────────────────
Solution:
  1. Check logs/build.log
  2. Fix compilation errors
  3. Run again: ./start-all-services.sh

Problem: Service fails to start
───────────────────────────────────────────────────────────────
Solution:
  1. Check logs/<service-name>.log
  2. Common issues:
     - PostgreSQL not running
     - Port already in use
     - Database doesn't exist
  3. Fix issue and run again

Problem: Port already in use
───────────────────────────────────────────────────────────────
Solution:
  1. Run: ./stop-all-services.sh
  2. Check: lsof -i :8080
  3. Kill process: kill -9 <PID>
  4. Run again: ./start-all-services.sh

Problem: Service timeout
───────────────────────────────────────────────────────────────
Solution:
  1. Service might need more time
  2. Check logs: tail -f logs/<service-name>.log
  3. Wait a bit longer
  4. Adjust STARTUP_TIMEOUT in script if needed

═══════════════════════════════════════════════════════════════

✅ FEATURES
═══════════════════════════════════════════════════════════════

✓ Automatic Infrastructure Startup
  - Starts PostgreSQL, MongoDB, Redis, RabbitMQ, MinIO
  - Creates databases automatically
  - Waits for services to be ready

✓ Smart Error Handling
  - Exits on critical failures (auth, user services)
  - Continues on optional failures (media, feed, etc.)
  - Shows clear error messages

✓ Health Checks
  - Waits for each service to be ready
  - Checks HTTP endpoints
  - Timeouts after 60 seconds

✓ Dependency Order
  - Services start in correct order
  - Waits between services
  - Handles dependencies properly

✓ Comprehensive Logging
  - All output to log files
  - Separate log per service
  - Easy to debug issues

✓ Clean Shutdown
  - Stops all services gracefully
  - Kills stuck processes
  - Frees all ports

✓ Status Reporting
  - Shows what's UP/DOWN
  - Lists all access URLs
  - Provides management commands

═══════════════════════════════════════════════════════════════

📋 COMPARISON WITH DOCKER-COMPOSE
═══════════════════════════════════════════════════════════════

docker-compose up              vs    ./start-all-services.sh
─────────────────────────────────────────────────────────────
Starts all containers          →     Starts all services
Builds images                  →     Runs mvn clean install
Shows logs                     →     Saves to logs/
Waits for health               →     Checks /actuator/health
Stops with Ctrl+C              →     Use ./stop-all-services.sh
Auto-restart on crash          →     Manual restart needed
Isolated networking            →     All on localhost
Resource limits                →     No limits (native)
Volume mounts                  →     Direct file access

═══════════════════════════════════════════════════════════════

🎯 ACCESS POINTS AFTER STARTUP
═══════════════════════════════════════════════════════════════

Microservices:
  http://localhost:8080  - API Gateway (main entry point)
  http://localhost:8084  - Auth Service
  http://localhost:8081  - User Service
  http://localhost:8082  - Media Service
  http://localhost:8083  - Feed Service
  http://localhost:8085  - Comment Service
  http://localhost:8086  - Social Graph Service
  http://localhost:8087  - Messaging Service

Infrastructure UIs:
  http://localhost:15672 - RabbitMQ Management (guest/guest)
  http://localhost:9001  - MinIO Console (minioadmin/minioadmin)

Health Checks:
  curl http://localhost:8080/actuator/health
  curl http://localhost:8084/actuator/health
  curl http://localhost:8081/actuator/health

═══════════════════════════════════════════════════════════════

📝 SCRIPT DETAILS
═══════════════════════════════════════════════════════════════

Files:
  start-all-services.sh - Main startup script (executable)
  stop-all-services.sh  - Shutdown script (executable)

Requirements:
  ✓ PostgreSQL installed
  ✓ MongoDB installed
  ✓ Redis installed (optional)
  ✓ RabbitMQ installed (optional)
  ✓ MinIO installed (optional)
  ✓ Java 17+ and Maven installed
  ✓ All services already configured (done!)

Configuration:
  STARTUP_TIMEOUT=60  - Max wait time per service
  LOG_DIR=logs        - Where to save logs

═══════════════════════════════════════════════════════════════

✅ READY TO USE
═══════════════════════════════════════════════════════════════

Everything is set up! Just run:

  ./start-all-services.sh

The script will:
  1. Start all infrastructure
  2. Build all services
  3. Start services in order
  4. Show you the status
  5. Provide access URLs

When done:
  ./stop-all-services.sh

═══════════════════════════════════════════════════════════════

Created: December 25, 2025
Script: start-all-services.sh
Similar to: docker-compose up
Status: ✅ Ready to use!

═══════════════════════════════════════════════════════════════

