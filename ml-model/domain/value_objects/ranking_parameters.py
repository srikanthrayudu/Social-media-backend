"""
Value Object: RankingParameters
Immutable object representing weights for ranking algorithm.
"""
from dataclasses import dataclass
from typing import Final


@dataclass(frozen=True)
class RankingParameters:
    """
    Value object for ranking weights.
    Immutable and validates business rules.
    """
    views_weight: float
    likes_weight: float
    watch_time_weight: float
    shares_weight: float

    def __post_init__(self):
        """Validate value object constraints."""
        if self.views_weight < 0:
            raise ValueError("Views weight cannot be negative")
        if self.likes_weight < 0:
            raise ValueError("Likes weight cannot be negative")
        if self.watch_time_weight < 0:
            raise ValueError("Watch time weight cannot be negative")
        if self.shares_weight < 0:
            raise ValueError("Shares weight cannot be negative")

    def get_weights_array(self) -> list[float]:
        """Return weights as an ordered array for feature engineering."""
        return [
            self.views_weight,
            self.likes_weight,
            self.watch_time_weight,
            self.shares_weight
        ]

