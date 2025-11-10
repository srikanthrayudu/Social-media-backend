package com.pm.mlmodelv2.presentation.controllers;

import com.pm.mlmodelv2.application.usecases.RankReelsUseCase;
import com.pm.mlmodelv2.domain.entities.Reel;
import com.pm.mlmodelv2.domain.valueobjects.RankingParameters;
import com.pm.mlmodelv2.infrastructure.repositories.TribuoModelRepository;
import com.pm.mlmodelv2.presentation.dtos.*;
import com.pm.mlmodelv2.presentation.mappers.RankingParametersMapper;
import com.pm.mlmodelv2.presentation.mappers.ReelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.tribuo.Model;
import org.tribuo.regression.Regressor;

import java.util.List;

/**
 * REST Controller for Feed Ranking ML Service
 * FastAPI equivalent with DDD architecture.
 */
@RestController
@CrossOrigin(origins = "*")
public class RankingController {

    private static final Logger log = LoggerFactory.getLogger(RankingController.class);

    private final RankReelsUseCase rankReelsUseCase;
    private final TribuoModelRepository modelRepository;

    public RankingController(RankReelsUseCase rankReelsUseCase, TribuoModelRepository modelRepository) {
        this.rankReelsUseCase = rankReelsUseCase;
        this.modelRepository = modelRepository;
    }

    /**
     * Health check endpoint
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
    public ResponseEntity<?> rankReels(@RequestBody RankRequestDTO request) {
        try {
            List<Reel> reelsDomain = ReelMapper.toDomainList(request.getReels());
            RankingParameters parametersDomain = RankingParametersMapper.toDomain(request.getBoxParams());

            Model<Regressor> model = modelRepository.loadModel();
            if (model == null) {
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                        .body(new ErrorResponse("ML model is not available. Please train the model first."));
            }

            List<Reel> rankedReelsDomain = rankReelsUseCase.execute(reelsDomain, parametersDomain, model);

            List<ReelDTO> rankedReelsDto = ReelMapper.toDtoList(rankedReelsDomain);

            return ResponseEntity.ok(new RankResponseDTO(rankedReelsDto));

        } catch (IllegalArgumentException e) {
            log.warn("Invalid request: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            log.error("Error ranking reels", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Internal server error"));
        }
    }

    /**
     * Error response DTO
     */
    private record ErrorResponse(String detail) {}
}

