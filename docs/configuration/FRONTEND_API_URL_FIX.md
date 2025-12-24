# Frontend API Request Error - 500 on localhost:5173

## Problem Identified

The error shows:
```
GET http://localhost:5173/api/v1/profiles/username/demotest 500 (Internal Server Error)
```

**Issue:** The frontend is making API requests to **itself** (port 5173) instead of to the **API Gateway** (port 8080).

## Root Cause

The frontend needs to be configured to:
1. **Either:** Make requests directly to `http://localhost:8080/api/v1/...`
2. **Or:** Configure a proxy in the frontend dev server to forward `/api/*` requests to the backend

## Solution 1: Update Frontend API Base URL (Recommended)

### For React/TypeScript Frontend:

Update your API service configuration to point to the gateway:

**File:** `src/services/api-config.ts` (or similar)

```typescript
// Base URL should point to API Gateway
export const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';

// NOT: http://localhost:5173 ❌
// YES: http://localhost:8080 ✅
```

**File:** `.env` or `.env.local`

```env
VITE_API_URL=http://localhost:8080
```

Then use in your service:

```typescript
// user-service.ts
const apiRequest = async (endpoint: string, options?: RequestInit) => {
  const url = `${API_BASE_URL}${endpoint}`;
  // http://localhost:8080/api/v1/profiles/username/demotest ✅
  
  const response = await fetch(url, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...options?.headers,
    },
  });
  
  return response;
};
```

## Solution 2: Configure Vite Proxy (Alternative)

If you're using Vite, add a proxy configuration:

**File:** `vite.config.ts`

```typescript
import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      // Proxy all /api requests to the backend gateway
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        secure: false,
      }
    }
  }
})
```

With this configuration:
- Frontend request: `http://localhost:5173/api/v1/profiles/username/demotest`
- Vite proxy forwards to: `http://localhost:8080/api/v1/profiles/username/demotest`
- Gateway routes to: `http://localhost:8081/v1/profiles/username/demotest`
- User-service responds: ✅

## Solution 3: Update Axios/Fetch Base URL

If you're using Axios:

```typescript
import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080', // Point to API Gateway
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add auth token interceptor
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export default api;
```

Then use:
```typescript
// Will make request to http://localhost:8080/api/v1/profiles/username/demotest
const profile = await api.get(`/api/v1/profiles/username/${username}`);
```

## Backend Setup (Required First!)

Before testing the frontend, make sure the backend is running:

### 1. Rebuild API Gateway with Fixed Routes
```bash
cd /home/srikanth-r/Desktop/social-media-backend/api-gateway
mvn clean package -DskipTests
```

### 2. Start/Restart API Gateway
```bash
# Stop old instance
pkill -f "api-gateway"

# Start new instance
cd /home/srikanth-r/Desktop/social-media-backend/api-gateway
java -jar target/api-gateway-0.0.1-SNAPSHOT.jar > ../logs/local/api-gateway.log 2>&1 &
```

### 3. Verify Gateway is Running
```bash
curl http://localhost:8080/actuator/health
# Should return: {"status":"UP"}
```

### 4. Verify User Service is Running
```bash
curl http://localhost:8081/actuator/health
# Should return: {"status":"UP"}
```

### 5. Test Profile Endpoint Through Gateway
```bash
# Should work WITHOUT authentication (public endpoint)
curl http://localhost:8080/api/v1/profiles/username/demotest
```

Expected response:
```json
{
  "userId": 1,
  "username": "demotest",
  "displayName": "Demo Test User",
  "bio": "...",
  "avatarUrl": null,
  "isPrivate": false,
  "followerCount": 0,
  "followingCount": 0,
  "postCount": 0
}
```

## Quick Test Commands

### Test Backend Direct (Should Work)
```bash
# Login
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}' \
  | jq -r '.token')

# Get profile by username (public endpoint)
curl http://localhost:8080/api/v1/profiles/username/demotest

# Get authenticated user profile
curl http://localhost:8080/api/v1/profiles/me \
  -H "Authorization: Bearer $TOKEN"

# Get user preferences
curl http://localhost:8080/api/v1/users/1/preferences \
  -H "Authorization: Bearer $TOKEN"
```

## Troubleshooting

### If backend tests work but frontend still fails:

1. **Check browser console** - Look for CORS errors
2. **Check Network tab** - Verify the request URL
3. **Check frontend API configuration** - Ensure it's pointing to `:8080` not `:5173`
4. **Clear browser cache** and hard reload (Ctrl+Shift+R)
5. **Restart frontend dev server** after config changes

### If backend tests fail:

1. **Check if services are running:**
   ```bash
   netstat -tlnp | grep -E ":(8080|8081|8084)"
   ```

2. **Check gateway logs:**
   ```bash
   tail -f logs/local/api-gateway.log
   ```

3. **Check user-service logs:**
   ```bash
   tail -f logs/local/user-service.log
   ```

## Summary

### ❌ Current (Wrong):
```
Frontend (5173) → http://localhost:5173/api/v1/profiles/username/demotest
                → Frontend dev server (5173) → 500 Error (no backend here!)
```

### ✅ Correct Option 1 (Direct):
```
Frontend (5173) → http://localhost:8080/api/v1/profiles/username/demotest
                → API Gateway (8080) → User Service (8081) → 200 OK
```

### ✅ Correct Option 2 (Proxy):
```
Frontend (5173) → http://localhost:5173/api/v1/profiles/username/demotest
                → Vite Proxy → http://localhost:8080/api/v1/profiles/username/demotest
                → API Gateway (8080) → User Service (8081) → 200 OK
```

## Action Items

### Backend (Do this first):
1. ✅ Routes already fixed in config
2. ⚠️ **Rebuild API Gateway** - `mvn clean package -DskipTests`
3. ⚠️ **Restart API Gateway** - Kill and restart with new JAR
4. ✅ Test endpoints with curl

### Frontend (Do this second):
1. ⚠️ **Update API base URL** to `http://localhost:8080`
2. **OR** Add Vite proxy configuration
3. ⚠️ **Restart frontend dev server**
4. ✅ Test in browser

---

**Priority:** First ensure backend is rebuilt and running, THEN fix frontend configuration.

