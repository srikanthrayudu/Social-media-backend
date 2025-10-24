# Content Generator Testing

This module auto-generates media content metadata and posts multipart/form-data uploads to the media-service `/media/reels` endpoint.

## What it does
- Auto-generate data: random title, description, hashtags, tags, and categories
- Add metadata: creatorId, title, description, hashtags, tags, categoryBoxes
- Randomize hashtags/tags and simulate users/time with optional delay and concurrency
- POST multipart/form-data with a file part and text fields to media-service

## Endpoint Contract (from media-service)
- URL: `POST http://localhost:8082/media/reels`
- multipart/form-data parts:
  - file: binary (video)
  - creatorId: string (required)
  - title: string (required)
  - description: string (optional)
  - hashtags: string[] (optional, can repeat or a single comma-separated string)
  - tags: string[] (optional)
  - categoryBoxes: string[] (optional)
- Response: JSON ReelDto with id, mediaUrl, thumbnailUrl, etc.

## Configuration (application.properties)
- `contentgen.base-url`: Base URL of media-service (default: http://localhost:8082)
- `contentgen.path`: Endpoint path (default: /media/reels)
- `contentgen.count`: Number of uploads to generate (default: 5)
- `contentgen.concurrent`: Concurrent workers (default: 1)
- `contentgen.delay-millis`: Delay between submissions in ms (default: 500)
- `contentgen.sample-file`: Optional path to a valid local MP4 to upload; recommended for local runs
- `contentgen.enabled`: Set to true to auto-run on startup (default: false)
- `contentgen.use-gateway`: Route through API Gateway (default: false)
- `contentgen.gateway-base-url`: API Gateway URL (default: http://localhost:8080)

## How to run

### Option 1: Direct to Media Service (Default)
```cmd
mvnw spring-boot:run
```

### Option 2: Through API Gateway
```cmd
mvnw spring-boot:run -Dspring-boot.run.profiles=gateway
```

Or use the convenience script from the root directory:
```cmd
..\test-generator-gateway.bat
```

### Option 3: With Environment Variables
```cmd
set CONTENTGEN_USE_GATEWAY=true
mvnw spring-boot:run
```

## Local Testing Requirements
1) Start media-service on port 8082 with valid S3/MinIO configuration and ffmpeg/ffprobe available on PATH.
2) If testing through API Gateway, also start the API Gateway on port 8080.
3) In this module, set `contentgen.enabled=true` and optionally `contentgen.sample-file=C:/path/to/sample.mp4` in `src/main/resources/application.properties` or via environment/properties.
4) Launch this Spring Boot app. It will POST uploads to media-service using the configured settings.

## Testing Through API Gateway

To test the API Gateway routing:

1. **Start all required services:**
   ```cmd
   docker-compose up -d
   ```

2. **Run the generator through the gateway:**
   ```cmd
   mvnw spring-boot:run -Dspring-boot.run.profiles=gateway
   ```

3. **Monitor the logs** to see requests going through `http://localhost:8080/media/reels`

## Notes
- If you don't supply a real sample file, the generator uses small random bytes which are not a valid video; media-service may fail thumbnail/duration probing unless you disable/adjust that behavior.
- The module includes a unit test `MediaServiceClientTest` that verifies the multipart request/response parsing using a mocked server.
- When using API Gateway mode, ensure port 8080 is available and the gateway service is running.
- The gateway profile enables debug logging for RestTemplate to help troubleshoot routing issues.

## Troubleshooting

**Connection refused to port 8080:**
- API Gateway is not running
- Check: `curl http://localhost:8080/actuator/health`

**404 Not Found:**
- Media service is not accessible through the gateway
- Check gateway routes in `api-gateway/src/main/resources/application.yml`

**Upload fails:**
- Ensure MinIO and PostgreSQL are running
- Check ffmpeg/ffprobe are available on PATH


