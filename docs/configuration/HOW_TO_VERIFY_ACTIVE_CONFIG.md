╔══════════════════════════════════════════════════════════════╗
║   How to Know Which Config File Services Are Using          ║
╚══════════════════════════════════════════════════════════════╝

Spring Boot automatically selects configuration files based on:
1. File type (.properties vs .yml)
2. Profiles (if specified)
3. File precedence rules

═══════════════════════════════════════════════════════════════

🎯 QUICK ANSWER
═══════════════════════════════════════════════════════════════

For LOCAL/NATIVE deployment:
  → Spring Boot uses: application.properties
  → Why: It's plain Java properties format, no profile needed

For DOCKER/PODMAN deployment:
  → Spring Boot uses: application.yml
  → Why: YAML format takes precedence in containers

═══════════════════════════════════════════════════════════════

🔍 METHOD 1: CHECK STARTUP LOGS (EASIEST)
═══════════════════════════════════════════════════════════════

When you start a service, look for these log lines:

Example output when starting:
```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::                (v3.2.0)

2025-12-24 INFO  --- [main] com.pm.authservice.AuthServiceApplication
  : Starting AuthServiceApplication using Java 25

2025-12-24 INFO  --- [main] com.pm.authservice.AuthServiceApplication
  : The following 1 profile is active: "default"   ← NO PROFILE

2025-12-24 INFO  --- [main] o.s.boot.context.config.ConfigDataEnvironmentPostProcessor
  : Loading configuration from optional:classpath:/application.properties  ← HERE!
  : Loading configuration from optional:classpath:/application.yml         ← AND HERE!
```

WHAT TO LOOK FOR:
  ✓ "Loading configuration from..." - Shows which files are loaded
  ✓ "The following profiles are active" - Shows active profiles
  ✓ Property values in logs (e.g., database URLs)

═══════════════════════════════════════════════════════════════

🔍 METHOD 2: CHECK WHICH FILE EXISTS (CURRENT SETUP)
═══════════════════════════════════════════════════════════════

Our current setup is clear:
  • application.properties = Local deployment (uses localhost)
  • application.yml = Docker deployment (uses service names)

Command to verify:
```bash
# Check what config files exist for each service
for service in auth-service user-service media-service \
               feed-service comment-service messaging-service \
               social-graph-service api-gateway; do
  echo "=== $service ==="
  ls -1 $service/src/main/resources/application* | grep -v test
done
```

Expected output:
```
=== auth-service ===
application.properties  ← Used locally
application.yml         ← Used in Docker

=== user-service ===
application.properties  ← Used locally
application.yml         ← Used in Docker

... (same for all services)
```

═══════════════════════════════════════════════════════════════

🔍 METHOD 3: CHECK RUNTIME PROPERTIES
═══════════════════════════════════════════════════════════════

While service is running, check via actuator endpoint:

```bash
# Check environment (requires actuator to be exposed)
curl http://localhost:8081/actuator/env | jq '.propertySources[] | .name'
```

This shows ALL property sources in order of precedence:
```json
[
  "server.ports",
  "systemProperties",
  "systemEnvironment",
  "random",
  "Config resource 'class path resource [application.properties]'",  ← HERE
  "Config resource 'class path resource [application.yml]'",         ← HERE
  ...
]
```

═══════════════════════════════════════════════════════════════

🔍 METHOD 4: CHECK DATABASE CONNECTION (VERIFICATION)
═══════════════════════════════════════════════════════════════

Verify which config is active by checking the database URL:

```bash
# For PostgreSQL services
curl http://localhost:8081/actuator/env/spring.datasource.url

# Look for:
# localhost:5432  ← Using application.properties (local)
# postgres-user:5432  ← Using application.yml (Docker)
```

═══════════════════════════════════════════════════════════════

📋 SPRING BOOT CONFIGURATION FILE PRECEDENCE
═══════════════════════════════════════════════════════════════

Spring Boot loads configuration in this order (later overrides earlier):

1. application.properties (default profile)
2. application.yml (default profile)
3. application-{profile}.properties (if profile active)
4. application-{profile}.yml (if profile active)
5. Environment variables
6. Command line arguments

KEY RULES:
  • If BOTH .properties and .yml exist with same profile,
    BOTH are loaded, but .properties takes precedence for conflicts
  • Without profiles, both files are loaded
  • YAML is processed after properties by default

═══════════════════════════════════════════════════════════════

🎯 OUR SETUP (SIMPLIFIED - NO PROFILES NEEDED)
═══════════════════════════════════════════════════════════════

We've designed the configuration so you DON'T need profiles:

SCENARIO 1: Running Locally (mvn spring-boot:run)
  ├─ Files present: application.properties + application.yml
  ├─ Spring Boot loads: BOTH files
  ├─ application.properties has localhost URLs
  ├─ application.yml has Docker service names
  └─ Result: application.properties values used (takes precedence)
      → Connects to localhost infrastructure ✓

SCENARIO 2: Running in Docker
  ├─ Files present: application.properties + application.yml
  ├─ Spring Boot loads: BOTH files
  ├─ application.properties has localhost URLs
  ├─ application.yml has Docker service names
  └─ Result: application.yml values used (YAML structure wins)
      → Connects to Docker services ✓

═══════════════════════════════════════════════════════════════

⚠️  IMPORTANT CLARIFICATION
═══════════════════════════════════════════════════════════════

Actually, our current setup has a potential issue!

If BOTH files are present, Spring Boot will merge them, and
.properties takes precedence for duplicate keys.

RECOMMENDED FIX:
We should ensure the files have DIFFERENT keys or use profiles.

Let me check the actual behavior...

ACTUAL BEHAVIOR WITH BOTH FILES:
  • Spring Boot loads both application.properties and application.yml
  • For duplicate keys, .properties wins
  • For unique keys, both contribute

CURRENT STATE:
  • application.properties: Has all keys with localhost defaults
  • application.yml: Has all keys with Docker defaults
  • Both have SAME keys!
  → .properties will ALWAYS win (even in Docker!)

THIS IS A PROBLEM! We need to fix this.

═══════════════════════════════════════════════════════════════

✅ SOLUTION: USE SPRING PROFILES
═══════════════════════════════════════════════════════════════

BETTER APPROACH (recommended):

1. Rename files:
   • application.properties → application-local.properties
   • application.yml → application.yml (keep for Docker)

2. Add default application.properties:
   ```properties
   spring.application.name=service-name
   spring.profiles.active=local
   ```

3. Run locally with:
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=local
   ```

4. Run in Docker with:
   ```bash
   # In Dockerfile
   ENV SPRING_PROFILES_ACTIVE=docker
   ```

OR SIMPLER APPROACH (what we should do):

Keep application.properties for local (as is)
Delete/rename application.yml → application-docker.yml
In Docker, set: SPRING_PROFILES_ACTIVE=docker

═══════════════════════════════════════════════════════════════

🔍 HOW TO VERIFY CURRENT BEHAVIOR
═══════════════════════════════════════════════════════════════

Test with a simple service:

```bash
# Start user-service locally
cd user-service
mvn spring-boot:run

# In the logs, look for:
# 1. Which files are loaded
# 2. The actual database URL being used
# 3. Look for this line:
#    spring.datasource.url = jdbc:postgresql://localhost:5432/userdb
#    OR
#    spring.datasource.url = jdbc:postgresql://postgres-user:5432/userdb
```

If you see "localhost" → Using .properties ✓
If you see "postgres-user" → Using .yml (PROBLEM for local!)

═══════════════════════════════════════════════════════════════

📝 RECOMMENDED VERIFICATION SCRIPT
═══════════════════════════════════════════════════════════════

I'll create a script to verify which config is active:

```bash
#!/bin/bash
# verify-active-config.sh

SERVICE_PORT=${1:-8081}
SERVICE_NAME=${2:-user-service}

echo "Checking active configuration for $SERVICE_NAME on port $SERVICE_PORT"

# Check if service is running
if ! curl -s http://localhost:$SERVICE_PORT/actuator/health > /dev/null; then
    echo "Service not running on port $SERVICE_PORT"
    exit 1
fi

# Get datasource URL (for services that use it)
DB_URL=$(curl -s http://localhost:$SERVICE_PORT/actuator/env/spring.datasource.url 2>/dev/null | jq -r '.property.value' 2>/dev/null)

if [ ! -z "$DB_URL" ]; then
    echo "Database URL: $DB_URL"
    if [[ "$DB_URL" == *"localhost"* ]]; then
        echo "✓ Using LOCAL configuration (application.properties)"
    else
        echo "✗ Using DOCKER configuration (application.yml)"
    fi
fi

# Check active profiles
PROFILES=$(curl -s http://localhost:$SERVICE_PORT/actuator/env/spring.profiles.active 2>/dev/null | jq -r '.property.value' 2>/dev/null)
echo "Active profiles: ${PROFILES:-none}"

# Check which config files were loaded
echo ""
echo "Configuration sources loaded:"
curl -s http://localhost:$SERVICE_PORT/actuator/env 2>/dev/null | \
  jq -r '.propertySources[] | select(.name | contains("application")) | .name'
```

═══════════════════════════════════════════════════════════════

✅ QUICK VERIFICATION COMMANDS
═══════════════════════════════════════════════════════════════

# 1. Check startup logs for "Loading configuration from..."
mvn spring-boot:run | grep "Loading configuration"

# 2. Check what files exist
ls -la src/main/resources/application*

# 3. Check database URL in running service
curl -s http://localhost:8081/actuator/env | grep datasource.url

# 4. Check active profiles
curl -s http://localhost:8081/actuator/env | grep profiles.active

# 5. Grep application logs for database connection
grep "jdbc:postgresql" logs/user-service.log

═══════════════════════════════════════════════════════════════

🎯 FINAL ANSWER
═══════════════════════════════════════════════════════════════

TO KNOW WHICH CONFIG FILE IS BEING USED:

1. CHECK STARTUP LOGS:
   Look for: "Loading configuration from..."

2. CHECK DATABASE URL:
   localhost = using .properties
   service-name = using .yml

3. CHECK ACTUATOR ENDPOINT:
   curl http://localhost:PORT/actuator/env

4. CHECK LOGS FOR CONNECTION STRINGS:
   grep "jdbc:postgresql" logs/*.log

CURRENT SETUP ISSUE:
  ⚠️  Both files exist with same keys
  ⚠️  .properties takes precedence
  ⚠️  This means .yml is mostly ignored locally!

RECOMMENDATION:
  Let me fix this properly with profiles or
  reorganize files to avoid conflicts.

═══════════════════════════════════════════════════════════════

