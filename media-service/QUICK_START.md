# Media Service - Quick Reference Guide

## 🚀 Quick Start

### Running the Service

```bash
cd media-service
./mvnw spring-boot:run
```

Access points:
- **Service**: http://localhost:8082
- **API Docs**: http://localhost:8082/swagger-ui.html  
- **Health**: http://localhost:8082/actuator/health
- **Via Gateway**: http://localhost:8080/media/reels

---

## 📡 API Endpoints

### Upload Video (Standard)
```bash
curl -X POST http://localhost:8080/media/reels \
  -F "file=@video.mp4" \
  -F "creatorId=user123" \
  -F "title=My Amazing Video" \
  -F "description=Check this out!" \
  -F "hashtags=tech" \
  -F "hashtags=coding" \
  -F "categoryBoxes=Technology" \
  -F "visibility=PUBLIC"
```

### Get Reel
```bash
curl http://localhost:8080/media/reels/1
```

### List Reels
```bash
# All reels (paginated)
curl "http://localhost:8080/media/reels?page=0&size=20"

# By creator
curl "http://localhost:8080/media/reels?creatorId=user123&page=0&size=20"

# By category
curl "http://localhost:8080/media/reels?category=Technology&page=0&size=20"
```

### Search Reels
```bash
curl "http://localhost:8080/media/reels/search?q=coding+tutorial&page=0&size=20"
```

### Get Trending
```bash
curl "http://localhost:8080/media/reels/trending?limit=20"
```

### Record Interaction
```bash
# Record a view
curl -X POST "http://localhost:8080/media/reels/1/interaction?type=VIEW"

# Record a like
curl -X POST "http://localhost:8080/media/reels/1/interaction?type=LIKE"

# Record a share
curl -X POST "http://localhost:8080/media/reels/1/interaction?type=SHARE"
```

### Get Analytics
```bash
curl http://localhost:8080/media/reels/1/analytics
```

---

## 📦 Chunked Upload (for large files)

### 1. Initialize Upload
```bash
curl -X POST "http://localhost:8080/media/reels/upload/init" \
  -d "creatorId=user123" \
  -d "fileName=large-video.mp4" \
  -d "totalSize=104857600" \
  -d "totalChunks=20"
```

Response:
```json
{
  "uploadId": "uuid-here",
  "message": "Upload session initialized"
}
```

### 2. Upload Chunks
```bash
# Upload chunk 1
curl -X POST "http://localhost:8080/media/reels/upload/{uploadId}/chunk?chunkNumber=1" \
  -F "chunk=@chunk1.bin"

# Upload chunk 2
curl -X POST "http://localhost:8080/media/reels/upload/{uploadId}/chunk?chunkNumber=2" \
  -F "chunk=@chunk2.bin"
```

### 3. Check Progress
```bash
curl http://localhost:8080/media/reels/upload/{uploadId}/progress
```

Response:
```json
{
  "uploadId": "uuid-here",
  "progress": 50,
  "uploaded": 52428800,
  "total": 104857600,
  "chunksReceived": 10,
  "totalChunks": 20,
  "status": "IN_PROGRESS"
}
```

### 4. Complete Upload
```bash
curl -X POST "http://localhost:8080/media/reels/upload/{uploadId}/complete" \
  -d "creatorId=user123" \
  -d "title=Large Video" \
  -d "description=Uploaded in chunks"
```

### 5. Cancel Upload (if needed)
```bash
curl -X DELETE http://localhost:8080/media/reels/upload/{uploadId}
```

---

## 🎨 Frontend Integration

### React/TypeScript Example

```typescript
import { mediaService } from './services/mediaService';

// Upload video with progress tracking
const uploadVideo = async (file: File, metadata: any) => {
  const result = await mediaService.uploadReel(
    {
      file,
      creatorId: 'user123',
      title: metadata.title,
      description: metadata.description,
      hashtags: metadata.hashtags,
      categoryBoxes: [metadata.category]
    },
    (progress) => {
      console.log(`Upload progress: ${progress}%`);
      setUploadProgress(progress);
    }
  );
  
  console.log('Uploaded:', result);
};

// Get trending reels
const trending = await mediaService.getTrending(20);

// Search reels
const results = await mediaService.searchReels('coding tutorial');

// Record like
await mediaService.recordInteraction(reelId, 'LIKE');
```

---

## 📊 Response Format

### ReelResponse
```json
{
  "id": 1,
  "creatorId": "user123",
  "title": "My Video",
  "description": "Description here",
  "videoUrl": "https://cdn.example.com/media/1.mp4",
  "thumbnailUrl": "https://cdn.example.com/thumbs/1.jpg",
  "duration": 45,
  "hashtags": ["tech", "coding"],
  "tags": ["tutorial"],
  "categoryBoxes": ["Technology"],
  "language": "en",
  "visibility": "PUBLIC",
  "location": "New York",
  "uploadTimestamp": "2025-11-24T10:30:00Z",
  "viewCount": 1000,
  "likeCount": 150,
  "shareCount": 25,
  "score": 2375.0
}
```

### Analytics Response
```json
{
  "id": 1,
  "title": "My Video",
  "creatorId": "user123",
  "viewCount": 1000,
  "likeCount": 150,
  "shareCount": 25,
  "engagementScore": 2375.0,
  "engagementRate": "17.50%",
  "uploadTimestamp": "2025-11-24T10:30:00Z",
  "duration": 45,
  "visibility": "PUBLIC"
}
```

---

## ⚙️ Configuration

### Key Properties

```properties
# Video Upload Limits
media.upload.max-file-size=104857600        # 100MB
media.upload.max-duration=300               # 5 minutes
media.upload.allowed-formats=mp4,mov,avi,mkv,webm

# Multipart Upload
spring.servlet.multipart.max-file-size=100MB
spring.servlet.multipart.max-request-size=100MB

# Redis Cache
spring.data.redis.host=localhost
spring.data.redis.port=6379

# Storage
media.s3.simulate=true                      # Use local storage
media.cdn.base-url=https://cdn.example.com
```

---

## 🐳 Docker Deployment

```yaml
services:
  media-service:
    image: media-service:latest
    ports:
      - "8082:8082"
    environment:
      - EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://eureka-server:8761/eureka/
      - SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/mediadb
      - REDIS_HOST=redis
      - RABBITMQ_HOST=rabbitmq
    depends_on:
      - postgres
      - redis
      - rabbitmq
      - eureka-server
```

---

## 🧪 Testing

### Generate Demo Data
```bash
curl -X POST "http://localhost:8080/media/reels/autogen?count=50"
```

### Health Check
```bash
curl http://localhost:8082/actuator/health
```

Response:
```json
{
  "status": "UP",
  "components": {
    "db": { "status": "UP" },
    "diskSpace": { "status": "UP" },
    "redis": { "status": "UP" },
    "storage": { "status": "UP" }
  }
}
```

---

## 📈 Performance Tips

1. **Use chunked upload for files > 50MB**
2. **Enable Redis caching** for faster reads
3. **Use CDN** for video delivery
4. **Implement pagination** in frontend
5. **Record views asynchronously**

---

## 🔧 Troubleshooting

### Upload fails with 413
- Check `spring.servlet.multipart.max-file-size`
- Check nginx/proxy max body size

### Slow video processing
- Check FFmpeg installation
- Consider async processing with RabbitMQ

### Cache not working
- Check Redis connection
- Verify cache configuration

---

## 📚 Documentation

- **Full API Guide**: `/FRONTEND_INTEGRATION_GUIDE.md`
- **Implementation Summary**: `/INDUSTRY_LEVEL_SUMMARY.md`
- **Swagger UI**: `http://localhost:8082/swagger-ui.html`

---

## 🎯 Key Features

✅ Standard & Chunked Upload  
✅ Automatic Thumbnail Generation  
✅ Video Validation  
✅ Search & Discovery  
✅ Analytics Dashboard  
✅ Caching (Redis)  
✅ Rate Limiting  
✅ CORS Support  
✅ Health Monitoring  
✅ Prometheus Metrics  

---

**Version**: 1.0.0-PRODUCTION  
**Port**: 8082  
**Status**: ✅ Ready for Production

