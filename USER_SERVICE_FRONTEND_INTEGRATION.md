# User Service Frontend Integration Guide
## Settings & Profile Management

**Date:** November 26, 2025  
**Service:** User Service (Port 8081)  
**API Gateway:** http://localhost:8080  
**Status:** ✅ Ready for Frontend Integration

---

## 📋 Table of Contents

1. [Quick Start](#quick-start)
2. [Authentication](#authentication)
3. [Profile Management](#profile-management)
4. [Settings Management](#settings-management)
5. [Social Features](#social-features)
6. [Complete Code Examples](#complete-code-examples)
7. [Error Handling](#error-handling)
8. [Testing](#testing)

---

## 🚀 Quick Start

### Base Configuration

```javascript
// API Configuration
const API_BASE_URL = 'http://localhost:8080';
const USER_SERVICE_PATH = '/api/users';

// Helper to get auth token
function getAuthToken() {
  return localStorage.getItem('jwt_token');
}

// Helper to create authenticated headers
function getAuthHeaders() {
  return {
    'Content-Type': 'application/json',
    'Authorization': `Bearer ${getAuthToken()}`
  };
}
```

---

## 🔐 Authentication

### Login First (Required)

Before accessing user profile or settings, you need to login and get a JWT token:

```javascript
async function login(username, password) {
  const response = await fetch(`${API_BASE_URL}/api/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username, password })
  });

  if (!response.ok) {
    throw new Error('Login failed');
  }

  const data = await response.json();
  
  // Store authentication data
  localStorage.setItem('jwt_token', data.token);
  localStorage.setItem('user_id', data.userId);
  localStorage.setItem('username', data.username);
  
  return data;
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqb2huX2RvZSIsInVpZCI6MSw...",
  "userId": 1,
  "username": "john_doe"
}
```

---

## 👤 Profile Management

### 1. Get User Profile

**Endpoint:** `GET /api/users/{userId}`

```javascript
async function getUserProfile(userId) {
  const response = await fetch(`${API_BASE_URL}/api/users/${userId}`, {
    method: 'GET',
    headers: getAuthHeaders()
  });

  if (!response.ok) {
    if (response.status === 401) {
      // Token expired - redirect to login
      window.location.href = '/login';
      return;
    }
    throw new Error('Failed to fetch profile');
  }

  return await response.json();
}
```

**Response:**
```json
{
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "fullName": "John Doe",
  "bio": "Software developer and content creator",
  "profilePicture": "https://cdn.example.com/profile/john_doe.jpg",
  "followersCount": 1250,
  "followingCount": 340,
  "reelsCount": 45,
  "createdAt": "2024-01-15T10:30:00Z",
  "isVerified": false,
  "isPrivate": false
}
```

**Usage Example:**
```javascript
// Get current user's profile
const userId = localStorage.getItem('user_id');
const profile = await getUserProfile(userId);

console.log(`Welcome ${profile.fullName}!`);
console.log(`You have ${profile.followersCount} followers`);
```

---

### 2. Update User Profile

**Endpoint:** `PUT /api/users/{userId}`

```javascript
async function updateUserProfile(userId, updates) {
  const response = await fetch(`${API_BASE_URL}/api/users/${userId}`, {
    method: 'PUT',
    headers: getAuthHeaders(),
    body: JSON.stringify(updates)
  });

  if (!response.ok) {
    throw new Error('Failed to update profile');
  }

  return await response.json();
}
```

**Request Body (All fields optional):**
```json
{
  "fullName": "John Michael Doe",
  "bio": "Updated bio text",
  "profilePicture": "https://cdn.example.com/new-profile.jpg",
  "email": "newemail@example.com"
}
```

**Usage Example:**
```javascript
// Update bio and full name
const userId = localStorage.getItem('user_id');
const updated = await updateUserProfile(userId, {
  fullName: "John Michael Doe",
  bio: "Professional content creator | Tech enthusiast"
});

console.log('Profile updated!', updated);
```

---

### 3. Upload Profile Picture

**Endpoint:** `POST /api/users/{userId}/profile-picture`

```javascript
async function uploadProfilePicture(userId, imageFile) {
  const formData = new FormData();
  formData.append('file', imageFile);

  const token = getAuthToken();
  const response = await fetch(`${API_BASE_URL}/api/users/${userId}/profile-picture`, {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${token}`
      // Don't set Content-Type - browser sets it with boundary for FormData
    },
    body: formData
  });

  if (!response.ok) {
    throw new Error('Failed to upload profile picture');
  }

  return await response.json();
}
```

**Usage Example:**
```javascript
// Handle file input change
function handleProfilePictureChange(event) {
  const file = event.target.files[0];
  if (file) {
    const userId = localStorage.getItem('user_id');
    uploadProfilePicture(userId, file)
      .then(data => {
        console.log('Profile picture updated!', data.profilePictureUrl);
        // Update UI with new image
      })
      .catch(error => {
        console.error('Upload failed:', error);
      });
  }
}
```

**HTML:**
```html
<input type="file" accept="image/*" onchange="handleProfilePictureChange(event)">
```

---

### 4. Delete Account

**Endpoint:** `DELETE /api/users/{userId}`

```javascript
async function deleteAccount(userId) {
  const confirmed = confirm('Are you sure you want to delete your account? This cannot be undone.');
  
  if (!confirmed) return;

  const response = await fetch(`${API_BASE_URL}/api/users/${userId}`, {
    method: 'DELETE',
    headers: getAuthHeaders()
  });

  if (!response.ok) {
    throw new Error('Failed to delete account');
  }

  // Clear local storage and redirect
  localStorage.clear();
  window.location.href = '/';
}
```

**Usage Example:**
```javascript
// Delete account button
document.getElementById('deleteAccountBtn').addEventListener('click', async () => {
  const userId = localStorage.getItem('user_id');
  await deleteAccount(userId);
});
```

---

## ⚙️ Settings Management

### 1. Get User Settings

**Endpoint:** `GET /api/users/{userId}/settings`

```javascript
async function getUserSettings(userId) {
  const response = await fetch(`${API_BASE_URL}/api/users/${userId}/settings`, {
    method: 'GET',
    headers: getAuthHeaders()
  });

  if (!response.ok) {
    throw new Error('Failed to fetch settings');
  }

  return await response.json();
}
```

**Response:**
```json
{
  "userId": 1,
  "isPrivate": false,
  "allowComments": true,
  "allowDuets": true,
  "allowStitch": true,
  "showOnlineStatus": true,
  "emailNotifications": true,
  "pushNotifications": true,
  "emailOnNewFollower": true,
  "emailOnComment": false,
  "emailOnLike": false,
  "language": "en",
  "theme": "dark"
}
```

**Usage Example:**
```javascript
// Load settings page
async function loadSettingsPage() {
  const userId = localStorage.getItem('user_id');
  const settings = await getUserSettings(userId);
  
  // Update UI with settings
  document.getElementById('privateAccount').checked = settings.isPrivate;
  document.getElementById('allowComments').checked = settings.allowComments;
  document.getElementById('emailNotifications').checked = settings.emailNotifications;
  // ... etc
}
```

---

### 2. Update User Settings

**Endpoint:** `PUT /api/users/{userId}/settings`

```javascript
async function updateUserSettings(userId, settings) {
  const response = await fetch(`${API_BASE_URL}/api/users/${userId}/settings`, {
    method: 'PUT',
    headers: getAuthHeaders(),
    body: JSON.stringify(settings)
  });

  if (!response.ok) {
    throw new Error('Failed to update settings');
  }

  return await response.json();
}
```

**Request Body (All fields optional):**
```json
{
  "isPrivate": true,
  "allowComments": false,
  "allowDuets": true,
  "allowStitch": true,
  "showOnlineStatus": false,
  "emailNotifications": true,
  "pushNotifications": true,
  "emailOnNewFollower": true,
  "emailOnComment": false,
  "emailOnLike": false,
  "language": "en",
  "theme": "dark"
}
```

**Usage Example:**
```javascript
// Save settings from form
async function saveSettings(event) {
  event.preventDefault();
  
  const userId = localStorage.getItem('user_id');
  const settings = {
    isPrivate: document.getElementById('privateAccount').checked,
    allowComments: document.getElementById('allowComments').checked,
    emailNotifications: document.getElementById('emailNotifications').checked,
    theme: document.getElementById('themeSelect').value
  };
  
  try {
    const updated = await updateUserSettings(userId, settings);
    alert('Settings saved successfully!');
  } catch (error) {
    alert('Failed to save settings: ' + error.message);
  }
}
```

---

### 3. Update Privacy Settings

**Endpoint:** `PUT /api/users/{userId}/settings/privacy`

```javascript
async function updatePrivacySettings(userId, privacySettings) {
  const response = await fetch(`${API_BASE_URL}/api/users/${userId}/settings/privacy`, {
    method: 'PUT',
    headers: getAuthHeaders(),
    body: JSON.stringify(privacySettings)
  });

  if (!response.ok) {
    throw new Error('Failed to update privacy settings');
  }

  return await response.json();
}
```

**Request Body:**
```json
{
  "isPrivate": true,
  "allowComments": false,
  "allowDuets": true,
  "allowStitch": false
}
```

**Usage Example:**
```javascript
// Toggle private account
async function togglePrivateAccount(isPrivate) {
  const userId = localStorage.getItem('user_id');
  await updatePrivacySettings(userId, { isPrivate });
  alert(isPrivate ? 'Account is now private' : 'Account is now public');
}
```

---

### 4. Update Notification Settings

**Endpoint:** `PUT /api/users/{userId}/settings/notifications`

```javascript
async function updateNotificationSettings(userId, notificationSettings) {
  const response = await fetch(`${API_BASE_URL}/api/users/${userId}/settings/notifications`, {
    method: 'PUT',
    headers: getAuthHeaders(),
    body: JSON.stringify(notificationSettings)
  });

  if (!response.ok) {
    throw new Error('Failed to update notification settings');
  }

  return await response.json();
}
```

**Request Body:**
```json
{
  "emailNotifications": true,
  "pushNotifications": true,
  "emailOnNewFollower": true,
  "emailOnComment": false,
  "emailOnLike": false,
  "emailOnMention": true
}
```

**Usage Example:**
```javascript
// Disable all email notifications
async function disableEmailNotifications() {
  const userId = localStorage.getItem('user_id');
  await updateNotificationSettings(userId, {
    emailNotifications: false,
    emailOnNewFollower: false,
    emailOnComment: false,
    emailOnLike: false,
    emailOnMention: false
  });
  alert('Email notifications disabled');
}
```

---

## 👥 Social Features

### 1. Search Users

**Endpoint:** `GET /api/users/search?query={searchTerm}`

```javascript
async function searchUsers(searchTerm) {
  const response = await fetch(
    `${API_BASE_URL}/api/users/search?query=${encodeURIComponent(searchTerm)}`,
    {
      method: 'GET',
      headers: getAuthHeaders()
    }
  );

  if (!response.ok) {
    throw new Error('Search failed');
  }

  return await response.json();
}
```

**Response:**
```json
[
  {
    "id": 2,
    "username": "jane_smith",
    "fullName": "Jane Smith",
    "profilePicture": "https://cdn.example.com/profile/jane.jpg",
    "followersCount": 850,
    "isVerified": true
  },
  {
    "id": 3,
    "username": "john_doe_2",
    "fullName": "John Doe",
    "profilePicture": null,
    "followersCount": 120,
    "isVerified": false
  }
]
```

**Usage Example:**
```javascript
// Search as user types
let searchTimeout;
function handleSearchInput(event) {
  clearTimeout(searchTimeout);
  const query = event.target.value;
  
  if (query.length < 2) return;
  
  searchTimeout = setTimeout(async () => {
    const results = await searchUsers(query);
    displaySearchResults(results);
  }, 300); // Debounce 300ms
}
```

---

### 2. Follow User

**Endpoint:** `POST /api/users/{userId}/follow/{targetUserId}`

```javascript
async function followUser(userId, targetUserId) {
  const response = await fetch(
    `${API_BASE_URL}/api/users/${userId}/follow/${targetUserId}`,
    {
      method: 'POST',
      headers: getAuthHeaders()
    }
  );

  if (!response.ok) {
    throw new Error('Failed to follow user');
  }

  return await response.json();
}
```

**Response:**
```json
{
  "success": true,
  "message": "Successfully followed user",
  "isFollowing": true
}
```

**Usage Example:**
```javascript
// Follow button click
async function handleFollowClick(targetUserId) {
  const userId = localStorage.getItem('user_id');
  
  try {
    await followUser(userId, targetUserId);
    // Update button text
    document.getElementById(`follow-btn-${targetUserId}`).textContent = 'Following';
  } catch (error) {
    alert('Failed to follow user');
  }
}
```

---

### 3. Unfollow User

**Endpoint:** `DELETE /api/users/{userId}/unfollow/{targetUserId}`

```javascript
async function unfollowUser(userId, targetUserId) {
  const response = await fetch(
    `${API_BASE_URL}/api/users/${userId}/unfollow/${targetUserId}`,
    {
      method: 'DELETE',
      headers: getAuthHeaders()
    }
  );

  if (!response.ok) {
    throw new Error('Failed to unfollow user');
  }

  return await response.json();
}
```

**Usage Example:**
```javascript
// Unfollow button click
async function handleUnfollowClick(targetUserId) {
  const userId = localStorage.getItem('user_id');
  
  try {
    await unfollowUser(userId, targetUserId);
    // Update button text
    document.getElementById(`follow-btn-${targetUserId}`).textContent = 'Follow';
  } catch (error) {
    alert('Failed to unfollow user');
  }
}
```

---

### 4. Get Followers

**Endpoint:** `GET /api/users/{userId}/followers`

```javascript
async function getFollowers(userId) {
  const response = await fetch(`${API_BASE_URL}/api/users/${userId}/followers`, {
    method: 'GET',
    headers: getAuthHeaders()
  });

  if (!response.ok) {
    throw new Error('Failed to fetch followers');
  }

  return await response.json();
}
```

**Response:**
```json
[
  {
    "id": 2,
    "username": "jane_smith",
    "fullName": "Jane Smith",
    "profilePicture": "https://cdn.example.com/profile/jane.jpg",
    "isFollowing": false
  },
  {
    "id": 3,
    "username": "bob_wilson",
    "fullName": "Bob Wilson",
    "profilePicture": null,
    "isFollowing": true
  }
]
```

**Usage Example:**
```javascript
// Display followers list
async function showFollowers() {
  const userId = localStorage.getItem('user_id');
  const followers = await getFollowers(userId);
  
  const listHtml = followers.map(user => `
    <div class="user-item">
      <img src="${user.profilePicture || '/default-avatar.png'}" alt="${user.username}">
      <span>${user.fullName} (@${user.username})</span>
      ${user.isFollowing ? 
        '<button onclick="handleUnfollowClick(' + user.id + ')">Following</button>' :
        '<button onclick="handleFollowClick(' + user.id + ')">Follow Back</button>'
      }
    </div>
  `).join('');
  
  document.getElementById('followersList').innerHTML = listHtml;
}
```

---

### 5. Get Following

**Endpoint:** `GET /api/users/{userId}/following`

```javascript
async function getFollowing(userId) {
  const response = await fetch(`${API_BASE_URL}/api/users/${userId}/following`, {
    method: 'GET',
    headers: getAuthHeaders()
  });

  if (!response.ok) {
    throw new Error('Failed to fetch following');
  }

  return await response.json();
}
```

**Usage Example:**
```javascript
// Display following list
async function showFollowing() {
  const userId = localStorage.getItem('user_id');
  const following = await getFollowing(userId);
  
  document.getElementById('followingCount').textContent = following.length;
  // Display list...
}
```

---

### 6. Check if Following

**Endpoint:** `GET /api/users/{userId}/following/{targetUserId}`

```javascript
async function isFollowing(userId, targetUserId) {
  const response = await fetch(
    `${API_BASE_URL}/api/users/${userId}/following/${targetUserId}`,
    {
      method: 'GET',
      headers: getAuthHeaders()
    }
  );

  if (!response.ok) {
    return false;
  }

  const data = await response.json();
  return data.isFollowing;
}
```

**Response:**
```json
{
  "isFollowing": true
}
```

**Usage Example:**
```javascript
// Update follow button based on relationship
async function updateFollowButton(targetUserId) {
  const userId = localStorage.getItem('user_id');
  const following = await isFollowing(userId, targetUserId);
  
  const button = document.getElementById('followBtn');
  button.textContent = following ? 'Following' : 'Follow';
  button.onclick = following ? 
    () => handleUnfollowClick(targetUserId) : 
    () => handleFollowClick(targetUserId);
}
```

---

## 💻 Complete Code Examples

### React Component - Profile Page

```javascript
import React, { useState, useEffect } from 'react';

function ProfilePage() {
  const [profile, setProfile] = useState(null);
  const [settings, setSettings] = useState(null);
  const [loading, setLoading] = useState(true);
  const [editing, setEditing] = useState(false);
  
  const userId = localStorage.getItem('user_id');
  const API_BASE_URL = 'http://localhost:8080';

  useEffect(() => {
    loadProfile();
    loadSettings();
  }, []);

  const getAuthHeaders = () => ({
    'Content-Type': 'application/json',
    'Authorization': `Bearer ${localStorage.getItem('jwt_token')}`
  });

  const loadProfile = async () => {
    try {
      const response = await fetch(`${API_BASE_URL}/api/users/${userId}`, {
        headers: getAuthHeaders()
      });
      
      if (response.status === 401) {
        window.location.href = '/login';
        return;
      }
      
      const data = await response.json();
      setProfile(data);
    } catch (error) {
      console.error('Failed to load profile:', error);
    }
  };

  const loadSettings = async () => {
    try {
      const response = await fetch(`${API_BASE_URL}/api/users/${userId}/settings`, {
        headers: getAuthHeaders()
      });
      const data = await response.json();
      setSettings(data);
      setLoading(false);
    } catch (error) {
      console.error('Failed to load settings:', error);
      setLoading(false);
    }
  };

  const updateProfile = async (updates) => {
    try {
      const response = await fetch(`${API_BASE_URL}/api/users/${userId}`, {
        method: 'PUT',
        headers: getAuthHeaders(),
        body: JSON.stringify(updates)
      });
      
      if (response.ok) {
        const updated = await response.json();
        setProfile(updated);
        setEditing(false);
        alert('Profile updated successfully!');
      }
    } catch (error) {
      alert('Failed to update profile');
    }
  };

  const handleProfilePictureUpload = async (event) => {
    const file = event.target.files[0];
    if (!file) return;

    const formData = new FormData();
    formData.append('file', file);

    try {
      const response = await fetch(`${API_BASE_URL}/api/users/${userId}/profile-picture`, {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${localStorage.getItem('jwt_token')}`
        },
        body: formData
      });

      if (response.ok) {
        const data = await response.json();
        setProfile({ ...profile, profilePicture: data.profilePictureUrl });
        alert('Profile picture updated!');
      }
    } catch (error) {
      alert('Failed to upload profile picture');
    }
  };

  const togglePrivacy = async () => {
    try {
      const response = await fetch(`${API_BASE_URL}/api/users/${userId}/settings/privacy`, {
        method: 'PUT',
        headers: getAuthHeaders(),
        body: JSON.stringify({ isPrivate: !settings.isPrivate })
      });

      if (response.ok) {
        const updated = await response.json();
        setSettings(updated);
      }
    } catch (error) {
      alert('Failed to update privacy setting');
    }
  };

  if (loading) return <div>Loading...</div>;

  return (
    <div className="profile-page">
      {/* Profile Section */}
      <div className="profile-header">
        <div className="profile-picture-container">
          <img 
            src={profile?.profilePicture || '/default-avatar.png'} 
            alt="Profile" 
            className="profile-picture"
          />
          <input 
            type="file" 
            accept="image/*" 
            onChange={handleProfilePictureUpload}
            style={{ display: 'none' }}
            id="profilePictureInput"
          />
          <button onClick={() => document.getElementById('profilePictureInput').click()}>
            Change Photo
          </button>
        </div>

        <div className="profile-info">
          {editing ? (
            <div className="edit-form">
              <input 
                type="text" 
                defaultValue={profile?.fullName}
                id="fullName"
                placeholder="Full Name"
              />
              <textarea 
                defaultValue={profile?.bio}
                id="bio"
                placeholder="Bio"
              />
              <button onClick={() => {
                updateProfile({
                  fullName: document.getElementById('fullName').value,
                  bio: document.getElementById('bio').value
                });
              }}>
                Save
              </button>
              <button onClick={() => setEditing(false)}>Cancel</button>
            </div>
          ) : (
            <div>
              <h1>{profile?.fullName}</h1>
              <p>@{profile?.username}</p>
              <p>{profile?.bio}</p>
              <div className="stats">
                <span>{profile?.followersCount} Followers</span>
                <span>{profile?.followingCount} Following</span>
                <span>{profile?.reelsCount} Reels</span>
              </div>
              <button onClick={() => setEditing(true)}>Edit Profile</button>
            </div>
          )}
        </div>
      </div>

      {/* Settings Section */}
      <div className="settings-section">
        <h2>Privacy Settings</h2>
        <label>
          <input 
            type="checkbox" 
            checked={settings?.isPrivate}
            onChange={togglePrivacy}
          />
          Private Account
        </label>
        
        <label>
          <input 
            type="checkbox" 
            checked={settings?.allowComments}
            onChange={() => {/* Update comments setting */}}
          />
          Allow Comments
        </label>

        <h2>Notifications</h2>
        <label>
          <input 
            type="checkbox" 
            checked={settings?.emailNotifications}
            onChange={() => {/* Update email notifications */}}
          />
          Email Notifications
        </label>
      </div>
    </div>
  );
}

export default ProfilePage;
```

---

### Vanilla JavaScript - Settings Page

```javascript
// settings.js
const API_BASE_URL = 'http://localhost:8080';
const userId = localStorage.getItem('user_id');

function getAuthHeaders() {
  return {
    'Content-Type': 'application/json',
    'Authorization': `Bearer ${localStorage.getItem('jwt_token')}`
  };
}

// Load settings on page load
document.addEventListener('DOMContentLoaded', async () => {
  await loadSettings();
  setupEventListeners();
});

async function loadSettings() {
  try {
    const response = await fetch(`${API_BASE_URL}/api/users/${userId}/settings`, {
      headers: getAuthHeaders()
    });

    if (response.status === 401) {
      window.location.href = '/login.html';
      return;
    }

    const settings = await response.json();
    
    // Update form fields
    document.getElementById('privateAccount').checked = settings.isPrivate;
    document.getElementById('allowComments').checked = settings.allowComments;
    document.getElementById('allowDuets').checked = settings.allowDuets;
    document.getElementById('emailNotifications').checked = settings.emailNotifications;
    document.getElementById('pushNotifications').checked = settings.pushNotifications;
    document.getElementById('themeSelect').value = settings.theme || 'light';
    
  } catch (error) {
    console.error('Failed to load settings:', error);
    alert('Failed to load settings');
  }
}

function setupEventListeners() {
  // Save settings button
  document.getElementById('saveSettingsBtn').addEventListener('click', saveSettings);
  
  // Privacy toggles - save immediately
  document.getElementById('privateAccount').addEventListener('change', updatePrivacy);
  document.getElementById('allowComments').addEventListener('change', updatePrivacy);
}

async function saveSettings() {
  const settings = {
    isPrivate: document.getElementById('privateAccount').checked,
    allowComments: document.getElementById('allowComments').checked,
    allowDuets: document.getElementById('allowDuets').checked,
    emailNotifications: document.getElementById('emailNotifications').checked,
    pushNotifications: document.getElementById('pushNotifications').checked,
    theme: document.getElementById('themeSelect').value
  };

  try {
    const response = await fetch(`${API_BASE_URL}/api/users/${userId}/settings`, {
      method: 'PUT',
      headers: getAuthHeaders(),
      body: JSON.stringify(settings)
    });

    if (response.ok) {
      alert('Settings saved successfully!');
    } else {
      alert('Failed to save settings');
    }
  } catch (error) {
    console.error('Error saving settings:', error);
    alert('Failed to save settings');
  }
}

async function updatePrivacy() {
  const privacySettings = {
    isPrivate: document.getElementById('privateAccount').checked,
    allowComments: document.getElementById('allowComments').checked
  };

  try {
    await fetch(`${API_BASE_URL}/api/users/${userId}/settings/privacy`, {
      method: 'PUT',
      headers: getAuthHeaders(),
      body: JSON.stringify(privacySettings)
    });
  } catch (error) {
    console.error('Error updating privacy:', error);
  }
}
```

**HTML:**
```html
<!DOCTYPE html>
<html>
<head>
  <title>Settings</title>
  <link rel="stylesheet" href="styles.css">
</head>
<body>
  <div class="settings-container">
    <h1>Settings</h1>
    
    <section class="settings-section">
      <h2>Privacy</h2>
      <label>
        <input type="checkbox" id="privateAccount">
        Private Account
      </label>
      <label>
        <input type="checkbox" id="allowComments">
        Allow Comments
      </label>
      <label>
        <input type="checkbox" id="allowDuets">
        Allow Duets
      </label>
    </section>

    <section class="settings-section">
      <h2>Notifications</h2>
      <label>
        <input type="checkbox" id="emailNotifications">
        Email Notifications
      </label>
      <label>
        <input type="checkbox" id="pushNotifications">
        Push Notifications
      </label>
    </section>

    <section class="settings-section">
      <h2>Appearance</h2>
      <label>
        Theme:
        <select id="themeSelect">
          <option value="light">Light</option>
          <option value="dark">Dark</option>
          <option value="auto">Auto</option>
        </select>
      </label>
    </section>

    <button id="saveSettingsBtn" class="btn-primary">Save Settings</button>
  </div>

  <script src="settings.js"></script>
</body>
</html>
```

---

## ⚠️ Error Handling

### Complete Error Handler

```javascript
async function apiRequest(url, options = {}) {
  try {
    const response = await fetch(url, options);

    // Handle different status codes
    switch (response.status) {
      case 200:
      case 201:
        return await response.json();
        
      case 401:
        // Unauthorized - token expired or invalid
        localStorage.clear();
        window.location.href = '/login.html';
        throw new Error('Session expired. Please login again.');
        
      case 403:
        // Forbidden - no permission
        throw new Error('You do not have permission to perform this action.');
        
      case 404:
        // Not found
        throw new Error('Resource not found.');
        
      case 400:
        // Bad request
        const errorData = await response.json();
        throw new Error(errorData.message || 'Invalid request.');
        
      case 500:
        // Server error
        throw new Error('Server error. Please try again later.');
        
      default:
        throw new Error(`Request failed with status ${response.status}`);
    }
  } catch (error) {
    console.error('API Request failed:', error);
    throw error;
  }
}

// Usage
try {
  const profile = await apiRequest(`${API_BASE_URL}/api/users/${userId}`, {
    headers: getAuthHeaders()
  });
  console.log(profile);
} catch (error) {
  alert(error.message);
}
```

---

## 🧪 Testing

### Test User Service Connection

```javascript
// test-user-service.js
async function testUserServiceConnection() {
  console.log('🧪 Testing User Service Connection...\n');
  
  const userId = localStorage.getItem('user_id');
  const token = localStorage.getItem('jwt_token');
  
  if (!token) {
    console.error('❌ No JWT token found. Please login first.');
    return;
  }

  const tests = [
    {
      name: 'Get User Profile',
      url: `${API_BASE_URL}/api/users/${userId}`,
      method: 'GET'
    },
    {
      name: 'Get User Settings',
      url: `${API_BASE_URL}/api/users/${userId}/settings`,
      method: 'GET'
    },
    {
      name: 'Search Users',
      url: `${API_BASE_URL}/api/users/search?query=john`,
      method: 'GET'
    },
    {
      name: 'Get Followers',
      url: `${API_BASE_URL}/api/users/${userId}/followers`,
      method: 'GET'
    },
    {
      name: 'Get Following',
      url: `${API_BASE_URL}/api/users/${userId}/following`,
      method: 'GET'
    }
  ];

  for (const test of tests) {
    try {
      const response = await fetch(test.url, {
        method: test.method,
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json'
        }
      });

      if (response.ok) {
        const data = await response.json();
        console.log(`✅ ${test.name}: SUCCESS`);
        console.log(`   Response:`, data);
      } else {
        console.log(`❌ ${test.name}: FAILED (${response.status})`);
      }
    } catch (error) {
      console.log(`❌ ${test.name}: ERROR - ${error.message}`);
    }
    console.log('');
  }
}

// Run tests
testUserServiceConnection();
```

**How to run:**
```html
<script src="test-user-service.js"></script>
```

---

## 📊 API Endpoints Summary

### Profile Management
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/users/{userId}` | Get user profile | ✅ Yes |
| PUT | `/api/users/{userId}` | Update profile | ✅ Yes |
| DELETE | `/api/users/{userId}` | Delete account | ✅ Yes |
| POST | `/api/users/{userId}/profile-picture` | Upload profile picture | ✅ Yes |

### Settings Management
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/users/{userId}/settings` | Get all settings | ✅ Yes |
| PUT | `/api/users/{userId}/settings` | Update all settings | ✅ Yes |
| PUT | `/api/users/{userId}/settings/privacy` | Update privacy settings | ✅ Yes |
| PUT | `/api/users/{userId}/settings/notifications` | Update notification settings | ✅ Yes |

### Social Features
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/users/search?query={q}` | Search users | ✅ Yes |
| POST | `/api/users/{userId}/follow/{targetId}` | Follow user | ✅ Yes |
| DELETE | `/api/users/{userId}/unfollow/{targetId}` | Unfollow user | ✅ Yes |
| GET | `/api/users/{userId}/followers` | Get followers | ✅ Yes |
| GET | `/api/users/{userId}/following` | Get following | ✅ Yes |
| GET | `/api/users/{userId}/following/{targetId}` | Check if following | ✅ Yes |

---

## 🎯 Quick Reference

### Essential Code Snippets

```javascript
// 1. Get Profile
const profile = await fetch(`${API_BASE_URL}/api/users/${userId}`, {
  headers: { 'Authorization': `Bearer ${token}` }
}).then(r => r.json());

// 2. Update Profile
await fetch(`${API_BASE_URL}/api/users/${userId}`, {
  method: 'PUT',
  headers: { 
    'Content-Type': 'application/json',
    'Authorization': `Bearer ${token}` 
  },
  body: JSON.stringify({ fullName: "New Name", bio: "New bio" })
});

// 3. Get Settings
const settings = await fetch(`${API_BASE_URL}/api/users/${userId}/settings`, {
  headers: { 'Authorization': `Bearer ${token}` }
}).then(r => r.json());

// 4. Update Settings
await fetch(`${API_BASE_URL}/api/users/${userId}/settings`, {
  method: 'PUT',
  headers: {
    'Content-Type': 'application/json',
    'Authorization': `Bearer ${token}`
  },
  body: JSON.stringify({ isPrivate: true, theme: 'dark' })
});

// 5. Follow User
await fetch(`${API_BASE_URL}/api/users/${userId}/follow/${targetId}`, {
  method: 'POST',
  headers: { 'Authorization': `Bearer ${token}` }
});
```

---

## 🎉 You're Ready!

Your backend User Service is fully configured and ready for frontend integration!

### ✅ What You Have:
- Complete profile management API
- Settings management API
- Social features (follow/unfollow)
- User search
- JWT authentication working
- No more 401 errors!

### 🚀 Next Steps:
1. Start your backend: `docker-compose up`
2. Implement the code examples above
3. Test with your frontend
4. Start building amazing features!

---

**Need More Help?**
- Full JWT Guide: `JWT_SECURITY_COMPLETE_SUMMARY.md`
- Frontend Integration: `FRONTEND_READY_NO_MORE_401.md`
- API Reference: `API_REFERENCE.md`

**Happy Coding! 🎊**

