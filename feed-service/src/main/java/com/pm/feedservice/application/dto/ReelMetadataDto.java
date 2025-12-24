package com.pm.feedservice.application.dto;

import com.pm.feedservice.domain.content.Reel;

/**
 * Combined DTO for complete reel metadata - merges static and interaction
 * metadata.
 * Used for sending to ML model for ranking.
 */
public record ReelMetadataDto(
        ReelStaticMetadata staticMetadata,
        ReelInteractionMetadata interactionMetadata) {
    /**
     * Factory method to create from a domain Reel entity
     */
    public static ReelMetadataDto fromReel(Reel reel) {
        ReelStaticMetadata staticMeta = new ReelStaticMetadata(
                reel.getId(),
                reel.getTitle(),
                reel.getDescription(),
                reel.getCreatorId(),
                reel.getCategory(),
                reel.getWatchTime(),
                reel.getMediaUrl(),
                reel.getThumbnailUrl(),
                null, // language - can be extended later
                "PUBLIC" // visibility
        );

        ReelInteractionMetadata interactionMeta = ReelInteractionMetadata.create(
                reel.getId(),
                reel.getViews(),
                reel.getLikes(),
                reel.getShares(),
                reel.getWatchTime(),
                reel.getScore());

        return new ReelMetadataDto(staticMeta, interactionMeta);
    }

    /**
     * Convert back to domain Reel with updated score
     */
    public Reel toReel(double score) {
        return Reel.builder()
                .id(staticMetadata.id())
                .title(staticMetadata.title())
                .description(staticMetadata.description())
                .creatorId(staticMetadata.creatorId())
                .category(staticMetadata.category())
                .views(interactionMetadata.views())
                .likes(interactionMetadata.likes())
                .shares(interactionMetadata.shares())
                .watchTime(interactionMetadata.watchTime())
                .score(score)
                .mediaUrl(staticMetadata.mediaUrl())
                .thumbnailUrl(staticMetadata.thumbnailUrl())
                .build();
    }

    // Getters for compatibility
    public ReelStaticMetadata getStaticMetadata() {
        return staticMetadata();
    }

    public ReelInteractionMetadata getInteractionMetadata() {
        return interactionMetadata();
    }

    public String getId() {
        return staticMetadata != null ? staticMetadata.id() : null;
    }

    public String getCategory() {
        return staticMetadata != null ? staticMetadata.category() : null;
    }
}
