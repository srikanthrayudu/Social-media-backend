# Frontend API Integration Guide
## React + Vite + TypeScript

> **Complete API reference for building a frontend with all endpoints, input fields, and AI integration support**

---

## 📋 Table of Contents

1. [Getting Started](#getting-started)
2. [Authentication Endpoints](#authentication-endpoints)
3. [User Service Endpoints](#user-service-endpoints)
4. [Media Service Endpoints](#media-service-endpoints)
5. [Feed Service Endpoints](#feed-service-endpoints)
6. [Messaging Service Endpoints](#messaging-service-endpoints)
7. [ML Model Service Endpoints](#ml-model-service-endpoints)
8. [TypeScript Types & Interfaces](#typescript-types--interfaces)
9. [Example React Components](#example-react-components)
10. [AI Integration Guide](#ai-integration-guide)

---

## 🚀 Getting Started

### Base Configuration

```typescript
// src/config/api.ts
export const API_CONFIG = {
  BASE_URL: 'http://localhost:8080', // API Gateway
  ML_MODEL_URL: 'http://localhost:5000', // ML Model Service
  TIMEOUT: 30000,
};

export const getAuthHeader = () => {
  const token = localStorage.getItem('authToken');
  return token ? { Authorization: `Bearer ${token}` } : {};
};
```

### API Client Setup

```typescript
// src/services/apiClient.ts
import axios from 'axios';
import { API_CONFIG, getAuthHeader } from '../config/api';

export const apiClient = axios.create({
  baseURL: API_CONFIG.BASE_URL,
  timeout: API_CONFIG.TIMEOUT,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add auth token to all requests
apiClient.interceptors.request.use((config) => {
  const authHeaders = getAuthHeader();
  config.headers = { ...config.headers, ...authHeaders };
  return config;
});

// Handle auth errors
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('authToken');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);
```

---

## 🔐 Authentication Endpoints

### 1. Register User

**Endpoint:** `POST /api/auth/register`

**Request Body:**
```typescript
interface RegisterRequest {
  username: string;      // Required, 3-50 chars, alphanumeric
  email: string;         // Required, valid email format
  password: string;      // Required, min 8 chars, must contain uppercase, lowercase, number, special char
}
```

**Response:**
```typescript
interface RegisterResponse {
  id: string;
  username: string;
  email: string;
}
```

**Form Fields:**
- Username (text input, validation: required, 3-50 chars, alphanumeric + underscore)
- Email (email input, validation: required, valid email)
- Password (password input, validation: required, min 8 chars, complexity rules)
- Confirm Password (password input, validation: must match password)

**Example Usage:**
```typescript
async function register(data: RegisterRequest) {
  const response = await apiClient.post('/api/auth/register', data);
  return response.data;
}
```

---

### 2. Login

**Endpoint:** `POST /api/auth/login`

**Request Body:**
```typescript
interface LoginRequest {
  identifier: string;    // Username or email
  password: string;      // User's password
}
```

**Response:**
```typescript
interface LoginResponse {
  token: string;         // JWT token
  userId?: number;       // Optional user ID
}
```

**Form Fields:**
- Username/Email (text input, validation: required)
- Password (password input, validation: required)
- Remember Me (checkbox, optional)

**Example Usage:**
```typescript
async function login(data: LoginRequest) {
  const response = await apiClient.post('/api/auth/login', data);
  localStorage.setItem('authToken', response.data.token);
  if (response.data.userId) {
    localStorage.setItem('userId', response.data.userId.toString());
  }
  return response.data;
}
```

---

### 3. Get Current User

**Endpoint:** `GET /api/auth/me`

**Headers:** Authorization: Bearer {token}

**Response:**
```typescript
interface CurrentUser {
  id: string;
  username: string;
  email: string;
}
```

---

### 4. Forgot Password

**Endpoint:** `POST /api/auth/forgot-password`

**Request Body:**
```typescript
interface ForgotPasswordRequest {
  email: string;         // User's email
}
```

**Form Fields:**
- Email (email input, validation: required, valid email)

---

### 5. Reset Password

**Endpoint:** `POST /api/auth/reset-password`

**Request Body:**
```typescript
interface ResetPasswordRequest {
  token: string;         // Reset token from email
  newPassword: string;   // New password
}
```

**Form Fields:**
- New Password (password input, validation: required, min 8 chars, complexity rules)
- Confirm New Password (password input, validation: must match)

---

## 👤 User Service Endpoints

### 1. Create User Profile

**Endpoint:** `POST /users`

**Request Body:**
```typescript
interface CreateUserRequest {
  username: string;       // Required
  email: string;          // Required
  displayName?: string;   // Optional
  bio?: string;           // Optional
  avatarUrl?: string;     // Optional
}
```

**Form Fields:**
- Username (text input, required)
- Email (email input, required)
- Display Name (text input, optional)
- Bio (textarea, optional, max 500 chars)
- Avatar URL (text input, optional, or file upload component)

---

### 2. Get User Profile

**Endpoint:** `GET /users/{id}`

**Response:**
```typescript
interface UserResponse {
  id: number;
  username: string;
  email: string;
  displayName?: string;
  bio?: string;
  avatarUrl?: string;
  createdAt: string;
  updatedAt: string;
}
```

---

### 3. Update User Profile

**Endpoint:** `PUT /users/{id}`

**Request Body:**
```typescript
interface UpdateUserRequest {
  displayName?: string;
  bio?: string;
  avatarUrl?: string;
}
```

**Form Fields:**
- Display Name (text input)
- Bio (textarea, max 500 chars)
- Avatar (file upload or URL input)

---

### 4. Get User Preferences

**Endpoint:** `GET /users/{id}/preferences`

**Response:**
```typescript
interface PreferencesResponse {
  userId: number;
  language: string;              // e.g., "en", "es", "fr"
  notificationsEnabled: boolean;
  theme: string;                 // "light", "dark", "auto"
  otherSettingsJson?: string;    // Additional settings as JSON
  updatedAt: string;
}
```

---

### 5. Update User Preferences

**Endpoint:** `PUT /users/{id}/preferences`

**Request Body:**
```typescript
interface UpdatePreferencesRequest {
  language?: string;
  notificationsEnabled?: boolean;
  theme?: string;
  otherSettingsJson?: string;
}
```

**Form Fields:**
- Language (dropdown: English, Spanish, French, German, Hindi, Japanese, etc.)
- Enable Notifications (toggle switch)
- Theme (radio buttons: Light, Dark, Auto)
- Additional Settings (advanced collapsible section with JSON editor or custom fields)

---

### 6. Get User Priority/Personalization

**Endpoint:** `GET /users/{id}/priority`

**Response:**
```typescript
interface PriorityResponse {
  userId: number;
  priorityList: string[];  // Ordered list of preference categories
}
```

---

### 7. Update User Priority

**Endpoint:** `PUT /users/{id}/priority`

**Request Body:**
```typescript
interface UpdatePriorityRequest {
  priorityList: string[];  // e.g., ["sports", "music", "tech", "food"]
}
```

**Form Fields:**
- Drag-and-drop list of categories
- Multi-select with ordering capability

---

### 8. Get Category Weights

**Endpoint:** `GET /users/{id}/categories`

**Response:**
```typescript
interface CategoryWeightsResponse {
  userId: number;
  categoryWeights: Record<string, number>;  // e.g., {"sports": 0.8, "music": 0.6}
}
```

---

### 9. Update Category Weights

**Endpoint:** `POST /users/{id}/categories`

**Request Body:**
```typescript
interface UpdateCategoryWeightsRequest {
  categoryWeights: Record<string, number>;
  replace: boolean;  // true = replace all, false = merge
}
```

**Form Fields:**
- Category sliders (range inputs from 0.0 to 1.0)
- Reset to defaults button
- Replace vs Merge toggle

---

### 10. Get Profile by Username

**Endpoint:** `GET /profiles/username/{username}`

**Response:** Same as UserResponse

---

## 🎬 Media Service Endpoints

### 1. Upload Reel/Video

**Endpoint:** `POST /media/reels`

**Content-Type:** `multipart/form-data`

**Request Body (FormData):**
```typescript
interface UploadReelRequest {
  file: File;                    // Required - Video file (MP4, MOV, etc.)
  creatorId: string;             // Required - User ID
  title: string;                 // Required
  description?: string;          // Optional
  hashtags?: string[];           // Optional - ["tech", "coding"]
  tags?: string[];               // Optional - ["tutorial", "beginner"]
  categoryBoxes?: string[];      // Optional - ["Education", "Technology"]
  language?: string;             // Optional - "en", "es", etc.
  visibility?: string;           // Optional - "PUBLIC", "PRIVATE", "UNLISTED"
  location?: string;             // Optional - "New York, USA"
}
```

**Response:**
```typescript
interface ReelResponse {
  id: number;
  creatorId: string;
  title: string;
  description?: string;
  videoUrl: string;              // CDN URL for video
  thumbnailUrl?: string;         // CDN URL for thumbnail
  duration?: number;             // Duration in seconds
  hashtags: string[];
  tags: string[];
  categoryBoxes: string[];
  language?: string;
  visibility: string;
  location?: string;
  uploadTimestamp: string;
  viewCount: number;
  likeCount: number;
  shareCount: number;
}
```

**Form Fields:**
- Video File (file input, accept: video/*, max size: 100MB)
- Title (text input, required, max 200 chars)
- Description (textarea, optional, max 2000 chars)
- Hashtags (tag input component, multi-value)
- Tags (tag input component, multi-value)
- Categories (multi-select dropdown: Education, Entertainment, Sports, Music, Food, Tech, etc.)
- Language (dropdown: English, Spanish, French, German, Hindi, Japanese, etc.)
- Visibility (radio buttons: Public, Private, Unlisted)
- Location (text input with autocomplete/geolocation)

**Example Usage:**
```typescript
async function uploadReel(data: {
  file: File;
  title: string;
  description?: string;
  hashtags?: string[];
  // ... other fields
}) {
  const formData = new FormData();
  formData.append('file', data.file);
  formData.append('creatorId', localStorage.getItem('userId') || '');
  formData.append('title', data.title);
  
  if (data.description) {
    formData.append('description', data.description);
  }
  
  if (data.hashtags && data.hashtags.length > 0) {
    data.hashtags.forEach(tag => formData.append('hashtags', tag));
  }
  
  // ... append other fields
  
  const response = await apiClient.post('/media/reels', formData, {
    headers: {
      'Content-Type': 'multipart/form-data',
    },
  });
  
  return response.data;
}
```

---

### 2. Get Reel by ID

**Endpoint:** `GET /media/reels/{id}`

**Response:** ReelResponse (see above)

---

### 3. List Reels (with filters)

**Endpoint:** `GET /media/reels`

**Query Parameters:**
```typescript
interface ListReelsParams {
  category?: string;    // Filter by category
  creatorId?: string;   // Filter by creator
  page?: number;        // Page number (0-indexed), default: 0
  size?: number;        // Items per page, default: 20, max: 100
}
```

**Response:**
```typescript
interface ReelListResponse {
  content: ReelResponse[];
  page: number;
  size: number;
  totalPages: number;
  totalElements: number;
}
```

**UI Components:**
- Category filter (dropdown)
- Creator filter (search/autocomplete)
- Pagination controls
- Items per page selector

---

### 4. Record Interaction

**Endpoint:** `POST /media/reels/{id}/interaction`

**Query Parameters:**
```typescript
interface RecordInteractionParams {
  type: 'VIEW' | 'LIKE' | 'SHARE';  // Interaction type
}
```

**Example Usage:**
```typescript
async function recordInteraction(reelId: number, type: 'VIEW' | 'LIKE' | 'SHARE') {
  await apiClient.post(`/media/reels/${reelId}/interaction?type=${type}`);
}
```

---

### 5. Auto-Generate Demo Reels

**Endpoint:** `POST /media/reels/autogen`

**Query Parameters:**
```typescript
interface AutogenParams {
  count?: number;  // Number of demo reels to generate (default: 20, max: 1000)
}
```

---

## 📱 Feed Service Endpoints

### 1. Get Personalized Feed

**Endpoint:** `GET /feed`

**Query Parameters:**
```typescript
interface GetFeedParams {
  userId: string;       // Required - Current user ID
  count?: number;       // Optional - Number of items (default: 20, max: 100)
}
```

**Response:**
```typescript
interface FeedResponse {
  reels: FeedReel[];
}

interface FeedReel {
  id: string;
  creatorId: string;
  creatorUsername: string;
  title: string;
  videoUrl: string;
  thumbnailUrl: string;
  duration: number;
  viewCount: number;
  likeCount: number;
  score?: number;        // Personalization score (0-1)
}
```

**UI Components:**
- Infinite scroll feed
- Loading indicators
- Pull-to-refresh

---

### 2. Get Recommendations

**Endpoint:** `GET /recommend`

**Query Parameters:**
```typescript
interface GetRecommendationsParams {
  userId: string;       // Required
  count?: number;       // Optional - default: 20, max: 100
}
```

**Response:** Same as FeedResponse

---

### 3. Record Interaction (Feed)

**Endpoint:** `POST /interaction`

**Request Body:**
```typescript
interface InteractionRequest {
  userId: string;               // Required
  reelId: string;               // Required
  type: InteractionType;        // Required
  value?: number;               // Optional - e.g., seconds watched
  timestamp?: string;           // Optional - ISO 8601 format
}

enum InteractionType {
  VIEW = 'VIEW',
  LIKE = 'LIKE',
  SHARE = 'SHARE',
  COMMENT = 'COMMENT',
  SKIP = 'SKIP',
  WATCH_TIME = 'WATCH_TIME'
}
```

**Example Usage:**
```typescript
async function trackWatchTime(reelId: string, secondsWatched: number) {
  await apiClient.post('/interaction', {
    userId: localStorage.getItem('userId'),
    reelId,
    type: 'WATCH_TIME',
    value: secondsWatched,
    timestamp: new Date().toISOString(),
  });
}
```

---

## 💬 Messaging Service Endpoints

### 1. Get User Conversations

**Endpoint:** `GET /api/conversations`

**Headers:** `X-User-Id: {userId}` (Required)

**Response:**
```typescript
interface ConversationDTO {
  id: string;
  type: 'DIRECT' | 'GROUP';
  name?: string;
  avatarUrl?: string;
  participants: ParticipantDTO[];
  lastMessage?: MessageDTO;
  unreadCount: number;
  createdAt: string;
  updatedAt: string;
}

interface ParticipantDTO {
  userId: string;
  username?: string;
  avatarUrl?: string;
  role?: string;
}
```

---

### 2. Create Conversation

**Endpoint:** `POST /api/conversations`

**Headers:** `X-User-Id: {userId}`

**Request Body:**
```typescript
interface CreateConversationCommand {
  type: 'DIRECT' | 'GROUP';     // Required
  participantIds: string[];      // Required - min 1, max 100
  name?: string;                 // Optional - max 100 chars
  avatarUrl?: string;            // Optional
}
```

**Form Fields:**
- Conversation Type (radio: Direct Message, Group Chat)
- Participants (multi-select user search)
- Group Name (text input, only for groups)
- Group Avatar (file upload, only for groups)

---

### 3. Get Single Conversation

**Endpoint:** `GET /api/conversations/{conversationId}`

**Headers:** `X-User-Id: {userId}`

---

### 4. Get Messages

**Endpoint:** `GET /api/conversations/{conversationId}/messages`

**Headers:** `X-User-Id: {userId}`

**Query Parameters:**
```typescript
interface GetMessagesParams {
  page?: number;        // Default: 0
  size?: number;        // Default: 50
}
```

**Response:**
```typescript
interface MessagePageResponse {
  content: MessageDTO[];
  number: number;
  size: number;
  totalPages: number;
  totalElements: number;
}

interface MessageDTO {
  id: string;
  conversationId: string;
  senderId: string;
  senderUsername?: string;
  content: string;
  type: 'TEXT' | 'IMAGE' | 'VIDEO' | 'AUDIO' | 'FILE';
  mediaUrl?: string;
  encrypted: boolean;
  replyToMessageId?: string;
  reactions: ReactionDTO[];
  readBy: string[];
  createdAt: string;
  updatedAt: string;
}

interface ReactionDTO {
  userId: string;
  emoji: string;
}
```

---

### 5. Send Message

**Endpoint:** `POST /api/conversations/{conversationId}/messages`

**Headers:** `X-User-Id: {userId}`

**Request Body:**
```typescript
interface SendMessageCommand {
  content: string;                  // Required
  type: MessageType;                // Required
  mediaUrl?: string;                // Optional
  encrypted?: boolean;              // Optional, default: false
  replyToMessageId?: string;        // Optional - for threading
}

enum MessageType {
  TEXT = 'TEXT',
  IMAGE = 'IMAGE',
  VIDEO = 'VIDEO',
  AUDIO = 'AUDIO',
  FILE = 'FILE'
}
```

**Form Fields:**
- Message Input (textarea, emoji picker integration)
- Media Upload (file input for images/videos/files)
- Reply To (show quoted message if replying)
- Encryption Toggle (toggle switch)

**Example Usage:**
```typescript
async function sendMessage(conversationId: string, content: string) {
  const response = await apiClient.post(
    `/api/conversations/${conversationId}/messages`,
    {
      content,
      type: 'TEXT',
      encrypted: false,
    },
    {
      headers: {
        'X-User-Id': localStorage.getItem('userId'),
      },
    }
  );
  return response.data;
}
```

---

### 6. Mark Message as Read

**Endpoint:** `PUT /api/conversations/{conversationId}/messages/{messageId}/read`

**Headers:** `X-User-Id: {userId}`

---

### 7. Add Reaction to Message

**Endpoint:** `POST /api/conversations/{conversationId}/messages/{messageId}/react`

**Headers:** `X-User-Id: {userId}`

**Query Parameters:**
```typescript
interface AddReactionParams {
  emoji: string;  // e.g., "👍", "❤️", "😂"
}
```

**UI Component:**
- Emoji picker popup
- Quick reaction bar

---

### 8. Remove Reaction

**Endpoint:** `DELETE /api/conversations/{conversationId}/messages/{messageId}/react`

**Headers:** `X-User-Id: {userId}`

---

### 9. Delete Message

**Endpoint:** `DELETE /api/conversations/{conversationId}/messages/{messageId}`

**Headers:** `X-User-Id: {userId}`

---

### 10. Add Participant to Conversation

**Endpoint:** `POST /api/conversations/{conversationId}/participants/{participantId}`

**Headers:** `X-User-Id: {userId}`

---

### 11. Remove Participant

**Endpoint:** `DELETE /api/conversations/{conversationId}/participants/{participantId}`

**Headers:** `X-User-Id: {userId}`

---

### 12. Delete Conversation

**Endpoint:** `DELETE /api/conversations/{conversationId}`

**Headers:** `X-User-Id: {userId}`

---

## 🤖 ML Model Service Endpoints

### 1. Health Check

**Endpoint:** `GET http://localhost:5000/health`

**Response:**
```typescript
interface HealthResponse {
  status: 'ok';
}
```

---

### 2. Rank Reels (ML-based)

**Endpoint:** `POST http://localhost:5000/rank`

**Request Body:**
```typescript
interface RankRequestDTO {
  reels: ReelForRankingDTO[];
  boxParams: RankingParametersDTO;
}

interface ReelForRankingDTO {
  id: string;
  title?: string;
  views: number;           // Total view count
  likes: number;           // Total like count
  watchTime: number;       // Average watch time in seconds
  shares: number;          // Total share count
  category?: string;
  uploadTimestamp?: string;
}

interface RankingParametersDTO {
  wViews: number;          // Weight for views (0.0 - 1.0)
  wLikes: number;          // Weight for likes (0.0 - 1.0)
  wWatchTime: number;      // Weight for watch time (0.0 - 1.0)
  wShares: number;         // Weight for shares (0.0 - 1.0)
}
// Note: Weights should sum to 1.0
```

**Response:**
```typescript
interface RankResponseDTO {
  ranked_reels: RankedReelDTO[];
}

interface RankedReelDTO {
  id: string;
  title?: string;
  views: number;
  likes: number;
  watchTime: number;
  shares: number;
  category?: string;
  score: number;           // Predicted engagement score
  rank: number;            // 1-based ranking
}
```

**Form Fields (Admin/Settings):**
- Views Weight (slider, 0.0 - 1.0, default: 0.3)
- Likes Weight (slider, 0.0 - 1.0, default: 0.3)
- Watch Time Weight (slider, 0.0 - 1.0, default: 0.3)
- Shares Weight (slider, 0.0 - 1.0, default: 0.1)
- Auto-normalize weights (checkbox to ensure sum = 1.0)

**Example Usage:**
```typescript
async function rankReels(reels: ReelForRankingDTO[]) {
  const response = await axios.post('http://localhost:5000/rank', {
    reels,
    boxParams: {
      wViews: 0.3,
      wLikes: 0.3,
      wWatchTime: 0.3,
      wShares: 0.1,
    },
  });
  return response.data.ranked_reels;
}
```

---

## 📦 TypeScript Types & Interfaces

### Complete Type Definitions

```typescript
// src/types/api.ts

// ============= Auth Types =============
export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
}

export interface LoginRequest {
  identifier: string;
  password: string;
}

export interface AuthResponse {
  token: string;
  userId?: number;
}

// ============= User Types =============
export interface User {
  id: number;
  username: string;
  email: string;
  displayName?: string;
  bio?: string;
  avatarUrl?: string;
  createdAt: string;
  updatedAt: string;
}

export interface UserPreferences {
  userId: number;
  language: string;
  notificationsEnabled: boolean;
  theme: 'light' | 'dark' | 'auto';
  otherSettingsJson?: string;
  updatedAt: string;
}

export interface CategoryWeights {
  userId: number;
  categoryWeights: Record<string, number>;
}

// ============= Media/Reel Types =============
export interface Reel {
  id: number;
  creatorId: string;
  title: string;
  description?: string;
  videoUrl: string;
  thumbnailUrl?: string;
  duration?: number;
  hashtags: string[];
  tags: string[];
  categoryBoxes: string[];
  language?: string;
  visibility: 'PUBLIC' | 'PRIVATE' | 'UNLISTED';
  location?: string;
  uploadTimestamp: string;
  viewCount: number;
  likeCount: number;
  shareCount: number;
}

export interface UploadReelFormData {
  file: File;
  title: string;
  description?: string;
  hashtags?: string[];
  tags?: string[];
  categoryBoxes?: string[];
  language?: string;
  visibility?: 'PUBLIC' | 'PRIVATE' | 'UNLISTED';
  location?: string;
}

// ============= Feed Types =============
export interface FeedReel {
  id: string;
  creatorId: string;
  creatorUsername: string;
  title: string;
  videoUrl: string;
  thumbnailUrl: string;
  duration: number;
  viewCount: number;
  likeCount: number;
  score?: number;
}

export type InteractionType = 
  | 'VIEW' 
  | 'LIKE' 
  | 'SHARE' 
  | 'COMMENT' 
  | 'SKIP' 
  | 'WATCH_TIME';

export interface InteractionEvent {
  userId: string;
  reelId: string;
  type: InteractionType;
  value?: number;
  timestamp?: string;
}

// ============= Messaging Types =============
export type ConversationType = 'DIRECT' | 'GROUP';
export type MessageType = 'TEXT' | 'IMAGE' | 'VIDEO' | 'AUDIO' | 'FILE';

export interface Conversation {
  id: string;
  type: ConversationType;
  name?: string;
  avatarUrl?: string;
  participants: Participant[];
  lastMessage?: Message;
  unreadCount: number;
  createdAt: string;
  updatedAt: string;
}

export interface Participant {
  userId: string;
  username?: string;
  avatarUrl?: string;
  role?: string;
}

export interface Message {
  id: string;
  conversationId: string;
  senderId: string;
  senderUsername?: string;
  content: string;
  type: MessageType;
  mediaUrl?: string;
  encrypted: boolean;
  replyToMessageId?: string;
  reactions: Reaction[];
  readBy: string[];
  createdAt: string;
  updatedAt: string;
}

export interface Reaction {
  userId: string;
  emoji: string;
}

export interface CreateConversationRequest {
  type: ConversationType;
  participantIds: string[];
  name?: string;
  avatarUrl?: string;
}

export interface SendMessageRequest {
  content: string;
  type: MessageType;
  mediaUrl?: string;
  encrypted?: boolean;
  replyToMessageId?: string;
}

// ============= ML Model Types =============
export interface ReelForRanking {
  id: string;
  title?: string;
  views: number;
  likes: number;
  watchTime: number;
  shares: number;
  category?: string;
  uploadTimestamp?: string;
}

export interface RankingParameters {
  wViews: number;
  wLikes: number;
  wWatchTime: number;
  wShares: number;
}

export interface RankedReel extends ReelForRanking {
  score: number;
  rank: number;
}

// ============= Pagination Types =============
export interface PaginationParams {
  page?: number;
  size?: number;
  sort?: string;
}

export interface PageResponse<T> {
  content: T[];
  number: number;
  size: number;
  totalPages: number;
  totalElements: number;
  last: boolean;
  first: boolean;
}
```

---

## 🎨 Example React Components

### 1. Login Form

```tsx
// src/components/auth/LoginForm.tsx
import React, { useState } from 'react';
import { login } from '../../services/authService';
import { LoginRequest } from '../../types/api';

export const LoginForm: React.FC = () => {
  const [formData, setFormData] = useState<LoginRequest>({
    identifier: '',
    password: '',
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError(null);

    try {
      const response = await login(formData);
      // Redirect to dashboard
      window.location.href = '/dashboard';
    } catch (err: any) {
      setError(err.response?.data?.message || 'Login failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <form onSubmit={handleSubmit} className="login-form">
      <h2>Login</h2>
      
      {error && <div className="error-message">{error}</div>}
      
      <div className="form-group">
        <label htmlFor="identifier">Username or Email</label>
        <input
          id="identifier"
          type="text"
          value={formData.identifier}
          onChange={(e) => setFormData({ ...formData, identifier: e.target.value })}
          required
          disabled={loading}
        />
      </div>

      <div className="form-group">
        <label htmlFor="password">Password</label>
        <input
          id="password"
          type="password"
          value={formData.password}
          onChange={(e) => setFormData({ ...formData, password: e.target.value })}
          required
          disabled={loading}
        />
      </div>

      <button type="submit" disabled={loading}>
        {loading ? 'Logging in...' : 'Login'}
      </button>
    </form>
  );
};
```

---

### 2. Upload Reel Form

```tsx
// src/components/media/UploadReelForm.tsx
import React, { useState } from 'react';
import { uploadReel } from '../../services/mediaService';
import { UploadReelFormData } from '../../types/api';

const CATEGORIES = [
  'Education', 'Entertainment', 'Sports', 'Music', 
  'Food', 'Technology', 'Travel', 'Fashion'
];

const LANGUAGES = [
  { code: 'en', name: 'English' },
  { code: 'es', name: 'Spanish' },
  { code: 'fr', name: 'French' },
  { code: 'de', name: 'German' },
  { code: 'hi', name: 'Hindi' },
  { code: 'ja', name: 'Japanese' },
];

export const UploadReelForm: React.FC = () => {
  const [formData, setFormData] = useState<UploadReelFormData>({
    file: null as any,
    title: '',
    description: '',
    hashtags: [],
    tags: [],
    categoryBoxes: [],
    language: 'en',
    visibility: 'PUBLIC',
    location: '',
  });
  const [hashtagInput, setHashtagInput] = useState('');
  const [loading, setLoading] = useState(false);
  const [progress, setProgress] = useState(0);

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    if (e.target.files && e.target.files[0]) {
      setFormData({ ...formData, file: e.target.files[0] });
    }
  };

  const handleAddHashtag = (e: React.KeyboardEvent) => {
    if (e.key === 'Enter' && hashtagInput.trim()) {
      e.preventDefault();
      const tag = hashtagInput.trim().replace(/^#/, '');
      if (!formData.hashtags?.includes(tag)) {
        setFormData({
          ...formData,
          hashtags: [...(formData.hashtags || []), tag],
        });
      }
      setHashtagInput('');
    }
  };

  const handleRemoveHashtag = (tag: string) => {
    setFormData({
      ...formData,
      hashtags: formData.hashtags?.filter((t) => t !== tag),
    });
  };

  const handleCategoryToggle = (category: string) => {
    const categories = formData.categoryBoxes || [];
    if (categories.includes(category)) {
      setFormData({
        ...formData,
        categoryBoxes: categories.filter((c) => c !== category),
      });
    } else {
      setFormData({
        ...formData,
        categoryBoxes: [...categories, category],
      });
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);

    try {
      const result = await uploadReel(formData, (progress) => {
        setProgress(progress);
      });
      alert('Reel uploaded successfully!');
      // Reset form or redirect
    } catch (err: any) {
      alert(err.message || 'Upload failed');
    } finally {
      setLoading(false);
      setProgress(0);
    }
  };

  return (
    <form onSubmit={handleSubmit} className="upload-reel-form">
      <h2>Upload Reel</h2>

      {/* File Upload */}
      <div className="form-group">
        <label htmlFor="file">Video File *</label>
        <input
          id="file"
          type="file"
          accept="video/*"
          onChange={handleFileChange}
          required
          disabled={loading}
        />
        {formData.file && (
          <p className="file-info">
            Selected: {formData.file.name} ({(formData.file.size / 1024 / 1024).toFixed(2)} MB)
          </p>
        )}
      </div>

      {/* Title */}
      <div className="form-group">
        <label htmlFor="title">Title *</label>
        <input
          id="title"
          type="text"
          value={formData.title}
          onChange={(e) => setFormData({ ...formData, title: e.target.value })}
          maxLength={200}
          required
          disabled={loading}
        />
      </div>

      {/* Description */}
      <div className="form-group">
        <label htmlFor="description">Description</label>
        <textarea
          id="description"
          value={formData.description}
          onChange={(e) => setFormData({ ...formData, description: e.target.value })}
          maxLength={2000}
          rows={4}
          disabled={loading}
        />
      </div>

      {/* Hashtags */}
      <div className="form-group">
        <label htmlFor="hashtags">Hashtags</label>
        <input
          id="hashtags"
          type="text"
          value={hashtagInput}
          onChange={(e) => setHashtagInput(e.target.value)}
          onKeyDown={handleAddHashtag}
          placeholder="Type and press Enter"
          disabled={loading}
        />
        <div className="tags-list">
          {formData.hashtags?.map((tag) => (
            <span key={tag} className="tag">
              #{tag}
              <button
                type="button"
                onClick={() => handleRemoveHashtag(tag)}
                disabled={loading}
              >
                ×
              </button>
            </span>
          ))}
        </div>
      </div>

      {/* Categories */}
      <div className="form-group">
        <label>Categories</label>
        <div className="checkbox-group">
          {CATEGORIES.map((category) => (
            <label key={category} className="checkbox-label">
              <input
                type="checkbox"
                checked={formData.categoryBoxes?.includes(category)}
                onChange={() => handleCategoryToggle(category)}
                disabled={loading}
              />
              {category}
            </label>
          ))}
        </div>
      </div>

      {/* Language */}
      <div className="form-group">
        <label htmlFor="language">Language</label>
        <select
          id="language"
          value={formData.language}
          onChange={(e) => setFormData({ ...formData, language: e.target.value })}
          disabled={loading}
        >
          {LANGUAGES.map((lang) => (
            <option key={lang.code} value={lang.code}>
              {lang.name}
            </option>
          ))}
        </select>
      </div>

      {/* Visibility */}
      <div className="form-group">
        <label>Visibility</label>
        <div className="radio-group">
          {['PUBLIC', 'PRIVATE', 'UNLISTED'].map((vis) => (
            <label key={vis} className="radio-label">
              <input
                type="radio"
                name="visibility"
                value={vis}
                checked={formData.visibility === vis}
                onChange={(e) => setFormData({ ...formData, visibility: e.target.value as any })}
                disabled={loading}
              />
              {vis}
            </label>
          ))}
        </div>
      </div>

      {/* Location */}
      <div className="form-group">
        <label htmlFor="location">Location</label>
        <input
          id="location"
          type="text"
          value={formData.location}
          onChange={(e) => setFormData({ ...formData, location: e.target.value })}
          placeholder="e.g., New York, USA"
          disabled={loading}
        />
      </div>

      {/* Progress Bar */}
      {loading && (
        <div className="progress-bar">
          <div className="progress-fill" style={{ width: `${progress}%` }} />
          <span>{progress}%</span>
        </div>
      )}

      {/* Submit Button */}
      <button type="submit" disabled={loading || !formData.file}>
        {loading ? 'Uploading...' : 'Upload Reel'}
      </button>
    </form>
  );
};
```

---

### 3. Feed Component with Interactions

```tsx
// src/components/feed/FeedView.tsx
import React, { useEffect, useState } from 'react';
import { getFeed, recordInteraction } from '../../services/feedService';
import { FeedReel, InteractionType } from '../../types/api';

export const FeedView: React.FC = () => {
  const [reels, setReels] = useState<FeedReel[]>([]);
  const [loading, setLoading] = useState(true);
  const [currentIndex, setCurrentIndex] = useState(0);

  const userId = localStorage.getItem('userId') || '';

  useEffect(() => {
    loadFeed();
  }, []);

  const loadFeed = async () => {
    try {
      const data = await getFeed(userId, 20);
      setReels(data.reels);
    } catch (error) {
      console.error('Failed to load feed:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleInteraction = async (type: InteractionType, value?: number) => {
    const reel = reels[currentIndex];
    if (!reel) return;

    try {
      await recordInteraction({
        userId,
        reelId: reel.id,
        type,
        value,
        timestamp: new Date().toISOString(),
      });

      // Update local state
      if (type === 'LIKE') {
        const updatedReels = [...reels];
        updatedReels[currentIndex] = {
          ...reel,
          likeCount: reel.likeCount + 1,
        };
        setReels(updatedReels);
      }
    } catch (error) {
      console.error('Failed to record interaction:', error);
    }
  };

  const handleVideoProgress = (secondsWatched: number) => {
    handleInteraction('WATCH_TIME', secondsWatched);
  };

  if (loading) return <div>Loading feed...</div>;
  if (reels.length === 0) return <div>No reels available</div>;

  const currentReel = reels[currentIndex];

  return (
    <div className="feed-view">
      <div className="reel-container">
        <video
          src={currentReel.videoUrl}
          poster={currentReel.thumbnailUrl}
          controls
          autoPlay
          onTimeUpdate={(e) => {
            const video = e.currentTarget;
            handleVideoProgress(Math.floor(video.currentTime));
          }}
        />

        <div className="reel-info">
          <h3>{currentReel.title}</h3>
          <p>@{currentReel.creatorUsername}</p>
          <p>{currentReel.viewCount} views • {currentReel.likeCount} likes</p>
        </div>

        <div className="interaction-buttons">
          <button onClick={() => handleInteraction('LIKE')}>
            ❤️ Like
          </button>
          <button onClick={() => handleInteraction('SHARE')}>
            🔗 Share
          </button>
          <button onClick={() => {
            handleInteraction('SKIP');
            setCurrentIndex((prev) => (prev + 1) % reels.length);
          }}>
            ⏭️ Next
          </button>
        </div>
      </div>
    </div>
  );
};
```

---

### 4. Messaging Component

```tsx
// src/components/messaging/ChatView.tsx
import React, { useEffect, useState } from 'react';
import { 
  getConversations, 
  getMessages, 
  sendMessage 
} from '../../services/messagingService';
import { Conversation, Message } from '../../types/api';

export const ChatView: React.FC = () => {
  const [conversations, setConversations] = useState<Conversation[]>([]);
  const [selectedConversation, setSelectedConversation] = useState<string | null>(null);
  const [messages, setMessages] = useState<Message[]>([]);
  const [messageInput, setMessageInput] = useState('');
  const [loading, setLoading] = useState(false);

  const userId = localStorage.getItem('userId') || '';

  useEffect(() => {
    loadConversations();
  }, []);

  useEffect(() => {
    if (selectedConversation) {
      loadMessages(selectedConversation);
    }
  }, [selectedConversation]);

  const loadConversations = async () => {
    try {
      const data = await getConversations(userId);
      setConversations(data);
    } catch (error) {
      console.error('Failed to load conversations:', error);
    }
  };

  const loadMessages = async (conversationId: string) => {
    try {
      const data = await getMessages(conversationId, userId, 0, 50);
      setMessages(data.content);
    } catch (error) {
      console.error('Failed to load messages:', error);
    }
  };

  const handleSendMessage = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!messageInput.trim() || !selectedConversation) return;

    setLoading(true);
    try {
      await sendMessage(selectedConversation, userId, {
        content: messageInput,
        type: 'TEXT',
        encrypted: false,
      });
      setMessageInput('');
      loadMessages(selectedConversation);
    } catch (error) {
      console.error('Failed to send message:', error);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="chat-view">
      {/* Conversations List */}
      <div className="conversations-list">
        <h2>Conversations</h2>
        {conversations.map((conv) => (
          <div
            key={conv.id}
            className={`conversation-item ${selectedConversation === conv.id ? 'active' : ''}`}
            onClick={() => setSelectedConversation(conv.id)}
          >
            <img src={conv.avatarUrl || '/default-avatar.png'} alt="" />
            <div>
              <h4>{conv.name || 'Conversation'}</h4>
              <p>{conv.lastMessage?.content}</p>
              {conv.unreadCount > 0 && (
                <span className="unread-badge">{conv.unreadCount}</span>
              )}
            </div>
          </div>
        ))}
      </div>

      {/* Messages View */}
      <div className="messages-view">
        {selectedConversation ? (
          <>
            <div className="messages-list">
              {messages.map((msg) => (
                <div
                  key={msg.id}
                  className={`message ${msg.senderId === userId ? 'sent' : 'received'}`}
                >
                  <div className="message-content">
                    <p>{msg.content}</p>
                    <span className="message-time">
                      {new Date(msg.createdAt).toLocaleTimeString()}
                    </span>
                  </div>
                  {msg.reactions.length > 0 && (
                    <div className="message-reactions">
                      {msg.reactions.map((r, i) => (
                        <span key={i}>{r.emoji}</span>
                      ))}
                    </div>
                  )}
                </div>
              ))}
            </div>

            <form onSubmit={handleSendMessage} className="message-input-form">
              <input
                type="text"
                value={messageInput}
                onChange={(e) => setMessageInput(e.target.value)}
                placeholder="Type a message..."
                disabled={loading}
              />
              <button type="submit" disabled={loading || !messageInput.trim()}>
                Send
              </button>
            </form>
          </>
        ) : (
          <div className="no-conversation-selected">
            Select a conversation to start messaging
          </div>
        )}
      </div>
    </div>
  );
};
```

---

## 🤖 AI Integration Guide

### Using AI to Generate Content with Reels

The backend supports AI-powered content generation and personalization. Here's how to integrate AI features:

### 1. AI-Powered Content Recommendations

Use the ML Model service to get personalized rankings:

```typescript
// src/services/aiService.ts
import axios from 'axios';
import { ReelForRanking, RankingParameters, RankedReel } from '../types/api';

const ML_API = 'http://localhost:5000';

export async function getAIRankedReels(
  reels: ReelForRanking[],
  userPreferences?: RankingParameters
): Promise<RankedReel[]> {
  const defaultParams: RankingParameters = {
    wViews: 0.3,
    wLikes: 0.3,
    wWatchTime: 0.3,
    wShares: 0.1,
  };

  const response = await axios.post(`${ML_API}/rank`, {
    reels,
    boxParams: userPreferences || defaultParams,
  });

  return response.data.ranked_reels;
}
```

### 2. Smart Feed with AI Rankings

```tsx
// Combine feed service with AI rankings
import { getFeed } from './feedService';
import { getAIRankedReels } from './aiService';

export async function getSmartFeed(userId: string, count: number = 20) {
  // Get initial feed
  const feedData = await getFeed(userId, count);
  
  // Convert to ranking format
  const reelsForRanking = feedData.reels.map(reel => ({
    id: reel.id,
    title: reel.title,
    views: reel.viewCount,
    likes: reel.likeCount,
    watchTime: reel.duration,
    shares: 0, // If not available
  }));
  
  // Get AI rankings
  const rankedReels = await getAIRankedReels(reelsForRanking);
  
  // Merge back with original feed data
  return rankedReels.map(ranked => {
    const original = feedData.reels.find(r => r.id === ranked.id);
    return { ...original, ...ranked };
  });
}
```

### 3. User Preference Learning

Track user interactions to improve AI recommendations:

```typescript
// Track all user interactions for AI learning
export async function trackInteractionForAI(
  userId: string,
  reelId: string,
  interactionType: InteractionType,
  value?: number
) {
  // Record in feed service
  await recordInteraction({
    userId,
    reelId,
    type: interactionType,
    value,
    timestamp: new Date().toISOString(),
  });
  
  // Update user category weights based on interaction
  if (interactionType === 'LIKE') {
    // Could call user service to update category weights
    // based on the category of the liked reel
  }
}
```

### 4. AI-Assisted Content Creation

Generate suggestions for titles, hashtags, and categories:

```typescript
// Placeholder for AI content generation
// You would connect this to an external AI service like OpenAI

export async function generateContentSuggestions(
  videoFile: File
): Promise<{
  suggestedTitle: string;
  suggestedHashtags: string[];
  suggestedCategories: string[];
  suggestedDescription: string;
}> {
  // This would integrate with an AI service
  // For example, analyzing video content and generating metadata
  
  // Placeholder implementation
  return {
    suggestedTitle: 'Untitled Video',
    suggestedHashtags: ['content', 'video'],
    suggestedCategories: ['General'],
    suggestedDescription: '',
  };
}

// Usage in upload form
const handleFileSelect = async (file: File) => {
  setFormData({ ...formData, file });
  
  // Get AI suggestions
  const suggestions = await generateContentSuggestions(file);
  
  // Optionally auto-fill form
  setFormData(prev => ({
    ...prev,
    title: suggestions.suggestedTitle,
    hashtags: suggestions.suggestedHashtags,
    categoryBoxes: suggestions.suggestedCategories,
    description: suggestions.suggestedDescription,
  }));
};
```

### 5. Personalized Category Weights

Automatically adjust user preferences based on viewing patterns:

```typescript
export async function updateUserPreferencesFromBehavior(
  userId: string,
  watchHistory: { reelId: string; category: string; watchTime: number }[]
) {
  // Calculate category preferences from watch history
  const categoryScores: Record<string, number> = {};
  
  watchHistory.forEach(({ category, watchTime }) => {
    categoryScores[category] = (categoryScores[category] || 0) + watchTime;
  });
  
  // Normalize scores
  const total = Object.values(categoryScores).reduce((a, b) => a + b, 0);
  const categoryWeights: Record<string, number> = {};
  
  Object.keys(categoryScores).forEach(cat => {
    categoryWeights[cat] = categoryScores[cat] / total;
  });
  
  // Update user preferences
  await apiClient.post(`/users/${userId}/categories`, {
    categoryWeights,
    replace: false, // Merge with existing
  });
}
```

---

## 📚 Additional Resources

### API Service Files Structure

```
src/
├── config/
│   ├── api.ts                 # API configuration
│   └── constants.ts           # App constants
├── services/
│   ├── authService.ts         # Auth API calls
│   ├── userService.ts         # User API calls
│   ├── mediaService.ts        # Media/Reel API calls
│   ├── feedService.ts         # Feed API calls
│   ├── messagingService.ts    # Messaging API calls
│   └── aiService.ts           # ML Model API calls
├── types/
│   └── api.ts                 # TypeScript type definitions
├── components/
│   ├── auth/
│   ├── media/
│   ├── feed/
│   ├── messaging/
│   └── user/
└── hooks/
    ├── useAuth.ts
    ├── useFeed.ts
    └── useMessaging.ts
```

### Complete Service Implementation Example

```typescript
// src/services/mediaService.ts
import { apiClient } from './apiClient';
import { Reel, UploadReelFormData } from '../types/api';

export async function uploadReel(
  data: UploadReelFormData,
  onProgress?: (progress: number) => void
): Promise<Reel> {
  const formData = new FormData();
  
  formData.append('file', data.file);
  formData.append('creatorId', localStorage.getItem('userId') || '');
  formData.append('title', data.title);
  
  if (data.description) formData.append('description', data.description);
  if (data.language) formData.append('language', data.language);
  if (data.visibility) formData.append('visibility', data.visibility);
  if (data.location) formData.append('location', data.location);
  
  data.hashtags?.forEach(tag => formData.append('hashtags', tag));
  data.tags?.forEach(tag => formData.append('tags', tag));
  data.categoryBoxes?.forEach(cat => formData.append('categoryBoxes', cat));
  
  const response = await apiClient.post('/media/reels', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
    onUploadProgress: (progressEvent) => {
      if (onProgress && progressEvent.total) {
        const progress = Math.round((progressEvent.loaded * 100) / progressEvent.total);
        onProgress(progress);
      }
    },
  });
  
  return response.data;
}

export async function getReel(id: number): Promise<Reel> {
  const response = await apiClient.get(`/media/reels/${id}`);
  return response.data;
}

export async function listReels(params: {
  category?: string;
  creatorId?: string;
  page?: number;
  size?: number;
}): Promise<{ content: Reel[] }> {
  const response = await apiClient.get('/media/reels', { params });
  return response.data;
}

export async function recordInteraction(
  reelId: number,
  type: 'VIEW' | 'LIKE' | 'SHARE'
): Promise<void> {
  await apiClient.post(`/media/reels/${reelId}/interaction`, null, {
    params: { type },
  });
}
```

---

## 🎯 Quick Reference Checklist

### Authentication Flow
- [ ] Implement register form with validation
- [ ] Implement login form
- [ ] Store JWT token in localStorage
- [ ] Add auth interceptor to API client
- [ ] Handle 401 errors (redirect to login)
- [ ] Implement logout functionality

### User Management
- [ ] Fetch and display user profile
- [ ] Implement profile edit form
- [ ] Create preferences settings page
- [ ] Build category weights UI (sliders)
- [ ] Add avatar upload functionality

### Media/Reels
- [ ] Build upload form with file picker
- [ ] Add hashtag input component
- [ ] Implement category multi-select
- [ ] Create video player component
- [ ] Add interaction buttons (like, share, etc.)
- [ ] Show upload progress bar

### Feed
- [ ] Implement infinite scroll feed
- [ ] Track video watch time
- [ ] Record all user interactions
- [ ] Integrate AI rankings
- [ ] Add pull-to-refresh

### Messaging
- [ ] Build conversations list
- [ ] Create chat interface
- [ ] Implement message sending
- [ ] Add emoji reactions
- [ ] Show unread counts
- [ ] Add WebSocket support (optional, for real-time)

### AI Integration
- [ ] Connect to ML model service
- [ ] Implement AI-powered rankings
- [ ] Track user behavior for learning
- [ ] Auto-update category weights
- [ ] Add AI content suggestions (optional)

---

## 🔧 Environment Variables

```env
# .env file
VITE_API_BASE_URL=http://localhost:8080
VITE_ML_MODEL_URL=http://localhost:5000
VITE_ENABLE_AI_FEATURES=true
VITE_MAX_UPLOAD_SIZE_MB=100
```

---

## 📞 Support

For questions or issues:
- Check the main API_REFERENCE.md for detailed API specs
- Review service-specific README files
- Check Postman collections in each service's `postman/` directory

---

**Happy Coding! 🚀**

