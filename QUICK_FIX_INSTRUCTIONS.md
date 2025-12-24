# Quick Fix Instructions - Resolve 403 Login Error

## ✅ What Was Fixed

The **403 Forbidden** error was caused by the API Gateway routing auth requests to the wrong port.

**Problem:** Gateway was sending `/api/v1/auth/login` to port 8081 (User Service) instead of port 8084 (Auth Service)

**Solution:** Updated API Gateway configuration to route to correct ports for all services.

## 🚀 Apply the Fix (2 Steps)

### Step 1: Restart Your Services

If using your existing script:
```bash
cd /home/srikanth-r/Desktop/social-media-backend
./run-local-complete.sh restart
```

OR manually restart:
```bash
# Stop old instances
pkill -f "api-gateway"
pkill -f "auth-service"

# Start API Gateway (in background)
cd /home/srikanth-r/Desktop/social-media-backend/api-gateway
nohup java -jar target/api-gateway-0.0.1-SNAPSHOT.jar > ../logs/local/api-gateway.log 2>&1 &

# Start Auth Service (in background)
cd /home/srikanth-r/Desktop/social-media-backend/auth-service
nohup java -jar target/auth-service-0.0.1-SNAPSHOT.jar > ../logs/local/auth-service.log 2>&1 &
```

### Step 2: Test the Fix

```bash
cd /home/srikanth-r/Desktop/social-media-backend
./test-login-fix.sh
```

This will test:
- ✓ API Gateway health
- ✓ Auth Service health
- ✓ Direct auth login
- ✓ **Login through API Gateway (the fix!)**
- ✓ CORS preflight

## 🎯 Expected Result

**Before Fix:**
```
POST http://localhost:8080/api/v1/auth/login
→ HTTP 403 Forbidden
```

**After Fix:**
```
POST http://localhost:8080/api/v1/auth/login
→ HTTP 200 OK
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "userId": 1
}
```

## 👤 Demo Credentials

```
Username: demo
Password: demo
Email: demo@example.com
```

You can use either username or email as the identifier.

## 🌐 Frontend Integration

Your frontend should now be able to login. Make sure:

1. **API URL** points to gateway:
   ```javascript
   const API_URL = 'http://localhost:8080';
   ```

2. **Login endpoint:**
   ```javascript
   POST `${API_URL}/api/v1/auth/login`
   ```

3. **Request body:**
   ```javascript
   {
     identifier: "demo",  // username or email
     password: "demo"
   }
   ```

4. **Headers:**
   ```javascript
   {
     'Content-Type': 'application/json'
   }
   ```

5. **Example fetch:**
   ```javascript
   const response = await fetch('http://localhost:8080/api/v1/auth/login', {
     method: 'POST',
     headers: {
       'Content-Type': 'application/json',
     },
     body: JSON.stringify({
       identifier: 'demo',
       password: 'demo'
     })
   });
   
   if (response.ok) {
     const data = await response.json();
     console.log('Login successful!', data.token);
     localStorage.setItem('token', data.token);
   }
   ```

## 📝 What Changed

### Files Modified:
1. ✅ `api-gateway/src/main/resources/application.yml` - Fixed service port routing
2. ✅ `auth-service/src/main/resources/application.yml` - Added CORS configuration

### Services Rebuilt:
1. ✅ `api-gateway-0.0.1-SNAPSHOT.jar` (rebuilt successfully)
2. ✅ `auth-service-0.0.1-SNAPSHOT.jar` (rebuilt successfully)

## 🔍 Troubleshooting

### Still getting 403?

**Check 1:** Services are running on correct ports
```bash
netstat -tlnp | grep -E ":(8080|8084)"
```
Should show:
- `8080` → API Gateway
- `8084` → Auth Service

**Check 2:** Check API Gateway logs
```bash
tail -f logs/local/api-gateway.log
```

**Check 3:** Check Auth Service logs
```bash
tail -f logs/local/auth-service.log
```

**Check 4:** Verify gateway routing
```bash
curl -v http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}'
```

### CORS Issues?

If browser shows CORS errors, verify:
1. Frontend is running on allowed origin (3000, 5173, or 8080)
2. No typos in origin URL (http vs https, trailing slash, etc.)

Add custom origin:
```bash
export CORS_ALLOWED_ORIGINS="http://localhost:3000,http://localhost:5173,http://your-frontend-url"
```

## 📚 Full Documentation

See `403_LOGIN_FIX.md` for comprehensive details about the fix.

---

**Status:** ✅ Fix applied and services rebuilt  
**Action Required:** Restart services and test  
**Expected Outcome:** Login will work, 403 error resolved

