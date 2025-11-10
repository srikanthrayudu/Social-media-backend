"""
Use Case: Rank Reels
Application service that orchestrates the reel ranking workflow.
"""
from typing import List
import numpy as np
import torch

from domain.entities import Reel
from domain.value_objects import RankingParameters
from domain.services import RankingService


class RankReelsUseCase:
    """
    Use case for ranking a list of reels based on ML model predictions.
    Orchestrates domain logic and infrastructure concerns.
    """

    def __init__(self, model):
        """
        Args:
            model: The ML ranking model (injected dependency)
        """
        self.model = model
        self.ranking_service = RankingService()

    def execute(self, reels: List[Reel], parameters: RankingParameters) -> List[Reel]:
        """
        Execute the ranking use case.

        Args:
            reels: List of reels to rank
            parameters: Ranking parameters with weights

        Returns:
            Sorted list of reels with assigned scores
        """
        # Validation (domain logic)
        if not reels:
            return []

        self.ranking_service.validate_ranking_input(reels, parameters)

        # Feature engineering (domain service)
        features = []
        for reel in reels:
            feature_vector = self.ranking_service.prepare_features(reel, parameters)
            features.append(feature_vector)

        # ML inference (infrastructure concern, but orchestrated here)
        features_array = np.array(features, dtype=np.float32)
        features_tensor = torch.tensor(features_array, dtype=torch.float32)

        with torch.no_grad():
            predictions = self.model(features_tensor)

        scores = predictions.detach().cpu().numpy().flatten()

        # Assign scores to domain entities
        for i, reel in enumerate(reels):
            reel.assign_score(float(scores[i]))

        # Sort using domain service
        ranked_reels = self.ranking_service.sort_reels_by_score(reels)

        return ranked_reels
"""
Domain Entity: Reel
Represents a reel in the feed ranking domain.
"""
from dataclasses import dataclass
from typing import Optional


@dataclass
class Reel:
    """
    Core domain entity representing a reel/content item.
    Contains intrinsic properties and business rules.
    """
    id: str
    title: str
    views: int
    likes: int
    watch_time: float
    shares: int
    category: str
    score: Optional[float] = None

    def __post_init__(self):
        """Validate domain invariants."""
        if self.views < 0:
            raise ValueError("Views cannot be negative")
        if self.likes < 0:
            raise ValueError("Likes cannot be negative")
        if self.watch_time < 0:
            raise ValueError("Watch time cannot be negative")
        if self.shares < 0:
            raise ValueError("Shares cannot be negative")

    def assign_score(self, score: float) -> None:
        """Business rule: Assign ranking score to the reel."""
        self.score = score

    def get_engagement_metrics(self) -> dict:
        """Return key engagement metrics as a dictionary."""
        return {
            'views': self.views,
            'likes': self.likes,
            'watch_time': self.watch_time,
            'shares': self.shares
        }

