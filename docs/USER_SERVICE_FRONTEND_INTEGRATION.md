# 🎯 User Service - Frontend Integration Guide

**Complete API Reference for AI Agent Implementation**  
**Date:** November 24, 2025  
**Version:** 1.0  
**Service:** User Service via API Gateway

---

## 📋 Table of Contents

1. [Quick Start](#quick-start)
2. [API Gateway Configuration](#api-gateway-configuration)
3. [Authentication Required](#authentication-required)
4. [User Management API](#user-management-api)
5. [Profile Management API](#profile-management-api)
6. [Account Management API](#account-management-api)
7. [Preferences & Categories API](#preferences--categories-api)
8. [Settings Management API](#settings-management-api)
9. [TypeScript Interfaces](#typescript-interfaces)
10. [React Hooks & Components](#react-hooks--components)
11. [Error Handling](#error-handling)
12. [Testing](#testing)

---

## 🚀 Quick Start

### Base Configuration
```typescript
const API_CONFIG = {
  baseURL: 'http://localhost:8080',
  userServicePrefix: '/api/users',
  profileServicePrefix: '/api/profiles',
  accountServicePrefix: '/api/accounts',
  timeout: 10000
};
```

### Demo Credentials
```typescript
const DEMO_CREDENTIALS = {
  username: 'demo',
  password: 'demo',
  email: 'demo@example.com'
};
```

### Quick Setup
1. **Login first** to get JWT token (see AUTH_SERVICE docs)
2. **Save token** in localStorage/sessionStorage
3. **Include token** in all User Service requests
4. **Handle 401** responses by redirecting to login

---

## 🔧 API Gateway Configuration

### Route Mapping
```yaml
User Service Routes:
  - Gateway Path: /api/users/**
  - Service: user-service (port 8081)
  - Strip Prefix: 1 (removes /api)
  - Load Balanced: Yes (via Eureka)
```

### How It Works
```
Frontend Request:  http://localhost:8080/api/users/123
                          ↓
API Gateway:       Routes to user-service
                          ↓
User Service:      Receives as /users/123
```

### Important Notes
- ✅ Gateway handles JWT validation
- ✅ Gateway extracts userId from token
- ✅ All requests must include `Authorization: Bearer {token}`
- ✅ CORS is configured on gateway
- ⚠️ Settings endpoints use `/api/users/{userId}/settings` prefix

---

## 🔐 Authentication Required

### All User Service endpoints require JWT authentication:

```typescript
// Add to all requests
headers: {
  'Authorization': `Bearer ${token}`,
  'Content-Type': 'application/json'
}
```

### Getting Current User ID
```typescript
// After login, save userId from auth response
const loginResponse = await login(username, password);
localStorage.setItem('userId', loginResponse.userId);
localStorage.setItem('token', loginResponse.token);
```

---

## 👤 User Management API

### Endpoints Available

#### 1. Create User
```http
POST /api/users
Content-Type: application/json
Authorization: Bearer {token}

{
  "name": "John Doe",
  "email": "john@example.com",
  "username": "johndoe",
  "avatarUrl": "https://example.com/avatar.jpg",
  "demoUser": false
}
```

**Response (201 Created):**
```json
{
  "id": 123,
  "name": "John Doe",
  "email": "john@example.com",
  "username": "johndoe",
  "avatarUrl": "https://example.com/avatar.jpg",
  "bio": null,
  "pronouns": null,
  "websiteLink": null,
  "displayName": null,
  "gender": null,
  "phoneNumber": null,
  "dateOfBirth": null,
  "storyHighlights": [],
  "postsCount": 0,
  "reelsCount": 0,
  "followersCount": 0,
  "followingCount": 0,
  "demoUser": false,
  "createdAt": "2025-11-24T10:30:00Z",
  "updatedAt": "2025-11-24T10:30:00Z"
}
```

#### 2. Get User by ID
```http
GET /api/users/{userId}
Authorization: Bearer {token}
```

**Response (200 OK):**
```json
{
  "id": 123,
  "name": "John Doe",
  "email": "john@example.com",
  "username": "johndoe",
  "avatarUrl": "https://example.com/avatar.jpg",
  "bio": "Software Developer",
  "pronouns": "he/him",
  "websiteLink": "https://johndoe.com",
  "displayName": "Johnny",
  "gender": "male",
  "phoneNumber": "+1234567890",
  "dateOfBirth": "1990-01-15",
  "storyHighlights": ["highlight1", "highlight2"],
  "postsCount": 42,
  "reelsCount": 10,
  "followersCount": 1500,
  "followingCount": 300,
  "demoUser": false,
  "createdAt": "2025-11-24T10:30:00Z",
  "updatedAt": "2025-11-24T12:00:00Z"
}
```

#### 3. Update User
```http
PUT /api/users/{userId}
Content-Type: application/json
Authorization: Bearer {token}

{
  "name": "John Updated",
  "avatarUrl": "https://example.com/new-avatar.jpg",
  "bio": "Senior Software Developer",
  "pronouns": "he/him",
  "websiteLink": "https://johndoe.dev",
  "displayName": "John D",
  "gender": "male",
  "phoneNumber": "+1234567890",
  "dateOfBirth": "1990-01-15",
  "storyHighlights": ["work", "travel"],
  "demoUser": false
}
```

**Response (200 OK):** Same as Get User response with updated fields.

#### 4. Get User Preferences
```http
GET /api/users/{userId}/preferences
Authorization: Bearer {token}
```

**Response (200 OK):**
```json
{
  "userId": 123,
  "language": "en",
  "notificationsEnabled": true,
  "theme": "dark",
  "otherSettingsJson": "{\"key\":\"value\"}",
  "updatedAt": "2025-11-24T10:30:00Z"
}
```

#### 5. Update User Preferences
```http
PUT /api/users/{userId}/preferences
Content-Type: application/json
Authorization: Bearer {token}

{
  "language": "fr",
  "notificationsEnabled": false,
  "theme": "light",
  "otherSettingsJson": "{\"custom\":\"settings\"}"
}
```

**Response (200 OK):** Same as Get Preferences response with updated fields.

#### 6. Get User Priority List
```http
GET /api/users/{userId}/priority
Authorization: Bearer {token}
```

**Response (200 OK):**
```json
{
  "userId": 123,
  "priorities": [
    {
      "category": "technology",
      "weight": 0.85,
      "lastUpdated": "2025-11-24T10:30:00Z"
    },
    {
      "category": "sports",
      "weight": 0.65,
      "lastUpdated": "2025-11-24T10:30:00Z"
    }
  ]
}
```

#### 7. Update User Priority List
```http
PUT /api/users/{userId}/priority
Content-Type: application/json
Authorization: Bearer {token}

{
  "priorities": [
    { "category": "technology", "weight": 0.9 },
    { "category": "sports", "weight": 0.7 },
    { "category": "music", "weight": 0.5 }
  ]
}
```

**Response (200 OK):** Same as Get Priority response with updated priorities.

#### 8. Get Category Weights (JSONB)
```http
GET /api/users/{userId}/categories
Authorization: Bearer {token}
```

**Response (200 OK):**
```json
{
  "userId": 123,
  "categoryWeights": {
    "technology": 0.85,
    "sports": 0.65,
    "music": 0.45,
    "travel": 0.75
  }
}
```

#### 9. Update Category Weights
```http
POST /api/users/{userId}/categories
Content-Type: application/json
Authorization: Bearer {token}

{
  "categoryWeights": {
    "technology": 0.9,
    "food": 0.6
  },
  "replace": false
}
```

**Parameters:**
- `replace: false` - Merge with existing weights
- `replace: true` - Replace all weights

**Response (200 OK):** Same as Get Categories response with updated weights.

---

## 👥 Profile Management API

### Endpoints Available

#### 1. Get Profile by User ID
```http
GET /api/profiles/{userId}
Authorization: Bearer {token}
```

**Response (200 OK):**
```json
{
  "id": 123,
  "name": "John Doe",
  "username": "johndoe",
  "email": "john@example.com",
  "avatarUrl": "https://example.com/avatar.jpg",
  "bio": "Software Developer",
  "pronouns": "he/him",
  "websiteLink": "https://johndoe.com",
  "displayName": "Johnny",
  "gender": "male",
  "phoneNumber": "+1234567890",
  "dateOfBirth": "1990-01-15",
  "storyHighlights": ["highlight1", "highlight2"],
  "postsCount": 42,
  "reelsCount": 10,
  "followersCount": 1500,
  "followingCount": 300,
  "createdAt": "2025-11-24T10:30:00Z",
  "updatedAt": "2025-11-24T12:00:00Z"
}
```

#### 2. Get Profile by Username
```http
GET /api/profiles/username/{username}
Authorization: Bearer {token}
```

**Response (200 OK):** Same as Get Profile by User ID.

**Use Case:** Looking up other users by their username.

#### 3. Update Profile
```http
PUT /api/profiles/{userId}
Content-Type: application/json
Authorization: Bearer {token}

{
  "name": "John Updated",
  "avatarUrl": "https://example.com/new-avatar.jpg",
  "bio": "Senior Developer",
  "pronouns": "he/him",
  "websiteLink": "https://johndoe.dev",
  "displayName": "John D",
  "gender": "male",
  "phoneNumber": "+1234567890",
  "dateOfBirth": "1990-01-15",
  "storyHighlights": ["work", "travel"]
}
```

**Response (200 OK):** Same as Get Profile response with updated fields.

---

## 🔑 Account Management API

### Endpoints Available

#### 1. Create Account
```http
POST /api/accounts
Content-Type: application/json
Authorization: Bearer {token}

{
  "name": "Jane Doe",
  "email": "jane@example.com",
  "username": "janedoe",
  "avatarUrl": "https://example.com/jane.jpg",
  "demoUser": false
}
```

**Response (201 Created):**
```json
{
  "id": 124,
  "name": "Jane Doe",
  "email": "jane@example.com",
  "username": "janedoe",
  "avatarUrl": "https://example.com/jane.jpg",
  "demoUser": false,
  "createdAt": "2025-11-24T11:00:00Z",
  "updatedAt": "2025-11-24T11:00:00Z"
}
```

#### 2. Get Account by User ID
```http
GET /api/accounts/{userId}
Authorization: Bearer {token}
```

**Response (200 OK):**
```json
{
  "id": 124,
  "name": "Jane Doe",
  "email": "jane@example.com",
  "username": "janedoe",
  "avatarUrl": "https://example.com/jane.jpg",
  "demoUser": false,
  "createdAt": "2025-11-24T11:00:00Z",
  "updatedAt": "2025-11-24T11:00:00Z"
}
```

#### 3. Get Account by Email
```http
GET /api/accounts/email/{email}
Authorization: Bearer {token}
```

**Response (200 OK):** Same as Get Account by User ID.

#### 4. Update Account
```http
PUT /api/accounts/{userId}
Content-Type: application/json
Authorization: Bearer {token}

{
  "email": "jane.updated@example.com",
  "demoUser": true
}
```

**Response (200 OK):** Same as Get Account response with updated fields.

---

## ⚙️ Preferences & Categories API

### Advanced Preferences Endpoint

#### 1. Get Preferences with Category Weights
```http
GET /api/users/{userId}/preferences
Authorization: Bearer {token}
```

**Response (200 OK):**
```json
{
  "userId": 123,
  "language": "en",
  "notificationsEnabled": true,
  "theme": "dark",
  "otherSettingsJson": "{}",
  "categoryWeights": {
    "technology": 0.85,
    "sports": 0.65
  },
  "updatedAt": "2025-11-24T10:30:00Z"
}
```

#### 2. Update Preferences with Categories
```http
PUT /api/users/{userId}/preferences
Content-Type: application/json
Authorization: Bearer {token}

{
  "language": "en",
  "notificationsEnabled": true,
  "theme": "dark",
  "otherSettingsJson": "{}",
  "categoryWeights": {
    "technology": 0.9,
    "sports": 0.7
  },
  "replace": false
}
```

**Response (200 OK):** Same as Get Preferences response.

#### 3. Get Only Category Weights
```http
GET /api/users/{userId}/preferences/categories
Authorization: Bearer {token}
```

**Response (200 OK):**
```json
{
  "technology": 0.85,
  "sports": 0.65,
  "music": 0.45
}
```

#### 4. Update Only Category Weights
```http
POST /api/users/{userId}/preferences/categories
Content-Type: application/json
Authorization: Bearer {token}

{
  "categoryWeights": {
    "technology": 0.95,
    "food": 0.5
  },
  "replace": false
}
```

**Response (200 OK):**
```json
{
  "userId": 123,
  "language": "en",
  "notificationsEnabled": true,
  "theme": "dark",
  "otherSettingsJson": "{}",
  "categoryWeights": {
    "technology": 0.95,
    "sports": 0.65,
    "music": 0.45,
    "food": 0.5
  },
  "updatedAt": "2025-11-24T12:00:00Z"
}
```

---

## 🛠️ Settings Management API

### Comprehensive Settings Endpoints

#### 1. Get All User Settings
```http
GET /api/users/{userId}/settings
Authorization: Bearer {token}
```

**Response (200 OK):**
```json
{
  "userId": 123,
  "accountSettings": {
    "passwordChangeRequired": false
  },
  "privacySettings": {
    "privateAccount": false,
    "commentSettings": {
      "allowFromEveryone": true,
      "allowFromFollowing": true,
      "allowFromFollowers": true
    },
    "messageSettings": {
      "allowMessageRequests": true
    },
    "storySettings": {
      "allowSharing": true,
      "allowReplies": true,
      "hideFrom": false,
      "hiddenUserIds": []
    },
    "allowReelsRemix": true,
    "showActivityStatus": true,
    "blockedUserIds": [],
    "restrictedUserIds": [],
    "sensitiveContentLevel": "moderate"
  },
  "securitySettings": {
    "twoFactorAuthEnabled": false,
    "twoFactorAuthMethod": null,
    "loginActivityNotifications": true,
    "emailsFromInstagram": true
  },
  "notificationSettings": {
    "pushNotifications": {
      "enabled": true,
      "notifyOnLikes": true,
      "notifyOnComments": true,
      "notifyOnFollows": true,
      "notifyOnMessages": true,
      "notifyOnStoryViews": false,
      "notifyOnMentions": true
    },
    "emailNotificationsEnabled": true,
    "smsNotificationsEnabled": false
  },
  "themeSettings": {
    "theme": "dark",
    "language": "en",
    "fontSize": "medium",
    "autoPlayVideos": true
  }
}
```

#### 2. Update Account Settings
```http
PUT /api/users/{userId}/settings/account
Content-Type: application/json
Authorization: Bearer {token}

{
  "passwordChangeRequired": true
}
```

**Response (200 OK):** Returns full settings object with updated account settings.

#### 3. Update Privacy Settings
```http
PUT /api/users/{userId}/settings/privacy
Content-Type: application/json
Authorization: Bearer {token}

{
  "privateAccount": true,
  "commentSettings": {
    "allowFromEveryone": false,
    "allowFromFollowing": true,
    "allowFromFollowers": true
  },
  "messageSettings": {
    "allowMessageRequests": false
  },
  "storySettings": {
    "allowSharing": false,
    "allowReplies": true,
    "hideFrom": false,
    "hiddenUserIds": []
  },
  "allowReelsRemix": false,
  "showActivityStatus": false,
  "sensitiveContentLevel": "high"
}
```

**Response (200 OK):** Returns full settings object with updated privacy settings.

#### 4. Update Security Settings
```http
PUT /api/users/{userId}/settings/security
Content-Type: application/json
Authorization: Bearer {token}

{
  "twoFactorAuthEnabled": true,
  "twoFactorAuthMethod": "authenticator",
  "loginActivityNotifications": true,
  "emailsFromInstagram": true
}
```

**Response (200 OK):** Returns full settings object with updated security settings.

#### 5. Update Notification Settings
```http
PUT /api/users/{userId}/settings/notifications
Content-Type: application/json
Authorization: Bearer {token}

{
  "pushNotifications": {
    "enabled": true,
    "notifyOnLikes": true,
    "notifyOnComments": true,
    "notifyOnFollows": true,
    "notifyOnMessages": true,
    "notifyOnStoryViews": false,
    "notifyOnMentions": true
  },
  "emailNotificationsEnabled": true,
  "smsNotificationsEnabled": false
}
```

**Response (200 OK):** Returns full settings object with updated notification settings.

#### 6. Update Theme Settings
```http
PUT /api/users/{userId}/settings/theme
Content-Type: application/json
Authorization: Bearer {token}

{
  "theme": "light",
  "language": "fr",
  "fontSize": "large",
  "autoPlayVideos": false
}
```

**Response (200 OK):** Returns full settings object with updated theme settings.

#### 7. Block User
```http
POST /api/users/{userId}/settings/privacy/block
Content-Type: application/json
Authorization: Bearer {token}

{
  "userIdToBlock": 456
}
```

**Response (200 OK):** Returns full settings object with updated blockedUserIds array.

#### 8. Unblock User
```http
DELETE /api/users/{userId}/settings/privacy/block/{userIdToUnblock}
Authorization: Bearer {token}
```

**Response (200 OK):** Returns full settings object with updated blockedUserIds array.

#### 9. Restrict User
```http
POST /api/users/{userId}/settings/privacy/restrict
Content-Type: application/json
Authorization: Bearer {token}

{
  "userIdToRestrict": 789
}
```

**Response (200 OK):** Returns full settings object with updated restrictedUserIds array.

#### 10. Unrestrict User
```http
DELETE /api/users/{userId}/settings/privacy/restrict/{userIdToUnrestrict}
Authorization: Bearer {token}
```

**Response (200 OK):** Returns full settings object with updated restrictedUserIds array.

---

## 📐 TypeScript Interfaces

### User Types

```typescript
// User Response
interface User {
  id: number;
  name: string;
  email: string;
  username: string;
  avatarUrl: string | null;
  bio: string | null;
  pronouns: string | null;
  websiteLink: string | null;
  displayName: string | null;
  gender: string | null;
  phoneNumber: string | null;
  dateOfBirth: string | null; // ISO date string
  storyHighlights: string[];
  postsCount: number;
  reelsCount: number;
  followersCount: number;
  followingCount: number;
  demoUser: boolean;
  createdAt: string; // ISO timestamp
  updatedAt: string; // ISO timestamp
}

// Create User Request
interface CreateUserRequest {
  name: string;
  email: string;
  username: string;
  avatarUrl?: string | null;
  demoUser?: boolean;
}

// Update User Request
interface UpdateUserRequest {
  name?: string;
  avatarUrl?: string | null;
  bio?: string;
  pronouns?: string;
  websiteLink?: string;
  displayName?: string;
  gender?: string;
  phoneNumber?: string;
  dateOfBirth?: string; // ISO date string
  storyHighlights?: string[];
  demoUser?: boolean;
}
```

### Profile Types

```typescript
// Profile Response (same as User but focused on public data)
interface Profile {
  id: number;
  name: string;
  username: string;
  email: string;
  avatarUrl: string | null;
  bio: string | null;
  pronouns: string | null;
  websiteLink: string | null;
  displayName: string | null;
  gender: string | null;
  phoneNumber: string | null;
  dateOfBirth: string | null;
  storyHighlights: string[];
  postsCount: number;
  reelsCount: number;
  followersCount: number;
  followingCount: number;
  createdAt: string;
  updatedAt: string;
}

// Update Profile Request
interface UpdateProfileRequest {
  name?: string;
  avatarUrl?: string | null;
  bio?: string;
  pronouns?: string;
  websiteLink?: string;
  displayName?: string;
  gender?: string;
  phoneNumber?: string;
  dateOfBirth?: string;
  storyHighlights?: string[];
}
```

### Account Types

```typescript
// Account Response
interface Account {
  id: number;
  name: string;
  email: string;
  username: string;
  avatarUrl: string | null;
  demoUser: boolean;
  createdAt: string;
  updatedAt: string;
}

// Create Account Request
interface CreateAccountRequest {
  name: string;
  email: string;
  username: string;
  avatarUrl?: string | null;
  demoUser?: boolean;
}

// Update Account Request
interface UpdateAccountRequest {
  email?: string;
  demoUser?: boolean;
}
```

### Preferences Types

```typescript
// Preferences Response
interface Preferences {
  userId: number;
  language: string;
  notificationsEnabled: boolean;
  theme: string;
  otherSettingsJson: string;
  categoryWeights?: Record<string, number>;
  updatedAt: string;
}

// Update Preferences Request
interface UpdatePreferencesRequest {
  language?: string;
  notificationsEnabled?: boolean;
  theme?: string;
  otherSettingsJson?: string;
  categoryWeights?: Record<string, number>;
  replace?: boolean;
}

// Category Weights Response
interface CategoryWeights {
  userId: number;
  categoryWeights: Record<string, number>;
}

// Update Category Weights Request
interface UpdateCategoryWeightsRequest {
  categoryWeights: Record<string, number>;
  replace?: boolean; // false = merge, true = replace all
}
```

### Priority Types

```typescript
// Priority Item
interface PriorityItem {
  category: string;
  weight: number;
  lastUpdated: string;
}

// Priority Response
interface PriorityResponse {
  userId: number;
  priorities: PriorityItem[];
}

// Update Priority Request
interface UpdatePriorityRequest {
  priorities: Array<{
    category: string;
    weight: number;
  }>;
}
```

### Settings Types

```typescript
// Settings Response
interface Settings {
  userId: number;
  accountSettings: AccountSettings;
  privacySettings: PrivacySettings;
  securitySettings: SecuritySettings;
  notificationSettings: NotificationSettings;
  themeSettings: ThemeSettings;
}

// Account Settings
interface AccountSettings {
  passwordChangeRequired: boolean;
}

// Privacy Settings
interface PrivacySettings {
  privateAccount: boolean;
  commentSettings: CommentSettings;
  messageSettings: MessageSettings;
  storySettings: StorySettings;
  allowReelsRemix: boolean;
  showActivityStatus: boolean;
  blockedUserIds: number[];
  restrictedUserIds: number[];
  sensitiveContentLevel: string;
}

interface CommentSettings {
  allowFromEveryone: boolean;
  allowFromFollowing: boolean;
  allowFromFollowers: boolean;
}

interface MessageSettings {
  allowMessageRequests: boolean;
}

interface StorySettings {
  allowSharing: boolean;
  allowReplies: boolean;
  hideFrom: boolean;
  hiddenUserIds: number[];
}

// Security Settings
interface SecuritySettings {
  twoFactorAuthEnabled: boolean;
  twoFactorAuthMethod: string | null;
  loginActivityNotifications: boolean;
  emailsFromInstagram: boolean;
}

// Notification Settings
interface NotificationSettings {
  pushNotifications: PushNotifications;
  emailNotificationsEnabled: boolean;
  smsNotificationsEnabled: boolean;
}

interface PushNotifications {
  enabled: boolean;
  notifyOnLikes: boolean;
  notifyOnComments: boolean;
  notifyOnFollows: boolean;
  notifyOnMessages: boolean;
  notifyOnStoryViews: boolean;
  notifyOnMentions: boolean;
}

// Theme Settings
interface ThemeSettings {
  theme: string;
  language: string;
  fontSize: string;
  autoPlayVideos: boolean;
}

// Update Requests
interface UpdateAccountSettingsRequest {
  passwordChangeRequired?: boolean;
}

interface UpdatePrivacySettingsRequest {
  privateAccount?: boolean;
  commentSettings?: Partial<CommentSettings>;
  messageSettings?: Partial<MessageSettings>;
  storySettings?: Partial<StorySettings>;
  allowReelsRemix?: boolean;
  showActivityStatus?: boolean;
  sensitiveContentLevel?: string;
}

interface UpdateSecuritySettingsRequest {
  twoFactorAuthEnabled?: boolean;
  twoFactorAuthMethod?: string | null;
  loginActivityNotifications?: boolean;
  emailsFromInstagram?: boolean;
}

interface UpdateNotificationSettingsRequest {
  pushNotifications?: Partial<PushNotifications>;
  emailNotificationsEnabled?: boolean;
  smsNotificationsEnabled?: boolean;
}

interface UpdateThemeSettingsRequest {
  theme?: string;
  language?: string;
  fontSize?: string;
  autoPlayVideos?: boolean;
}

interface BlockUserRequest {
  userIdToBlock: number;
}

interface RestrictUserRequest {
  userIdToRestrict: number;
}
```

---

## ⚛️ React Hooks & Components

### API Service Layer

```typescript
// src/services/userService.ts
import axios, { AxiosInstance } from 'axios';

const BASE_URL = 'http://localhost:8080';

class UserService {
  private api: AxiosInstance;

  constructor() {
    this.api = axios.create({
      baseURL: BASE_URL,
      timeout: 10000,
      headers: {
        'Content-Type': 'application/json',
      },
    });

    // Add token to all requests
    this.api.interceptors.request.use((config) => {
      const token = localStorage.getItem('token');
      if (token) {
        config.headers.Authorization = `Bearer ${token}`;
      }
      return config;
    });

    // Handle 401 responses
    this.api.interceptors.response.use(
      (response) => response,
      (error) => {
        if (error.response?.status === 401) {
          localStorage.removeItem('token');
          localStorage.removeItem('userId');
          window.location.href = '/login';
        }
        return Promise.reject(error);
      }
    );
  }

  // User Management
  async createUser(data: CreateUserRequest): Promise<User> {
    const response = await this.api.post<User>('/api/users', data);
    return response.data;
  }

  async getUser(userId: number): Promise<User> {
    const response = await this.api.get<User>(`/api/users/${userId}`);
    return response.data;
  }

  async updateUser(userId: number, data: UpdateUserRequest): Promise<User> {
    const response = await this.api.put<User>(`/api/users/${userId}`, data);
    return response.data;
  }

  // Profile Management
  async getProfile(userId: number): Promise<Profile> {
    const response = await this.api.get<Profile>(`/api/profiles/${userId}`);
    return response.data;
  }

  async getProfileByUsername(username: string): Promise<Profile> {
    const response = await this.api.get<Profile>(`/api/profiles/username/${username}`);
    return response.data;
  }

  async updateProfile(userId: number, data: UpdateProfileRequest): Promise<Profile> {
    const response = await this.api.put<Profile>(`/api/profiles/${userId}`, data);
    return response.data;
  }

  // Account Management
  async createAccount(data: CreateAccountRequest): Promise<Account> {
    const response = await this.api.post<Account>('/api/accounts', data);
    return response.data;
  }

  async getAccount(userId: number): Promise<Account> {
    const response = await this.api.get<Account>(`/api/accounts/${userId}`);
    return response.data;
  }

  async getAccountByEmail(email: string): Promise<Account> {
    const response = await this.api.get<Account>(`/api/accounts/email/${email}`);
    return response.data;
  }

  async updateAccount(userId: number, data: UpdateAccountRequest): Promise<Account> {
    const response = await this.api.put<Account>(`/api/accounts/${userId}`, data);
    return response.data;
  }

  // Preferences
  async getPreferences(userId: number): Promise<Preferences> {
    const response = await this.api.get<Preferences>(`/api/users/${userId}/preferences`);
    return response.data;
  }

  async updatePreferences(userId: number, data: UpdatePreferencesRequest): Promise<Preferences> {
    const response = await this.api.put<Preferences>(`/api/users/${userId}/preferences`, data);
    return response.data;
  }

  async getCategoryWeights(userId: number): Promise<Record<string, number>> {
    const response = await this.api.get<Record<string, number>>(`/api/users/${userId}/preferences/categories`);
    return response.data;
  }

  async updateCategoryWeights(userId: number, data: UpdateCategoryWeightsRequest): Promise<Preferences> {
    const response = await this.api.post<Preferences>(`/api/users/${userId}/preferences/categories`, data);
    return response.data;
  }

  // Priority
  async getPriority(userId: number): Promise<PriorityResponse> {
    const response = await this.api.get<PriorityResponse>(`/api/users/${userId}/priority`);
    return response.data;
  }

  async updatePriority(userId: number, data: UpdatePriorityRequest): Promise<PriorityResponse> {
    const response = await this.api.put<PriorityResponse>(`/api/users/${userId}/priority`, data);
    return response.data;
  }

  // Settings
  async getSettings(userId: number): Promise<Settings> {
    const response = await this.api.get<Settings>(`/api/users/${userId}/settings`);
    return response.data;
  }

  async updateAccountSettings(userId: number, data: UpdateAccountSettingsRequest): Promise<Settings> {
    const response = await this.api.put<Settings>(`/api/users/${userId}/settings/account`, data);
    return response.data;
  }

  async updatePrivacySettings(userId: number, data: UpdatePrivacySettingsRequest): Promise<Settings> {
    const response = await this.api.put<Settings>(`/api/users/${userId}/settings/privacy`, data);
    return response.data;
  }

  async updateSecuritySettings(userId: number, data: UpdateSecuritySettingsRequest): Promise<Settings> {
    const response = await this.api.put<Settings>(`/api/users/${userId}/settings/security`, data);
    return response.data;
  }

  async updateNotificationSettings(userId: number, data: UpdateNotificationSettingsRequest): Promise<Settings> {
    const response = await this.api.put<Settings>(`/api/users/${userId}/settings/notifications`, data);
    return response.data;
  }

  async updateThemeSettings(userId: number, data: UpdateThemeSettingsRequest): Promise<Settings> {
    const response = await this.api.put<Settings>(`/api/users/${userId}/settings/theme`, data);
    return response.data;
  }

  async blockUser(userId: number, userIdToBlock: number): Promise<Settings> {
    const response = await this.api.post<Settings>(`/api/users/${userId}/settings/privacy/block`, {
      userIdToBlock,
    });
    return response.data;
  }

  async unblockUser(userId: number, userIdToUnblock: number): Promise<Settings> {
    const response = await this.api.delete<Settings>(`/api/users/${userId}/settings/privacy/block/${userIdToUnblock}`);
    return response.data;
  }

  async restrictUser(userId: number, userIdToRestrict: number): Promise<Settings> {
    const response = await this.api.post<Settings>(`/api/users/${userId}/settings/privacy/restrict`, {
      userIdToRestrict,
    });
    return response.data;
  }

  async unrestrictUser(userId: number, userIdToUnrestrict: number): Promise<Settings> {
    const response = await this.api.delete<Settings>(`/api/users/${userId}/settings/privacy/restrict/${userIdToUnrestrict}`);
    return response.data;
  }
}

export const userService = new UserService();
```

### Custom React Hooks

```typescript
// src/hooks/useUser.ts
import { useState, useEffect } from 'react';
import { userService } from '../services/userService';

export function useUser(userId: number | null) {
  const [user, setUser] = useState<User | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!userId) {
      setLoading(false);
      return;
    }

    const fetchUser = async () => {
      try {
        setLoading(true);
        const data = await userService.getUser(userId);
        setUser(data);
        setError(null);
      } catch (err: any) {
        setError(err.response?.data?.message || 'Failed to fetch user');
        setUser(null);
      } finally {
        setLoading(false);
      }
    };

    fetchUser();
  }, [userId]);

  const updateUser = async (data: UpdateUserRequest) => {
    if (!userId) return;
    
    try {
      const updated = await userService.updateUser(userId, data);
      setUser(updated);
      return updated;
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to update user');
      throw err;
    }
  };

  return { user, loading, error, updateUser };
}

// src/hooks/useProfile.ts
export function useProfile(userId: number | null) {
  const [profile, setProfile] = useState<Profile | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!userId) {
      setLoading(false);
      return;
    }

    const fetchProfile = async () => {
      try {
        setLoading(true);
        const data = await userService.getProfile(userId);
        setProfile(data);
        setError(null);
      } catch (err: any) {
        setError(err.response?.data?.message || 'Failed to fetch profile');
      } finally {
        setLoading(false);
      }
    };

    fetchProfile();
  }, [userId]);

  const updateProfile = async (data: UpdateProfileRequest) => {
    if (!userId) return;
    
    try {
      const updated = await userService.updateProfile(userId, data);
      setProfile(updated);
      return updated;
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to update profile');
      throw err;
    }
  };

  return { profile, loading, error, updateProfile };
}

// src/hooks/useSettings.ts
export function useSettings(userId: number | null) {
  const [settings, setSettings] = useState<Settings | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!userId) {
      setLoading(false);
      return;
    }

    const fetchSettings = async () => {
      try {
        setLoading(true);
        const data = await userService.getSettings(userId);
        setSettings(data);
        setError(null);
      } catch (err: any) {
        setError(err.response?.data?.message || 'Failed to fetch settings');
      } finally {
        setLoading(false);
      }
    };

    fetchSettings();
  }, [userId]);

  const updatePrivacy = async (data: UpdatePrivacySettingsRequest) => {
    if (!userId) return;
    
    try {
      const updated = await userService.updatePrivacySettings(userId, data);
      setSettings(updated);
      return updated;
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to update privacy settings');
      throw err;
    }
  };

  const updateNotifications = async (data: UpdateNotificationSettingsRequest) => {
    if (!userId) return;
    
    try {
      const updated = await userService.updateNotificationSettings(userId, data);
      setSettings(updated);
      return updated;
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to update notification settings');
      throw err;
    }
  };

  const blockUser = async (userIdToBlock: number) => {
    if (!userId) return;
    
    try {
      const updated = await userService.blockUser(userId, userIdToBlock);
      setSettings(updated);
      return updated;
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to block user');
      throw err;
    }
  };

  const unblockUser = async (userIdToUnblock: number) => {
    if (!userId) return;
    
    try {
      const updated = await userService.unblockUser(userId, userIdToUnblock);
      setSettings(updated);
      return updated;
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to unblock user');
      throw err;
    }
  };

  return { settings, loading, error, updatePrivacy, updateNotifications, blockUser, unblockUser };
}
```

### Example Components

```typescript
// src/components/UserProfile.tsx
import React from 'react';
import { useProfile } from '../hooks/useProfile';

interface UserProfileProps {
  userId: number;
}

export const UserProfile: React.FC<UserProfileProps> = ({ userId }) => {
  const { profile, loading, error, updateProfile } = useProfile(userId);

  if (loading) return <div>Loading profile...</div>;
  if (error) return <div>Error: {error}</div>;
  if (!profile) return <div>Profile not found</div>;

  const handleUpdateBio = async () => {
    try {
      await updateProfile({ bio: 'Updated bio text' });
      alert('Profile updated!');
    } catch (err) {
      alert('Failed to update profile');
    }
  };

  return (
    <div className="user-profile">
      <img src={profile.avatarUrl || '/default-avatar.png'} alt={profile.name} />
      <h1>{profile.displayName || profile.name}</h1>
      <p>@{profile.username}</p>
      <p>{profile.bio}</p>
      <div className="stats">
        <span>{profile.postsCount} posts</span>
        <span>{profile.followersCount} followers</span>
        <span>{profile.followingCount} following</span>
      </div>
      <button onClick={handleUpdateBio}>Update Bio</button>
    </div>
  );
};

// src/components/SettingsPage.tsx
import React from 'react';
import { useSettings } from '../hooks/useSettings';

interface SettingsPageProps {
  userId: number;
}

export const SettingsPage: React.FC<SettingsPageProps> = ({ userId }) => {
  const { settings, loading, error, updatePrivacy, updateNotifications } = useSettings(userId);

  if (loading) return <div>Loading settings...</div>;
  if (error) return <div>Error: {error}</div>;
  if (!settings) return <div>Settings not found</div>;

  const handleTogglePrivateAccount = async () => {
    try {
      await updatePrivacy({
        privateAccount: !settings.privacySettings.privateAccount,
      });
      alert('Privacy setting updated!');
    } catch (err) {
      alert('Failed to update privacy setting');
    }
  };

  const handleToggleNotifications = async () => {
    try {
      await updateNotifications({
        pushNotifications: {
          ...settings.notificationSettings.pushNotifications,
          enabled: !settings.notificationSettings.pushNotifications.enabled,
        },
      });
      alert('Notification setting updated!');
    } catch (err) {
      alert('Failed to update notification setting');
    }
  };

  return (
    <div className="settings-page">
      <h1>Settings</h1>
      
      <section>
        <h2>Privacy</h2>
        <label>
          <input
            type="checkbox"
            checked={settings.privacySettings.privateAccount}
            onChange={handleTogglePrivateAccount}
          />
          Private Account
        </label>
      </section>

      <section>
        <h2>Notifications</h2>
        <label>
          <input
            type="checkbox"
            checked={settings.notificationSettings.pushNotifications.enabled}
            onChange={handleToggleNotifications}
          />
          Push Notifications
        </label>
      </section>
    </div>
  );
};
```

---

## ⚠️ Error Handling

### Common Error Responses

#### 400 Bad Request
```json
{
  "timestamp": "2025-11-24T12:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/users"
}
```

**Causes:**
- Invalid request body
- Missing required fields
- Validation constraints violated

#### 401 Unauthorized
```json
{
  "timestamp": "2025-11-24T12:00:00Z",
  "status": 401,
  "error": "Unauthorized",
  "message": "Invalid or expired token",
  "path": "/api/users/123"
}
```

**Causes:**
- Missing Authorization header
- Invalid JWT token
- Expired JWT token

**Action:** Redirect to login page

#### 404 Not Found
```json
{
  "timestamp": "2025-11-24T12:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "User not found",
  "path": "/api/users/999"
}
```

**Causes:**
- User ID doesn't exist
- Username doesn't exist
- Email doesn't exist

#### 409 Conflict
```json
{
  "timestamp": "2025-11-24T12:00:00Z",
  "status": 409,
  "error": "Conflict",
  "message": "Email already in use",
  "path": "/api/accounts"
}
```

**Causes:**
- Duplicate email
- Duplicate username

#### 500 Internal Server Error
```json
{
  "timestamp": "2025-11-24T12:00:00Z",
  "status": 500,
  "error": "Internal Server Error",
  "message": "An unexpected error occurred",
  "path": "/api/users/123"
}
```

**Causes:**
- Database connection issues
- Service unavailable
- Unexpected exceptions

### Error Handling Pattern

```typescript
try {
  const user = await userService.getUser(userId);
  // Success handling
} catch (error: any) {
  if (error.response) {
    // Server responded with error
    switch (error.response.status) {
      case 400:
        console.error('Validation error:', error.response.data.message);
        break;
      case 401:
        console.error('Unauthorized - redirecting to login');
        window.location.href = '/login';
        break;
      case 404:
        console.error('User not found');
        break;
      case 409:
        console.error('Conflict:', error.response.data.message);
        break;
      case 500:
        console.error('Server error - please try again later');
        break;
      default:
        console.error('Unexpected error:', error.response.data.message);
    }
  } else if (error.request) {
    // Request made but no response
    console.error('Network error - server not responding');
  } else {
    // Something else happened
    console.error('Error:', error.message);
  }
}
```

---

## 🧪 Testing

### Test with Postman

1. **Import Collection:**
   - File: `/api-gateway/postman/API Gateway.postman_collection.json`
   - Environment: `/api-gateway/postman/API Gateway.local.postman_environment.json`

2. **Test Flow:**
   ```
   1. Auth > Login → Get token
   2. Users > Get User by ID → Verify data
   3. Users > Update User by ID → Verify update
   4. Profiles > Get Profile by ID → Verify profile
   5. Settings > Get All User Settings → Verify settings
   ```

### Integration Tests

```typescript
// src/tests/userService.test.ts
import { userService } from '../services/userService';

describe('User Service', () => {
  let userId: number;
  let token: string;

  beforeAll(async () => {
    // Login to get token
    const loginResponse = await axios.post('http://localhost:8080/api/auth/login', {
      identifier: 'demo',
      password: 'demo',
    });
    token = loginResponse.data.token;
    userId = loginResponse.data.userId;
    localStorage.setItem('token', token);
    localStorage.setItem('userId', userId);
  });

  test('should get user by ID', async () => {
    const user = await userService.getUser(userId);
    expect(user.id).toBe(userId);
    expect(user.username).toBe('demo');
  });

  test('should update user', async () => {
    const updated = await userService.updateUser(userId, {
      bio: 'Test bio',
    });
    expect(updated.bio).toBe('Test bio');
  });

  test('should get user settings', async () => {
    const settings = await userService.getSettings(userId);
    expect(settings.userId).toBe(userId);
    expect(settings).toHaveProperty('privacySettings');
  });

  test('should update notification settings', async () => {
    const updated = await userService.updateNotificationSettings(userId, {
      emailNotificationsEnabled: false,
    });
    expect(updated.notificationSettings.emailNotificationsEnabled).toBe(false);
  });
});
```

### Manual Testing Checklist

- [ ] Login and get JWT token
- [ ] Create new user
- [ ] Get user by ID
- [ ] Update user profile
- [ ] Get user preferences
- [ ] Update category weights
- [ ] Get user settings
- [ ] Update privacy settings
- [ ] Block a user
- [ ] Unblock a user
- [ ] Test 401 error (invalid token)
- [ ] Test 404 error (non-existent user)

---

## 📦 Quick Implementation Checklist

### For AI Agent Implementation:

1. **Setup (5 minutes)**
   - [ ] Create TypeScript interfaces from this doc
   - [ ] Create axios instance with interceptors
   - [ ] Setup token management

2. **User Service (10 minutes)**
   - [ ] Implement all User Management methods
   - [ ] Implement Profile Management methods
   - [ ] Implement Account Management methods

3. **Settings Service (10 minutes)**
   - [ ] Implement Settings Management methods
   - [ ] Implement block/unblock/restrict methods

4. **React Hooks (10 minutes)**
   - [ ] Create useUser hook
   - [ ] Create useProfile hook
   - [ ] Create useSettings hook
   - [ ] Create usePreferences hook

5. **Components (15 minutes)**
   - [ ] Create UserProfile component
   - [ ] Create SettingsPage component
   - [ ] Create PreferencesPage component
   - [ ] Create ProfileEdit component

6. **Testing (10 minutes)**
   - [ ] Test login flow
   - [ ] Test user CRUD operations
   - [ ] Test settings updates
   - [ ] Test error handling

**Total Time: ~60 minutes for complete implementation**

---

## 🎯 AI Agent Prompt Template

```
I need you to implement a complete React + TypeScript frontend integration for the User Service.

Backend: http://localhost:8080
Documentation: /home/srikanth/startup/social-backend/docs/USER_SERVICE_FRONTEND_INTEGRATION.md

Requirements:
1. Create all TypeScript interfaces for User, Profile, Account, Settings, Preferences
2. Create a UserService class with axios for all API endpoints
3. Add request/response interceptors for JWT token handling
4. Create React hooks: useUser, useProfile, useSettings, usePreferences
5. Create components: UserProfile, SettingsPage, ProfileEditForm
6. Implement proper error handling for all status codes
7. Add loading and error states to all hooks
8. Use functional components with TypeScript

Tech Stack:
- React 18+
- TypeScript 5+
- Axios
- React Hooks

Follow the exact API endpoints and request/response formats from the documentation.
Include all CRUD operations, settings management, and block/unblock functionality.
```

---

## 📚 Related Documentation

- **Auth Service Integration:** `/docs/AI_AGENT_QUICK_REFERENCE.md`
- **API Gateway Config:** `/api-gateway/API_GATEWAY_CONFIGURATION.md`
- **Postman Collection:** `/api-gateway/postman/README.md`
- **Quick Reference Card:** `/QUICK_REFERENCE_CARD.md`

---

## ✅ Summary

### Available APIs
- ✅ **User Management** - 9 endpoints
- ✅ **Profile Management** - 3 endpoints
- ✅ **Account Management** - 4 endpoints
- ✅ **Preferences & Categories** - 9 endpoints
- ✅ **Settings Management** - 10 endpoints

**Total: 35 endpoints**

### Key Features
- ✅ Complete CRUD for users, profiles, accounts
- ✅ Preferences with category weights
- ✅ Priority list management
- ✅ Comprehensive settings (privacy, security, notifications, theme)
- ✅ Block/unblock/restrict user functionality
- ✅ JWT authentication on all endpoints
- ✅ Proper error responses
- ✅ RESTful API design

### Frontend Ready
- ✅ TypeScript interfaces for all types
- ✅ Service class with all methods
- ✅ React hooks for state management
- ✅ Example components
- ✅ Error handling patterns
- ✅ Testing examples

---

**🎉 Everything you need to implement a complete User Service frontend! 🎉**

**Last Updated:** November 24, 2025  
**Status:** Production Ready  
**Estimated Implementation Time:** 60 minutes

