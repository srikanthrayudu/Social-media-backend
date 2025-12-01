"""
Main Application Entry Point
FastAPI application with DDD architecture.
"""
from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
import uvicorn
import os
import logging
from typing import List, Optional

# DDD Layers
from infrastructure.repositories import TorchModelRepository
from application.services import ModelTrainingService
from application.use_cases import RankReelsUseCase
from presentation.dtos import (
    RankRequestDTO,
    RankResponseDTO,
    HealthResponseDTO,
    ReelDTO,
    RankingParametersDTO
)
from presentation.mappers import ReelMapper, RankingParametersMapper
from pydantic import BaseModel, Field

# -------------------------
# Setup logging
# -------------------------
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

# -------------------------
# Dependency Injection / Setup
# -------------------------
# Infrastructure Layer
model_repository = TorchModelRepository()
model = model_repository.load_model()

# Application Layer
training_service = ModelTrainingService(model)
rank_reels_use_case = RankReelsUseCase(model)

# Train model if needed
if os.getenv("SKIP_DUMMY_TRAIN", "0") not in {"1", "true", "TRUE", "yes", "YES"}:
    training_service.train_with_dummy_data()
else:
    model.eval()

# -------------------------
# FastAPI Application
# -------------------------
app = FastAPI(
    title="Feed Ranking ML Service",
    description="ML service for ranking reels using DDD architecture with batch processing support",
    version="2.1.0"
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=os.getenv("CORS_ALLOW_ORIGINS", "*").split(","),
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


# -------------------------
# Batch Processing DTOs
# -------------------------
class BatchRankRequestDTO(BaseModel):
    """DTO for category-wise batch ranking request."""
    category: str
    reels: List[ReelDTO]
    boxParams: RankingParametersDTO
    batchNumber: int = Field(ge=1)
    totalBatches: int = Field(ge=1)


class BatchRankResponseDTO(BaseModel):
    """DTO for category-wise batch ranking response."""
    category: str
    ranked_reels: List[ReelDTO]
    batch_number: int
    total_batches: int


# -------------------------
# API Endpoints (Presentation Layer)
# -------------------------
@app.get("/health", response_model=HealthResponseDTO)
def health():
    """Health check endpoint."""
    return HealthResponseDTO(status="ok")


@app.post("/rank", response_model=RankResponseDTO)
def rank_reels(request: RankRequestDTO):
    """
    Rank reels based on ML model predictions.

    This endpoint follows DDD principles:
    - DTOs for API contracts
    - Mappers to convert to domain entities
    - Use case orchestrates the business logic
    - Domain services handle core business rules
    """
    try:
        # Convert DTOs to domain entities (Anti-Corruption Layer)
        reels_domain = ReelMapper.to_domain_list(request.reels)
        parameters_domain = RankingParametersMapper.to_domain(request.boxParams)

        # Execute use case (Application Layer)
        ranked_reels_domain = rank_reels_use_case.execute(reels_domain, parameters_domain)

        # Convert back to DTOs (Presentation Layer)
        ranked_reels_dto = ReelMapper.to_dto_list(ranked_reels_domain)

        return RankResponseDTO(ranked_reels=ranked_reels_dto)

    except ValueError as e:
        raise HTTPException(status_code=400, detail=str(e))
    except Exception as e:
        logger.error(f"Error ranking reels: {e}")
        raise HTTPException(status_code=500, detail="Internal server error")


@app.post("/rank/batch", response_model=BatchRankResponseDTO)
def rank_batch(request: BatchRankRequestDTO):
    """
    Rank a batch of reels for a specific category.

    This endpoint supports category-wise batch processing:
    - Receives reels from a single category
    - Applies category-specific ranking parameters
    - Returns ranked reels with scores
    - Supports sequential batch processing (batch 1 of N, batch 2 of N, etc.)

    Flow:
    1. Feed service sends batches category-by-category
    2. Each batch contains reels from one category with static and interaction metadata
    3. ML model ranks reels within the batch
    4. Returns ranked reels which feed service uses to build final feed
    """
    try:
        logger.info(f"Processing batch {request.batchNumber}/{request.totalBatches} "
                   f"for category '{request.category}' with {len(request.reels)} reels")

        if not request.reels:
            return BatchRankResponseDTO(
                category=request.category,
                ranked_reels=[],
                batch_number=request.batchNumber,
                total_batches=request.totalBatches
            )

        # Convert DTOs to domain entities
        reels_domain = ReelMapper.to_domain_list(request.reels)
        parameters_domain = RankingParametersMapper.to_domain(request.boxParams)

        # Execute ranking use case
        ranked_reels_domain = rank_reels_use_case.execute(reels_domain, parameters_domain)

        # Convert back to DTOs
        ranked_reels_dto = ReelMapper.to_dto_list(ranked_reels_domain)

        logger.info(f"Ranked {len(ranked_reels_dto)} reels for category '{request.category}' "
                   f"(batch {request.batchNumber}/{request.totalBatches})")

        return BatchRankResponseDTO(
            category=request.category,
            ranked_reels=ranked_reels_dto,
            batch_number=request.batchNumber,
            total_batches=request.totalBatches
        )

    except ValueError as e:
        logger.error(f"Validation error in batch ranking: {e}")
        raise HTTPException(status_code=400, detail=str(e))
    except Exception as e:
        logger.error(f"Error in batch ranking for category '{request.category}': {e}")
        raise HTTPException(status_code=500, detail="Internal server error")


if __name__ == "__main__":
    port = int(os.getenv("PORT", "5000"))
    uvicorn.run(app, host="0.0.0.0", port=port)

