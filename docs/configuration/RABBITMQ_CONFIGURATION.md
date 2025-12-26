╔══════════════════════════════════════════════════════════════╗
║  RabbitMQ Configuration - Where It's Connected               ║
╚══════════════════════════════════════════════════════════════╝

📍 RABBITMQ USAGE IN YOUR MICROSERVICES
═══════════════════════════════════════════════════════════════

Only 1 service uses RabbitMQ:
  ✓ media-service (for async media processing)

Services that DO NOT use RabbitMQ:
  • auth-service (only uses PostgreSQL)
  • user-service (uses PostgreSQL + Redis)
  • feed-service (stateless, no queue)
  • comment-service (only uses MongoDB)
  • messaging-service (uses MongoDB + Redis + WebSocket)
  • social-graph-service (only uses MongoDB)
  • api-gateway (uses Redis)

═══════════════════════════════════════════════════════════════

📋 MEDIA-SERVICE RABBITMQ CONFIGURATION
═══════════════════════════════════════════════════════════════

File: media-service/src/main/resources/application.properties

Configuration:
  spring.rabbitmq.host=${RABBITMQ_HOST:localhost}
  spring.rabbitmq.port=${RABBITMQ_PORT:5672}
  spring.rabbitmq.username=${RABBITMQ_USERNAME:guest}
  spring.rabbitmq.password=${RABBITMQ_PASSWORD:guest}

Connection Details:
  ✓ Host: localhost
  ✓ Port: 5672 (AMQP)
  ✓ Username: guest
  ✓ Password: guest
  ✓ Management UI: http://localhost:15672

═══════════════════════════════════════════════════════════════

🔍 CURRENT STATUS
═══════════════════════════════════════════════════════════════

RabbitMQ Status: ⚠️ NOT RUNNING

To check:
  sudo systemctl status rabbitmq-server
  sudo ss -tlnp | grep 5672

═══════════════════════════════════════════════════════════════

✅ HOW TO START RABBITMQ
═══════════════════════════════════════════════════════════════

If RabbitMQ is installed:
───────────────────────────────────────────────────────────────
# Start RabbitMQ service
sudo systemctl start rabbitmq-server

# Enable on boot
sudo systemctl enable rabbitmq-server

# Check status
sudo systemctl status rabbitmq-server

# Verify it's listening
sudo ss -tlnp | grep 5672

If RabbitMQ is NOT installed:
───────────────────────────────────────────────────────────────
# Install RabbitMQ
sudo apt update
sudo apt install -y rabbitmq-server

# Start service
sudo systemctl start rabbitmq-server
sudo systemctl enable rabbitmq-server

# Enable management plugin (optional, for web UI)
sudo rabbitmq-plugins enable rabbitmq_management

# Access management UI
http://localhost:15672
Username: guest
Password: guest

═══════════════════════════════════════════════════════════════

🎯 WHICH SERVICES NEED WHAT
═══════════════════════════════════════════════════════════════

auth-service:
  ✓ PostgreSQL (localhost:5432) - REQUIRED
  ✗ RabbitMQ - NOT NEEDED
  ✗ Redis - NOT NEEDED
  ✗ MongoDB - NOT NEEDED

user-service:
  ✓ PostgreSQL (localhost:5432) - REQUIRED
  ✓ Redis (localhost:6379) - OPTIONAL (for caching)
  ✗ RabbitMQ - NOT NEEDED
  ✗ MongoDB - NOT NEEDED

media-service:
  ✓ PostgreSQL (localhost:5432) - REQUIRED
  ✓ Redis (localhost:6379) - REQUIRED (for caching)
  ✓ RabbitMQ (localhost:5672) - REQUIRED (for async jobs)
  ✓ MinIO (localhost:9000) - REQUIRED (for storage)
  ✗ MongoDB - NOT NEEDED

feed-service:
  ✗ PostgreSQL - NOT NEEDED (stateless)
  ✗ RabbitMQ - NOT NEEDED
  ✗ Redis - NOT NEEDED
  ✗ MongoDB - NOT NEEDED
  ✓ Calls other services via HTTP

comment-service:
  ✓ MongoDB (localhost:27017) - REQUIRED
  ✗ PostgreSQL - NOT NEEDED
  ✗ RabbitMQ - NOT NEEDED
  ✗ Redis - NOT NEEDED

messaging-service:
  ✓ MongoDB (localhost:27017) - REQUIRED
  ✓ Redis (localhost:6379) - REQUIRED (for WebSocket)
  ✗ PostgreSQL - NOT NEEDED
  ✗ RabbitMQ - NOT NEEDED

social-graph-service:
  ✓ MongoDB (localhost:27017) - REQUIRED
  ✗ PostgreSQL - NOT NEEDED
  ✗ RabbitMQ - NOT NEEDED
  ✗ Redis - NOT NEEDED

api-gateway:
  ✓ Redis (localhost:6379) - OPTIONAL (for rate limiting)
  ✗ PostgreSQL - NOT NEEDED
  ✗ RabbitMQ - NOT NEEDED
  ✗ MongoDB - NOT NEEDED

═══════════════════════════════════════════════════════════════

📝 STARTING SERVICES IN ORDER
═══════════════════════════════════════════════════════════════

Start infrastructure first:
  1. PostgreSQL (for auth, user, media)
  2. MongoDB (for comment, messaging, social-graph)
  3. Redis (for user, media, messaging, api-gateway)
  4. RabbitMQ (for media only)
  5. MinIO (for media only)

Then start services:
  1. auth-service (needs: PostgreSQL only)
  2. user-service (needs: PostgreSQL, optionally Redis)
  3. media-service (needs: PostgreSQL, Redis, RabbitMQ, MinIO)
  4. feed-service (needs: HTTP access to user & media)
  5. comment-service (needs: MongoDB)
  6. messaging-service (needs: MongoDB, Redis)
  7. social-graph-service (needs: MongoDB)
  8. api-gateway (needs: Redis optionally)

═══════════════════════════════════════════════════════════════

✅ CURRENT INFRASTRUCTURE STATUS
═══════════════════════════════════════════════════════════════

To check all infrastructure:
  ./verify-connections.sh

Expected status:
  ✓ PostgreSQL (localhost:5432) - Running
  ⚠ MongoDB (localhost:27017) - Check needed
  ⚠ Redis (localhost:6379) - Check needed  
  ⚠ RabbitMQ (localhost:5672) - NOT running
  ⚠ MinIO (localhost:9000) - Check needed

═══════════════════════════════════════════════════════════════

🎯 SUMMARY
═══════════════════════════════════════════════════════════════

Question: Where did you connect RabbitMQ?

Answer:
  RabbitMQ is ONLY configured in media-service at:
  
  File: media-service/src/main/resources/application.properties
  
  Configuration:
    Host: localhost
    Port: 5672
    Username: guest
    Password: guest

Current Status:
  RabbitMQ is NOT running on your system.
  
  To start RabbitMQ:
    sudo systemctl start rabbitmq-server

Services that need RabbitMQ:
  Only media-service

Services that DON'T need RabbitMQ:
  auth-service ✓ (can run without RabbitMQ)
  user-service ✓ (can run without RabbitMQ)
  feed-service ✓ (can run without RabbitMQ)
  comment-service ✓ (can run without RabbitMQ)
  messaging-service ✓ (can run without RabbitMQ)
  social-graph-service ✓ (can run without RabbitMQ)
  api-gateway ✓ (can run without RabbitMQ)

═══════════════════════════════════════════════════════════════

Created: December 25, 2025
Topic: RabbitMQ Configuration in Microservices
File: media-service/src/main/resources/application.properties

