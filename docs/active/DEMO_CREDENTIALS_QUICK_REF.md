# Demo Credentials Quick Reference

## 🔑 Credentials

```
Username: demotest
Email:    demotest@example.com
Password: Demo@test1
```

## 🚀 Quick Commands

### Start Everything
```bash
./scripts/startup-with-demo.sh
```

### Validate Setup
```bash
./scripts/validate-demo-credentials.sh
```

### Run Content Generator
```bash
./scripts/run-content-generator-via-gateway.sh
```

## 🧪 Manual Testing

### Get JWT Token
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}' \
  | jq -r '.token'
```

### Test Media Service
```bash
TOKEN="your-jwt-token"
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/media/reels
```

### Test User Profile
```bash
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/users/profile
```

## 🔍 Debugging

### Check Demo User Created
```bash
docker logs auth-service | grep -i "demo user created"
```

### Verify JWT Secrets Match
```bash
docker exec auth-service env | grep AUTH_JWT_SECRET
docker exec media-service env | grep AUTH_JWT_SECRET
docker exec api-gateway env | grep JWT_SECRET
```

### Check Services Health
```bash
docker ps --format "table {{.Names}}\t{{.Status}}"
```

## 📚 Documentation

- [Complete Startup Guide](DEMO_CREDENTIALS_STARTUP.md)
- [Implementation Details](DEMO_CREDENTIALS_IMPLEMENTATION_COMPLETE.md)
- [Content Generator Guide](content-generator-testing/RUN_VIA_GATEWAY.md)

---

**All credentials auto-created on startup. No manual setup required!**

