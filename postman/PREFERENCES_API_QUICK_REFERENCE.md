# 🎯 User Service Preferences API - Quick Reference

## Base URL
```
http://localhost:8080/api/v1
```

## Authentication
All endpoints require JWT Bearer token:
```
Authorization: Bearer <your-token>
```

---

## 📋 **Endpoints Overview**

| Method | Endpoint | Description | Priority |
|--------|----------|-------------|----------|
| **GET** | `/users/{userId}/preferences` | Get all preferences + category weights | ⭐⭐⭐ |
| **PUT** | `/users/{userId}/preferences` | Update all preferences (merge/replace) | ⭐⭐⭐ |
| **GET** | `/users/{userId}/preferences/categories` | Get category weights only | ⭐⭐⭐ |
| **POST** | `/users/{userId}/preferences/categories` | Update category weights (merge) | ⭐⭐⭐ |
| **POST** | `/users/{userId}/preferences/categories` | Replace all category weights | ⭐⭐ |

---

## 🔍 **1. GET All Preferences**

```http
GET /api/v1/users/1/preferences
Authorization: Bearer <token>
```

### Response (200 OK)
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

---

## ✏️ **2. PUT Update Preferences (Full)**

```http
PUT /api/v1/users/1/preferences
Authorization: Bearer <token>
Content-Type: application/json

{
  "language": "es",
  "notificationsEnabled": false,
  "theme": "light",
  "otherSettingsJson": "{\"fontSize\":\"large\"}",
  "categoryWeights": {
    "Technology": 0.9,
    "Sports": 0.7
  },
  "replace": false
}
```

### Notes:
- **All fields optional** - update only what you need
- `replace: false` - Merges category weights (default)
- `replace: true` - Replaces all category weights

---

## 📊 **3. GET Category Weights Only**

```http
GET /api/v1/users/1/preferences/categories
Authorization: Bearer <token>
```

### Response (200 OK)
```json
{
  "Technology": 0.8,
  "Sports": 0.6,
  "Music": 0.4,
  "Gaming": 0.7
}
```

### Use Cases:
- ML model input
- Quick preference check
- Display user interests
- Category filtering

---

## ➕ **4. POST Update Category Weights (Merge)**

```http
POST /api/v1/users/1/preferences/categories
Authorization: Bearer <token>
Content-Type: application/json

{
  "categoryWeights": {
    "AI": 0.95,
    "MachineLearning": 0.9
  },
  "replace": false
}
```

### Behavior (Merge Mode):
```
Before:  { "Technology": 0.8, "Sports": 0.6 }
Request: { "AI": 0.95, "Technology": 0.9 }
After:   { "Technology": 0.9, "Sports": 0.6, "AI": 0.95 }
```

### Use Cases:
- User shows new interest
- Gradual learning
- ML feedback loop
- Interest refinement

---

## 🔄 **5. POST Replace Category Weights (Full)**

```http
POST /api/v1/users/1/preferences/categories
Authorization: Bearer <token>
Content-Type: application/json

{
  "categoryWeights": {
    "Technology": 1.0,
    "Programming": 0.95
  },
  "replace": true
}
```

### Behavior (Replace Mode):
```
Before:  { "Technology": 0.8, "Sports": 0.6, "Music": 0.4 }
Request: { "Tech": 1.0, "Programming": 0.95 } + replace: true
After:   { "Tech": 1.0, "Programming": 0.95 }
         (Sports & Music REMOVED)
```

### Use Cases:
- Preference reset
- Import from another platform
- Complete reconfiguration
- Fresh start after onboarding

---

## 🎯 **Category Weight Guidelines**

| Weight | Interest Level | Description |
|--------|---------------|-------------|
| `0.0` | None | No interest |
| `0.1-0.3` | Low | Minimal interest |
| `0.4-0.6` | Moderate | Some interest |
| `0.7-0.9` | High | Strong interest |
| `1.0` | Maximum | Primary interest |

---

## 🏷️ **Common Categories**

```
Technology      Programming     DevOps          CloudComputing
AI              MachineLearning DataScience     WebDevelopment
Sports          Gaming          Entertainment   Music
Art             Design          Photography     Video
Education       Science         Health          Fitness
Finance         Business        News            Politics
Travel          Food            Fashion         Lifestyle
```

---

## ⚠️ **Error Codes**

| Code | Meaning | Solution |
|------|---------|----------|
| `200` | Success | ✅ |
| `400` | Bad Request | Check request body format |
| `401` | Unauthorized | Check JWT token |
| `404` | Not Found | Verify userId exists |
| `500` | Server Error | Check service logs |

---

## 🧪 **Testing with cURL**

### Get Preferences
```bash
curl -X GET "http://localhost:8080/api/v1/users/1/preferences" \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### Update Category Weights (Merge)
```bash
curl -X POST "http://localhost:8080/api/v1/users/1/preferences/categories" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "categoryWeights": {
      "Technology": 0.9,
      "AI": 0.95
    },
    "replace": false
  }'
```

### Replace All Category Weights
```bash
curl -X POST "http://localhost:8080/api/v1/users/1/preferences/categories" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "categoryWeights": {
      "Technology": 1.0,
      "Programming": 0.95,
      "DevOps": 0.9
    },
    "replace": true
  }'
```

---

## 📱 **Integration Example (JavaScript)**

```javascript
// Get user preferences
async function getUserPreferences(userId, token) {
  const response = await fetch(
    `http://localhost:8080/api/v1/users/${userId}/preferences`,
    {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    }
  );
  return await response.json();
}

// Update category weights (merge)
async function updateCategoryWeights(userId, token, weights) {
  const response = await fetch(
    `http://localhost:8080/api/v1/users/${userId}/preferences/categories`,
    {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        categoryWeights: weights,
        replace: false
      })
    }
  );
  return await response.json();
}

// Usage
const prefs = await getUserPreferences(1, 'your-token');
console.log('Category weights:', prefs.categoryWeights);

await updateCategoryWeights(1, 'your-token', {
  'Technology': 0.9,
  'AI': 0.95
});
```

---

## 🔗 **Related Endpoints**

- **Settings:** `/api/v1/users/{userId}/settings`
- **Profile:** `/api/v1/profiles/{userId}`
- **Account:** `/api/v1/accounts/{userId}`

---

## 📞 **Quick Help**

**Can't find category weights?**
- Use GET `/preferences/categories` for just weights

**Want to reset preferences?**
- Use POST with `replace: true`

**Need to merge new interests?**
- Use POST with `replace: false`

**Looking for full preferences?**
- Use GET `/preferences`

---

**Last Updated:** Dec 26, 2025 | **Version:** 3.1.0

