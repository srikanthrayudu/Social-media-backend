# Security Quick Reference Guide

## 🚀 Quick Start

### Set JWT Secret (Required for all services)
```bash
export AUTH_JWT_SECRET="MySecureJwtKey2025-ChangeMeInProduction-64CharSecret12345"
```

### Start Services with Security Enabled
```bash
cd /home/srikanth-r/Desktop/social-media-backend
mvn clean package -DskipTests
# Then start each service individually or use docker-compose
```

---

## 🔑 Environment Variables

| Variable | Purpose | Default | Required |
|----------|---------|---------|----------|
| `AUTH_JWT_SECRET` | JWT signing key | Development default | ✅ Yes |
| `APP_SECURITY_ENABLED` | Enable/disable security | `true` | No |
| `AUTH_WEBHOOK_SECRET` | Auth webhook validation | Development default | Recommended |
| `USER_SYNC_WEBHOOK_SECRET` | User sync webhook | Development default | Recommended |

---

## 🧪 Test Authentication

```bash
# 1. Login to get JWT token
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "demotest",
    "password": "Demo@test1"
  }'

# Response: {"token": "eyJhbGc..."}

# 2. Use token for protected endpoints
curl http://localhost:8080/api/v1/users/me \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

---

## 🛡️ Security Status (All Services)

✅ **API Gateway** - JWT validation + routing
✅ **Auth Service** - Token generation + validation  
✅ **User Service** - JWT authentication enabled
✅ **Media Service** - JWT authentication enabled
✅ **Feed Service** - JWT authentication enabled
✅ **Messaging Service** - JWT authentication enabled
✅ **Comment Service** - JWT authentication enabled (NEW)
✅ **Social Graph Service** - JWT authentication enabled (NEW)

---

## 📍 Public Endpoints (No Auth Required)

- `/api/auth/login`
- `/api/auth/register`
- `/api/auth/verify-email`
- `/actuator/health`
- `/actuator/health/**`

---

## 🔒 Protected Endpoints (Auth Required)

- `/api/v1/users/**`
- `/api/v1/accounts/**`
- `/api/v1/profiles/me`
- `/api/v1/media/**`
- `/api/v1/feed/**`
- `/api/v1/conversations/**`
- `/api/v1/messages/**`
- `/api/v1/comments/**`
- `/api/v1/social/**`

---

## 🐛 Common Issues

### "401 Unauthorized" on all requests
- Check JWT token is valid and not expired
- Verify all services use same `AUTH_JWT_SECRET`
- Ensure `Authorization: Bearer TOKEN` header is included

### "Could not resolve placeholder 'auth.jwt.secret'"
- Set `AUTH_JWT_SECRET` environment variable
- Or add to `application.properties`

### Services won't start
- Check all dependencies are installed
- Verify database connections
- Ensure ports are available

---

## 📚 Documentation

- **Complete Guide**: `SECURITY_CONFIGURATION_COMPLETE.md`
- **Fix Summary**: `SECURITY_FIXES_COMPLETE.md`
- **JWT Config**: `JWT_CONFIG_COMPLETE.md`

---

## ⚠️ Production Checklist

- [ ] Generate strong JWT secret: `openssl rand -base64 48`
- [ ] Set `AUTH_JWT_SECRET` in production environment
- [ ] Generate webhook secrets
- [ ] Enable HTTPS/TLS
- [ ] Update CORS origins to production URLs
- [ ] Set strong database passwords
- [ ] Enable production logging
- [ ] Configure rate limiting
- [ ] Set up monitoring and alerts

---

**Last Updated**: December 25, 2025

