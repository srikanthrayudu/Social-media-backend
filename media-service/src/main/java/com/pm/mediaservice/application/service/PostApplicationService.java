package com.pm.mediaservice.application.service;

import com.pm.mediaservice.application.dto.CreatePostCommand;
import com.pm.mediaservice.application.dto.PostResponse;
import com.pm.mediaservice.application.mapper.PostMapper;
import com.pm.mediaservice.domain.model.PostAggregate;
import com.pm.mediaservice.domain.repository.IPostRepository;
import com.pm.mediaservice.infrastructure.exception.NotFoundException;
import com.pm.mediaservice.infrastructure.external.UserServiceClient;
import com.pm.mediaservice.infrastructure.storage.IStorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PostApplicationService {

    private static final Logger log = LoggerFactory.getLogger(PostApplicationService.class);
    private static final int MAX_IMAGES_PER_POST = 10;

    private final IPostRepository postRepository;
    private final IStorageService storageService;
    private final UserServiceClient userServiceClient;

    public PostApplicationService(IPostRepository postRepository,
                                  IStorageService storageService,
                                  UserServiceClient userServiceClient) {
        this.postRepository = postRepository;
        this.storageService = storageService;
        this.userServiceClient = userServiceClient;
    }

    /**
     * Create a text-only post
     */
    @Transactional
    public PostResponse createTextPost(CreatePostCommand command) {
        log.info("Creating text post for creator: {}, title: {}", command.userId(), command.title());

        PostAggregate post = PostAggregate.createTextPost(
            command.userId(),
            command.title(),
            command.content(),
            normalizeList(command.hashtags()),
            normalizeList(command.tags()),
            normalizeList(command.categories()),
            command.language(),
            command.visibility(),
            command.location()
        );

        post = postRepository.save(post);
        log.info("Text post created successfully with ID: {}", post.getId());

        // Increment user's post count
        userServiceClient.incrementPostCount(command.userId());

        return PostMapper.toResponse(post);
    }

    /**
     * Create a post with images
     */
    @Transactional
    public PostResponse createImagePost(List<MultipartFile> images, CreatePostCommand command) {
        log.info("Creating image post for creator: {}, title: {}, images: {}",
            command.userId(), command.title(), images.size());

        if (images == null || images.isEmpty()) {
            throw new IllegalArgumentException("At least one image is required for image posts");
        }

        if (images.size() > MAX_IMAGES_PER_POST) {
            throw new IllegalArgumentException("Maximum " + MAX_IMAGES_PER_POST + " images allowed per post");
        }

        try {
            // Create post in UPLOADING state
            PostAggregate post = PostAggregate.createImagePost(
                command.userId(),
                command.title(),
                command.content(),
                normalizeList(command.hashtags()),
                normalizeList(command.tags()),
                normalizeList(command.categories()),
                command.language(),
                command.visibility(),
                command.location()
            );

            post = postRepository.save(post);
            log.info("Post created with ID: {}, uploading {} images...", post.getId(), images.size());

            // Upload images
            List<String> uploadedUrls = new ArrayList<>();
            for (int i = 0; i < images.size(); i++) {
                MultipartFile image = images.get(i);
                String originalName = image.getOriginalFilename() != null ?
                    image.getOriginalFilename() : "image.jpg";
                String contentType = image.getContentType() != null ?
                    image.getContentType() : MediaType.IMAGE_JPEG_VALUE;

                // Save to temp file
                Path tmpFile = Files.createTempFile("post-image-", "-" + originalName);
                image.transferTo(tmpFile);

                // Upload to storage
                String imageUrl = storageService.uploadFile(
                    "posts/" + post.getId() + "/image-" + i,
                    tmpFile,
                    contentType
                );

                post.addImageUrl(imageUrl);
                uploadedUrls.add(imageUrl);

                // Cleanup temp file
                Files.deleteIfExists(tmpFile);

                log.info("Uploaded image {}/{}: {}", i + 1, images.size(), imageUrl);
            }

            // Mark as ready
            post.markAsReady();
            post = postRepository.save(post);

            log.info("Image post created successfully with ID: {}, uploaded {} images",
                post.getId(), uploadedUrls.size());

            // Increment user's post count
            userServiceClient.incrementPostCount(command.userId());

            return PostMapper.toResponse(post);

        } catch (Exception ex) {
            log.error("Failed to create image post: {}", ex.getMessage(), ex);
            throw new RuntimeException("Failed to create image post", ex);
        }
    }

    /**
     * Get post by ID
     */
    @Transactional(readOnly = true)
    public PostResponse getPostById(Long id) {
        PostAggregate post = postRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Post not found with id: " + id));

        // Increment view count
        post.recordView();
        postRepository.save(post);

        return PostMapper.toResponse(post);
    }

    /**
     * Get all public posts (feed)
     */
    @Transactional(readOnly = true)
    public List<PostResponse> getPostsFeed(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<PostAggregate> posts = postRepository.findAll(pageable);

        return posts.stream()
            .map(PostMapper::toResponse)
            .collect(Collectors.toList());
    }

    /**
     * Get posts by creator
     */
    @Transactional(readOnly = true)
    public List<PostResponse> getPostsByCreator(String creatorId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<PostAggregate> posts = postRepository.findByCreatorId(creatorId, pageable);

        return posts.stream()
            .map(PostMapper::toResponse)
            .collect(Collectors.toList());
    }

    /**
     * Record interaction
     */
    @Transactional
    public void recordInteraction(Long postId, String interactionType) {
        PostAggregate post = postRepository.findById(postId)
            .orElseThrow(() -> new NotFoundException("Post not found with id: " + postId));

        switch (interactionType.toUpperCase()) {
            case "VIEW" -> post.recordView();
            case "LIKE" -> post.recordLike();
            case "SHARE" -> post.recordShare();
            default -> throw new IllegalArgumentException("Invalid interaction type: " + interactionType);
        }

        postRepository.save(post);
    }

    /**
     * Update post content
     */
    @Transactional
    public PostResponse updatePost(Long postId, String newContent) {
        PostAggregate post = postRepository.findById(postId)
            .orElseThrow(() -> new NotFoundException("Post not found with id: " + postId));

        post.updateContent(newContent);
        post = postRepository.save(post);

        // Return with signed URLs valid for 60 minutes
        return PostMapper.toResponseWithSignedUrls(post, storageService, 60);
    }

    /**
     * Delete post
     */
    @Transactional
    public void deletePost(Long postId) {
        PostAggregate post = postRepository.findById(postId)
            .orElseThrow(() -> new NotFoundException("Post not found with id: " + postId));

        String creatorId = post.getCreatorId();
        postRepository.deleteById(postId);

        // Decrement user's post count
        userServiceClient.decrementPostCount(creatorId);
    }

    // Helper methods
    private List<String> normalizeList(List<String> list) {
        return list != null ? new ArrayList<>(list) : new ArrayList<>();
    }
}

