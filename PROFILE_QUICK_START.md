# 🚀 Quick Start - Profile Page

## Start Services (Choose One)

### Option 1: Automated Start
```bash
cd /home/srikanth-r/Desktop/social-media-backend
./start-frontend-with-profile.sh
```

### Option 2: Manual Start
```bash
# Terminal 1 - API Gateway
cd api-gateway && mvn spring-boot:run

# Terminal 2 - Frontend
cd frontend && mvn spring-boot:run
```

## Access Profile

1. **Open:** http://localhost:8090
2. **Login:** demotest / Demo@test1
3. **Click:** Profile in navigation menu

## What You'll See

✅ Name and username header
✅ Stats cards (Posts, Reels, Followers, Following)
✅ Complete profile details:
   - Email, Bio, Display Name
   - Pronouns, Gender, Phone
   - Date of Birth, Website
   - Avatar URL

## Troubleshooting

### Profile doesn't load?
```bash
# Check services
curl http://localhost:8081/actuator/health  # User Service
curl http://localhost:8080/actuator/health  # API Gateway

# Check logs
tail -f /tmp/frontend.log
```

### JWT issues?
- Logout and login again
- Check cookies in browser DevTools

### Service not found?
```bash
# Check Eureka
curl http://localhost:8761/eureka/apps/USER-SERVICE

# Restart if needed
docker-compose restart user-service
```

## Key Files

- **UserService:** `frontend/src/main/java/com/pm/frontend/service/UserService.java`
- **ProfileView:** `frontend/src/main/java/com/pm/frontend/views/ProfileView.java`
- **DTOs:** `frontend/src/main/java/com/pm/frontend/dto/`

## Documentation

📖 **Detailed Guide:** FRONTEND_USER_SERVICE_INTEGRATION.md
📋 **Complete Summary:** PROFILE_INTEGRATION_COMPLETE.md

## Test Integration
```bash
./test-frontend-profile.sh
```

---
**Status:** ✅ Working and Ready to Use

