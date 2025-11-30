# Content Generator Testing - Troubleshooting Guide

## Common Build Errors and Solutions

### Error: "package does not exist" or "cannot find symbol"

**Cause**: Missing dependencies or Maven repository issues

**Solution**:
```bash
# Clean Maven cache
rm -rf ~/.m2/repository/com/pm

# Clean and rebuild
./mvnw clean
./mvnw package -DskipTests -U  # -U forces update
```

### Error: "Source option 25 is no longer supported"

**Cause**: Wrong Java version

**Solution**:
```bash
# Check Java version
java -version

# Should show Java 25. If not, install Java 25:
sdk install java 25-open  # Using SDKMAN
# Or download from https://jdk.java.net/25/
```

### Error: "The JAVA_HOME environment variable is not defined correctly"

**Cause**: JAVA_HOME not set or pointing to wrong version

**Solution**:
```bash
# Find Java 25 installation
which java

# Set JAVA_HOME
export JAVA_HOME=/path/to/java-25
export PATH=$JAVA_HOME/bin:$PATH

# Verify
echo $JAVA_HOME
java -version
```

### Error: "Could not resolve dependencies"

**Cause**: Network issues or Maven repository problems

**Solution**:
```bash
# Try with verbose output
./mvnw clean package -DskipTests -X

# Or update Maven wrapper
./mvnw wrapper:wrapper

# Check internet connection
curl -I https://repo.maven.apache.org/maven2/
```

### Error: "BUILD FAILURE" with compilation errors

**Cause**: Code syntax errors or incompatible Spring Boot version

**Solution**:
```bash
# Check the pom.xml is correct
cat pom.xml | grep -A5 "spring-boot-starter-parent"

# Should show version 3.5.7 or compatible with Java 25

# Try cleaning and compiling step by step
./mvnw clean
./mvnw compile
./mvnw test -DskipTests
./mvnw package -DskipTests
```

## Runtime Errors

### Error: "Connection refused" to API Gateway/Auth Service

**Cause**: Required services not running

**Solution**:
```bash
# Start all services
cd /home/srikanth-r/Desktop/social-media-backend
docker compose up -d

# Wait for services to start (30-60 seconds)
sleep 60

# Verify services
curl http://localhost:8080/actuator/health  # API Gateway
curl http://localhost:8084/actuator/health  # Auth Service
curl http://localhost:8082/actuator/health  # Media Service
```

### Error: "Authentication failed" or 401 Unauthorized

**Cause**: Wrong credentials or auth service not ready

**Solution**:
```bash
# Check auth service logs
docker logs auth-service

# Verify credentials in application.properties
cat src/main/resources/application.properties | grep auth

# Default credentials should be:
# contentgen.auth-username=demo
# contentgen.auth-password=demo

# Test authentication manually
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"demo","password":"demo"}'
```

### Error: "File upload failed" or 413 Payload Too Large

**Cause**: Video file too large or media service configuration

**Solution**:
```bash
# Reduce video duration
# Edit application.properties:
contentgen.video-duration-seconds=30  # Instead of 60

# Or check media service max file size
docker logs media-service | grep "max-file-size"
```

### Error: FFmpeg not found

**Cause**: FFmpeg not installed (not critical)

**Solution**:
```bash
# The app will create dummy video files if FFmpeg not available
# This is OK for testing

# To install FFmpeg (optional):
# Ubuntu/Debian:
sudo apt-get install ffmpeg

# macOS:
brew install ffmpeg

# Verify:
ffmpeg -version
```

## Configuration Issues

### Can't change number of videos generated

**Solution**:
Edit `src/main/resources/application.properties`:
```properties
contentgen.count=10  # Generate 10 videos
```

Or pass as command line argument:
```bash
java -jar target/*.jar --contentgen.count=10
```

### Videos not appearing in Media Service

**Cause**: MinIO not running or configured incorrectly

**Solution**:
```bash
# Check MinIO is running
docker logs minio

# Check MinIO console
open http://localhost:9001  # Login: admin/password

# Restart MinIO if needed
docker compose restart minio
```

## Quick Fixes

### Complete Reset

```bash
cd /home/srikanth-r/Desktop/social-media-backend/content-generator-testing

# Clean everything
./mvnw clean
rm -rf target/

# Rebuild
./mvnw package -DskipTests

# Run
./mvnw spring-boot:run
```

### Quick Test Build

```bash
# Just compile, don't package
./mvnw compile

# If successful, then package
./mvnw package -DskipTests
```

### Check Logs

```bash
# Content generator logs are in console output
# Look for:
# ✅ = Success
# ❌ = Error  
# ⚠️ = Warning

# Save logs to file
./mvnw spring-boot:run > generator.log 2>&1
```

## Still Having Issues?

1. **Check Java version**: `java -version` (must be 17+, preferably 25)
2. **Check Maven**: `./mvnw --version`
3. **Check network**: Can you access https://repo.maven.apache.org?
4. **Check services**: Are Docker containers running?
5. **Check logs**: Look for specific error messages

### Get Detailed Error Information

```bash
# Build with full error output
./mvnw clean package -DskipTests -e -X > build-error.log 2>&1

# Check the log
cat build-error.log | grep -A10 "ERROR"
```

### Minimal Test

```bash
# Try the simplest possible run
cd /home/srikanth-r/Desktop/social-media-backend/content-generator-testing

# Compile only
./mvnw clean compile

# If that works
./mvnw package -DskipTests

# If that works  
./mvnw spring-boot:run
```

## Environment Checklist

Before running, verify:

- [ ] Java 17+ installed (`java -version`)
- [ ] Maven wrapper present (`ls mvnw`)
- [ ] Internet connection working
- [ ] Docker services running (`docker compose ps`)
- [ ] API Gateway responding (`curl http://localhost:8080/actuator/health`)
- [ ] Auth Service responding (`curl http://localhost:8084/actuator/health`)
- [ ] Media Service responding (`curl http://localhost:8082/actuator/health`)

## Support

If none of these solutions work:

1. Save the full build output: `./mvnw clean package > build.log 2>&1`
2. Save the runtime output: `./mvnw spring-boot:run > run.log 2>&1`
3. Check Docker logs: `docker compose logs > docker.log`
4. Share these logs for debugging

---

**Quick Commands Reference:**

```bash
# Build only
./mvnw clean package -DskipTests

# Run only (if already built)
java -jar target/content-generator-testing-0.0.1-SNAPSHOT.jar

# Build and run in one step
./mvnw spring-boot:run

# Use the quick run script
./quick-run.sh
```

