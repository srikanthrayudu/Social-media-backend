package com.pm.feedservice.application.dto;

import com.pm.feedservice.domain.content.Reel;

/**
 * Combined DTO for complete reel metadata - merges static and interaction metadata.
 * Used for sending to ML model for ranking.
 */
public class ReelMetadataDto {

    private ReelStaticMetadata staticMetadata;
    private ReelInteractionMetadata interactionMetadata;

    public ReelMetadataDto() {}

    public ReelMetadataDto(ReelStaticMetadata staticMetadata, ReelInteractionMetadata interactionMetadata) {
        this.staticMetadata = staticMetadata;
        this.interactionMetadata = interactionMetadata;
    }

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

        ReelInteractionMetadata interactionMeta = new ReelInteractionMetadata(
            reel.getId(),
            reel.getViews(),
            reel.getLikes(),
            reel.getShares(),
            reel.getWatchTime(),
            0.0, // engagement rate
            reel.getScore()
        );
        interactionMeta.calculateEngagementRate();

        return new ReelMetadataDto(staticMeta, interactionMeta);
    }

    /**
     * Convert back to domain Reel with updated score
     */
    public Reel toReel(double score) {
        return Reel.builder()
            .id(staticMetadata.getId())
            .title(staticMetadata.getTitle())
            .description(staticMetadata.getDescription())
            .creatorId(staticMetadata.getCreatorId())
            .category(staticMetadata.getCategory())
            .views(interactionMetadata.getViews())
            .likes(interactionMetadata.getLikes())
            .shares(interactionMetadata.getShares())
            .watchTime(interactionMetadata.getWatchTime())
            .score(score)
            .mediaUrl(staticMetadata.getMediaUrl())
            .thumbnailUrl(staticMetadata.getThumbnailUrl())
            .build();
    }

    // Getters and Setters
    public ReelStaticMetadata getStaticMetadata() { return staticMetadata; }
    public void setStaticMetadata(ReelStaticMetadata staticMetadata) { this.staticMetadata = staticMetadata; }

    public ReelInteractionMetadata getInteractionMetadata() { return interactionMetadata; }
    public void setInteractionMetadata(ReelInteractionMetadata interactionMetadata) { this.interactionMetadata = interactionMetadata; }

    public String getId() { return staticMetadata != null ? staticMetadata.getId() : null; }
    public String getCategory() { return staticMetadata != null ? staticMetadata.getCategory() : null; }
}

