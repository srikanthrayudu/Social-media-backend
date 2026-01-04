package com.example.mlmodelv1.presentation.controller;

import com.example.mlmodelv1.application.usecase.RankReelsUseCase;
import com.example.mlmodelv1.domain.entity.Reel;
import com.example.mlmodelv1.domain.valueobject.RankingParameters;
import com.example.mlmodelv1.presentation.dto.*;
import com.example.mlmodelv1.presentation.mapper.RankingParametersMapper;
import com.example.mlmodelv1.presentation.mapper.ReelMapper;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.ArrayList;
import java.util.List;

/**
 * REST Controller for Feed Ranking ML Service.
 * Handles ranking requests following DDD principles.
 */
@RestController
@RequestMapping("/api/v1/ml/ranking")
@CrossOrigin(origins = "*")
public class RankingController {

    private static final Logger log = System.getLogger(RankingController.class.getName());

    private final RankReelsUseCase rankReelsUseCase;
    private final ReelMapper reelMapper;
    private final RankingParametersMapper rankingParametersMapper;

    public RankingController(RankReelsUseCase rankReelsUseCase, ReelMapper reelMapper, RankingParametersMapper rankingParametersMapper) {
        this.rankReelsUseCase = rankReelsUseCase;
        this.reelMapper = reelMapper;
        this.rankingParametersMapper = rankingParametersMapper;
    }

    /**
     * Health check endpoint.
     */
    @GetMapping("/health")
    public ResponseEntity<HealthResponseDTO> health() {
        return ResponseEntity.ok(new HealthResponseDTO("ok"));
    }

    /**
     * Rank reels based on ML model predictions.
     *
     * This endpoint follows DDD principles:
     * - DTOs for API contracts
     * - Mappers to convert to domain entities
     * - Use case orchestrates the business logic
     * - Domain services handle core business rules
     */
    @PostMapping("/rank")
    public ResponseEntity<RankResponseDTO> rankReels(@Valid @RequestBody RankRequestDTO request) {
        try {
            log.log(Level.INFO, "Received ranking request with {0} reels", request.reels().size());

            // Convert DTOs to domain entities (Anti-Corruption Layer)
            List<Reel> reelsDomain = reelMapper.toDomainList(request.reels());
            RankingParameters parametersDomain = rankingParametersMapper.toDomain(request.boxParams());

            // Execute use case (Application Layer)
            List<Reel> rankedReelsDomain = rankReelsUseCase.execute(reelsDomain, parametersDomain);

            // Convert back to DTOs (Presentation Layer)
            List<ReelDTO> rankedReelsDto = reelMapper.toDtoList(rankedReelsDomain);

            log.log(Level.INFO, "Successfully ranked {0} reels", rankedReelsDto.size());
            return ResponseEntity.ok(new RankResponseDTO(rankedReelsDto));

        } catch (IllegalArgumentException e) {
            log.log(Level.ERROR, "Validation error: {0}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.log(Level.ERROR, "Error ranking reels: {0}", e.getMessage());
            throw new RuntimeException("Internal server error", e);
        }
    }

    /**
     * Rank a batch of reels for a specific category.
     *
     * This endpoint supports category-wise batch processing:
     * - Receives reels from a single category
     * - Applies category-specific ranking parameters
     * - Returns ranked reels with scores
     * - Supports sequential batch processing (batch 1 of N, batch 2 of N, etc.)
     */
    @PostMapping("/rank/batch")
    public ResponseEntity<BatchRankResponseDTO> rankBatch(@Valid @RequestBody BatchRankRequestDTO request) {
        try {
            log.log(Level.INFO, "Processing batch {0}/{1} for category ''{2}'' with {3} reels",
                    request.batchNumber(), request.totalBatches(),
                    request.category(), request.reels().size());

            if (request.reels() == null || request.reels().isEmpty()) {
                return ResponseEntity.ok(new BatchRankResponseDTO(
                        request.category(),
                        new ArrayList<>(),
                        request.batchNumber(),
                        request.totalBatches()
                ));
            }

            // Convert DTOs to domain entities
            List<Reel> reelsDomain = reelMapper.toDomainList(request.reels());
            RankingParameters parametersDomain = rankingParametersMapper.toDomain(request.boxParams());

            // Execute ranking use case
            List<Reel> rankedReelsDomain = rankReelsUseCase.execute(reelsDomain, parametersDomain);

            // Convert back to DTOs
            List<ReelDTO> rankedReelsDto = reelMapper.toDtoList(rankedReelsDomain);

            log.log(Level.INFO, "Ranked {0} reels for category ''{1}'' (batch {2}/{3})",
                    rankedReelsDto.size(), request.category(),
                    request.batchNumber(), request.totalBatches());

            return ResponseEntity.ok(new BatchRankResponseDTO(
                    request.category(),
                    rankedReelsDto,
                    request.batchNumber(),
                    request.totalBatches()
            ));

        } catch (IllegalArgumentException e) {
            log.log(Level.ERROR, "Validation error in batch ranking: {0}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.log(Level.ERROR, "Error in batch ranking for category ''{0}'': {1}", request.category(), e.getMessage());
            throw new RuntimeException("Internal server error", e);
        }
    }
}
