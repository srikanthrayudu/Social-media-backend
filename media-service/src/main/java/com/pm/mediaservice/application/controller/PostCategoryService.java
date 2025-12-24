package com.pm.mediaservice.application.controller;

import com.pm.mediaservice.application.dto.PostResponse;
import com.pm.mediaservice.application.mapper.PostMapper;
import com.pm.mediaservice.domain.model.PostAggregate;
import com.pm.mediaservice.domain.repository.IPostRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for fetching posts by category.
 * Used by InternalPostsController for Feed Service integration.
 */
@Service
public class PostCategoryService {
    private static final Logger log = LoggerFactory.getLogger(PostCategoryService.class);

    private final IPostRepository postRepository;

    public PostCategoryService(IPostRepository postRepository) {
        this.postRepository = postRepository;
    }

    /**
     * Get posts by category with pagination.
     * Filters posts that have the specified category in their categories list.
     *
     * @param category The category to filter by
     * @param page Page number (0-based)
     * @param size Number of posts per page
     * @return List of posts matching the category
     */
    @Transactional(readOnly = true)
    public List<PostResponse> getPostsByCategory(String category, int page, int size) {
        log.debug("Fetching posts for category: {}, page: {}, size: {}", category, page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        // Get all posts and filter by category
        // Note: For better performance, consider adding a custom query in the repository
        Page<PostAggregate> allPosts = postRepository.findByVisibility("PUBLIC", pageable);

        List<PostResponse> categoryPosts = allPosts.stream()
            .filter(post -> post.getCategories() != null &&
                           post.getCategories().stream()
                               .anyMatch(cat -> cat.equalsIgnoreCase(category)))
            .map(PostMapper::toResponse)
            .collect(Collectors.toList());

        log.debug("Found {} posts for category: {}", categoryPosts.size(), category);
        return categoryPosts;
    }
}

