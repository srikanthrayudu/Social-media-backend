# Complete Fix Action Plan - Frontend + Backend

## Current Status

### ✅ Backend Configuration Fixed:
1. ✅ Auth service port routing (8084)
2. ✅ All service ports corrected
3. ✅ StripPrefix settings fixed for all services
4. ✅ Demo credentials updated to `demotest`/`Demo@test1`

### ⚠️ Pending Actions:
1. ⚠️ **Rebuild API Gateway** (in progress)
2. ⚠️ **Restart API Gateway** with new configuration
3. ⚠️ **Fix Frontend API URL** (currently pointing to itself)

## The Two Issues

### Issue 1: Backend Not Rebuilt ⚠️
The API Gateway configuration has been fixed but needs to be rebuilt into a new JAR file.

### Issue 2: Frontend Pointing to Wrong URL ❌
Frontend is making requests to `http://localhost:5173/api/...` instead of `http://localhost:8080/api/...`

## Step-by-Step Fix

### Step 1: Rebuild API Gateway (Backend)

```bash
cd /home/srikanth-r/Desktop/social-media-backend/api-gateway
mvn clean package -DskipTests
```

**Wait for:** `BUILD SUCCESS` message

### Step 2: Restart API Gateway

```bash
# Stop old instance
pkill -f "api-gateway"

# Start new instance (in background with logging)
cd /home/srikanth-r/Desktop/social-media-backend/api-gateway
nohup java -jar target/api-gateway-0.0.1-SNAPSHOT.jar > ../logs/local/api-gateway.log 2>&1 &

# Verify it started
sleep 5
curl http://localhost:8080/actuator/health
```

**Expected:** `{"status":"UP"}`

### Step 3: Test Backend Endpoints

```bash
# Test login
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}'

# Expected: {"token":"eyJ...","userId":1}

# Test profile endpoint (public, no auth needed)
curl http://localhost:8080/api/v1/profiles/username/demotest

# Expected: {"userId":1,"username":"demotest",...}
```

If these work, **backend is ready** ✅

### Step 4: Fix Frontend Configuration

You need to update your frontend to make API requests to `http://localhost:8080` instead of `http://localhost:5173`.

#### Option A: Update API Base URL (Recommended)

Find your frontend API configuration file (e.g., `src/services/api-config.ts`, `src/config/api.ts`, or similar):

**Before:**
```typescript
const API_BASE_URL = '/api'; // Relative URL → goes to localhost:5173
```

**After:**
```typescript
const API_BASE_URL = 'http://localhost:8080';
```

**Or create/update `.env` file:**
```env
VITE_API_URL=http://localhost:8080
```

**Then use it:**
```typescript
const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';
```

#### Option B: Add Vite Proxy Configuration

If you want to keep using relative URLs in your code, configure Vite to proxy:

**File:** `vite.config.ts` (in your frontend project root)

```typescript
import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        secure: false,
      }
    }
  }
})
```

### Step 5: Restart Frontend Dev Server

After making the changes:

```bash
# In your frontend directory
# Stop the dev server (Ctrl+C)

# Restart it
npm run dev
# or
yarn dev
# or
pnpm dev
```

### Step 6: Test in Browser

1. Open browser to `http://localhost:5173` (or your frontend port)
2. Open Developer Tools (F12) → Network tab
3. Try to login with:
   - Username: `demotest`
   - Password: `Demo@test1`
4. Check the Network tab - requests should go to:
   - ✅ `http://localhost:8080/api/v1/auth/login`
   - NOT ❌ `http://localhost:5173/api/v1/auth/login`

## Quick Verification Checklist

### Backend:
- [ ] API Gateway rebuilt (`mvn clean package`)
- [ ] API Gateway restarted (check with `netstat -tlnp | grep 8080`)
- [ ] Health check works: `curl http://localhost:8080/actuator/health`
- [ ] Login works: `curl -X POST http://localhost:8080/api/v1/auth/login -H "Content-Type: application/json" -d '{"identifier":"demotest","password":"Demo@test1"}'`
- [ ] Profile works: `curl http://localhost:8080/api/v1/profiles/username/demotest`

### Frontend:
- [ ] API base URL updated to `http://localhost:8080` OR proxy configured
- [ ] Frontend dev server restarted
- [ ] Browser cache cleared (Ctrl+Shift+R)
- [ ] Network tab shows requests going to port 8080
- [ ] Login successful in browser
- [ ] Profile loads without 500 error

## Expected Results After Fix

### Login:
```
POST http://localhost:8080/api/v1/auth/login
→ 200 OK
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "userId": 1
}
```

### Get Profile by Username:
```
GET http://localhost:8080/api/v1/profiles/username/demotest
→ 200 OK
{
  "userId": 1,
  "username": "demotest",
  "displayName": "Demo Test User",
  "bio": "...",
  "isPrivate": false,
  "followerCount": 0,
  "followingCount": 0,
  "postCount": 0
}
```

### Get User Preferences:
```
GET http://localhost:8080/api/v1/users/1/preferences
Authorization: Bearer {token}
→ 200 OK
{
  "userId": 1,
  "language": "en",
  "theme": "light",
  "categoryWeights": {...}
}
```

## Troubleshooting

### Backend tests pass but frontend still shows 500:

1. **Check browser Network tab** - What URL is being called?
   - If it's `localhost:5173` → Frontend config issue
   - If it's `localhost:8080` → Backend issue

2. **Check for CORS errors** in browser console
   - Should see: `Access-Control-Allow-Origin: http://localhost:5173`
   - If CORS error, verify gateway CORS config

3. **Check browser console for errors**
   - Look for fetch/axios errors
   - Check the actual error message

### Gateway health check fails:

1. Check if process is running:
   ```bash
   ps aux | grep api-gateway
   ```

2. Check logs:
   ```bash
   tail -f logs/local/api-gateway.log
   ```

3. Check port:
   ```bash
   netstat -tlnp | grep 8080
   ```

## Summary

### Root Causes:
1. ✅ Backend routing config was wrong (FIXED in code)
2. ⚠️ Backend not rebuilt with new config (ACTION NEEDED)
3. ❌ Frontend making requests to wrong port (ACTION NEEDED)

### Actions Required:
1. **Backend:** Rebuild + Restart API Gateway
2. **Frontend:** Update API base URL to `http://localhost:8080`
3. **Testing:** Verify endpoints work in both curl AND browser

---

**Next Steps:**
1. Wait for `mvn clean package` to complete
2. Restart API Gateway
3. Update frontend API configuration
4. Test everything in browser

