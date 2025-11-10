package com.pm.mlmodelv2.presentation.mappers;

import com.pm.mlmodelv2.domain.valueobjects.RankingParameters;
import com.pm.mlmodelv2.presentation.dtos.RankingParametersDTO;

/**
 * Mapper: RankingParametersMapper
 * Maps between RankingParametersDTO and RankingParameters value object.
 */
public class RankingParametersMapper {

    /**
     * Convert DTO to value object
     */
    public static RankingParameters toDomain(RankingParametersDTO dto) {
        return new RankingParameters(
                dto.getWViews(),
                dto.getWLikes(),
                dto.getWWatchTime(),
                dto.getWShares()
        );
    }
}

