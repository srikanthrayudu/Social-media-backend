# Content Viewer Testing - Quick Start Guide

## What This Service Does

The Content Viewer Testing service simulates a user viewing and interacting with content from the Feed Service. It:
1. Fetches personalized feed recommendations
2. Displays reel information
3. Posts user interactions (like LIKE events)

## Quick Start Options

### Option 1: Direct Mode (Simplest)

Call Feed Service directly without API Gateway:

```cmd
cd content-viewer-testing
mvnw spring-boot:run
```

**Requirements:**
- Feed Service running on port 8083

---

### Option 2: Gateway Mode (Recommended)

Route through API Gateway with automatic authentication:

```cmd
cd content-viewer-testing
mvnw spring-boot:run -Dspring-boot.run.profiles=gateway
```

**Requirements:**
- API Gateway running on port 8080
- Feed Service running on port 8083
- Auth Service running on port 8084
- Test user registered (see below)

---

### Option 3: Using Test Script (Easiest)

```cmd
test-viewer-gateway.bat
```

This script:
- Checks service availability
- Registers test user automatically
- Runs the viewer with gateway profile

---

## First Time Setup (Gateway Mode)

### Step 1: Start All Services

```cmd
docker-compose up -d
```

Wait for all services to be healthy (~30 seconds)

### Step 2: Register Test User

```cmd
curl -X POST "http://localhost:8080/api/auth/register" ^
  -H "Content-Type: application/json" ^
  -d "{\"username\": \"testuser\", \"password\": \"Test123!\", \"email\": \"test@example.com\"}"
```

**Note:** You only need to do this once. Skip if user already exists.

### Step 3: Generate Some Content (Optional but Recommended)

```cmd
cd content-generator-testing
mvnw spring-boot:run -Dspring-boot.run.profiles=gateway
cd ..
```

This creates test reels to view.

### Step 4: Run Content Viewer

```cmd
cd content-viewer-testing
mvnw spring-boot:run -Dspring-boot.run.profiles=gateway
```

---

## Expected Output

### Successful Run

```
========================================
Content Viewer Testing Application
========================================
Mode: API Gateway
Auth: Enabled
Authenticating user: testuser
Authentication successful. Token acquired.
========================================
Fetching feed for user: demo-user
✓ Fetched 5 reel(s) for demo-user
  - ReelDto{id='abc123', title='Tech Tutorial', category='tech', score=0.95}
  - ReelDto{id='def456', title='Gaming Highlights', category='gaming', score=0.89}
  - ReelDto{id='ghi789', title='Music Video', category='music', score=0.87}
Posting interaction: LIKE on reel abc123
✓ Interaction posted successfully
========================================
Content Viewer Test Completed Successfully!
========================================
```

---

## Troubleshooting

### "Failed to authenticate"

**Solution:** Ensure test user is registered:
```cmd
curl -X POST "http://localhost:8080/api/auth/register" ^
  -H "Content-Type: application/json" ^
  -d "{\"username\": \"testuser\", \"password\": \"Test123!\", \"email\": \"test@example.com\"}"
```

### "Connection refused"

**Solution:** Check services are running:
```cmd
curl http://localhost:8080/actuator/health  # API Gateway
curl http://localhost:8083/actuator/health  # Feed Service
curl http://localhost:8084/actuator/health  # Auth Service
```

### "No reels found in feed"

**Solution:** Generate test content first:
```cmd
cd content-generator-testing
mvnw spring-boot:run -Dspring-boot.run.profiles=gateway
```

---

## Configuration Cheat Sheet

### Environment Variables (Alternative to Profiles)

```cmd
# Gateway Mode with Auth
set VIEWER_USE_GATEWAY=true
set VIEWER_AUTH_ENABLED=true
set VIEWER_AUTH_USERNAME=testuser
set VIEWER_AUTH_PASSWORD=Test123!

# Run
cd content-viewer-testing
mvnw spring-boot:run
```

### Properties File Locations

- Default config: `src/main/resources/application.properties`
- Gateway config: `src/main/resources/application-gateway.properties`
- Dev config: `src/main/resources/application-dev.properties`

---

## Service Ports Reference

| Service | Port | URL |
|---------|------|-----|
| API Gateway | 8080 | http://localhost:8080 |
| User Service | 8081 | http://localhost:8081 |
| Media Service | 8082 | http://localhost:8082 |
| Feed Service | 8083 | http://localhost:8083 |
| Auth Service | 8084 | http://localhost:8084 |
| ML Model | 5000 | http://localhost:5000 |
| Content Viewer Testing | 8092 | http://localhost:8092 |
| Content Generator Testing | 8091 | http://localhost:8091 |

---

## Common Workflows

### Workflow 1: Full Stack Test

```cmd
# Terminal 1: Start services
docker-compose up -d

# Terminal 2: Generate content
cd content-generator-testing
mvnw spring-boot:run -Dspring-boot.run.profiles=gateway

# Terminal 3: View content
cd content-viewer-testing
mvnw spring-boot:run -Dspring-boot.run.profiles=gateway
```

### Workflow 2: Repeated Testing

After first-time setup, just run:

```cmd
test-viewer-gateway.bat
```

### Workflow 3: Development/Debugging

```cmd
# Use direct mode for faster iteration
cd content-viewer-testing
mvnw spring-boot:run

# Or with debug logging
mvnw spring-boot:run -Dlogging.level.com.pm=DEBUG
```

---

## Need More Help?

- **Full Documentation:** See [README.md](README.md)
- **API Gateway Guide:** See [../docs/TESTING_SERVICES_GATEWAY_GUIDE.md](../docs/TESTING_SERVICES_GATEWAY_GUIDE.md)
- **Integration Summary:** See [GATEWAY_INTEGRATION_SUMMARY.md](GATEWAY_INTEGRATION_SUMMARY.md)

---

## Quick Commands Reference

```cmd
# Start all services
docker-compose up -d

# Stop all services
docker-compose down

# Register test user
curl -X POST "http://localhost:8080/api/auth/register" -H "Content-Type: application/json" -d "{\"username\": \"testuser\", \"password\": \"Test123!\", \"email\": \"test@example.com\"}"

# Check service health
curl http://localhost:8080/actuator/health

# Run viewer (direct)
cd content-viewer-testing & mvnw spring-boot:run

# Run viewer (gateway)
cd content-viewer-testing & mvnw spring-boot:run -Dspring-boot.run.profiles=gateway

# Run viewer (test script)
test-viewer-gateway.bat
```

---

**Last Updated:** October 29, 2025

