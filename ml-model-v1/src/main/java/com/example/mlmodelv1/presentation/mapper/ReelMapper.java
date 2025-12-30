package com.example.mlmodelv1.presentation.mapper;

import com.example.mlmodelv1.domain.entity.Reel;
import com.example.mlmodelv1.presentation.dto.ReelDTO;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Maps between ReelDTO and Reel domain entity.
 * Implements the Anti-Corruption Layer pattern.
 */
@Component
public class ReelMapper {

    /**
     * Convert DTO to domain entity.
     */
    public Reel toDomain(ReelDTO dto) {
        Reel reel = Reel.builder()
                .id(dto.id())
                .title(dto.title())
                .views(dto.views())
                .likes(dto.likes())
                .watchTime(dto.watchTime())
                .shares(dto.shares())
                .category(dto.category())
                .score(dto.score() != 0.0 ? dto.score() : null)
                .description(dto.description())
                .creatorId(dto.creatorId())
                .mediaUrl(dto.mediaUrl())
                .thumbnailUrl(dto.thumbnailUrl())
                .build();
        reel.validate();
        return reel;
    }

    /**
     * Convert domain entity to DTO.
     */
    public ReelDTO toDto(Reel domain) {
        return new ReelDTO(
                domain.getId(),
                domain.getTitle(),
                domain.getDescription(),
                domain.getCreatorId(),
                domain.getViews(),
                domain.getLikes(),
                domain.getWatchTime(),
                domain.getShares(),
                domain.getCategory(),
                domain.getScore() != null ? domain.getScore() : 0.0,
                domain.getMediaUrl(),
                domain.getThumbnailUrl()
        );
    }

    /**
     * Convert list of DTOs to list of domain entities.
     */
    public List<Reel> toDomainList(List<ReelDTO> dtos) {
        return dtos.stream()
                .map(this::toDomain)
                .toList();
    }

    /**
     * Convert list of domain entities to list of DTOs.
     */
    public List<ReelDTO> toDtoList(List<Reel> domains) {
        return domains.stream()
                .map(this::toDto)
                .toList();
    }
}
