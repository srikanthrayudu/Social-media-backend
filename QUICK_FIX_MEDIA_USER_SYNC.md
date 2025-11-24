# Quick Fix: Media-Service ↔ User-Service Synchronization

## 🎯 Objective

Implement user validation in media-service to prevent orphaned content and enable creator profile enrichment.

**Priority:** 🔴 **P0 - Critical**  
**Estimated Time:** 2-3 days  
**Risk Level:** Low (additive changes, backward compatible)

---

## 📋 Implementation Checklist

### Step 1: Create UserServiceClient in media-service

**File:** `/media-service/src/main/java/com/pm/mediaservice/infrastructure/external/UserServiceClient.java`

```java
package com.pm.mediaservice.infrastructure.external;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.Optional;

@Component
public class UserServiceClient {
    
    private static final Logger log = LoggerFactory.getLogger(UserServiceClient.class);
    
    private final RestTemplate restTemplate;
    private final String userServiceUrl;
    
    public UserServiceClient(
            RestTemplate restTemplate,
            @Value("${services.user-service.url:http://user-service:8081}") String userServiceUrl) {
        this.restTemplate = restTemplate;
        this.userServiceUrl = userServiceUrl;
    }
    
    /**
     * Get user profile for creator enrichment
     */
    public Optional<UserProfileDTO> getUser(String userId) {
        try {
            String url = userServiceUrl + "/users/" + userId;
            UserProfileDTO user = restTemplate.getForObject(url, UserProfileDTO.class);
            log.debug("✅ Fetched user profile: {}", userId);
            return Optional.ofNullable(user);
        } catch (RestClientException e) {
            log.warn("❌ User not found: {}", userId);
            return Optional.empty();
        }
    }
    
    /**
     * Check if user exists (lightweight validation)
     */
    public boolean userExists(String userId) {
        try {
            String url = userServiceUrl + "/users/" + userId + "/exists";
            Boolean exists = restTemplate.getForObject(url, Boolean.class);
            return exists != null && exists;
        } catch (RestClientException e) {
            // Fallback to full user fetch
            return getUser(userId).isPresent();
        }
    }
    
    /**
     * Get user's upload quota information
     */
    public UserQuotaDTO getUserQuota(String userId) {
        try {
            String url = userServiceUrl + "/users/" + userId + "/quota";
            UserQuotaDTO quota = restTemplate.getForObject(url, UserQuotaDTO.class);
            return quota != null ? quota : UserQuotaDTO.defaultQuota();
        } catch (RestClientException e) {
            log.warn("Failed to fetch quota for user {}, using defaults", userId);
            return UserQuotaDTO.defaultQuota();
        }
    }
}
```

---

### Step 2: Create DTOs

**File:** `/media-service/src/main/java/com/pm/mediaservice/infrastructure/external/UserProfileDTO.java`

```java
package com.pm.mediaservice.infrastructure.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class UserProfileDTO {
    private String id;
    private String username;
    private String name;
    private String profilePictureUrl;
    private String bio;
    private boolean verified;
    private boolean active;
    
    // Constructors
    public UserProfileDTO() {}
    
    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getProfilePictureUrl() { return profilePictureUrl; }
    public void setProfilePictureUrl(String url) { this.profilePictureUrl = url; }
    
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    
    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }
    
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
```

**File:** `/media-service/src/main/java/com/pm/mediaservice/infrastructure/external/UserQuotaDTO.java`

```java
package com.pm.mediaservice.infrastructure.external;

public class UserQuotaDTO {
    private long maxVideos;           // Maximum videos allowed
    private long maxStorageBytes;     // Maximum storage in bytes
    private long maxVideoSizeBytes;   // Maximum single video size
    private long currentVideos;       // Current video count
    private long currentStorageBytes; // Current storage used
    
    public static UserQuotaDTO defaultQuota() {
        UserQuotaDTO quota = new UserQuotaDTO();
        quota.maxVideos = 100;
        quota.maxStorageBytes = 10L * 1024 * 1024 * 1024; // 10GB
        quota.maxVideoSizeBytes = 100L * 1024 * 1024;     // 100MB
        quota.currentVideos = 0;
        quota.currentStorageBytes = 0;
        return quota;
    }
    
    public boolean canUpload(long videoSize) {
        return currentVideos < maxVideos 
                && (currentStorageBytes + videoSize) <= maxStorageBytes
                && videoSize <= maxVideoSizeBytes;
    }
    
    // Getters and Setters
    public long getMaxVideos() { return maxVideos; }
    public void setMaxVideos(long maxVideos) { this.maxVideos = maxVideos; }
    
    public long getMaxStorageBytes() { return maxStorageBytes; }
    public void setMaxStorageBytes(long maxStorageBytes) { 
        this.maxStorageBytes = maxStorageBytes; 
    }
    
    public long getMaxVideoSizeBytes() { return maxVideoSizeBytes; }
    public void setMaxVideoSizeBytes(long maxVideoSizeBytes) { 
        this.maxVideoSizeBytes = maxVideoSizeBytes; 
    }
    
    public long getCurrentVideos() { return currentVideos; }
    public void setCurrentVideos(long currentVideos) { 
        this.currentVideos = currentVideos; 
    }
    
    public long getCurrentStorageBytes() { return currentStorageBytes; }
    public void setCurrentStorageBytes(long currentStorageBytes) { 
        this.currentStorageBytes = currentStorageBytes; 
    }
}
```

---

### Step 3: Update MediaController with Validation

**File:** `/media-service/src/main/java/com/pm/mediaservice/presentation/MediaController.java`

```java
// Add field
private final UserServiceClient userServiceClient;

// Update constructor
public MediaController(
        ReelApplicationService applicationService,
        ChunkedUploadService chunkedUploadService,
        UserServiceClient userServiceClient) {
    this.applicationService = applicationService;
    this.chunkedUploadService = chunkedUploadService;
    this.userServiceClient = userServiceClient;
}

// Update upload method
@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
public ResponseEntity<?> upload(
        @RequestPart("file") MultipartFile file,
        @RequestParam("creatorId") @NotBlank String creatorId,
        @RequestParam("title") @NotBlank String title,
        // ... other params
) {
    log.info("Upload request for creator: {}, title: {}", creatorId, title);
    
    // ✅ NEW: Validate creator exists
    if (!userServiceClient.userExists(creatorId)) {
        log.warn("❌ Creator not found: {}", creatorId);
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", "Invalid creator", "creatorId", creatorId));
    }
    
    // ✅ NEW: Check quota
    UserQuotaDTO quota = userServiceClient.getUserQuota(creatorId);
    if (!quota.canUpload(file.getSize())) {
        log.warn("❌ Upload quota exceeded for creator: {}", creatorId);
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                .body(Map.of(
                        "error", "Quota exceeded",
                        "quota", quota,
                        "requestedSize", file.getSize()
                ));
    }
    
    UploadReelCommand command = new UploadReelCommand(
            creatorId, title, description, hashtags, tags, categoryBoxes,
            language, visibility, location
    );
    
    ReelResponse created = applicationService.uploadReel(file, command);
    return ResponseEntity.created(URI.create("/media/reels/" + created.id())).body(created);
}

// Update metadata-only upload
@PostMapping(value = "/metadata", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
public ResponseEntity<?> uploadMetadataOnly(
        @RequestParam("creatorId") @NotBlank String creatorId,
        // ... other params
) {
    log.info("✨ Metadata-only upload for creator: {}", creatorId);
    
    // ✅ NEW: Validate creator exists
    if (!userServiceClient.userExists(creatorId)) {
        log.warn("❌ Creator not found: {}", creatorId);
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", "Invalid creator", "creatorId", creatorId));
    }
    
    UploadReelCommand command = new UploadReelCommand(
            creatorId, title, description, hashtags, tags, categoryBoxes,
            language, visibility, location
    );
    
    ReelResponse created = applicationService.createReelMetadataOnly(
            command, mediaUrl, thumbnailUrl, duration != null ? duration : 60L
    );
    
    return ResponseEntity.created(URI.create("/media/reels/" + created.id())).body(created);
}
```

---

### Step 4: Enrich ReelResponse with Creator Details

**File:** `/media-service/src/main/java/com/pm/mediaservice/application/service/ReelApplicationService.java`

```java
// Add field
private final UserServiceClient userServiceClient;

// Update constructor
public ReelApplicationService(
        ReelDomainService domainService,
        StorageService storageService,
        VideoProcessor videoProcessor,
        ReelRepository repository,
        UserServiceClient userServiceClient) {
    this.domainService = domainService;
    this.storageService = storageService;
    this.videoProcessor = videoProcessor;
    this.repository = repository;
    this.userServiceClient = userServiceClient;
}

// Add creator enrichment method
private ReelResponse enrichWithCreator(ReelResponse response) {
    Optional<UserProfileDTO> creator = userServiceClient.getUser(response.creatorId());
    
    if (creator.isPresent()) {
        UserProfileDTO user = creator.get();
        // Add creator details to response
        return new ReelResponse(
                response.id(),
                response.creatorId(),
                user.getUsername(),           // ✅ NEW
                user.getName(),                // ✅ NEW
                user.getProfilePictureUrl(),   // ✅ NEW
                user.isVerified(),             // ✅ NEW
                response.title(),
                response.description(),
                response.hashtags(),
                response.tags(),
                response.categoryBoxes(),
                response.language(),
                response.visibility(),
                response.location(),
                response.mediaUrl(),
                response.thumbnailUrl(),
                response.duration(),
                response.views(),
                response.likes(),
                response.shares(),
                response.score(),
                response.status(),
                response.createdAt(),
                response.updatedAt()
        );
    }
    
    return response;
}

// Update getReelById to enrich response
public ReelResponse getReelById(Long id) {
    Reel reel = repository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Reel not found: " + id));
    
    ReelResponse response = ReelResponse.from(reel);
    return enrichWithCreator(response);  // ✅ NEW
}

// Update listReels to enrich responses
public List<ReelResponse> listReels(int page, int size) {
    Page<Reel> reels = repository.findAll(PageRequest.of(page, size));
    
    return reels.stream()
            .map(ReelResponse::from)
            .map(this::enrichWithCreator)  // ✅ NEW
            .collect(Collectors.toList());
}
```

---

### Step 5: Update ReelResponse DTO

**File:** `/media-service/src/main/java/com/pm/mediaservice/application/dto/ReelResponse.java`

```java
public record ReelResponse(
    Long id,
    String creatorId,
    String creatorUsername,        // ✅ NEW
    String creatorName,            // ✅ NEW
    String creatorProfilePicture,  // ✅ NEW
    Boolean creatorVerified,       // ✅ NEW
    String title,
    String description,
    List<String> hashtags,
    List<String> tags,
    List<String> categoryBoxes,
    String language,
    String visibility,
    String location,
    String mediaUrl,
    String thumbnailUrl,
    Long duration,
    Long views,
    Long likes,
    Long shares,
    Double score,
    String status,
    String createdAt,
    String updatedAt
) {
    
    public static ReelResponse from(Reel reel) {
        return new ReelResponse(
                reel.getId(),
                reel.getCreatorId(),
                null,  // Will be enriched by service
                null,  // Will be enriched by service
                null,  // Will be enriched by service
                null,  // Will be enriched by service
                reel.getTitle(),
                reel.getDescription(),
                reel.getHashtags(),
                reel.getTags(),
                reel.getCategoryBoxes(),
                reel.getLanguage(),
                reel.getVisibility().name(),
                reel.getLocation(),
                reel.getMediaUrl(),
                reel.getThumbnailUrl(),
                reel.getDuration(),
                reel.getViews(),
                reel.getLikes(),
                reel.getShares(),
                reel.getScore(),
                reel.getStatus().name(),
                reel.getCreatedAt().toString(),
                reel.getUpdatedAt().toString()
        );
    }
}
```

---

### Step 6: Add Configuration

**File:** `/media-service/src/main/resources/application.properties`

```properties
# User Service Integration
services.user-service.url=${USER_SERVICE_URL:http://user-service:8081}

# Upload Quota Settings (defaults if user-service unavailable)
media.quota.default-max-videos=100
media.quota.default-max-storage-gb=10
media.quota.default-max-video-size-mb=100
```

---

### Step 7: Create RestTemplate Bean

**File:** `/media-service/src/main/java/com/pm/mediaservice/config/RestClientConfig.java`

```java
package com.pm.mediaservice.config;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Configuration
public class RestClientConfig {
    
    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder
                .setConnectTimeout(Duration.ofSeconds(2))
                .setReadTimeout(Duration.ofSeconds(5))
                .build();
    }
}
```

---

### Step 8: Add Quota Tracking (Optional Enhancement)

**File:** `/media-service/src/main/java/com/pm/mediaservice/application/service/QuotaService.java`

```java
package com.pm.mediaservice.application.service;

import com.pm.mediaservice.domain.repository.ReelRepository;
import com.pm.mediaservice.infrastructure.external.UserQuotaDTO;
import com.pm.mediaservice.infrastructure.external.UserServiceClient;
import org.springframework.stereotype.Service;

@Service
public class QuotaService {
    
    private final ReelRepository reelRepository;
    private final UserServiceClient userServiceClient;
    
    public QuotaService(ReelRepository reelRepository, UserServiceClient userServiceClient) {
        this.reelRepository = reelRepository;
        this.userServiceClient = userServiceClient;
    }
    
    /**
     * Get current quota status for a creator
     */
    public UserQuotaDTO getQuotaStatus(String creatorId) {
        UserQuotaDTO quota = userServiceClient.getUserQuota(creatorId);
        
        // Update with actual usage from database
        long videoCount = reelRepository.countByCreatorId(creatorId);
        long storageUsed = reelRepository.sumStorageBytesForCreator(creatorId);
        
        quota.setCurrentVideos(videoCount);
        quota.setCurrentStorageBytes(storageUsed);
        
        return quota;
    }
    
    /**
     * Check if creator can upload a video of given size
     */
    public boolean canUpload(String creatorId, long videoSize) {
        UserQuotaDTO quota = getQuotaStatus(creatorId);
        return quota.canUpload(videoSize);
    }
}
```

---

## 🧪 Testing

### Unit Tests

```java
@ExtendWith(MockitoExtension.class)
class MediaControllerTest {
    
    @Mock
    private UserServiceClient userServiceClient;
    
    @Mock
    private ReelApplicationService applicationService;
    
    @InjectMocks
    private MediaController controller;
    
    @Test
    void upload_invalidCreator_returnsForbidden() {
        // Given
        when(userServiceClient.userExists("invalid-user")).thenReturn(false);
        
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.mp4", "video/mp4", new byte[100]);
        
        // When
        ResponseEntity<?> response = controller.upload(
                file, "invalid-user", "Test Video", null, null, null, null, null, null, null);
        
        // Then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        verify(applicationService, never()).uploadReel(any(), any());
    }
    
    @Test
    void upload_quotaExceeded_returnsPayloadTooLarge() {
        // Given
        when(userServiceClient.userExists("user-123")).thenReturn(true);
        
        UserQuotaDTO quota = new UserQuotaDTO();
        quota.setMaxVideoSizeBytes(50);
        quota.setCurrentStorageBytes(900);
        quota.setMaxStorageBytes(1000);
        when(userServiceClient.getUserQuota("user-123")).thenReturn(quota);
        
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.mp4", "video/mp4", new byte[200]);
        
        // When
        ResponseEntity<?> response = controller.upload(
                file, "user-123", "Test Video", null, null, null, null, null, null, null);
        
        // Then
        assertEquals(HttpStatus.PAYLOAD_TOO_LARGE, response.getStatusCode());
        verify(applicationService, never()).uploadReel(any(), any());
    }
}
```

### Integration Test

```bash
#!/bin/bash
# test-media-user-sync.sh

echo "🧪 Testing Media-User Service Sync"

# Test 1: Upload with valid creator
echo "Test 1: Valid creator can upload"
curl -X POST http://localhost:8082/media/reels \
  -F "file=@test-video.mp4" \
  -F "creatorId=1" \
  -F "title=Test Video" \
  -F "categoryBoxes=Tech" \
  -w "\nStatus: %{http_code}\n"

# Test 2: Upload with invalid creator
echo "Test 2: Invalid creator cannot upload"
curl -X POST http://localhost:8082/media/reels \
  -F "file=@test-video.mp4" \
  -F "creatorId=99999" \
  -F "title=Ghost Upload" \
  -w "\nStatus: %{http_code}\n"

# Test 3: Get reel with creator details
echo "Test 3: Reel includes creator details"
curl -X GET http://localhost:8082/media/reels/1 \
  -w "\nStatus: %{http_code}\n" | jq '.creatorUsername, .creatorName'

# Test 4: Check quota status
echo "Test 4: Quota check works"
curl -X GET http://localhost:8082/media/quota/1 \
  -w "\nStatus: %{http_code}\n"
```

---

## 📊 Expected Outcomes

### Before Implementation

```json
// Upload accepted from non-existent creator
POST /media/reels
creatorId: 99999

Response: 201 Created ❌ WRONG!
{
  "id": 123,
  "creatorId": "99999",
  "title": "Ghost Video"
}
```

### After Implementation

```json
// Upload rejected for non-existent creator
POST /media/reels
creatorId: 99999

Response: 403 Forbidden ✅ CORRECT!
{
  "error": "Invalid creator",
  "creatorId": "99999"
}
```

```json
// Reel enriched with creator details
GET /media/reels/123

Response: 200 OK ✅
{
  "id": 123,
  "creatorId": "1",
  "creatorUsername": "johndoe",           // ✅ NEW
  "creatorName": "John Doe",              // ✅ NEW
  "creatorProfilePicture": "https://...", // ✅ NEW
  "creatorVerified": true,                // ✅ NEW
  "title": "Tech Tutorial",
  "views": 1000,
  ...
}
```

---

## 🚀 Deployment Steps

Same as messaging-service deployment (see QUICK_FIX_MESSAGING_USER_SYNC.md)

---

## ✅ Success Criteria

- [ ] No uploads accepted from non-existent creators
- [ ] Quota enforcement works correctly
- [ ] Creator details displayed in all reel responses
- [ ] <100ms p99 user validation latency
- [ ] Quota checks don't impact upload performance
- [ ] Zero production errors after deployment

---

## 🎯 Next Steps

1. Implement webhook for user deletion events
2. Add caching for creator profiles
3. Implement batch creator fetch for list endpoints
4. Add analytics for quota usage trends

---

**Status:** 📝 Ready for Implementation  
**Assignee:** Backend Team  
**Due Date:** Within 3 days

