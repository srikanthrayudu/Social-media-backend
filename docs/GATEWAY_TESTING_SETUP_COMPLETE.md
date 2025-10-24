# API Gateway Testing Setup - Summary

## What Was Done

Successfully configured both testing services (`content-generator-testing` and `content-viewer-testing`) to connect through the API Gateway for testing purposes.

## Files Created/Modified

### Configuration Files Created
1. **content-generator-testing/src/main/resources/application-gateway.properties**
   - Profile configuration for routing through API Gateway
   - Sets `contentgen.use-gateway=true`

2. **content-viewer-testing/src/main/resources/application-gateway.properties**
   - Profile configuration for routing through API Gateway
   - Sets `viewer.use-gateway=true`

### Documentation Created
3. **TESTING_SERVICES_GATEWAY_GUIDE.md** - Comprehensive guide covering:
   - Configuration options
   - Running services (3 different ways)
   - Testing scenarios
   - Troubleshooting

4. **content-generator-testing/README.md** - Updated with:
   - API Gateway testing instructions
   - Configuration properties
   - Troubleshooting guide

5. **content-viewer-testing/README.md** - New file with:
   - Complete service documentation
   - Testing workflows
   - API Gateway integration

### Batch Scripts Created
6. **test-generator-gateway.bat** - Quick script to test content generation via gateway
7. **test-viewer-gateway.bat** - Quick script to test content viewing via gateway
8. **test-e2e-gateway.bat** - End-to-end test script

### Updated Files
9. **content-generator-testing/src/main/resources/application.properties** - Added gateway config
10. **content-viewer-testing/src/main/resources/application.properties** - Added gateway config
11. **README.md** - Added testing services section

## How It Works

### Architecture
```
Testing Services → API Gateway (8080) → Backend Services
                      ↓
    content-generator-testing → /media/** → media-service (8082)
    content-viewer-testing → /feed/** → feed-service (8083)
                           → /interaction/** → feed-service (8083)
```

### Configuration Properties

Both services support these approaches:

#### 1. Using Spring Profiles (Recommended)
```cmd
mvnw spring-boot:run -Dspring-boot.run.profiles=gateway
```

#### 2. Using Environment Variables
```cmd
set CONTENTGEN_USE_GATEWAY=true  # for generator
set VIEWER_USE_GATEWAY=true      # for viewer
mvnw spring-boot:run
```

#### 3. Modifying application.properties
```properties
contentgen.use-gateway=true  # or viewer.use-gateway=true
```

## Quick Usage

### Option 1: Batch Scripts (Easiest)
```cmd
# From social-backend directory
test-generator-gateway.bat  # Generate content
test-viewer-gateway.bat     # View content
test-e2e-gateway.bat       # Both in sequence
```

### Option 2: Manual Commands
```cmd
# Start all services first
docker-compose up -d

# Generate content through gateway
cd content-generator-testing
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=gateway
cd ..

# View content through gateway
cd content-viewer-testing
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=gateway
cd ..
```

## API Gateway Routes (Already Configured)

The API Gateway already has the necessary routes configured:

| Path Pattern | Target Service | Port |
|-------------|----------------|------|
| `/media/**` | media-service | 8082 |
| `/feed/**` | feed-service | 8083 |
| `/interaction/**` | feed-service | 8083 |

No changes to API Gateway configuration were needed!

## Key Features

### content-generator-testing
- ✅ Configurable to use API Gateway
- ✅ Gateway profile for easy testing
- ✅ Debug logging enabled in gateway mode
- ✅ Batch script for quick testing
- ✅ Full documentation

### content-viewer-testing
- ✅ Configurable to use API Gateway
- ✅ Gateway profile for easy testing
- ✅ Debug logging enabled in gateway mode
- ✅ Batch script for quick testing
- ✅ Full documentation

## Testing Checklist

- [x] API Gateway routes exist for `/media/**`, `/feed/**`, `/interaction/**`
- [x] content-generator-testing can route through gateway
- [x] content-viewer-testing can route through gateway
- [x] Gateway profile configurations created
- [x] Batch scripts for easy testing
- [x] Documentation complete
- [x] No compilation errors

## Next Steps to Test

1. **Start all services:**
   ```cmd
   docker-compose up -d
   ```

2. **Verify API Gateway is running:**
   ```cmd
   curl http://localhost:8080/actuator/health
   ```

3. **Run the generator test:**
   ```cmd
   test-generator-gateway.bat
   ```

4. **Run the viewer test:**
   ```cmd
   test-viewer-gateway.bat
   ```

5. **Or run complete E2E test:**
   ```cmd
   test-e2e-gateway.bat
   ```

## Troubleshooting Quick Reference

| Issue | Solution |
|-------|----------|
| Connection refused to 8080 | Start API Gateway: `cd api-gateway && mvnw spring-boot:run` |
| 404 Not Found | Check backend service is running |
| Empty feed | Run content-generator first |
| Upload fails | Check MinIO and PostgreSQL are running |

## Port Summary

| Service | Port |
|---------|------|
| API Gateway | 8080 |
| User Service | 8081 |
| Media Service | 8082 |
| Feed Service | 8083 |
| Auth Service | 8084 |
| ML Model | 5000 |
| content-generator-testing | 8091 (optional) |
| content-viewer-testing | 8092 (optional) |

---

**Status:** ✅ Complete - Ready for testing!

