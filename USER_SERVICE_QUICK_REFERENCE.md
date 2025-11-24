# User Service Quick Reference
## Profile & Settings API

**Base URL:** `http://localhost:8080/api/users`  
**Auth:** JWT Token Required (include in Authorization header)

---

## 🔐 Authentication Header

```javascript
headers: {
  'Authorization': 'Bearer YOUR_JWT_TOKEN',
  'Content-Type': 'application/json'
}
```

---

## 👤 Profile Endpoints

### Get Profile
```javascript
GET /api/users/{userId}

const profile = await fetch('http://localhost:8080/api/users/1', {
  headers: { 'Authorization': `Bearer ${token}` }
});
```

### Update Profile
```javascript
PUT /api/users/{userId}
Body: { "fullName": "John Doe", "bio": "Updated bio" }

await fetch('http://localhost:8080/api/users/1', {
  method: 'PUT',
  headers: {
    'Authorization': `Bearer ${token}`,
    'Content-Type': 'application/json'
  },
  body: JSON.stringify({ fullName: "John Doe", bio: "Updated" })
});
```

### Upload Profile Picture
```javascript
POST /api/users/{userId}/profile-picture
Body: FormData with 'file' field

const formData = new FormData();
formData.append('file', imageFile);

await fetch('http://localhost:8080/api/users/1/profile-picture', {
  method: 'POST',
  headers: { 'Authorization': `Bearer ${token}` },
  body: formData
});
```

---

## ⚙️ Settings Endpoints

### Get Settings
```javascript
GET /api/users/{userId}/settings

const settings = await fetch('http://localhost:8080/api/users/1/settings', {
  headers: { 'Authorization': `Bearer ${token}` }
});
```

### Update Settings
```javascript
PUT /api/users/{userId}/settings
Body: { "isPrivate": true, "theme": "dark" }

await fetch('http://localhost:8080/api/users/1/settings', {
  method: 'PUT',
  headers: {
    'Authorization': `Bearer ${token}`,
    'Content-Type': 'application/json'
  },
  body: JSON.stringify({ isPrivate: true, theme: 'dark' })
});
```

### Update Privacy Only
```javascript
PUT /api/users/{userId}/settings/privacy
Body: { "isPrivate": true, "allowComments": false }
```

### Update Notifications Only
```javascript
PUT /api/users/{userId}/settings/notifications
Body: { "emailNotifications": true, "pushNotifications": false }
```

---

## 👥 Social Endpoints

### Search Users
```javascript
GET /api/users/search?query=john

const results = await fetch('http://localhost:8080/api/users/search?query=john', {
  headers: { 'Authorization': `Bearer ${token}` }
});
```

### Follow User
```javascript
POST /api/users/{userId}/follow/{targetUserId}

await fetch('http://localhost:8080/api/users/1/follow/2', {
  method: 'POST',
  headers: { 'Authorization': `Bearer ${token}` }
});
```

### Unfollow User
```javascript
DELETE /api/users/{userId}/unfollow/{targetUserId}

await fetch('http://localhost:8080/api/users/1/unfollow/2', {
  method: 'DELETE',
  headers: { 'Authorization': `Bearer ${token}` }
});
```

### Get Followers
```javascript
GET /api/users/{userId}/followers

const followers = await fetch('http://localhost:8080/api/users/1/followers', {
  headers: { 'Authorization': `Bearer ${token}` }
});
```

### Get Following
```javascript
GET /api/users/{userId}/following

const following = await fetch('http://localhost:8080/api/users/1/following', {
  headers: { 'Authorization': `Bearer ${token}` }
});
```

### Check if Following
```javascript
GET /api/users/{userId}/following/{targetUserId}

const { isFollowing } = await fetch(
  'http://localhost:8080/api/users/1/following/2',
  { headers: { 'Authorization': `Bearer ${token}` } }
).then(r => r.json());
```

---

## 📋 Complete Code Template

```javascript
// Configuration
const API_BASE_URL = 'http://localhost:8080';

// Helper functions
const getToken = () => localStorage.getItem('jwt_token');
const getUserId = () => localStorage.getItem('user_id');

const getHeaders = () => ({
  'Content-Type': 'application/json',
  'Authorization': `Bearer ${getToken()}`
});

// API Functions
const api = {
  // Profile
  async getProfile(userId) {
    const res = await fetch(`${API_BASE_URL}/api/users/${userId}`, {
      headers: getHeaders()
    });
    return res.json();
  },

  async updateProfile(userId, data) {
    const res = await fetch(`${API_BASE_URL}/api/users/${userId}`, {
      method: 'PUT',
      headers: getHeaders(),
      body: JSON.stringify(data)
    });
    return res.json();
  },

  // Settings
  async getSettings(userId) {
    const res = await fetch(`${API_BASE_URL}/api/users/${userId}/settings`, {
      headers: getHeaders()
    });
    return res.json();
  },

  async updateSettings(userId, settings) {
    const res = await fetch(`${API_BASE_URL}/api/users/${userId}/settings`, {
      method: 'PUT',
      headers: getHeaders(),
      body: JSON.stringify(settings)
    });
    return res.json();
  },

  // Social
  async searchUsers(query) {
    const res = await fetch(`${API_BASE_URL}/api/users/search?query=${query}`, {
      headers: getHeaders()
    });
    return res.json();
  },

  async followUser(userId, targetId) {
    const res = await fetch(`${API_BASE_URL}/api/users/${userId}/follow/${targetId}`, {
      method: 'POST',
      headers: getHeaders()
    });
    return res.json();
  },

  async unfollowUser(userId, targetId) {
    const res = await fetch(`${API_BASE_URL}/api/users/${userId}/unfollow/${targetId}`, {
      method: 'DELETE',
      headers: getHeaders()
    });
    return res.json();
  }
};

// Usage Examples
const userId = getUserId();

// Get and display profile
const profile = await api.getProfile(userId);
console.log(profile);

// Update profile
await api.updateProfile(userId, {
  fullName: "New Name",
  bio: "New bio"
});

// Get settings
const settings = await api.getSettings(userId);
console.log(settings);

// Update settings
await api.updateSettings(userId, {
  isPrivate: true,
  theme: 'dark'
});

// Search users
const users = await api.searchUsers('john');
console.log(users);

// Follow someone
await api.followUser(userId, 2);
```

---

## 🚨 Error Handling

```javascript
async function safeApiCall(apiFunction) {
  try {
    const result = await apiFunction();
    return result;
  } catch (error) {
    if (error.status === 401) {
      // Token expired
      localStorage.clear();
      window.location.href = '/login';
    } else {
      console.error('API Error:', error);
      alert('Operation failed. Please try again.');
    }
  }
}

// Usage
await safeApiCall(() => api.getProfile(userId));
```

---

## 📦 Response Examples

### Profile Response
```json
{
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "fullName": "John Doe",
  "bio": "Software developer",
  "profilePicture": "https://cdn.example.com/profile.jpg",
  "followersCount": 1250,
  "followingCount": 340,
  "reelsCount": 45,
  "isVerified": false,
  "isPrivate": false
}
```

### Settings Response
```json
{
  "userId": 1,
  "isPrivate": false,
  "allowComments": true,
  "allowDuets": true,
  "emailNotifications": true,
  "pushNotifications": true,
  "theme": "dark",
  "language": "en"
}
```

### Search Results
```json
[
  {
    "id": 2,
    "username": "jane_smith",
    "fullName": "Jane Smith",
    "profilePicture": "https://cdn.example.com/jane.jpg",
    "followersCount": 850,
    "isVerified": true
  }
]
```

---

## 🎯 Common Tasks

### Load Profile Page
```javascript
const userId = getUserId();
const profile = await api.getProfile(userId);
document.getElementById('username').textContent = profile.username;
document.getElementById('fullName').textContent = profile.fullName;
document.getElementById('bio').textContent = profile.bio;
document.getElementById('followers').textContent = profile.followersCount;
```

### Load Settings Page
```javascript
const settings = await api.getSettings(userId);
document.getElementById('privateToggle').checked = settings.isPrivate;
document.getElementById('commentsToggle').checked = settings.allowComments;
document.getElementById('themeSelect').value = settings.theme;
```

### Search and Display Users
```javascript
const query = document.getElementById('searchInput').value;
const users = await api.searchUsers(query);

const html = users.map(u => `
  <div class="user-card">
    <img src="${u.profilePicture || '/default.png'}" alt="${u.username}">
    <span>${u.fullName}</span>
    <button onclick="followUser(${u.id})">Follow</button>
  </div>
`).join('');

document.getElementById('searchResults').innerHTML = html;
```

---

## ✅ Checklist

Before using User Service APIs:
- [ ] Backend services running (`docker-compose up`)
- [ ] User logged in (JWT token in localStorage)
- [ ] Token included in Authorization header
- [ ] Handling 401 errors (redirect to login)
- [ ] Base URL configured correctly

---

## 📚 Full Documentation

**Complete Guide:** `USER_SERVICE_FRONTEND_INTEGRATION.md`  
**JWT Security:** `JWT_SECURITY_COMPLETE_SUMMARY.md`  
**All APIs:** `API_REFERENCE.md`

---

**Quick Test:**
```bash
# Terminal
curl -H "Authorization: Bearer YOUR_TOKEN" \
  http://localhost:8080/api/users/1
```

**Expected:** User profile data (200 OK) ✅

