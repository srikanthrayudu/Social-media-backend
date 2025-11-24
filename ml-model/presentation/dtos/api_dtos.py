"""
Data Transfer Objects (DTOs) for API
Separates API contracts from domain entities.
"""
from pydantic import BaseModel, Field
from typing import List


class ReelDTO(BaseModel):
    """API DTO for Reel data."""
    id: str | int
    title: str
    description: str | None = None
    creatorId: str | None = None
    views: int = Field(ge=0)
    likes: int = Field(ge=0)
    watchTime: float = Field(ge=0)
    shares: int = Field(ge=0)
    category: str
    score: float = 0.0
    mediaUrl: str | None = None
    thumbnailUrl: str | None = None


class RankingParametersDTO(BaseModel):
    """API DTO for ranking parameters."""
    wViews: float = Field(ge=0)
    wLikes: float = Field(ge=0)
    wWatchTime: float = Field(ge=0)
    wShares: float = Field(ge=0)


class RankRequestDTO(BaseModel):
    """API DTO for ranking request."""
    reels: List[ReelDTO]
    boxParams: RankingParametersDTO


class RankResponseDTO(BaseModel):
    """API DTO for ranking response."""
    ranked_reels: List[ReelDTO]


class HealthResponseDTO(BaseModel):
    """API DTO for health check."""
    status: str

