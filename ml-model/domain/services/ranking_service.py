"""
Domain Service: RankingService
Encapsulates core ranking business logic that doesn't belong to a single entity.
"""
from typing import List
from domain.entities import Reel
from domain.value_objects import RankingParameters


class RankingService:
    """
    Domain service for ranking operations.
    Contains business logic that operates on multiple entities.
    """

    @staticmethod
    def sort_reels_by_score(reels: List[Reel]) -> List[Reel]:
        """
        Business rule: Sort reels by score in descending order.
        Higher scores appear first.
        """
        return sorted(reels, key=lambda x: x.score or 0.0, reverse=True)

    @staticmethod
    def validate_ranking_input(reels: List[Reel], parameters: RankingParameters) -> None:
        """
        Validate that ranking inputs meet domain requirements.
        """
        if not reels:
            raise ValueError("Cannot rank empty list of reels")

        if not parameters:
            raise ValueError("Ranking parameters are required")

    @staticmethod
    def prepare_features(reel: Reel, parameters: RankingParameters) -> List[float]:
        """
        Business logic: Prepare weighted features for a single reel.
        """
        weights = parameters.get_weights_array()
        metrics = reel.get_engagement_metrics()

        return [
            float(metrics['views']) * weights[0],
            float(metrics['likes']) * weights[1],
            float(metrics['watch_time']) * weights[2],
            float(metrics['shares']) * weights[3]
        ]

