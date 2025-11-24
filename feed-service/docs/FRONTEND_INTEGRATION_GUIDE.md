# Feed Service - Frontend Integration Guide

> **Last Updated:** November 24, 2025  
> **Service Version:** 1.0  
> **API Version:** v1

## Table of Contents
1. [Overview](#overview)
2. [Quick Start](#quick-start)
3. [Authentication](#authentication)
4. [API Endpoints](#api-endpoints)
5. [Request/Response Examples](#requestresponse-examples)
6. [Error Handling](#error-handling)
7. [Best Practices](#best-practices)
8. [Frontend Code Examples](#frontend-code-examples)
9. [Troubleshooting](#troubleshooting)

---

## Overview

The Feed Service provides personalized content feeds powered by machine learning. It delivers ranked reels based on user preferences, viewing history, and engagement metrics.

### Key Features
- ✅ Personalized feed ranking
- ✅ ML-powered recommendations
- ✅ Category-based content organization
- ✅ Real-time interaction tracking
- ✅ Cursor-based pagination support
- ✅ Circuit breaker for high availability
- ✅ CORS enabled for web clients

### Base URLs

| Environment | URL | Notes |
|------------|-----|-------|
| **Local Development** | `http://localhost:8083` | Direct service access |
| **Via API Gateway** | `http://localhost:8080/feed-service` | Recommended for production |
| **Docker** | `http://feed-service:8083` | Internal container network |
| **Production** | `https://api.yourdomain.com/feed-service` | Configure in .env |

---

## Quick Start

### 1. Environment Configuration

Create a `.env` file in your frontend project:

```.env
# Feed Service Configuration
VITE_FEED_SERVICE_URL=http://localhost:8080/feed-service
VITE_API_GATEWAY_URL=http://localhost:8080

# For React (CRA)
REACT_APP_FEED_SERVICE_URL=http://localhost:8080/feed-service
REACT_APP_API_GATEWAY_URL=http://localhost:8080

# For Next.js
NEXT_PUBLIC_FEED_SERVICE_URL=http://localhost:8080/feed-service
NEXT_PUBLIC_API_GATEWAY_URL=http://localhost:8080
```

### 2. Install Dependencies

```bash
# Using npm
npm install axios

# Using yarn
yarn add axios

# Using pnpm
pnpm add axios
```

### 3. Create API Client

```javascript
// src/api/feedClient.js
import axios from 'axios';

const feedClient = axios.create({
  baseURL: process.env.REACT_APP_FEED_SERVICE_URL || 'http://localhost:8083',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add auth token interceptor
feedClient.interceptors.request.use((config) => {
  const token = localStorage.getItem('authToken');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Add response interceptor for error handling
feedClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      // Redirect to login
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export default feedClient;
```

---

## Authentication

### JWT Token Required

All endpoints require a valid JWT token obtained from the Auth Service.

**Header Format:**
```http
Authorization: Bearer <your-jwt-token>
```

### Getting a Token

1. Call Auth Service login endpoint
2. Store the received token
3. Include in all Feed Service requests

```javascript
// Example: Login and get token
const login = async (username, password) => {
  const response = await axios.post('http://localhost:8080/auth-service/auth/login', {
    username,
    password
  });
  
  const { token } = response.data;
  localStorage.setItem('authToken', token);
  return token;
};
```

---

## API Endpoints

### 1. Get Personalized Feed

Retrieves a ranked, personalized feed for the authenticated user.

**Endpoint:**  
```
GET /feed
```

**Query Parameters:**

| Parameter | Type | Required | Default | Description |
|-----------|------|----------|---------|-------------|
| `userId` | string | ✅ Yes | - | User identifier (from JWT) |
| `count` | integer | ❌ No | 20 | Number of items (1-100) |

**Request Example:**
```http
GET /feed?userId=user_123&count=20
Authorization: Bearer eyJhbGciOiJIUzI1NiIs...
```

**Response (200 OK):**
```json
[
  {
    "id": "reel_789",
    "title": "Amazing Tech Tutorial",
    "description": "Learn Spring Boot microservices",
    "creatorId": "user_456",
    "views": 15420,
    "likes": 1234,
    "watchTime": 8765,
    "shares": 89,
    "category": "Tech",
    "score": 0.8734,
    "mediaUrl": "https://cdn.example.com/reels/reel_789.mp4",
    "thumbnailUrl": "https://cdn.example.com/thumbnails/reel_789.jpg"
  }
]
```

---

### 2. Get Recommendations

Get ML-powered content recommendations based on user behavior.

**Endpoint:**  
```
GET /recommend
```

**Query Parameters:**

| Parameter | Type | Required | Default | Description |
|-----------|------|----------|---------|-------------|
| `userId` | string | ✅ Yes | - | User identifier |
| `count` | integer | ❌ No | 20 | Number of recommendations |

**Request Example:**
```http
GET /recommend?userId=user_123&count=15
Authorization: Bearer eyJhbGciOiJIUzI1NiIs...
```

**Response Format:** Same as feed endpoint

---

### 3. Record Interaction

Track user interactions with reels for analytics and improved recommendations.

**Endpoint:**  
```
POST /interaction
```

**Request Body:**
```json
{
  "userId": "user_123",
  "reelId": "reel_789",
  "type": "LIKE",
  "value": null,
  "timestamp": "2025-11-24T10:15:30Z"
}
```

**Interaction Types:**

| Type | Description | Value Field |
|------|-------------|-------------|
| `VIEW` | User viewed the reel | null |
| `LIKE` | User liked the reel | null |
| `SHARE` | User shared the reel | null |
| `COMMENT` | User commented | null |
| `WATCH_TIME` | Track watch duration | seconds (integer) |

**Response (202 Accepted):**
```http
HTTP/1.1 202 Accepted
Content-Length: 0
```

**Request Example with Watch Time:**
```json
{
  "userId": "user_123",
  "reelId": "reel_789",
  "type": "WATCH_TIME",
  "value": 45,
  "timestamp": "2025-11-24T10:15:30Z"
}
```

---

## Request/Response Examples

### Complete Feed Fetch Flow

```javascript
// src/services/feedService.js
import feedClient from '../api/feedClient';

export const FeedService = {
  /**
   * Get personalized feed
   * @param {string} userId - User ID
   * @param {number} count - Number of items to fetch
   * @returns {Promise<Array>} Array of reel objects
   */
  async getFeed(userId, count = 20) {
    try {
      const response = await feedClient.get('/feed', {
        params: { userId, count }
      });
      return response.data;
    } catch (error) {
      console.error('Failed to fetch feed:', error);
      throw error;
    }
  },

  /**
   * Get recommendations
   * @param {string} userId - User ID
   * @param {number} count - Number of recommendations
   * @returns {Promise<Array>} Array of recommended reels
   */
  async getRecommendations(userId, count = 20) {
    try {
      const response = await feedClient.get('/recommend', {
        params: { userId, count }
      });
      return response.data;
    } catch (error) {
      console.error('Failed to fetch recommendations:', error);
      throw error;
    }
  },

  /**
   * Record user interaction
   * @param {Object} interaction - Interaction details
   * @returns {Promise<void>}
   */
  async recordInteraction(interaction) {
    try {
      await feedClient.post('/interaction', {
        ...interaction,
        timestamp: interaction.timestamp || new Date().toISOString()
      });
    } catch (error) {
      console.error('Failed to record interaction:', error);
      // Don't throw - interactions are fire-and-forget
    }
  }
};
```

### React Component Example

```jsx
// src/components/Feed.jsx
import React, { useState, useEffect } from 'react';
import { FeedService } from '../services/feedService';

const Feed = ({ userId }) => {
  const [reels, setReels] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    loadFeed();
  }, [userId]);

  const loadFeed = async () => {
    try {
      setLoading(true);
      const data = await FeedService.getFeed(userId, 20);
      setReels(data);
      setError(null);
    } catch (err) {
      setError('Failed to load feed. Please try again.');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleLike = async (reelId) => {
    await FeedService.recordInteraction({
      userId,
      reelId,
      type: 'LIKE'
    });
    
    // Update local state
    setReels(reels.map(reel =>
      reel.id === reelId
        ? { ...reel, likes: reel.likes + 1 }
        : reel
    ));
  };

  const handleShare = async (reelId) => {
    await FeedService.recordInteraction({
      userId,
      reelId,
      type: 'SHARE'
    });
    
    // Implement share logic
    navigator.share({
      title: 'Check out this reel!',
      url: `${window.location.origin}/reel/${reelId}`
    });
  };

  if (loading) return <div>Loading feed...</div>;
  if (error) return <div>Error: {error}</div>;

  return (
    <div className="feed-container">
      {reels.map(reel => (
        <ReelCard
          key={reel.id}
          reel={reel}
          onLike={() => handleLike(reel.id)}
          onShare={() => handleShare(reel.id)}
        />
      ))}
    </div>
  );
};

export default Feed;
```

### Vue.js Component Example

```vue
<!-- src/components/Feed.vue -->
<template>
  <div class="feed-container">
    <div v-if="loading">Loading feed...</div>
    <div v-else-if="error">{{ error }}</div>
    <div v-else>
      <ReelCard
        v-for="reel in reels"
        :key="reel.id"
        :reel="reel"
        @like="handleLike"
        @share="handleShare"
      />
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue';
import { FeedService } from '../services/feedService';

export default {
  name: 'Feed',
  props: {
    userId: {
      type: String,
      required: true
    }
  },
  setup(props) {
    const reels = ref([]);
    const loading = ref(true);
    const error = ref(null);

    const loadFeed = async () => {
      try {
        loading.value = true;
        reels.value = await FeedService.getFeed(props.userId, 20);
        error.value = null;
      } catch (err) {
        error.value = 'Failed to load feed';
        console.error(err);
      } finally {
        loading.value = false;
      }
    };

    const handleLike = async (reelId) => {
      await FeedService.recordInteraction({
        userId: props.userId,
        reelId,
        type: 'LIKE'
      });
    };

    const handleShare = async (reelId) => {
      await FeedService.recordInteraction({
        userId: props.userId,
        reelId,
        type: 'SHARE'
      });
    };

    onMounted(() => {
      loadFeed();
    });

    return {
      reels,
      loading,
      error,
      handleLike,
      handleShare
    };
  }
};
</script>
```

---

## Error Handling

### Error Response Format

All errors follow a consistent JSON structure:

```json
{
  "timestamp": "2025-11-24T10:15:30.123Z",
  "status": 400,
  "error": "Bad Request",
  "message": "userId: userId is required",
  "path": "/feed"
}
```

### Common HTTP Status Codes

| Code | Description | Action |
|------|-------------|--------|
| **200** | Success | Process response |
| **202** | Accepted (async) | Interaction recorded |
| **400** | Bad Request | Check request parameters |
| **401** | Unauthorized | Refresh or re-login |
| **429** | Too Many Requests | Implement backoff |
| **500** | Server Error | Retry with exponential backoff |
| **502** | Bad Gateway | Service unavailable, fallback UI |
| **504** | Gateway Timeout | Retry request |

### Error Handling Implementation

```javascript
// src/utils/errorHandler.js
export const handleFeedError = (error) => {
  if (!error.response) {
    // Network error
    return {
      message: 'Network error. Please check your connection.',
      retry: true
    };
  }

  const { status, data } = error.response;

  switch (status) {
    case 400:
      return {
        message: data.message || 'Invalid request',
        retry: false
      };
    case 401:
      localStorage.removeItem('authToken');
      window.location.href = '/login';
      return {
        message: 'Session expired. Please login again.',
        retry: false
      };
    case 429:
      return {
        message: 'Too many requests. Please wait a moment.',
        retry: true,
        retryAfter: 5000
      };
    case 500:
    case 502:
    case 504:
      return {
        message: 'Service temporarily unavailable. Please try again.',
        retry: true,
        retryAfter: 3000
      };
    default:
      return {
        message: 'An unexpected error occurred.',
        retry: true
      };
  }
};
```

---

## Best Practices

### 1. Pagination & Infinite Scroll

```javascript
const InfiniteFeed = ({ userId }) => {
  const [reels, setReels] = useState([]);
  const [loading, setLoading] = useState(false);
  const [hasMore, setHasMore] = useState(true);

  const loadMore = async () => {
    if (loading || !hasMore) return;

    setLoading(true);
    try {
      const newReels = await FeedService.getFeed(userId, 20);
      
      if (newReels.length < 20) {
        setHasMore(false);
      }
      
      setReels(prev => [...prev, ...newReels]);
    } catch (error) {
      console.error('Failed to load more:', error);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadMore();
  }, []);

  return (
    <InfiniteScroll
      dataLength={reels.length}
      next={loadMore}
      hasMore={hasMore}
      loader={<h4>Loading...</h4>}
    >
      {reels.map(reel => (
        <ReelCard key={reel.id} reel={reel} />
      ))}
    </InfiniteScroll>
  );
};
```

### 2. Caching Strategy

```javascript
// src/utils/feedCache.js
class FeedCache {
  constructor(ttl = 5 * 60 * 1000) { // 5 minutes
    this.cache = new Map();
    this.ttl = ttl;
  }

  set(key, value) {
    this.cache.set(key, {
      value,
      timestamp: Date.now()
    });
  }

  get(key) {
    const item = this.cache.get(key);
    if (!item) return null;

    if (Date.now() - item.timestamp > this.ttl) {
      this.cache.delete(key);
      return null;
    }

    return item.value;
  }

  clear() {
    this.cache.clear();
  }
}

export const feedCache = new FeedCache();

// Usage in service
export const FeedService = {
  async getFeed(userId, count = 20) {
    const cacheKey = `feed_${userId}_${count}`;
    const cached = feedCache.get(cacheKey);
    
    if (cached) {
      return cached;
    }

    const response = await feedClient.get('/feed', {
      params: { userId, count }
    });
    
    feedCache.set(cacheKey, response.data);
    return response.data;
  }
};
```

### 3. Optimistic UI Updates

```javascript
const handleLike = async (reelId) => {
  // Optimistically update UI
  setReels(prev => prev.map(reel =>
    reel.id === reelId
      ? { ...reel, likes: reel.likes + 1, isLiked: true }
      : reel
  ));

  try {
    // Send to server
    await FeedService.recordInteraction({
      userId,
      reelId,
      type: 'LIKE'
    });
  } catch (error) {
    // Revert on error
    setReels(prev => prev.map(reel =>
      reel.id === reelId
        ? { ...reel, likes: reel.likes - 1, isLiked: false }
        : reel
    ));
    
    toast.error('Failed to like. Please try again.');
  }
};
```

### 4. Watch Time Tracking

```javascript
const VideoPlayer = ({ reel, userId }) => {
  const [watchStartTime, setWatchStartTime] = useState(null);
  const videoRef = useRef(null);

  useEffect(() => {
    const video = videoRef.current;
    if (!video) return;

    const handlePlay = () => {
      setWatchStartTime(Date.now());
    };

    const handlePause = () => {
      if (watchStartTime) {
        const watchTime = Math.floor((Date.now() - watchStartTime) / 1000);
        
        FeedService.recordInteraction({
          userId,
          reelId: reel.id,
          type: 'WATCH_TIME',
          value: watchTime
        });
        
        setWatchStartTime(null);
      }
    };

    video.addEventListener('play', handlePlay);
    video.addEventListener('pause', handlePause);
    video.addEventListener('ended', handlePause);

    return () => {
      video.removeEventListener('play', handlePlay);
      video.removeEventListener('pause', handlePause);
      video.removeEventListener('ended', handlePause);
    };
  }, [watchStartTime, reel.id, userId]);

  return (
    <video
      ref={videoRef}
      src={reel.mediaUrl}
      poster={reel.thumbnailUrl}
      controls
    />
  );
};
```

### 5. Retry Logic with Exponential Backoff

```javascript
const fetchWithRetry = async (fetchFn, maxRetries = 3) => {
  for (let i = 0; i < maxRetries; i++) {
    try {
      return await fetchFn();
    } catch (error) {
      if (i === maxRetries - 1) throw error;
      
      const delay = Math.min(1000 * Math.pow(2, i), 10000);
      await new Promise(resolve => setTimeout(resolve, delay));
    }
  }
};

// Usage
const loadFeed = async () => {
  try {
    const data = await fetchWithRetry(() => 
      FeedService.getFeed(userId, 20)
    );
    setReels(data);
  } catch (error) {
    setError('Failed to load feed after multiple attempts');
  }
};
```

---

## Frontend Code Examples

### TypeScript Types

```typescript
// src/types/feed.ts
export interface Reel {
  id: string;
  title: string;
  description: string;
  creatorId: string;
  views: number;
  likes: number;
  watchTime: number;
  shares: number;
  category: string;
  score: number;
  mediaUrl: string;
  thumbnailUrl: string;
}

export enum InteractionType {
  VIEW = 'VIEW',
  LIKE = 'LIKE',
  SHARE = 'SHARE',
  COMMENT = 'COMMENT',
  WATCH_TIME = 'WATCH_TIME'
}

export interface Interaction {
  userId: string;
  reelId: string;
  type: InteractionType;
  value?: number;
  timestamp?: string;
}

export interface FeedResponse {
  data: Reel[];
  hasMore: boolean;
  cursor?: string;
}
```

### React Hooks

```typescript
// src/hooks/useFeed.ts
import { useState, useEffect, useCallback } from 'react';
import { FeedService } from '../services/feedService';
import { Reel } from '../types/feed';

export const useFeed = (userId: string, count: number = 20) => {
  const [reels, setReels] = useState<Reel[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [refreshing, setRefreshing] = useState(false);

  const loadFeed = useCallback(async () => {
    try {
      setLoading(true);
      const data = await FeedService.getFeed(userId, count);
      setReels(data);
      setError(null);
    } catch (err: any) {
      setError(err.message || 'Failed to load feed');
    } finally {
      setLoading(false);
    }
  }, [userId, count]);

  const refresh = useCallback(async () => {
    try {
      setRefreshing(true);
      const data = await FeedService.getFeed(userId, count);
      setReels(data);
      setError(null);
    } catch (err: any) {
      setError(err.message || 'Failed to refresh feed');
    } finally {
      setRefreshing(false);
    }
  }, [userId, count]);

  useEffect(() => {
    loadFeed();
  }, [loadFeed]);

  return {
    reels,
    loading,
    error,
    refreshing,
    refresh
  };
};
```

### State Management (Redux)

```javascript
// src/store/feedSlice.js
import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import { FeedService } from '../services/feedService';

export const fetchFeed = createAsyncThunk(
  'feed/fetchFeed',
  async ({ userId, count }, { rejectWithValue }) => {
    try {
      const data = await FeedService.getFeed(userId, count);
      return data;
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message);
    }
  }
);

export const recordInteraction = createAsyncThunk(
  'feed/recordInteraction',
  async (interaction, { rejectWithValue }) => {
    try {
      await FeedService.recordInteraction(interaction);
      return interaction;
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message);
    }
  }
);

const feedSlice = createSlice({
  name: 'feed',
  initialState: {
    reels: [],
    loading: false,
    error: null
  },
  reducers: {
    clearFeed: (state) => {
      state.reels = [];
      state.error = null;
    }
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchFeed.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(fetchFeed.fulfilled, (state, action) => {
        state.loading = false;
        state.reels = action.payload;
      })
      .addCase(fetchFeed.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      });
  }
});

export const { clearFeed } = feedSlice.actions;
export default feedSlice.reducer;
```

---

## Troubleshooting

### Common Issues

#### 1. CORS Errors

**Problem:**
```
Access to XMLHttpRequest at 'http://localhost:8083/feed' from origin 
'http://localhost:3000' has been blocked by CORS policy
```

**Solution:**
- Use API Gateway instead of direct service access
- Ensure backend CORS is configured properly
- Check allowed origins in service configuration

#### 2. 401 Unauthorized

**Problem:**
```json
{
  "status": 401,
  "error": "Unauthorized",
  "message": "Invalid or missing JWT token"
}
```

**Solution:**
```javascript
// Verify token is being sent
const config = {
  headers: {
    Authorization: `Bearer ${localStorage.getItem('authToken')}`
  }
};
```

#### 3. Empty Feed Response

**Problem:** Feed returns empty array `[]`

**Possible Causes:**
- User has no category preferences set
- Media service has no content
- ML service is down (fallback returns empty)

**Solution:**
1. Ensure user has category weights set in user-service
2. Check media-service has reels available
3. Verify ML service is running

#### 4. Slow Response Times

**Problem:** Feed takes > 5 seconds to load

**Solution:**
- Reduce `count` parameter (try 10-15 instead of 20)
- Implement client-side caching
- Use loading skeletons for better UX
- Check network tab for slow services

---

## Testing

### Unit Tests

```javascript
// __tests__/feedService.test.js
import { FeedService } from '../services/feedService';
import feedClient from '../api/feedClient';

jest.mock('../api/feedClient');

describe('FeedService', () => {
  afterEach(() => {
    jest.clearAllMocks();
  });

  describe('getFeed', () => {
    it('should fetch feed successfully', async () => {
      const mockData = [{ id: 'reel_1', title: 'Test Reel' }];
      feedClient.get.mockResolvedValue({ data: mockData });

      const result = await FeedService.getFeed('user_123', 20);

      expect(feedClient.get).toHaveBeenCalledWith('/feed', {
        params: { userId: 'user_123', count: 20 }
      });
      expect(result).toEqual(mockData);
    });

    it('should handle errors', async () => {
      const mockError = new Error('Network error');
      feedClient.get.mockRejectedValue(mockError);

      await expect(
        FeedService.getFeed('user_123', 20)
      ).rejects.toThrow('Network error');
    });
  });

  describe('recordInteraction', () => {
    it('should record interaction without throwing', async () => {
      feedClient.post.mockResolvedValue({});

      await expect(
        FeedService.recordInteraction({
          userId: 'user_123',
          reelId: 'reel_456',
          type: 'LIKE'
        })
      ).resolves.not.toThrow();
    });
  });
});
```

### Integration Tests

```javascript
// __tests__/integration/feed.test.js
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import Feed from '../components/Feed';
import { FeedService } from '../services/feedService';

jest.mock('../services/feedService');

describe('Feed Component Integration', () => {
  it('should load and display feed', async () => {
    const mockReels = [
      {
        id: 'reel_1',
        title: 'Test Reel',
        likes: 100
      }
    ];

    FeedService.getFeed.mockResolvedValue(mockReels);

    render(<Feed userId="user_123" />);

    expect(screen.getByText('Loading feed...')).toBeInTheDocument();

    await waitFor(() => {
      expect(screen.getByText('Test Reel')).toBeInTheDocument();
    });
  });

  it('should handle like interaction', async () => {
    const mockReels = [
      {
        id: 'reel_1',
        title: 'Test Reel',
        likes: 100
      }
    ];

    FeedService.getFeed.mockResolvedValue(mockReels);
    FeedService.recordInteraction.mockResolvedValue();

    render(<Feed userId="user_123" />);

    await waitFor(() => {
      expect(screen.getByText('Test Reel')).toBeInTheDocument();
    });

    const likeButton = screen.getByRole('button', { name: /like/i });
    await userEvent.click(likeButton);

    expect(FeedService.recordInteraction).toHaveBeenCalledWith({
      userId: 'user_123',
      reelId: 'reel_1',
      type: 'LIKE'
    });
  });
});
```

---

## Performance Optimization

### 1. Lazy Loading Images

```jsx
const LazyImage = ({ src, alt, placeholder }) => {
  const [imageSrc, setImageSrc] = useState(placeholder);
  const imgRef = useRef();

  useEffect(() => {
    const observer = new IntersectionObserver(
      (entries) => {
        if (entries[0].isIntersecting) {
          setImageSrc(src);
          observer.disconnect();
        }
      },
      { threshold: 0.1 }
    );

    if (imgRef.current) {
      observer.observe(imgRef.current);
    }

    return () => observer.disconnect();
  }, [src]);

  return <img ref={imgRef} src={imageSrc} alt={alt} />;
};
```

### 2. Request Debouncing

```javascript
import { debounce } from 'lodash';

const debouncedRecordView = useCallback(
  debounce((reelId) => {
    FeedService.recordInteraction({
      userId,
      reelId,
      type: 'VIEW'
    });
  }, 1000),
  [userId]
);
```

### 3. Virtual Scrolling

For large feeds, use virtual scrolling:

```bash
npm install react-window
```

```jsx
import { FixedSizeList } from 'react-window';

const VirtualFeed = ({ reels }) => {
  const Row = ({ index, style }) => (
    <div style={style}>
      <ReelCard reel={reels[index]} />
    </div>
  );

  return (
    <FixedSizeList
      height={window.innerHeight}
      itemCount={reels.length}
      itemSize={600}
      width="100%"
    >
      {Row}
    </FixedSizeList>
  );
};
```

---

## API Reference Quick Links

- **OpenAPI Documentation:** `http://localhost:8083/swagger-ui.html`
- **API Docs JSON:** `http://localhost:8083/v3/api-docs`
- **Health Check:** `http://localhost:8083/actuator/health`

---

## Support & Resources

- **Backend Service Docs:** `/feed-service/docs/README.md`
- **Architecture Docs:** `/ARCHITECTURE.md`
- **API Gateway Guide:** `/api-gateway/README.md`

For issues or questions, please contact the backend team or create an issue in the repository.

---

**Last Updated:** November 24, 2025  
**Maintained by:** Backend Team

