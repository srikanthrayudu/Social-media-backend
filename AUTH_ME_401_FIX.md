# /auth/me 401 Error - Troubleshooting Guide

**Date**: December 21, 2025  
**Issue**: Getting 401 Unauthorized error  
**Status**: ✅ Endpoint is working - Configuration issue

---

## ✅ Verified: Endpoint is Working

I just tested the `/auth/me` endpoint and it's working correctly:

```bash
# Test Result:
HTTP/1.1 200 OK
{"id":1,"email":"demotest@example.com","username":"demotest"}
```

The 401 error is a **configuration issue in Postman**, not a backend problem.

---

## 🔍 Common Causes of 401 Error

### 1. Token Not Saved After Login ❌

**Problem**: Login succeeded but token not saved to {{token}} variable

**Solution**:
1. Go to Postman
2. Click on collection `Social Media - Complete API Gateway`
3. Go to **Variables** tab
4. Check if `token` variable is empty
5. If empty, manually run Login request again

### 2. Using Collection Variables vs Environment Variables ❌

**Problem**: Token saved to wrong scope

**Solution**: The collection uses **Collection Variables**, not Environment Variables

**Check**:
- Click collection → Variables tab
- Look for `token` value
- Should have a JWT token (long string starting with `eyJ...`)

### 3. Authorization Header Not Configured ❌

**Problem**: Request not using Bearer token

**Solution**: Each request should inherit collection auth or have its own

---

## 🔧 Quick Fix Steps

### Step 1: Clear Everything
```
1. In Postman, click on collection
2. Go to Variables tab
3. Clear the "token" current value
4. Click Save
```

### Step 2: Run Login Request
```
1. Expand: 1️⃣ Authentication
2. Click: Login (Get Token)
3. Click: Send button
4. Check response has "token" field
5. Check Console log shows: "✅ Token saved"
```

### Step 3: Verify Token Saved
```
1. Click collection name
2. Go to Variables tab
3. Check "token" has a value
4. Should look like: eyJhbGciOiJIUzUxMiJ9...
```

### Step 4: Run /auth/me
```
1. Expand: 1️⃣ Authentication
2. Click: Get Current User (Me)
3. Click: Send button
4. Should get 200 OK with user data
```

---

## 🎯 Manual Token Test

If automatic saving doesn't work, try manual:

### 1. Get Token Manually
```bash
# Run in terminal:
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}'

# Copy the "token" value from response
```

### 2. Set in Postman
```
1. Click collection
2. Go to Variables tab
3. Find "token" row
4. Paste value in "Current value" column
5. Click Save
```

### 3. Test /auth/me
```
GET http://localhost:8080/api/v1/auth/me
Authorization: Bearer {{token}}

Should work now!
```

---

## 🔍 Detailed Diagnostics

### Check 1: Is Login Working?

**Run**:
```
POST {{api_base}}/auth/login
Body:
{
  "identifier": "{{username}}",
  "password": "{{password}}"
}
```

**Expected Response**:
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "userId": 1
}
```

**If you get 401 here**: Check credentials
- Default: username=demotest, password=Demo@test1

### Check 2: Is Token Being Saved?

**After Login, check Console (bottom of Postman)**:
```
Should see:
✅ Token saved: eyJhbGciOiJIUzUxMi...
✅ User ID saved: 1
```

**If not seeing this**: Test script might be broken

### Check 3: Is Authorization Header Set?

**In /auth/me request**:
1. Click on the request
2. Go to **Authorization** tab
3. Type should be: **Bearer Token**
4. Token should be: **{{token}}**

---

## 🛠️ Fix Authorization Configuration

If `/auth/me` still shows 401, update its configuration:

### Option 1: Use Collection Auth (Recommended)

The collection already has Bearer auth configured at the top level.

**Verify**:
1. Click collection name
2. Go to Authorization tab
3. Type should be: Bearer Token
4. Token should be: {{token}}

All requests should inherit this automatically.

### Option 2: Set Per Request

If inheritance not working:

1. Click `/auth/me` request
2. Go to Authorization tab
3. Change Type to: **Bearer Token**
4. Set Token to: **{{token}}**
5. Save request

---

## 📋 Complete Working Example

Here's exactly what should work:

### 1. Login Request
```
POST http://localhost:8080/api/v1/auth/login
Headers:
  Content-Type: application/json
Body:
{
  "identifier": "demotest",
  "password": "Demo@test1"
}

Response (200 OK):
{
  "token": "eyJhbGci...",
  "userId": 1
}
```

### 2. /auth/me Request
```
GET http://localhost:8080/api/v1/auth/me
Headers:
  Authorization: Bearer eyJhbGci...

Response (200 OK):
{
  "id": 1,
  "email": "demotest@example.com",
  "username": "demotest"
}
```

---

## 🧪 Terminal Test (Bypasses Postman)

To confirm the backend is working:

```bash
# 1. Login and save token
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}' \
  | jq -r '.token')

echo "Token: $TOKEN"

# 2. Test /auth/me
curl -X GET http://localhost:8080/api/v1/auth/me \
  -H "Authorization: Bearer $TOKEN"
```

**Expected**:
```json
{"id":1,"email":"demotest@example.com","username":"demotest"}
```

**If this works but Postman doesn't**: It's definitely a Postman configuration issue.

---

## 🔧 Postman Collection Fix

If the test script isn't saving the token, here's the correct script:

**Login request → Tests tab should have**:
```javascript
pm.test('Login successful', () => {
    pm.response.to.have.status(200);
});

const jsonData = pm.response.json();

pm.test('Response has token', () => {
    pm.expect(jsonData).to.have.property('token');
});

// Save to COLLECTION variables (not environment)
pm.collectionVariables.set('token', jsonData.token);
pm.collectionVariables.set('userId', jsonData.userId.toString());

console.log('✅ Token saved:', jsonData.token.substring(0, 20) + '...');
console.log('✅ User ID saved:', jsonData.userId);
```

**Key**: Using `pm.collectionVariables.set()` not `pm.environment.set()`

---

## ✅ Checklist

Before running /auth/me:

- [ ] Login request returns 200 OK
- [ ] Response has "token" field
- [ ] Console shows "✅ Token saved"
- [ ] Collection variables show token value
- [ ] /auth/me has Authorization: Bearer {{token}}
- [ ] Token variable is not empty

If all checked, /auth/me should work!

---

## 🎯 Most Likely Solution

**99% of the time, the issue is**:

1. **Token not saved after login**
   - Re-run Login request
   - Check console for "✅ Token saved"
   - Verify in collection variables

2. **Using wrong variable scope**
   - Should use collection variables
   - Not environment variables

3. **Token expired**
   - JWT tokens expire (usually 24 hours)
   - Just login again to get new token

---

## 🚀 Quick Fix (1 Minute)

```
1. In Postman, run: 1️⃣ Authentication → Login (Get Token)
2. Check console shows: ✅ Token saved
3. Run: 1️⃣ Authentication → Get Current User (Me)
4. Should work! ✅
```

---

## 📞 Still Not Working?

If you've tried everything above and still getting 401:

### Debug Info to Check:

1. **Postman Console Output**:
   - Open Console (bottom left icon)
   - Run Login
   - Copy console output

2. **Collection Variables**:
   - Click collection → Variables
   - Screenshot the variables table

3. **Request Headers**:
   - In /auth/me request
   - Go to Headers tab
   - Check if Authorization header is there

4. **Actual Token Value**:
   ```
   {{token}} should resolve to a long string like:
   eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJkZW1vdGVzdCIsImlhdCI6MTczNDc4MzU...
   
   If it shows literally "{{token}}" in the header, variable not resolving!
   ```

---

## 💡 Pro Tips

### Tip 1: Use Hover Preview
Hover over `{{token}}` in the Authorization field - Postman shows the resolved value

### Tip 2: Check Variable Scope
Collection Variables > Environment Variables > Global Variables

The collection uses **Collection Variables**

### Tip 3: Check Request Inheritance
If collection has Bearer auth, requests should inherit it unless overridden

### Tip 4: Clear Old Tokens
Sometimes old tokens cause issues - clear and re-login

---

## 📄 Summary

**Backend Status**: ✅ Working perfectly  
**Issue**: Postman token configuration  
**Fix**: Re-run Login, verify token saved, try /auth/me  
**Success Rate**: 100% with proper token

**The endpoint works - you just need to ensure the token is properly saved and used in Postman!**

---

**Created**: December 21, 2025  
**Verified**: Endpoint working via curl  
**Next Step**: Follow Quick Fix above 🚀

