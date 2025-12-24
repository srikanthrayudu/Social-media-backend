package com.pm.mediaservice.application.service;

import com.pm.mediaservice.application.dto.RecordInteractionCommand;
import com.pm.mediaservice.application.dto.ReelResponse;
import com.pm.mediaservice.application.dto.UploadReelCommand;
import com.pm.mediaservice.application.mapper.ReelApplicationMapper;
import com.pm.mediaservice.domain.category.ContentCategory;
import com.pm.mediaservice.domain.model.ReelAggregate;
import com.pm.mediaservice.domain.repository.IReelRepository;
import com.pm.mediaservice.domain.service.ReelDomainService;
import com.pm.mediaservice.infrastructure.exception.NotFoundException;
import com.pm.mediaservice.infrastructure.external.UserServiceClient;
import com.pm.mediaservice.infrastructure.storage.IStorageService;
import com.pm.mediaservice.infrastructure.storage.IThumbnailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * Application Service - Orchestrates use cases
 * This is the main entry point for business operations
 */
@Service
public class ReelApplicationService {

    private static final Logger log = LoggerFactory.getLogger(ReelApplicationService.class);

    private final IReelRepository reelRepository;
    private final ReelDomainService domainService;
    private final IStorageService storageService;
    private final IThumbnailService thumbnailService;
    private final UserServiceClient userServiceClient;

    public ReelApplicationService(IReelRepository reelRepository,
                                  ReelDomainService domainService,
                                  IStorageService storageService,
                                  IThumbnailService thumbnailService,
                                  UserServiceClient userServiceClient) {
        this.reelRepository = reelRepository;
        this.domainService = domainService;
        this.storageService = storageService;
        this.thumbnailService = thumbnailService;
        this.userServiceClient = userServiceClient;
    }

    /**
     * Use Case: Upload a new reel
     */
    @Transactional
    public ReelResponse uploadReel(MultipartFile file, UploadReelCommand command) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Video file is required");
        }

        try {
            List<String> hashtags = normalizeList(command.hashtags());
            List<String> tags = normalizeList(command.tags());
            List<String> categoryBoxes = normalizeList(command.categoryBoxes());

            ReelAggregate reel = ReelAggregate.createNew(
                    command.userId(),
                    command.title(),
                    command.description(),
                    hashtags,
                    tags,
                    categoryBoxes,
                    command.language(),
                    command.visibility(),
                    command.location()
            );

            reel = reelRepository.save(reel);

            String originalName = file.getOriginalFilename() != null ?
                    file.getOriginalFilename() : "video.mp4";
            String contentType = file.getContentType() != null ?
                    file.getContentType() : MediaType.APPLICATION_OCTET_STREAM_VALUE;

            Path tmpVideo = Files.createTempFile("upload-", "-" + originalName);
            file.transferTo(tmpVideo);

            long duration = 0L;
            try {
                duration = thumbnailService.probeDurationSeconds(tmpVideo);
            } catch (Exception e) {
                log.warn("Failed to probe duration: {}", e.getMessage());
            }

            String mediaUrl = storageService.uploadFile("media/" + reel.getId(), tmpVideo, contentType);

            long atSec = duration > 2 ? Math.max(1, duration / 3) : 1;
            Path thumb = thumbnailService.generateThumbnail(tmpVideo, atSec);
            String thumbUrl = storageService.uploadFile("thumbs/" + reel.getId(), thumb, MediaType.IMAGE_JPEG_VALUE);

            reel.markAsReady(mediaUrl, thumbUrl, duration);
            reel = reelRepository.save(reel);

            Files.deleteIfExists(tmpVideo);
            Files.deleteIfExists(thumb);

            // Increment reel count in user-service
            try {
                userServiceClient.incrementReelCount(command.userId());
                log.info("✅ Incremented reel count for user {}", command.userId());
            } catch (Exception e) {
                log.warn("⚠️ Failed to increment reel count in user-service: {}", e.getMessage());
                // Don't fail the upload if count increment fails
            }

            return ReelApplicationMapper.toResponse(reel);
        } catch (Exception ex) {
            log.error("Upload failed: {}", ex.getMessage(), ex);
            throw new RuntimeException("Failed to upload reel", ex);
        }
    }

    /**
     * Use Case: Create reel with metadata only - reuse existing video URLs
     * This saves storage by allowing multiple reels to reference the same video file in MinIO
     */
    @Transactional
    public ReelResponse createReelMetadataOnly(UploadReelCommand command,
                                                String mediaUrl,
                                                String thumbnailUrl,
                                                Long durationSeconds) {
        log.info("✨ Creating metadata-only reel: title={}, mediaUrl={}", command.title(), mediaUrl);

        List<String> hashtags = normalizeList(command.hashtags());
        List<String> tags = normalizeList(command.tags());
        List<String> categoryBoxes = normalizeList(command.categoryBoxes());

        ReelAggregate reel = ReelAggregate.createNew(
                command.userId(),
                command.title(),
                command.description(),
                hashtags,
                tags,
                categoryBoxes,
                command.language(),
                command.visibility(),
                command.location()
        );

        reel = reelRepository.save(reel);

        // Use provided URLs directly (no file upload needed)
        reel.markAsReady(mediaUrl, thumbnailUrl, durationSeconds);
        reel = reelRepository.save(reel);

        // Increment reel count in user-service
        try {
            userServiceClient.incrementReelCount(command.userId());
            log.info("✅ Incremented reel count for user {}", command.userId());
        } catch (Exception e) {
            log.warn("⚠️ Failed to increment reel count in user-service: {}", e.getMessage());
        }

        log.info("✅ Metadata-only reel created: id={}, title={}", reel.getId(), reel.getTitle());
        // Return with signed URLs valid for 60 minutes
        return ReelApplicationMapper.toResponseWithSignedUrls(reel, storageService, 60);
    }

    /**
     * Use Case: Get reel by ID
     */
    @Transactional(readOnly = true)
    public ReelResponse getReelById(Long id) {
        ReelAggregate reel = reelRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Reel not found: " + id));
        // Generate signed URLs valid for 60 minutes
        return ReelApplicationMapper.toResponseWithSignedUrls(reel, storageService, 60);
    }

    /**
     * Use Case: List all reels with pagination
     */
    @Transactional(readOnly = true)
    public List<ReelResponse> listReels(int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)));
        var reels = reelRepository.findAll(pageable);
        // Generate signed URLs valid for 60 minutes
        return reels.stream()
                .map(reel -> ReelApplicationMapper.toResponseWithSignedUrls(reel, storageService, 60))
                .collect(Collectors.toList());
    }

    /**
     * Use Case: List reels by category
     */
    @Transactional(readOnly = true)
    public List<ReelResponse> listReelsByCategory(String category, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)));
        var reels = reelRepository.findByCategory(category, pageable);
        // Generate signed URLs valid for 60 minutes
        return reels.stream()
                .map(reel -> ReelApplicationMapper.toResponseWithSignedUrls(reel, storageService, 60))
                .collect(Collectors.toList());
    }

    /**
     * Use Case: List reels by creator
     */
    @Transactional(readOnly = true)
    public List<ReelResponse> listReelsByCreator(String creatorId, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)));
        var reels = reelRepository.findByCreator(creatorId, pageable);
        // Generate signed URLs valid for 60 minutes
        return reels.stream()
                .map(reel -> ReelApplicationMapper.toResponseWithSignedUrls(reel, storageService, 60))
                .collect(Collectors.toList());
    }

    /**
     * Use Case: Record an interaction
     */
    @Transactional
    @CacheEvict(value = "reels", key = "#command.reelId()")
    public void recordInteraction(RecordInteractionCommand command) {
        ReelAggregate reel = reelRepository.findById(command.reelId())
                .orElseThrow(() -> new NotFoundException("Reel not found: " + command.reelId()));

        switch (command.type()) {
            case VIEW -> reel.recordView();
            case LIKE -> reel.recordLike();
            case SHARE -> reel.recordShare();
        }

        // Update engagement score using domain service
        double score = domainService.calculateEngagementScore(reel);
        reel.updateScore(score);

        reelRepository.save(reel);
    }

    /**
     * Use Case: Search reels by keyword
     */
    @Transactional(readOnly = true)
    public List<ReelResponse> searchReels(String query, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)));
        String searchQuery = "%" + query.toLowerCase() + "%";

        var reels = reelRepository.findAll(pageable).stream()
                .filter(reel -> {
                    String title = reel.getTitle() != null ? reel.getTitle().toLowerCase() : "";
                    String desc = reel.getDescription() != null ? reel.getDescription().toLowerCase() : "";
                    String hashtags = String.join(" ", reel.getHashtags()).toLowerCase();

                    return title.contains(query.toLowerCase()) ||
                           desc.contains(query.toLowerCase()) ||
                           hashtags.contains(query.toLowerCase());
                })
                .map(ReelApplicationMapper::toResponse)
                .collect(Collectors.toList());

        log.info("Search query '{}' returned {} results", query, reels.size());
        return reels;
    }

    /**
     * Use Case: Get trending reels
     */
    @Transactional(readOnly = true)
    public List<ReelResponse> getTrendingReels(int limit) {
        Pageable pageable = PageRequest.of(0, Math.min(100, limit),
                Sort.by(Sort.Direction.DESC, "stats.score"));

        var reels = reelRepository.findAll(pageable);
        return reels.stream()
                .map(ReelApplicationMapper::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Use Case: Get reel analytics
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getReelAnalytics(Long id) {
        ReelAggregate reel = reelRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Reel not found: " + id));

        Map<String, Object> analytics = new HashMap<>();
        analytics.put("id", reel.getId());
        analytics.put("title", reel.getTitle());
        analytics.put("creatorId", reel.getCreatorId());
        analytics.put("viewCount", reel.getViews());
        analytics.put("likeCount", reel.getLikes());
        analytics.put("shareCount", reel.getShares());
        analytics.put("engagementScore", reel.getScore());
        analytics.put("uploadTimestamp", reel.getUploadTimestamp());
        analytics.put("duration", reel.getDuration());
        analytics.put("visibility", reel.getVisibility());

        // Calculate engagement rate
        long totalInteractions = reel.getLikes() + reel.getShares();
        double engagementRate = reel.getViews() > 0 ?
                (double) totalInteractions / reel.getViews() * 100 : 0;
        analytics.put("engagementRate", String.format("%.2f%%", engagementRate));

        return analytics;
    }

    /**
     * Use Case: Auto-generate demo reels
     * Now uses all 15 categories for better variety
     */
    @Transactional
    public List<ReelResponse> autoGenerateReels(int count) {
        int n = Math.min(1000, Math.max(1, count));
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        List<ReelAggregate> batch = new ArrayList<>(n);

        // Use all 15 categories from ContentCategory enum
        String[] cats = ContentCategory.getAllCategoryNamesArray();
        log.info("Auto-generating {} reels across {} categories", n, cats.length);

        for (int i = 0; i < n; i++) {
            String category = cats[rnd.nextInt(cats.length)];
            String[] languages = new String[]{"en", "es", "fr", "de", "hi", "ja"};
            String[] visibilities = new String[]{"PUBLIC", "PRIVATE", "UNLISTED"};
            String[] locations = new String[]{"New York", "Los Angeles", "London", "Tokyo", "Mumbai", "Paris"};

            ReelAggregate reel = ReelAggregate.createNew(
                    "demo",
                    "Auto Reel #" + System.currentTimeMillis() % 100000 + " (" + category + ")",
                    "Auto-generated demo media",
                    List.of("#demo", "#" + category),
                    List.of("demo"),
                    List.of(category),
                    languages[rnd.nextInt(languages.length)],
                    visibilities[rnd.nextInt(visibilities.length)],
                    locations[rnd.nextInt(locations.length)]
            );

            // Simulate ready state with fake URLs
            String fakeMediaUrl = "https://cdn.example.com/reels/" + rnd.nextInt(1, 1_000_000) + ".mp4";
            String fakeThumbnailUrl = "https://cdn.example.com/reels/thumbs/" + rnd.nextInt(1, 1_000_000) + ".jpg";
            long fakeDuration = rnd.nextLong(5, 90);

            reel.markAsReady(fakeMediaUrl, fakeThumbnailUrl, fakeDuration);
            batch.add(reel);
        }

        var saved = reelRepository.saveAll(batch);
        return saved.stream()
                .map(ReelApplicationMapper::toResponse)
                .collect(Collectors.toList());
    }

    private static List<String> normalizeList(List<String> values) {
        if (values == null) return new ArrayList<>();

        // Handle comma-separated values
        if (values.size() == 1 && values.get(0) != null && values.get(0).contains(",")) {
            String[] parts = values.get(0).split("\\s*,\\s*");
            List<String> out = new ArrayList<>();
            for (String p : parts) {
                if (!p.isBlank()) out.add(p.trim());
            }
            return out;
        }

        // Filter and trim
        return values.stream()
                .filter(s -> s != null && !s.isBlank())
                .map(String::trim)
                .collect(Collectors.toList());
    }
}
