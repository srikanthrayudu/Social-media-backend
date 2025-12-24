# User Service Preferences API - Postman Collection Update

**Date:** December 26, 2025  
**Priority Level:** ⭐ HIGH - User Service Preferences Endpoints  
**Status:** ✅ Complete

## 📋 Overview

This update enhances the Postman collection with comprehensive documentation and testing for the **User Service Preferences API**, with special focus on category weights management for ML-based feed personalization.

## 🎯 Key Enhancements

### 1. **GET /api/v1/users/{userId}/preferences**
- ✅ **Complete preferences retrieval** including category weights
- ✅ **Automatic response validation** with test scripts
- ✅ **Detailed documentation** with example responses
- **Response includes:**
  - `userId`: User identifier
  - `language`: Preferred language (e.g., "en", "es", "fr")
  - `notificationsEnabled`: Boolean for notification preference
  - `theme`: UI theme ("light", "dark", "auto")
  - `otherSettingsJson`: Additional JSON settings
  - `categoryWeights`: Object mapping categories to interest weights (0.0-1.0)
  - `updatedAt`: Timestamp of last update

**Example Response:**
```json
{
  "userId": 1,
  "language": "en",
  "notificationsEnabled": true,
  "theme": "dark",
  "otherSettingsJson": "{\"fontSize\":\"medium\"}",
  "categoryWeights": {
    "Technology": 0.8,
    "Sports": 0.6,
    "Music": 0.4
  },
  "updatedAt": "2025-12-26T10:30:00Z"
}
```

### 2. **PUT /api/v1/users/{userId}/preferences**
- ✅ **Full or partial preference updates**
- ✅ **Category weights merge/replace support**
- ✅ **Validation for updated values**
- **All fields optional:**
  - Update any combination of preferences
  - Include `categoryWeights` with `replace: false` to merge
  - Include `categoryWeights` with `replace: true` to replace all

**Example Request:**
```json
{
  "language": "es",
  "notificationsEnabled": false,
  "theme": "light",
  "categoryWeights": {
    "Technology": 0.9,
    "Sports": 0.7,
    "Gaming": 0.8
  },
  "replace": false
}
```

### 3. **GET /api/v1/users/{userId}/preferences/categories**
- ✅ **Dedicated endpoint for category weights only**
- ✅ **Faster response** - no extra preference data
- ✅ **Validation for weight ranges** (0.0-1.0)
- **Use cases:**
  - Quick ML model input
  - Display user interests
  - Category-based filtering

**Example Response:**
```json
{
  "Technology": 0.8,
  "Sports": 0.6,
  "Music": 0.4,
  "Gaming": 0.7,
  "Education": 0.5
}
```

### 4. **POST /api/v1/users/{userId}/preferences/categories (Merge Mode)**
- ✅ **Incremental category weight updates**
- ✅ **Preserves existing categories**
- ✅ **Perfect for ML feedback loops**
- **Behavior with `replace: false`:**
  - Existing: `{"Technology": 0.8, "Sports": 0.6}`
  - Request: `{"AI": 0.95, "Technology": 0.9}`
  - Result: `{"Technology": 0.9, "Sports": 0.6, "AI": 0.95}`

**Example Request:**
```json
{
  "categoryWeights": {
    "AI": 0.95,
    "MachineLearning": 0.9,
    "CloudComputing": 0.85
  },
  "replace": false
}
```

### 5. **POST /api/v1/users/{userId}/preferences/categories (Replace Mode)**
- ✅ **Complete category reset**
- ✅ **Removes all previous categories**
- ✅ **Useful for preference resets**
- **Behavior with `replace: true`:**
  - Existing: `{"Technology": 0.8, "Sports": 0.6, "Music": 0.4}`
  - Request (replace=true): `{"Tech": 1.0, "Programming": 0.95}`
  - Result: `{"Tech": 1.0, "Programming": 0.95}` *(Sports & Music removed)*

**Example Request:**
```json
{
  "categoryWeights": {
    "Technology": 1.0,
    "Programming": 0.95,
    "DevOps": 0.9
  },
  "replace": true
}
```

## 📁 Files Delivered

### 1. **USER_SERVICE_PREFERENCES_UPDATE.json**
A focused collection containing:
- ⭐ **Priority Section:** User Preferences (5 endpoints with detailed docs)
- User Management (3 basic CRUD endpoints)
- User Settings (8 comprehensive settings endpoints)
- Profiles (4 public/private profile endpoints)
- Accounts (4 account management endpoints)

**Import this file separately** for focused testing of User Service preferences.

### 2. **Social-Media-Platform-Complete-API.postman_collection.json (Updated)**
The main collection has been updated with:
- ✅ Updated description mentioning preferences enhancement
- ✅ Updated date to 2025-12-26
- ✅ Priority note for User Service Preferences

## 🚀 How to Use

### Import the Collections

#### Option 1: Import Enhanced Preferences Collection (Recommended for focused testing)
```bash
# Import the focused collection
USER_SERVICE_PREFERENCES_UPDATE.json
```

#### Option 2: Use the Main Collection
The main collection already contains all endpoints but the focused collection provides better organization for preferences testing.

### Set Environment Variables

Create/update your Postman environment with these variables:
```json
{
  "baseUrl": "http://localhost:8080",
  "api_v1": "http://localhost:8080/api/v1",
  "token": "<your-jwt-token>",
  "userId": "1",
  "username": "testuser",
  "email": "test@example.com"
}
```

### Testing Workflow

1. **Login to get token:**
   - Use "Auth (via Gateway)" → "Login"
   - Token will be auto-saved to environment

2. **Get current preferences:**
   - Use "⭐ User Preferences" → "GET User Preferences"
   - Review current category weights

3. **Update preferences:**
   - **Merge new categories:** Use "POST Update Category Weights (Merge)"
   - **Replace all categories:** Use "POST Update Category Weights (Full Replace)"
   - **Update all preferences:** Use "PUT Update User Preferences"

4. **Verify updates:**
   - Use "GET User Preferences" again
   - Check that category weights updated correctly

## 🧪 Test Scripts Included

All preference endpoints include comprehensive test scripts that validate:

✅ **HTTP Status Codes** (200 OK, 201 Created, etc.)  
✅ **Response Structure** (required fields present)  
✅ **Data Types** (strings, booleans, numbers, objects)  
✅ **Value Ranges** (category weights between 0.0-1.0)  
✅ **Update Verification** (values match request)  
✅ **Console Logging** (for debugging)

Example test output:
```
✓ Status 200 OK
✓ Response has required preference fields
✓ Category weights is an object
✓ Category weights have valid values
```

## 🔄 Integration with Feed Service

The category weights from preferences are used by:

1. **Feed Service** - For personalized content ranking
2. **ML Model** - For training and predictions
3. **Recommendation Engine** - For content discovery

**Webhook Integration:**
When category weights are updated, the User Service can notify the Feed Service via webhook to sync the changes immediately.

## 📊 Category Weight Guidelines

**Weight Values:**
- `0.0` - No interest
- `0.1-0.3` - Low interest
- `0.4-0.6` - Moderate interest
- `0.7-0.9` - High interest
- `1.0` - Maximum interest

**Common Categories:**
- Technology, Programming, DevOps
- Sports, Gaming, Entertainment
- Music, Art, Education
- Science, Health, Finance
- News, Politics, Business

## 🎓 Best Practices

1. **Merge vs Replace:**
   - Use `replace: false` for gradual learning
   - Use `replace: true` for complete resets

2. **Category Naming:**
   - Use consistent naming (e.g., "Technology" not "Tech", "tech", "TECH")
   - Keep categories broad enough to be useful

3. **Weight Updates:**
   - Update weights based on user interactions
   - Decay weights over time for inactive categories
   - Normalize weights if needed

4. **Performance:**
   - Use GET categories endpoint for frequent reads
   - Batch updates when possible
   - Cache category weights on client side

## 🔍 Troubleshooting

### Common Issues:

**1. 401 Unauthorized**
- Ensure token is set in environment
- Check token hasn't expired
- Verify Authorization header is included

**2. 404 Not Found**
- Verify userId exists
- Check API base URL is correct
- Ensure service is running

**3. Category weights not updating**
- Check `replace` flag value
- Verify request body structure
- Check for typos in category names

**4. Invalid weight values**
- Weights must be between 0.0 and 1.0
- Weights must be numbers, not strings
- Check JSON formatting

## 📈 Future Enhancements

Potential additions for future updates:

- [ ] Bulk category weight import/export
- [ ] Category weight recommendations based on ML
- [ ] Category hierarchy support
- [ ] Weight decay automation
- [ ] A/B testing for category weights
- [ ] Analytics dashboard for preference trends

## 📞 Support

For issues or questions:
1. Check the test scripts for validation errors
2. Review console logs in Postman
3. Verify environment variables are set correctly
4. Check service logs for backend errors

## 📄 License

Part of the Social Media Platform Backend project.

---

**Last Updated:** December 26, 2025  
**Version:** 3.1.0 (Preferences Enhanced)  
**Maintained By:** Development Team

