# REELS FETCH TESTING - READY TO USE

## ✅ Setup Complete!

I've created comprehensive testing tools for fetching reels through the API Gateway to the Feed Service using demo credentials.

---

## 📁 Files Created

### Test Scripts:
1. **test-reels-api.py** - Python test script (RECOMMENDED)
2. **test-reels-fetch.sh** - Comprehensive bash script
3. **quick-test-reels.sh** - Simple quick test
4. **check-reels-status.sh** - Status checker

### Documentation:
1. **REELS_TESTING_COMPLETE.md** - Complete setup guide
2. **REELS_FETCH_TESTING_GUIDE.md** - Step-by-step testing guide

---

## 🚀 How to Run Tests

### Recommended: Python Script
```bash
cd /home/srikanth-r/Desktop/social-media-backend
python3 test-reels-api.py
```

### Alternative: Quick Bash Script
```bash
cd /home/srikanth-r/Desktop/social-media-backend
./quick-test-reels.sh
```

### Check Status First
```bash
./check-reels-status.sh
```

---

## 🔑 Demo Credentials

- **Username**: demotest
- **Email**: demotest@example.com
- **Password**: Demo@test1

These credentials are auto-created when auth-service starts (configured via AUTH_DEV_ENABLED=true).

---

## 📊 What Gets Tested

1. ✅ Service Health (API Gateway, Auth Service, Feed Service)
2. ✅ Authentication (Login with demo credentials)
3. ✅ Token Generation (JWT token from auth)
4. ✅ API Gateway → Feed Service Routing
5. ✅ Reels Retrieval (GET /api/v1/feed)
6. ✅ Database Check (Count of videos/reels)

---

## 🔄 Testing Flow

```
Step 1: Health Check
  → Check if API Gateway (8080), Auth (8084), Feed (8083) are UP

Step 2: Login
  → POST /api/auth/login
  → Get token and userId

Step 3: Fetch Reels via API Gateway
  → GET /api/v1/feed?userId={userId}&count=10
  → Header: Authorization: Bearer {token}

Step 4: Direct Feed Service Test (comparison)
  → GET localhost:8083/v1/feed

Step 5: Database Verification
  → Check postgres-media for video count
```

---

## 📝 Manual Testing (If Scripts Don't Work)

### 1. Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"demotest","password":"Demo@test1"}'
```

Save the `token` and `userId` from the response.

### 2. Fetch Reels
```bash
# Replace YOUR_TOKEN and USER_ID with values from step 1
curl -X GET "http://localhost:8080/api/v1/feed?userId=USER_ID&count=10" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Accept: application/json"
```

---

## 🎯 Expected Results

### If System is Working:
- ✅ Login returns 200 OK with token and userId
- ✅ Feed endpoint returns 200 OK with reels array
- ✅ Either: Array of reel objects OR empty array [] (if no reels in DB)

### If No Reels in Database:
- ✅ All APIs work, but return empty array []
- ℹ️ Need to populate database with test data

### To Populate Database:
```bash
cd content-generator-testing
./run-200-reels.sh
```

---

## 🔍 Verification Commands

### Check if services are running:
```bash
podman ps | grep -E "api-gateway|auth-service|feed-service"
```

### Check demo user creation:
```bash
podman logs auth-service 2>&1 | grep -i "demo"
```

### Check reels in database:
```bash
podman exec postgres-media psql -U postgres -d mediadb -c \
  "SELECT COUNT(*) FROM media WHERE media_type = 'VIDEO';"
```

---

## 🐛 Troubleshooting

### Issue: Login fails (401/403)
→ Check if demo user was created in auth-service logs
→ Restart auth-service if needed: `podman restart auth-service`

### Issue: 404 Not Found
→ Check API Gateway routing configuration
→ Verify Feed Service is registered in Eureka: http://localhost:8761

### Issue: Empty response []
→ Database is empty, populate with test data
→ Run content generator script

### Issue: Services not responding
→ Check if containers are running: `podman ps`
→ Check logs: `podman logs <service-name>`

---

## 📚 Documentation Reference

All testing instructions and troubleshooting:
- Read: **REELS_FETCH_TESTING_GUIDE.md**
- Read: **REELS_TESTING_COMPLETE.md**

API Integration for frontend:
- Read: **FRONTEND_INTEGRATION_GUIDE.md**

Database and credentials:
- Read: **DATABASE_CREDENTIALS.md**

---

## ✨ Next Steps After Testing

1. ✅ Verify the flow works (API Gateway → Feed Service)
2. ⬜ Populate database with test reels if empty
3. ⬜ Test interactions (likes, views, shares)
4. ⬜ Test recommendations endpoint
5. ⬜ Integrate with React frontend
6. ⬜ Performance testing with larger datasets

---

## 🎬 Quick Start Summary

```bash
# 1. Navigate to project
cd /home/srikanth-r/Desktop/social-media-backend

# 2. Run test (choose one)
python3 test-reels-api.py        # Python (recommended)
# OR
./quick-test-reels.sh            # Bash (simple)
# OR
./test-reels-fetch.sh            # Bash (comprehensive)

# 3. Review results
cat reels-response.json          # View fetched reels
cat login-response.json          # View login details

# 4. If no reels found, populate database
cd content-generator-testing
./run-200-reels.sh
```

---

## 📞 Support

If you encounter issues:
1. Check service logs: `podman logs <service-name>`
2. Review the comprehensive guide: REELS_FETCH_TESTING_GUIDE.md
3. Try manual curl commands (documented above)
4. Check service health: http://localhost:8080/actuator/health

---

**Status**: ✅ Ready for Testing
**Created**: December 20, 2025
**Services Required**: API Gateway, Auth Service, Feed Service, PostgreSQL
**Demo User**: demotest / Demo@test1

---

**START TESTING NOW:**
```bash
python3 test-reels-api.py
```


