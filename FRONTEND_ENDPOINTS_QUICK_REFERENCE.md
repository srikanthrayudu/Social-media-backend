# Frontend API Endpoints - Quick Reference

> **Ultra-concise reference for all API endpoints with input fields**

---

## 🔗 Base URLs

- **API Gateway:** `http://localhost:8080`
- **ML Model Service:** `http://localhost:5000`

---

## 📋 All Endpoints Summary

### 🔐 Authentication Service

| Method | Endpoint | Auth Required | Input Fields | Response |
|--------|----------|---------------|--------------|----------|
| POST | `/api/auth/register` | No | `username`, `email`, `password` | `id`, `username`, `email` |
| POST | `/api/auth/login` | No | `identifier` (username/email), `password` | `token`, `userId` |
| GET | `/api/auth/me` | Yes | - | `id`, `username`, `email` |
| POST | `/api/auth/forgot-password` | No | `email` | `status: "ok"` |
| POST | `/api/auth/reset-password` | No | `token`, `newPassword` | `status: "ok"` |
| GET | `/api/auth/verify-email` | No | `token` (query param) | Redirect |
| POST | `/api/auth/resend-verification` | No | `email` | `status: "ok"` |

---

### 👤 User Service

| Method | Endpoint | Auth Required | Input Fields | Description |
|--------|----------|---------------|--------------|-------------|
| POST | `/users` | Yes | `username`, `email`, `displayName?`, `bio?`, `avatarUrl?` | Create user profile |
| GET | `/users/{id}` | Yes | - | Get user by ID |
| PUT | `/users/{id}` | Yes | `displayName?`, `bio?`, `avatarUrl?` | Update profile |
| GET | `/users/{id}/preferences` | Yes | - | Get preferences |
| PUT | `/users/{id}/preferences` | Yes | `language?`, `notificationsEnabled?`, `theme?`, `otherSettingsJson?` | Update preferences |
| GET | `/users/{id}/priority` | Yes | - | Get priority list |
| PUT | `/users/{id}/priority` | Yes | `priorityList: string[]` | Update priority |
| GET | `/users/{id}/categories` | Yes | - | Get category weights |
| POST | `/users/{id}/categories` | Yes | `categoryWeights: Record<string, number>`, `replace: boolean` | Update category weights |
| GET | `/profiles/{userId}` | Yes | - | Get profile by user ID |
| GET | `/profiles/username/{username}` | Yes | - | Get profile by username |
| PUT | `/profiles/{userId}` | Yes | `displayName?`, `bio?`, `avatarUrl?` | Update profile |

---

### 🎬 Media Service

| Method | Endpoint | Auth Required | Input Fields | Description |
|--------|----------|---------------|--------------|-------------|
| POST | `/media/reels` | Yes | `file` (multipart), `creatorId`, `title`, `description?`, `hashtags?`, `tags?`, `categoryBoxes?`, `language?`, `visibility?`, `location?` | Upload video/reel |
| GET | `/media/reels/{id}` | Yes | - | Get reel by ID |
| GET | `/media/reels` | Yes | `category?`, `creatorId?`, `page?`, `size?` (query params) | List/filter reels |
| POST | `/media/reels/{id}/interaction` | Yes | `type` (VIEW/LIKE/SHARE) query param | Record interaction |
| POST | `/media/reels/autogen` | Yes | `count?` (query param, default: 20) | Generate demo reels |

---

### 📱 Feed Service

| Method | Endpoint | Auth Required | Input Fields | Description |
|--------|----------|---------------|--------------|-------------|
| GET | `/feed` | Yes | `userId`, `count?` (query params) | Get personalized feed |
| GET | `/recommend` | Yes | `userId`, `count?` (query params) | Get recommendations |
| POST | `/interaction` | Yes | `userId`, `reelId`, `type`, `value?`, `timestamp?` | Record interaction |
| POST | `/users/{userId}/categories` | No | `categoryWeights: Record<string, number>`, `replace: boolean` | Webhook: update category weights |

**Interaction Types:** `VIEW`, `LIKE`, `SHARE`, `COMMENT`, `SKIP`, `WATCH_TIME`

---

### 💬 Messaging Service

**Note:** All endpoints require `X-User-Id` header

| Method | Endpoint | Input Fields | Description |
|--------|----------|--------------|-------------|
| GET | `/api/conversations` | - | Get all user conversations |
| POST | `/api/conversations` | `type` (DIRECT/GROUP), `participantIds: string[]`, `name?`, `avatarUrl?` | Create conversation |
| GET | `/api/conversations/{conversationId}` | - | Get conversation details |
| DELETE | `/api/conversations/{conversationId}` | - | Delete conversation |
| GET | `/api/conversations/{conversationId}/messages` | `page?`, `size?` (query params) | Get messages |
| POST | `/api/conversations/{conversationId}/messages` | `content`, `type` (TEXT/IMAGE/VIDEO/AUDIO/FILE), `mediaUrl?`, `encrypted?`, `replyToMessageId?` | Send message |
| PUT | `/api/conversations/{conversationId}/messages/{messageId}/read` | - | Mark as read |
| POST | `/api/conversations/{conversationId}/messages/{messageId}/react` | `emoji` (query param) | Add reaction |
| DELETE | `/api/conversations/{conversationId}/messages/{messageId}/react` | - | Remove reaction |
| DELETE | `/api/conversations/{conversationId}/messages/{messageId}` | - | Delete message |
| POST | `/api/conversations/{conversationId}/participants/{participantId}` | - | Add participant |
| DELETE | `/api/conversations/{conversationId}/participants/{participantId}` | - | Remove participant |

---

### 🤖 ML Model Service

| Method | Endpoint | Auth Required | Input Fields | Description |
|--------|----------|---------------|--------------|-------------|
| GET | `http://localhost:5000/health` | No | - | Health check |
| POST | `http://localhost:5000/rank` | No | `reels: ReelForRanking[]`, `boxParams: RankingParameters` | Rank reels using ML |

**ReelForRanking fields:**
- `id`, `title?`, `views`, `likes`, `watchTime`, `shares`, `category?`, `uploadTimestamp?`

**RankingParameters fields:**
- `wViews`, `wLikes`, `wWatchTime`, `wShares` (all 0.0-1.0, should sum to 1.0)

---

## 🎨 Form Field Definitions

### Upload Reel Form Fields

```typescript
interface UploadReelFormFields {
  file: File;                          // Video file (required)
  title: string;                       // Max 200 chars (required)
  description?: string;                // Max 2000 chars (optional)
  hashtags?: string[];                 // Tag input (optional)
  tags?: string[];                     // Tag input (optional)
  categoryBoxes?: string[];            // Multi-select (optional)
  language?: string;                   // Dropdown (optional)
  visibility?: 'PUBLIC' | 'PRIVATE' | 'UNLISTED';  // Radio (optional, default: PUBLIC)
  location?: string;                   // Text with autocomplete (optional)
}
```

**Category Options:**
- Education, Entertainment, Sports, Music, Food, Technology, Travel, Fashion, Beauty, Gaming, Fitness, Lifestyle, Comedy, News, DIY, Science, Art

**Language Options:**
- en (English), es (Spanish), fr (French), de (German), hi (Hindi), ja (Japanese), zh (Chinese), ar (Arabic), pt (Portuguese), ru (Russian)

---

### User Preferences Form Fields

```typescript
interface PreferencesFormFields {
  language: string;                    // Dropdown (en, es, fr, de, hi, ja, etc.)
  notificationsEnabled: boolean;       // Toggle switch
  theme: 'light' | 'dark' | 'auto';    // Radio buttons
  otherSettingsJson?: string;          // JSON editor (advanced)
}
```

---

### User Profile Form Fields

```typescript
interface ProfileFormFields {
  displayName?: string;                // Text input (max 100 chars)
  bio?: string;                        // Textarea (max 500 chars)
  avatarUrl?: string;                  // File upload or URL input
}
```

---

### Category Weights Form Fields

```typescript
interface CategoryWeightsFormFields {
  categoryWeights: Record<string, number>;  // Sliders 0.0-1.0 for each category
  replace: boolean;                          // Toggle: Replace all vs Merge
}
```

Example:
```json
{
  "sports": 0.8,
  "music": 0.6,
  "tech": 0.9,
  "food": 0.3
}
```

---

### Send Message Form Fields

```typescript
interface SendMessageFormFields {
  content: string;                     // Textarea (required)
  type: MessageType;                   // Dropdown (TEXT, IMAGE, VIDEO, AUDIO, FILE)
  mediaUrl?: string;                   // File upload URL (optional)
  encrypted?: boolean;                 // Toggle switch (optional)
  replyToMessageId?: string;           // Hidden field for threading (optional)
}
```

---

### Create Conversation Form Fields

```typescript
interface CreateConversationFormFields {
  type: 'DIRECT' | 'GROUP';            // Radio buttons
  participantIds: string[];            // Multi-select user picker (min: 1, max: 100)
  name?: string;                       // Text input (only for GROUP, max: 100 chars)
  avatarUrl?: string;                  // File upload (only for GROUP)
}
```

---

### Interaction Tracking Fields

```typescript
interface InteractionFields {
  userId: string;                      // Auto-filled from localStorage
  reelId: string;                      // From current reel
  type: InteractionType;               // VIEW, LIKE, SHARE, COMMENT, SKIP, WATCH_TIME
  value?: number;                      // Seconds watched (for WATCH_TIME)
  timestamp?: string;                  // Auto-filled (ISO 8601)
}
```

---

## 🔑 Authentication Header Format

For all authenticated endpoints:

```typescript
headers: {
  'Authorization': `Bearer ${token}`
}
```

For messaging service endpoints:

```typescript
headers: {
  'X-User-Id': userId
}
```

---

## 📊 Response Pagination Format

For paginated endpoints:

```typescript
interface PaginatedResponse<T> {
  content: T[];              // Array of items
  number: number;            // Current page (0-indexed)
  size: number;              // Items per page
  totalPages: number;        // Total number of pages
  totalElements: number;     // Total number of items
  last: boolean;             // Is last page
  first: boolean;            // Is first page
}
```

---

## ⚠️ Error Response Format

All errors follow this structure:

```typescript
interface ErrorResponse {
  timestamp: string;
  status: number;            // HTTP status code
  error: string;             // Error type
  message: string;           // Error message
  path: string;              // Request path
  errors?: Array<{           // Validation errors (optional)
    field: string;
    message: string;
  }>;
}
```

**Common Status Codes:**
- `200` - OK
- `201` - Created
- `204` - No Content
- `400` - Bad Request (validation error)
- `401` - Unauthorized (missing/invalid token)
- `403` - Forbidden (insufficient permissions)
- `404` - Not Found
- `409` - Conflict
- `500` - Internal Server Error

---

## 🚀 Quick Start Checklist

### Setup (5 min)
- [ ] Install axios: `npm install axios`
- [ ] Create `src/config/api.ts` with base URLs
- [ ] Create `src/services/apiClient.ts` with interceptors
- [ ] Create `src/types/api.ts` with TypeScript interfaces

### Authentication (15 min)
- [ ] Build login form
- [ ] Build register form
- [ ] Store token in localStorage
- [ ] Add auth interceptor
- [ ] Handle 401 redirects

### Core Features (30 min)
- [ ] Create upload form (media service)
- [ ] Build feed view component (feed service)
- [ ] Implement interaction tracking
- [ ] Add messaging UI (messaging service)
- [ ] Create user profile page

### AI Integration (10 min)
- [ ] Connect to ML model service
- [ ] Implement AI rankings
- [ ] Track user behavior

---

## 📱 Recommended Component Structure

```
src/
├── components/
│   ├── auth/
│   │   ├── LoginForm.tsx
│   │   ├── RegisterForm.tsx
│   │   └── ForgotPasswordForm.tsx
│   ├── media/
│   │   ├── UploadReelForm.tsx
│   │   ├── ReelCard.tsx
│   │   └── ReelPlayer.tsx
│   ├── feed/
│   │   ├── FeedView.tsx
│   │   ├── ReelFeed.tsx
│   │   └── InteractionButtons.tsx
│   ├── messaging/
│   │   ├── ConversationList.tsx
│   │   ├── ChatView.tsx
│   │   ├── MessageInput.tsx
│   │   └── MessageBubble.tsx
���   └── user/
│       ├── ProfileView.tsx
│       ├── ProfileEditForm.tsx
│       ├── PreferencesForm.tsx
│       └── CategoryWeightsForm.tsx
├── services/
│   ├── authService.ts
│   ├── userService.ts
│   ├── mediaService.ts
│   ├── feedService.ts
│   ├── messagingService.ts
│   └── aiService.ts
├── hooks/
│   ├── useAuth.ts
│   ├── useFeed.ts
│   └── useMessaging.ts
└── types/
    └── api.ts
```

---

## 🎯 Field Validation Rules

### Authentication
- **Username**: 3-50 chars, alphanumeric + underscore
- **Email**: Valid email format
- **Password**: Min 8 chars, must contain uppercase, lowercase, number, special char

### User Profile
- **Display Name**: Max 100 chars
- **Bio**: Max 500 chars

### Media Upload
- **Title**: Required, max 200 chars
- **Description**: Max 2000 chars
- **File**: Video formats (MP4, MOV, AVI), max 100MB

### Messaging
- **Conversation Name**: Max 100 chars (for groups)
- **Message Content**: Required, max 5000 chars
- **Participants**: Min 1, max 100

---

## 💡 Pro Tips

1. **Use React Query** for caching and automatic refetching
2. **Implement optimistic updates** for better UX (like, share buttons)
3. **Add skeleton loaders** while data is loading
4. **Implement infinite scroll** for feeds
5. **Use WebSockets** for real-time messaging (optional)
6. **Add file upload progress** for video uploads
7. **Implement error boundaries** for graceful error handling
8. **Use debouncing** for search/filter inputs
9. **Cache user preferences** in localStorage
10. **Track analytics** for all user interactions

---

## 📚 Additional Documentation

- **Complete Guide:** [FRONTEND_API_GUIDE.md](./FRONTEND_API_GUIDE.md)
- **API Reference:** [API_REFERENCE.md](./API_REFERENCE.md)
- **Architecture:** [ARCHITECTURE.md](./ARCHITECTURE.md)
- **Getting Started:** [GETTING_STARTED.md](./GETTING_STARTED.md)

---

**Last Updated:** November 17, 2025

