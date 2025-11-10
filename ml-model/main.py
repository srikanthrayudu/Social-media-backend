"""
Main Application Entry Point
FastAPI application with DDD architecture.
"""
from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
import uvicorn
import os
import logging

# DDD Layers
from infrastructure.repositories import TorchModelRepository
from application.services import ModelTrainingService
from application.use_cases import RankReelsUseCase
from presentation.dtos import (
    RankRequestDTO,
    RankResponseDTO,
    HealthResponseDTO
)
from presentation.mappers import ReelMapper, RankingParametersMapper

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
    description="ML service for ranking reels using DDD architecture",
    version="2.0.0"
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=os.getenv("CORS_ALLOW_ORIGINS", "*").split(","),
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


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


if __name__ == "__main__":
    port = int(os.getenv("PORT", "5000"))
    uvicorn.run(app, host="0.0.0.0", port=port)

