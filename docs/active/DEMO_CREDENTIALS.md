# Demo Credentials Configuration

This document outlines the consistent demo user credentials used across all microservices in the social media backend platform.

## 🔑 Demo User Credentials

All services use the following consistent demo credentials for testing and validation:

```
Username: demotest
Email: demotest@example.com
Password: Demo@test1
```

## 📋 Service Configuration

### Auth Service
- **Environment Variables in docker-compose.yml:**
  - `AUTH_DEV_ENABLED=true`
  - `AUTH_DEV_USERNAME=demotest`
  - `AUTH_DEV_EMAIL=demotest@example.com`
  - `AUTH_DEV_PASSWORD=Demo@test1`

- **Configuration in application.properties:**
  ```properties
  auth.dev.enabled=true
  auth.dev.username=demotest
  auth.dev.email=demotest@example.com
  auth.dev.password=Demo@test1
  ```

### Content Generator Testing
- **Configuration in application.properties:**
  ```properties
  contentgen.authenticate-first=true
  contentgen.auth-service-url=http://localhost:8080
  contentgen.auth-username=demotest
  contentgen.auth-password=Demo@test1
  contentgen.use-gateway=true
  contentgen.gateway-base-url=http://localhost:8080
  ```

**Note:** Content generator authenticates through API Gateway (port 8080), not directly to auth-service.

### JWT Secret (Consistent Across All Services)
All services use the same JWT secret for token validation:
```
AUTH_JWT_SECRET=a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ
```

## 🚀 Usage

### 1. Login via Auth Service

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "identifier": "demotest",
    "password": "Demo@test1"
  }'
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "...",
  "user": {
    "id": "...",
    "username": "demotest",
    "email": "demotest@example.com"
  }
}
```

### 2. Use Token in Subsequent Requests

```bash
TOKEN="your-jwt-token-here"

# Upload a reel
curl -X POST http://localhost:8080/api/media/reels \
  -H "Authorization: Bearer $TOKEN" \
  -F "file=@video.mp4" \
  -F "creatorId=user-123" \
  -F "title=Test Video"
```

### 3. Run Content Generator Testing

The content-generator-testing service automatically authenticates using these credentials:

```bash
cd content-generator-testing
./mvnw spring-boot:run
```

## 🔒 Password Policy Compliance

The demo password `Demo@test1` meets all password policy requirements:

- ✅ Minimum 8 characters
- ✅ Contains uppercase letter (D)
- ✅ Contains lowercase letters (emo, test)
- ✅ Contains digit (1)
- ✅ Contains special character (@)

## 🌐 Services Using Demo Credentials

| Service | Port | Uses Demo User | JWT Validation |
|---------|------|----------------|----------------|
| Auth Service | 8084 | ✅ Creates user | ✅ Issues tokens |
| User Service | 8081 | ✅ Syncs user | ✅ Validates tokens |
| Media Service | 8082 | ❌ No user creation | ✅ Validates tokens |
| Feed Service | 8083 | ❌ No user creation | ✅ Validates tokens |
| Messaging Service | 8087 | ❌ No user creation | ✅ Validates tokens |
| API Gateway | 8080 | ❌ Routes only | ✅ Validates tokens |

## 🔄 User Synchronization

When the demo user is created in Auth Service:
1. Auth Service creates the user in its database
2. Sends webhook to User Service at `/internal/auth-events`
3. User Service creates corresponding user profile
4. User Service sends webhook to other services at `/internal/user-sync`
5. All services receive user synchronization data

## 🧪 Testing Workflow

### Complete Testing Flow:
```bash
# 1. Start all services
docker-compose up -d

# 2. Wait for services to be healthy (about 60 seconds)
sleep 60

# 3. Verify demo user exists and get token
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}' \
  | jq -r '.token')

echo "Token: $TOKEN"

# 4. Run content generator with authentication
cd content-generator-testing
./mvnw spring-boot:run
```

## 🛡️ Security Notes

**⚠️ IMPORTANT:** These credentials are for **development and testing only**.

In production:
- Disable demo user creation (`AUTH_DEV_ENABLED=false`)
- Use strong, unique passwords
- Rotate JWT secrets regularly
- Implement proper user registration flow
- Enable email verification
- Use secure password reset mechanisms

## 📝 Configuration Files

### docker-compose.yml
All demo credentials are configured as environment variables in the Auth Service section.

### Auth Service application.properties
Located at: `auth-service/src/main/resources/application.properties`

### Content Generator application.properties
Located at: `content-generator-testing/src/main/resources/application.properties`

## 🔍 Troubleshooting

### Issue: Login returns 401 Unauthorized
**Solution:** 
- Verify auth-service is running: `docker ps | grep auth-service`
- Check auth-service logs: `docker logs auth-service`
- Ensure demo user was created on startup
- Verify credentials match exactly (case-sensitive)

### Issue: Content generator fails with 401
**Solution:**
- Check `contentgen.auth-username` and `contentgen.auth-password` in application.properties
- Verify auth-service is accessible at `http://localhost:8084`
- Test login manually with curl first

### Issue: Token validation fails
**Solution:**
- Ensure all services use the same `AUTH_JWT_SECRET`
- Check that JWT secret is at least 32 characters
- Verify no whitespace in JWT secret environment variable

## 📚 Related Documentation

- [Authentication Service Documentation](auth-service/README.md)
- [Content Generator Documentation](content-generator-testing/README.md)
- [API Gateway Documentation](api-gateway/README.md)
- [Security Configuration](docs/services/auth-service.md)

---

**Last Updated:** December 3, 2025  
**Version:** 1.0.0

