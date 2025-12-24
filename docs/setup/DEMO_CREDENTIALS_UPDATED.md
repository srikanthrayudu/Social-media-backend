# Demo Credentials Updated ✅

## Changes Made

### 1. Updated `auth-service/src/main/resources/application.yml`

Changed demo user configuration to match Java defaults:

**Before:**
```yaml
dev:
  enabled: true
  username: demo
  email: demo@example.com
  password: demo
```

**After:**
```yaml
dev:
  enabled: true
  username: demotest
  email: demotest@example.com
  password: Demo@test1
```

### 2. Rebuilt Auth Service

✅ Auth service rebuilt successfully with new credentials

### 3. Updated All Documentation

Updated demo credentials in:
- ✅ `403_LOGIN_FIX.md`
- ✅ `QUICK_FIX_INSTRUCTIONS.md`
- ✅ `test-login-fix.sh`

## Current Demo Credentials

### For Login

```
Username: demotest
Password: Demo@test1
Email: demotest@example.com
```

You can use **either** username or email as the identifier.

### Example Login Requests

**Via API Gateway (recommended):**
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "identifier": "demotest",
    "password": "Demo@test1"
  }'
```

**Direct to Auth Service:**
```bash
curl -X POST http://localhost:8084/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "identifier": "demotest",
    "password": "Demo@test1"
  }'
```

**Using email:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "identifier": "demotest@example.com",
    "password": "Demo@test1"
  }'
```

## Frontend Usage

```javascript
// Login with demo user
const response = await fetch('http://localhost:8080/api/v1/auth/login', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json',
  },
  body: JSON.stringify({
    identifier: 'demotest',
    password: 'Demo@test1'
  })
});

const data = await response.json();
console.log('Token:', data.token);
console.log('User ID:', data.userId);
```

## Next Steps

1. **Restart Auth Service** to apply the new credentials:
   ```bash
   ./run-local-complete.sh restart
   ```
   
   OR manually:
   ```bash
   pkill -f "auth-service"
   cd auth-service
   java -jar target/auth-service-0.0.1-SNAPSHOT.jar &
   ```

2. **Test the login**:
   ```bash
   ./test-login-fix.sh
   ```

3. **Login from your frontend** using the new credentials

## Summary

✅ **application.yml updated** with correct demo credentials  
✅ **Auth service rebuilt** successfully  
✅ **All documentation updated** with new credentials  
✅ **Test script updated** with new credentials  

**Action Required:** Restart auth-service to use the new credentials!

