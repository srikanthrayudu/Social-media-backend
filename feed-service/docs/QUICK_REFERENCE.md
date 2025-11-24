# Feed Service - Quick Reference Card

## 🚀 Quick Start

### Base URL
```
Local: http://localhost:8083
Gateway: http://localhost:8080/feed-service
```

### Authentication
```javascript
headers: {
  'Authorization': 'Bearer <JWT_TOKEN>'
}
```

---

## 📡 API Endpoints

### 1. Get Feed
```http
GET /feed?userId={userId}&count={count}
```
**Returns:** Array of personalized reels

### 2. Get Recommendations
```http
GET /recommend?userId={userId}&count={count}
```
**Returns:** Array of recommended reels

### 3. Record Interaction
```http
POST /interaction
Content-Type: application/json

{
  "userId": "user_123",
  "reelId": "reel_789",
  "type": "LIKE|VIEW|SHARE|COMMENT|WATCH_TIME",
  "value": 45,
  "timestamp": "2025-11-24T10:15:30Z"
}
```
**Returns:** 202 Accepted

---

## 📦 Response Format

### Reel Object
```json
{
  "id": "reel_789",
  "title": "Amazing Content",
  "description": "Description here",
  "creatorId": "user_456",
  "views": 15420,
  "likes": 1234,
  "watchTime": 8765,
  "shares": 89,
  "category": "Tech|Music|Sports|Comedy|News",
  "score": 0.8734,
  "mediaUrl": "https://cdn.example.com/video.mp4",
  "thumbnailUrl": "https://cdn.example.com/thumb.jpg"
}
```

### Error Response
```json
{
  "timestamp": "2025-11-24T10:15:30Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Error details",
  "path": "/feed"
}
```

---

## 🔧 JavaScript/TypeScript Example

```javascript
import axios from 'axios';

const feedClient = axios.create({
  baseURL: 'http://localhost:8083',
  headers: {
    'Authorization': `Bearer ${token}`
  }
});

// Get Feed
const feed = await feedClient.get('/feed', {
  params: { userId: 'user_123', count: 20 }
});

// Record Like
await feedClient.post('/interaction', {
  userId: 'user_123',
  reelId: 'reel_789',
  type: 'LIKE'
});
```

---

## 🐛 Common Errors

| Code | Issue | Solution |
|------|-------|----------|
| 400 | Bad Request | Check parameters |
| 401 | Unauthorized | Verify JWT token |
| 429 | Rate Limited | Slow down requests |
| 500 | Server Error | Retry with backoff |
| 502 | Bad Gateway | Service unavailable |

---

## ⚙️ Configuration

### Environment Variables
```bash
FEED_ML_BASE_URL=http://ml-model:5000
FEED_USER_SERVICE_NAME=user-service
FEED_MEDIA_SERVICE_NAME=media-service
EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://eureka:8761/eureka/
```

---

## 📊 Monitoring

### Health Check
```
GET /actuator/health
```

### Metrics
```
GET /actuator/metrics
GET /actuator/prometheus
```

### Swagger UI
```
http://localhost:8083/swagger-ui.html
```

---

## 💡 Best Practices

1. **Always use API Gateway** in production
2. **Cache feed responses** (5min TTL recommended)
3. **Use pagination** (default: 20 items)
4. **Implement retry logic** with exponential backoff
5. **Track watch time** for better recommendations
6. **Handle errors gracefully** - don't block UI
7. **Use optimistic updates** for interactions

---

## 🎯 Performance Tips

- **Lazy load** images and videos
- **Virtual scrolling** for long feeds
- **Debounce** interaction events
- **Prefetch** next page of content
- **Compress** images appropriately

---

## 📚 Documentation Links

- **Full Integration Guide:** `/feed-service/docs/FRONTEND_INTEGRATION_GUIDE.md`
- **Industry Standards:** `/feed-service/docs/INDUSTRY_STANDARDS_SUMMARY.md`
- **Service README:** `/feed-service/docs/README.md`
- **API Docs:** `/swagger-ui.html`

---

**Need Help?** Check the full documentation or contact the backend team.

