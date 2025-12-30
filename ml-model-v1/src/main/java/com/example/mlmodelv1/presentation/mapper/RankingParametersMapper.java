package com.example.mlmodelv1.presentation.mapper;

import com.example.mlmodelv1.domain.valueobject.RankingParameters;
import com.example.mlmodelv1.presentation.dto.RankingParametersDTO;
import org.springframework.stereotype.Component;

/**
 * Maps between RankingParametersDTO and RankingParameters value object.
 */
@Component
public class RankingParametersMapper {

    /**
     * Convert DTO to value object.
     */
    public RankingParameters toDomain(RankingParametersDTO dto) {
        return new RankingParameters(
                dto.wViews(),
                dto.wLikes(),
                dto.wWatchTime(),
                dto.wShares()
        );
    }
}
