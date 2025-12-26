# Troubleshooting Guide

## RabbitMQ Issues

### Error: "Error when reading /var/lib/rabbitmq/.erlang.cookie: eacces"

**Symptoms:**
- RabbitMQ container fails to start
- Error messages about .erlang.cookie permissions
- BOOT FAILED messages in logs

**Root Cause:**
RabbitMQ needs to create and read the `.erlang.cookie` file for node authentication. After volume cleanup, permission issues can occur.

**Solution Applied:**
✅ **Already Fixed in both podman-compose files!**

The following environment variables have been added to RabbitMQ:
- `RABBITMQ_ERLANG_COOKIE`: Provides a consistent erlang cookie
- `RABBITMQ_NODENAME`: Ensures consistent node naming
- `HOME`: Points to /var/lib/rabbitmq
- `start_period: 30s`: Gives RabbitMQ time to initialize

**How to Verify:**
```bash
# Check RabbitMQ logs
podman-compose -f podman-compose2.yml logs rabbitmq

# Check if healthy
podman-compose -f podman-compose2.yml ps rabbitmq

# Should show "healthy" status
```

**Access Management Console:**
- URL: http://localhost:15672
- Username: guest
- Password: guest

---

## MongoDB Issues

### Error: "Connection refused" or slow startup

**Solution Applied:**
✅ **Already Fixed!** Added `start_period: 30s` to MongoDB healthcheck

This gives MongoDB more time to initialize after volume cleanup.

**How to Verify:**
```bash
# Check MongoDB logs
podman-compose -f podman-compose2.yml logs mongodb

# Test connection
podman exec -it mongodb mongosh -u admin -p admin123 --authenticationDatabase admin
```

---

## PostgreSQL Issues

### Database connection errors

**Common Causes:**
1. Database not initialized
2. Wrong credentials
3. Network issues

**How to Debug:**
```bash
# Check PostgreSQL logs
podman-compose -f podman-compose2.yml logs postgres-auth
podman-compose -f podman-compose2.yml logs postgres-user
podman-compose -f podman-compose2.yml logs postgres-media

# Test connection
podman exec -it postgres-auth psql -U postgres -d authdb
```

**Credentials:**
- Username: postgres
- Password: postgres

---

## Service Health Check Failures

### Services showing as "unhealthy"

**Possible Causes:**
1. Service taking too long to start
2. Dependencies not ready
3. Configuration errors

**Solutions:**

1. **Check service logs:**
```bash
podman-compose -f podman-compose2.yml logs <service-name>
```

2. **Check all service status:**
```bash
podman-compose -f podman-compose2.yml ps
```

3. **Restart specific service:**
```bash
podman-compose -f podman-compose2.yml restart <service-name>
```

4. **Rebuild and restart:**
```bash
./rebuild-service.sh <service-name>
```

---

## Port Conflicts

### Error: "Address already in use"

**Solution:**
```bash
# Find what's using the port (example: port 8080)
sudo lsof -i :8080

# Kill the process
kill -9 <PID>

# Or stop all podman containers
podman stop $(podman ps -aq)
```

---

## Volume/Data Issues

### Old data causing problems

**Solution:**
```bash
# Clean start (removes all data!)
./stop-all.sh --clean

# Then rebuild
./build-and-run.sh
```

**Warning:** This will delete all database data!

---

## JAR Build Failures

### Maven build errors

**Common Issues:**
1. Missing dependencies
2. Code compilation errors
3. Test failures

**Solutions:**

1. **Build with verbose output:**
```bash
cd <service-name>
mvn clean package -DskipTests
```

2. **Check for errors:**
```bash
mvn clean package -DskipTests -X  # Debug mode
```

3. **Clear Maven cache:**
```bash
rm -rf ~/.m2/repository
mvn clean package -DskipTests
```

---

## Container Build Failures

### Podman build errors

**Solutions:**

1. **Check Containerfile:**
```bash
# Verify syntax
podman build -f <service-name>/Containerfile2 <service-name>/
```

2. **Clear build cache:**
```bash
podman system prune -a -f
```

3. **Rebuild everything:**
```bash
./build-and-run.sh
```

---

## Memory/Resource Issues

### Services crashing due to memory

**Solutions:**

1. **Check resource usage:**
```bash
podman stats
```

2. **Increase container memory:**
Edit podman-compose2.yml and add memory limits:
```yaml
services:
  service-name:
    # ...
    mem_limit: 2g
    memswap_limit: 2g
```

3. **Adjust JVM memory:**
Update JAVA_OPTS in service environment:
```yaml
JAVA_OPTS: "-Xmx512m -Xms256m"
```

---

## Network Issues

### Services can't communicate

**Solutions:**

1. **Check network:**
```bash
podman network ls
podman network inspect social-backend_default
```

2. **Restart networking:**
```bash
./stop-all.sh
./build-and-run.sh
```

3. **Test connectivity:**
```bash
# From one service to another
podman exec -it auth-service ping rabbitmq
podman exec -it auth-service curl http://user-service:8081/actuator/health
```

---

## Complete Fresh Start

### When all else fails

**Nuclear Option - Clean Everything:**
```bash
# 1. Stop everything
./stop-all.sh --clean

# 2. Remove all podman resources manually
podman system prune -a -f --volumes

# 3. Clear Maven artifacts (optional)
find . -name target -type d -exec rm -rf {} +

# 4. Rebuild from scratch
./build-and-run.sh
```

---

## Useful Commands Reference

### Logs
```bash
# All services
podman-compose -f podman-compose2.yml logs -f

# Specific service
podman-compose -f podman-compose2.yml logs -f <service-name>

# Last 100 lines
podman-compose -f podman-compose2.yml logs --tail=100 <service-name>
```

### Service Management
```bash
# List all services
podman-compose -f podman-compose2.yml ps

# Restart service
podman-compose -f podman-compose2.yml restart <service-name>

# Stop service
podman-compose -f podman-compose2.yml stop <service-name>

# Start service
podman-compose -f podman-compose2.yml start <service-name>
```

### Debugging
```bash
# Enter container shell
podman exec -it <container-name> /bin/sh

# Check container details
podman inspect <container-name>

# View container logs
podman logs <container-name>
```

### Health Checks
```bash
# Check all services health
for service in auth-service user-service media-service feed-service; do
  echo "Checking $service..."
  curl -s http://localhost:8084/actuator/health | jq
done
```

---

## Getting Help

If you're still stuck:

1. **Check service-specific logs:**
   - Look in `logs/` directory
   - Check podman logs for each service

2. **Verify configuration:**
   - Check environment variables
   - Verify database credentials
   - Confirm port mappings

3. **Test infrastructure:**
   - Ensure PostgreSQL is accessible
   - Verify RabbitMQ is running
   - Check MinIO is responding

4. **Review documentation:**
   - See QUICK_START.md
   - See BUILD_AND_RUN_GUIDE.md
   - Check service-specific docs in each service folder

---

**Last Updated:** December 24, 2025

