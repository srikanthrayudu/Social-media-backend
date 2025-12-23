# MinIO Signed URLs Implementation Guide

## Overview

This media service now generates **presigned URLs** for all media content (reels, thumbnails, and post images) stored in MinIO. This allows you to keep your MinIO buckets private while still providing secure, time-limited access to media files from the frontend.

## What Changed

### 1. Storage Service Enhancement

**New Methods Added:**
- `generatePresignedUrl(String objectUrl, int expirationMinutes)` - Generate signed URL from a full object URL
- `generatePresignedUrl(String bucketName, String objectKey, int expirationMinutes)` - Generate signed URL from bucket and key

### 2. Mapper Updates

**ReelApplicationMapper:**
- Added `toResponseWithSignedUrls()` method that generates signed URLs for `mediaUrl` and `thumbnailUrl`
- Original `toResponse()` method still available for internal use

**PostMapper:**
- Added `toResponseWithSignedUrls()` method that generates signed URLs for all `imageUrls`
- Original `toResponse()` method still available for internal use

### 3. Service Updates

**ReelApplicationService:**
All methods that return `ReelResponse` now use signed URLs:
- `uploadReel()` - Returns newly uploaded reel with signed URLs
- `createReelMetadataOnly()` - Returns metadata-only reel with signed URLs
- `getReelById()` - Returns single reel with signed URLs
- `listReels()` - Returns list of reels with signed URLs
- `listReelsByCategory()` - Returns category-filtered reels with signed URLs
- `listReelsByCreator()` - Returns creator's reels with signed URLs
- `searchReels()` - Returns search results with signed URLs
- `getTrendingReels()` - Returns trending reels with signed URLs

**PostApplicationService:**
All methods that return `PostResponse` now use signed URLs:
- `createTextPost()` - Returns newly created text post
- `createImagePost()` - Returns newly created image post with signed URLs
- `getPostById()` - Returns single post with signed URLs
- `getPostsFeed()` - Returns feed of posts with signed URLs
- `getPostsByCreator()` - Returns creator's posts with signed URLs
- `updatePost()` - Returns updated post with signed URLs

## Configuration

### URL Expiration Time

Currently set to **60 minutes** by default. You can adjust this in the service methods if needed:

```java
// Change 60 to your desired expiration in minutes
return ReelApplicationMapper.toResponseWithSignedUrls(reel, storageService, 60);
```

### MinIO Configuration

Ensure your `application.yml` or `application.properties` has the following MinIO settings:

```yaml
media:
  s3:
    simulate: false  # Set to false to use real MinIO
    endpoint: http://minio:9000  # Your MinIO endpoint
    access-key: ${MINIO_ACCESS_KEY}
    secret-key: ${MINIO_SECRET_KEY}
    bucket-name: media-files
    posts-bucket-name: post-files
    region: us-east-1
```

### Environment Variables

Set these environment variables when running the service:

```bash
export MINIO_ACCESS_KEY=your_access_key
export MINIO_SECRET_KEY=your_secret_key
```

## How Signed URLs Work

1. **Upload**: When media is uploaded, the raw MinIO URL is stored in the database (e.g., `http://minio:9000/media-files/media/123/video.mp4`)

2. **Retrieval**: When the API returns media metadata, it automatically generates a presigned URL using AWS S3 Presigner

3. **Frontend Access**: The frontend receives a signed URL with query parameters like:
   ```
   http://minio:9000/media-files/media/123/video.mp4?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Date=...&X-Amz-Expires=3600&X-Amz-Signature=...
   ```

4. **Expiration**: The URL is valid for 60 minutes (3600 seconds) and then expires

5. **Security**: MinIO validates the signature and expiration before serving the file

### 💰 Important: No AWS Costs!

**You are NOT using AWS S3!** You're using MinIO (self-hosted).
- AWS SDK is just a free, open-source library
- Signing happens locally (no AWS API calls)
- MinIO is free and runs on your infrastructure
- No AWS account or charges required! ✅

## Frontend Integration

### Example Response (Before)

```json
{
  "id": 1,
  "title": "My Reel",
  "mediaUrl": "http://minio:9000/media-files/media/1/video.mp4",
  "thumbnailUrl": "http://minio:9000/media-files/thumbs/1/thumb.jpg"
}
```

### Example Response (After - with Signed URLs)

```json
{
  "id": 1,
  "title": "My Reel",
  "mediaUrl": "http://minio:9000/media-files/media/1/video.mp4?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Date=20251223T035721Z&X-Amz-Expires=3600&X-Amz-Credential=...&X-Amz-Signature=...",
  "thumbnailUrl": "http://minio:9000/media-files/thumbs/1/thumb.jpg?X-Amz-Algorithm=AWS4-HMAC-SHA256&..."
}
```

### Frontend Usage

Simply use the URLs directly in your video/image tags:

```html
<!-- Video -->
<video src="${reel.mediaUrl}" poster="${reel.thumbnailUrl}" controls></video>

<!-- Image -->
<img src="${post.imageUrls[0]}" alt="Post image" />
```

**Note**: URLs expire after 60 minutes. If users keep the same page open for longer, you may need to:
- Refresh the feed/data periodically
- Implement URL refresh logic in the frontend
- Increase the expiration time if needed

## Testing

### Test MinIO Connectivity

```bash
curl http://localhost:9000/minio/health/live
```

### Test Signed URL Generation

1. Upload a reel or post with an image
2. Fetch the reel/post via API
3. Copy the signed URL from the response
4. Try accessing it directly in a browser - it should work
5. Wait 60+ minutes and try again - it should return 403 Forbidden

## Benefits

✅ **Security**: MinIO buckets can be kept private
✅ **Access Control**: Only authenticated users can get signed URLs
✅ **Time-Limited**: URLs expire automatically
✅ **Transparent**: No frontend code changes needed
✅ **Scalable**: AWS SDK handles all the signing logic

## Troubleshooting

### Issue: URLs don't work / 403 Forbidden

**Possible causes:**
1. MinIO credentials are incorrect
2. MinIO is not accessible from the network
3. Clock skew between service and MinIO (check system time)
4. URL has expired

**Solutions:**
- Verify MinIO credentials in configuration
- Check MinIO health endpoint
- Ensure system clocks are synchronized (use NTP)
- Try with a longer expiration time for testing

### Issue: URLs work but videos don't play

**Possible causes:**
1. CORS not configured properly in MinIO
2. Network firewall blocking video streaming
3. Video codec not supported by browser

**Solutions:**
- Configure MinIO CORS policy
- Check network/firewall rules
- Verify video format (MP4 with H.264 codec recommended)

### Issue: Performance degradation

**Possible causes:**
1. Too many signature generation operations
2. MinIO endpoint latency

**Solutions:**
- Consider caching signed URLs (with appropriate TTL)
- Use a CDN in front of MinIO for production
- Monitor MinIO performance metrics

## Production Recommendations

1. **Use HTTPS**: Configure MinIO with TLS/SSL certificates
2. **Use CDN**: Put CloudFront or another CDN in front of MinIO
3. **Shorter Expiration**: Use 15-30 minutes for better security
4. **Monitor Usage**: Track presigned URL generation metrics
5. **Bucket Policy**: Ensure buckets are private, not public
6. **Network Isolation**: Run MinIO in a private network

## See Also

- [AWS S3 Presigner Documentation](https://docs.aws.amazon.com/AmazonS3/latest/userguide/ShareObjectPreSignedURL.html)
- [MinIO Documentation](https://min.io/docs/minio/linux/index.html)
- [MinIO Security Best Practices](https://min.io/docs/minio/linux/operations/concepts/security.html)

