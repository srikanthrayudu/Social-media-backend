# Quick Start Guide - Media, Messaging & ML Services with RabbitMQ

**Last Updated:** November 25, 2025

---

## ✅ Build Status

| Service | Status | JAR Size | Build Time |
|---------|--------|----------|------------|
| **media-service** | ✅ SUCCESS | 775 MB | 11.6s |
| **messaging-service** | ✅ SUCCESS | 61 MB | 2.2s |
| **ml-model** | ✅ READY | Python | N/A |

---

## 🚀 Quick Start - Docker Compose

### Start All Services with RabbitMQ

```bash
cd /home/srikanth/startup/social-backend

# Start RabbitMQ + Media Service
docker-compose -f docker-compose.local.yml up -d rabbitmq media-service

# Start Messaging Service
docker-compose -f docker-compose.local.yml up -d messaging-service

# Start ML Model
docker-compose -f docker-compose.local.yml up -d ml-model

# Or start all at once
docker-compose -f docker-compose.local.yml up -d
```

### Check Service Health

```bash
# RabbitMQ
curl http://localhost:15672/api/overview

# Media Service
curl http://localhost:8082/actuator/health

# Messaging Service
curl http://localhost:8084/actuator/health

# ML Model
curl http://localhost:5000/health
```

---

## 📊 RabbitMQ Management UI

**Access the RabbitMQ dashboard:**

```
URL: http://localhost:15672
Username: guest
Password: guest
```

**What you can do:**
- ✅ View queue stats (depth, consumers, message rates)
- ✅ Monitor exchanges and bindings
- ✅ Publish test messages manually
- ✅ View connections and channels
- ✅ Set up policies and alerts

---

## 🔧 Rebuild Services Locally

### Build Media Service

```bash
cd /home/srikanth/startup/social-backend/media-service
mvn clean package -DskipTests
```

**Output:** `target/media-service-0.0.1-SNAPSHOT.jar` (775 MB)

### Build Messaging Service

```bash
cd /home/srikanth/startup/social-backend/messaging-service
mvn clean package -DskipTests
```

**Output:** `target/messaging-service-0.0.1-SNAPSHOT.jar` (61 MB)

### Build ML Model (Docker only)

```bash
cd /home/srikanth/startup/social-backend/ml-model
docker build -t ml-model:latest .
```

---

## 🧪 Test RabbitMQ Integration

### 1. Check RabbitMQ Queues

```bash
# List all queues
curl -u guest:guest http://localhost:15672/api/queues

# Check specific queue
curl -u guest:guest http://localhost:15672/api/queues/%2F/media.video.processing
```

### 2. Publish Test Message via API

```bash
# Publish to exchange
curl -u guest:guest -H "content-type:application/json" \
  -X POST http://localhost:15672/api/exchanges/%2F/media.exchange/publish \
  -d '{
    "properties":{},
    "routing_key":"media.video.process",
    "payload":"{\"reelId\":\"123\",\"videoUrl\":\"https://example.com/video.mp4\",\"creatorId\":\"user1\",\"duration\":120,\"category\":\"entertainment\"}",
    "payload_encoding":"string"
  }'
```

### 3. Check Media Service Logs

```bash
# Docker logs
docker logs media-service -f

# Look for:
# "Received video processing message: VideoProcessingMessage{reelId='123'..."
```

---

## 📁 RabbitMQ Architecture in Media Service

### Queues Created

| Queue Name | Purpose | Consumer |
|------------|---------|----------|
| `media.video.processing` | Video transcoding jobs | VideoProcessingListener |
| `media.thumbnail.generation` | Thumbnail extraction | ThumbnailProcessingListener |
| `media.processed` | Completion events | ML-Model, Feed-Service (future) |

### Exchange

- **Name:** `media.exchange`
- **Type:** DirectExchange
- **Routing Keys:**
  - `media.video.process` → `media.video.processing` queue
  - `media.thumbnail.generate` → `media.thumbnail.generation` queue
  - `media.processed` → `media.processed` queue

### Message Flow

```
Upload Video
    ↓
Media Controller
    ↓
Save to MinIO/S3
    ↓
MediaMessagePublisher.publishVideoProcessingMessage()
    ↓
[RabbitMQ Exchange: media.exchange]
    ↓
[Queue: media.video.processing]
    ↓
VideoProcessingListener.handleVideoProcessing()
    ↓
Process Video (transcode, extract metadata)
    ↓
MediaMessagePublisher.publishMediaProcessedEvent()
    ↓
[Queue: media.processed]
    ↓
ML-Model / Feed-Service (consume event)
```

---

## 🔍 Monitoring & Debugging

### View Queue Stats in Real-Time

```bash
watch -n 2 'curl -s -u guest:guest http://localhost:15672/api/queues | jq ".[] | {name: .name, messages: .messages, consumers: .consumers}"'
```

### Check Message Rates

```bash
curl -s -u guest:guest http://localhost:15672/api/queues/%2F/media.video.processing | jq '.message_stats'
```

### View Consumer Details

```bash
curl -s -u guest:guest http://localhost:15672/api/consumers | jq '.[] | select(.queue.name == "media.video.processing")'
```

### Check RabbitMQ Connection from Media Service

```bash
docker exec -it media-service sh
# Inside container:
curl rabbitmq:15672/api/overview
```

---

## 🐛 Troubleshooting

### Issue: Media Service Can't Connect to RabbitMQ

**Solution:**
```bash
# Check RabbitMQ is running
docker ps | grep rabbitmq

# Check media-service environment
docker exec -it media-service env | grep RABBIT

# Should show:
# RABBITMQ_HOST=rabbitmq
# RABBITMQ_PORT=5672
# RABBITMQ_USERNAME=guest
# RABBITMQ_PASSWORD=guest

# Restart with dependency check
docker-compose -f docker-compose.local.yml down
docker-compose -f docker-compose.local.yml up -d rabbitmq
docker-compose -f docker-compose.local.yml up -d media-service
```

### Issue: Messages Not Being Consumed

**Solution:**
```bash
# Check listeners are active
docker logs media-service 2>&1 | grep "RabbitListener"

# Check consumer count on queue
curl -s -u guest:guest http://localhost:15672/api/queues/%2F/media.video.processing | jq '.consumers'

# Should be > 0 (3-10 concurrent consumers configured)
```

### Issue: Messages Piling Up in Queue

**Solution:**
```bash
# Check queue depth
curl -s -u guest:guest http://localhost:15672/api/queues/%2F/media.video.processing | jq '.messages'

# Scale up consumers (add more media-service containers)
docker-compose -f docker-compose.local.yml up -d --scale media-service=3

# Or purge queue (use with caution!)
curl -u guest:guest -X DELETE http://localhost:15672/api/queues/%2F/media.video.processing/contents
```

---

## 🎯 Testing Complete Flow

### 1. Start Services

```bash
cd /home/srikanth/startup/social-backend
docker-compose -f docker-compose.local.yml up -d rabbitmq postgres-media minio media-service
```

### 2. Upload a Video

```bash
curl -X POST http://localhost:8082/api/media/upload \
  -H "Content-Type: multipart/form-data" \
  -F "file=@/path/to/test-video.mp4" \
  -F "creatorId=user123" \
  -F "category=entertainment"
```

### 3. Watch RabbitMQ Process It

```bash
# Open RabbitMQ UI
firefox http://localhost:15672 &

# Watch media-service logs
docker logs media-service -f

# Should see:
# "Publishing video processing message for reelId: xxx"
# "Received video processing message: VideoProcessingMessage{...}"
# "Starting video processing for reelId: xxx"
# "Completed video processing for reelId: xxx"
```

---

## 🔄 Environment Variables

### Media Service RabbitMQ Config

**Local (docker-compose.local.yml):**
```yaml
RABBITMQ_HOST=rabbitmq
RABBITMQ_PORT=5672
RABBITMQ_USERNAME=guest
RABBITMQ_PASSWORD=guest
```

**Production Override:**
```bash
export RABBITMQ_HOST=production-rabbitmq.example.com
export RABBITMQ_PORT=5672
export RABBITMQ_USERNAME=admin
export RABBITMQ_PASSWORD=strong-password-here
```

---

## 📚 Key Files Reference

| File | Purpose |
|------|---------|
| `media-service/src/main/java/com/pm/mediaservice/config/RabbitMQConfig.java` | Queue/Exchange configuration |
| `media-service/src/main/java/com/pm/mediaservice/infrastructure/messaging/MediaMessagePublisher.java` | Publishes messages |
| `media-service/src/main/java/com/pm/mediaservice/infrastructure/processing/VideoProcessingListener.java` | Consumes video processing messages |
| `media-service/src/main/java/com/pm/mediaservice/infrastructure/processing/ThumbnailProcessingListener.java` | Consumes thumbnail generation messages |
| `media-service/src/main/resources/application.properties` | RabbitMQ connection properties |
| `docker-compose.local.yml` | RabbitMQ container definition |

---

## 🎓 Next Steps

### Add to Your Controller

```java
@Autowired
private MediaMessagePublisher messagePublisher;

@PostMapping("/upload")
public ResponseEntity<?> uploadVideo(@RequestParam MultipartFile file) {
    // Save to storage
    String url = storageService.save(file);
    
    // Trigger async processing
    messagePublisher.publishVideoProcessingMessage(
        new VideoProcessingMessage(reelId, url, userId, duration, category)
    );
    
    return ResponseEntity.ok("Upload started");
}
```

### Monitor in Production

```bash
# Set up Prometheus metrics
# Add to media-service pom.xml (already present):
# spring-boot-starter-actuator
# micrometer-registry-prometheus

# Access metrics
curl http://localhost:8082/actuator/prometheus | grep rabbitmq
```

---

## ✅ Summary

- ✅ **Media Service:** Built successfully with RabbitMQ support (775 MB JAR)
- ✅ **Messaging Service:** Built successfully (61 MB JAR) - Uses WebSocket, not RabbitMQ
- ✅ **ML Model:** Ready to run (Python/FastAPI) - Uses HTTP, can add RabbitMQ later
- ✅ **RabbitMQ:** Configured and ready at ports 5672 (AMQP) and 15672 (Management UI)

**Your services are ready for deployment!** 🚀

