package com.pm.mediaservice.presentation.dto;

import com.pm.mediaservice.application.dto.CreatePostCommand;
import com.pm.mediaservice.application.dto.UploadReelCommand;

/**
 * Presentation layer mapper for converting HTTP request DTOs to application commands.
 *
 * <p>This mapper handles the conversion between:</p>
 * <ul>
 *   <li>Presentation DTOs (HTTP boundary) → Application Commands</li>
 * </ul>
 *
 * <p><strong>Why this exists:</strong></p>
 * <ul>
 *   <li>Decouples HTTP contract from application layer</li>
 *   <li>Allows field name differences to be handled in one place</li>
 *   <li>No Jackson annotations needed - mapping is explicit</li>
 *   <li>AOT/native-image friendly (no reflection)</li>
 * </ul>
 *
 * <p>This is a utility class with static methods - no Spring dependency injection needed.</p>
 */
public final class PresentationMapper {

    private PresentationMapper() {
        // Utility class - prevent instantiation
    }

    /**
     * Convert a CreatePostRequest to a CreatePostCommand.
     *
     * @param request   the HTTP request DTO
     * @param creatorId the authenticated user's ID (from JWT)
     * @return the application command
     */
    public static CreatePostCommand toCommand(CreatePostRequest request, String creatorId) {
        return new CreatePostCommand(
            creatorId,
            request.title(),
            request.content(),
            request.hashtags(),
            request.tags(),
            request.categories(),
            request.language(),
            request.visibility(),
            request.location()
        );
    }

    /**
     * Convert an UploadReelRequest to an UploadReelCommand.
     *
     * @param request   the HTTP request DTO
     * @param creatorId the authenticated user's ID (from JWT)
     * @return the application command
     */
    public static UploadReelCommand toCommand(UploadReelRequest request, String creatorId) {
        return new UploadReelCommand(
            creatorId,
            request.title(),
            request.description(),
            request.hashtags(),
            request.tags(),
            request.categoryBoxes(),
            request.language(),
            request.visibility(),
            request.location()
        );
    }
}

