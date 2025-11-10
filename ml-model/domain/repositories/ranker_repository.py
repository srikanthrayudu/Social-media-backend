"""
Repository Interface: RankerRepository
Abstract interface for ML model persistence and loading.
"""
from abc import ABC, abstractmethod
from typing import Any


class IRankerRepository(ABC):
    """
    Repository interface for ML model management.
    Follows the Repository pattern from DDD.
    """

    @abstractmethod
    def load_model(self) -> Any:
        """Load the trained ranking model."""
        pass

    @abstractmethod
    def save_model(self, model: Any, path: str) -> None:
        """Persist the model to storage."""
        pass

    @abstractmethod
    def is_model_trained(self) -> bool:
        """Check if model is trained and ready."""
        pass

