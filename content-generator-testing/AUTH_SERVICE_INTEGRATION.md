# Content Generator with Auth-Service Integration

## 🎉 Overview

The **content-generator-testing** service integrates with **auth-service** to obtain JWT tokens before uploading content through the **API Gateway**. This matches the production authentication flow!

---

## 🔄 Authentication Flow

### Complete Flow (Production-like)

```
1. Content Generator starts
   ↓
2. Calls auth-service: POST /api/auth/login
   - Sends demo credentials: username=demo, password=demo
   - These are automatically created by auth-service when auth.dev.enabled=true
   ↓
3. Auth-service validates and returns JWT token
   - Returns: { "token": "eyJhbGc...", "userId": 1 }
   ↓
4. Content Generator stores JWT token
   ↓
5. For each upload:
   - Adds header: Authorization: Bearer <jwt-token>
   - Uploads via API Gateway
   ↓
6. API Gateway validates JWT (JwtAuthFilter)
   ↓
7. Media Service processes upload
   ↓
8. Success! ✅
```

---

## 📁 Key Components

### AuthServiceClient.java

**Location**: `src/main/java/com/pm/contentgeneratortesting/client/AuthServiceClient.java`

**Purpose**: Handles authentication with auth-service

**Methods**:
- `login(username, password)` - Login and get JWT token

**Example**:
```java
String token = authClient.login("demo", "demo");
// Returns: "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

---

## 🔧 Configuration

### Content Generator Properties

```properties
# Always routes through API Gateway
contentgen.use-gateway=true
contentgen.gateway-base-url=http://localhost:8080

# Authentication with auth-service (required)
contentgen.authenticate-first=true
contentgen.auth-service-url=http://localhost:8084
contentgen.auth-username=demo
contentgen.auth-password=demo
```

### Auth-Service Configuration

**Demo user auto-created on startup**:

```properties
# auth-service/application.properties
auth.dev.enabled=true
auth.dev.username=demo
auth.dev.email=demo@example.com
auth.dev.password=demo
```

---

## 🚀 Usage

### Default (JWT Authentication)

```bash
# Start services
cd auth-service && mvnw spring-boot:run      # Port 8084
cd api-gateway && mvnw spring-boot:run       # Port 8080
cd media-service && mvnw spring-boot:run     # Port 8082

# Run generator (authenticates automatically!)
cd content-generator-testing
mvnw spring-boot:run -Dspring-boot.run.arguments="--contentgen.enabled=true"
```

**Expected Output**:
```
INFO : Content generator starting: count=5, concurrent=1, delay=500ms
INFO : Using API Gateway: http://localhost:8080
INFO : Authenticating with auth-service...
INFO : Logging in with credentials: username=demo
INFO : ✅ Authentication successful! JWT token obtained.
INFO : Uploaded reel id=1 title=Adventure Coding 42 ...
INFO : Uploaded reel id=2 title=Music Travel 73 ...
INFO : Content generator finished
```

### Custom Credentials

```bash
mvnw spring-boot:run -Dspring-boot.run.arguments="--contentgen.enabled=true --contentgen.auth-username=myuser --contentgen.auth-password=mypass"
```

---

## 🔍 Troubleshooting

### Problem: Authentication Fails

```
ERROR: ❌ Authentication failed: 401 Unauthorized
```

**Solutions**:
1. Check auth-service is running: `http://localhost:8084/actuator/health`
2. Verify credentials match demo user (username=demo, password=demo)
3. Check auth-service dev mode is enabled: `auth.dev.enabled=true`
4. Look for "✓ Demo user created successfully" in auth-service logs

### Problem: Connection Refused

```
ERROR: Connection refused: http://localhost:8084
```

**Solution**: Start auth-service first:
```bash
cd auth-service
mvnw spring-boot:run
```

### Problem: JWT Token Invalid

```
ERROR: 401 Unauthorized (token expired or invalid)
```

**Solutions**:
1. Token may have expired (2 hour expiration) - restart content-generator
2. Check JWT secret matches between auth-service and api-gateway
3. Ensure auth-service and api-gateway are both running

---

## 📊 Service Startup Order

For best results, start services in this order:

```bash
# 1. Auth Service (creates demo user)
cd auth-service
mvnw spring-boot:run  # Port 8084

# 2. API Gateway
cd api-gateway
mvnw spring-boot:run  # Port 8080

# 3. Media Service
cd media-service
mvnw spring-boot:run  # Port 8082

# 4. Content Generator (authenticates automatically)
cd content-generator-testing
mvnw spring-boot:run -Dspring-boot.run.arguments="--contentgen.enabled=true"
```

---

## ✅ Benefits

### Production-Like Authentication ✅
- **Secure**: Uses JWT tokens from auth-service
- **Complete Flow**: Tests Auth → Gateway → Media path
- **No Bypasses**: Authentication required, can't be disabled
- **Consistent**: Same demo credentials across all testing services

---

## 📚 Related Documentation

- **[AUTHENTICATION_GUIDE.md](./AUTHENTICATION_GUIDE.md)** - General authentication guide
- **[README.md](./README.md)** - Complete usage guide
- **[UPDATE_SUMMARY.md](./UPDATE_SUMMARY.md)** - All changes summary

---

**Status**: ✅ COMPLETE  
**Last Updated**: November 8, 2025  
**Version**: 2.0 - Auth-Service Integration  
**Recommended Mode**: JWT from auth-service (authenticate-first=true)

