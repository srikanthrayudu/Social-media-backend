# JWT Security Quick Reference

## 🔐 JWT Token Flow

```
Login → Get Token → Use Token in Headers → Services Validate → Access Granted
```

## 🔑 Get JWT Token

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "john_doe", "password": "Password123!"}'
```

**Response:**
```json
{"token": "eyJhbGciOiJIUzI1NiJ9...", "userId": 1, "username": "john_doe"}
```

## 📡 Use JWT Token

```bash
curl -X GET http://localhost:8080/api/feed/1 \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

## 🛡️ Security Status

| Service | Port | JWT Enabled | Status |
|---------|------|-------------|--------|
| API Gateway | 8080 | ✅ | Active |
| Auth Service | 8084 | ✅ | Token Gen |
| User Service | 8081 | ✅ | Active |
| Feed Service | 8083 | ✅ | Active |
| Media Service | 8082 | ✅ | Active |
| Messaging | 8087 | ✅ | Active |

## 🔧 Configuration

### Enable/Disable Security

**Docker Compose:**
```yaml
environment:
  - APP_SECURITY_ENABLED=true  # or false for dev
  - AUTH_JWT_SECRET=your-secret-key-here
```

**Application Properties:**
```properties
app.security.enabled=${APP_SECURITY_ENABLED:true}
auth.jwt.secret=${AUTH_JWT_SECRET:...}
```

### Current Secret (CHANGE IN PRODUCTION!)

```
a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ
```

## 🧪 Testing

### Valid Request (Should Succeed)
```bash
TOKEN="eyJhbGciOiJIUzI1NiJ9..."
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/feed/1
```

### No Token (Should Fail - 401)
```bash
curl http://localhost:8080/api/feed/1
```

### Invalid Token (Should Fail - 401)
```bash
curl -H "Authorization: Bearer invalid-token" http://localhost:8080/api/feed/1
```

## 📁 JWT Implementation Files

### Feed Service
- `security/JwtUtil.java` ✅
- `security/JwtAuthenticationFilter.java` ✅
- `config/SecurityConfig.java` ✅

### Media Service
- `security/JwtUtil.java` ✅
- `security/JwtAuthenticationFilter.java` ✅
- `config/SecurityConfig.java` ✅

### Messaging Service
- `security/JwtUtil.java` ✅ NEW
- `security/JwtAuthenticationFilter.java` ✅ NEW
- `config/SecurityConfig.java` ✅ NEW

## 🚀 Quick Start

```bash
# 1. Start services
docker-compose up --build

# 2. Login to get token
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"john_doe","password":"Password123!"}' \
  | jq -r '.token')

# 3. Use token
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/feed/1
```

## 🔐 Production Checklist

- [ ] Change JWT secret to strong random value
- [ ] Set `APP_SECURITY_ENABLED=true` for all services
- [ ] Use HTTPS/TLS
- [ ] Rotate secrets periodically
- [ ] Monitor failed auth attempts

## 📚 Full Documentation

See: `JWT_SECURITY_IMPLEMENTATION_COMPLETE.md`

