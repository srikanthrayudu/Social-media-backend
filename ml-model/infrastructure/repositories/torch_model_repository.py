"""
Repository Implementation: TorchModelRepository
Concrete implementation of IRankerRepository for PyTorch models.
"""
import os
import torch
import torch.nn as nn
from typing import Optional

from domain.repositories import IRankerRepository
from infrastructure.ml import ReelRanker


class TorchModelRepository(IRankerRepository):
    """
    Concrete repository for managing PyTorch models.
    Implements persistence and loading of trained models.
    """

    def __init__(self, model_path: Optional[str] = None):
        """
        Args:
            model_path: Path where model is stored (optional)
        """
        self.model_path = model_path or os.getenv("MODEL_PATH", "model/checkpoint.pth")
        self._model: Optional[nn.Module] = None

    def load_model(self) -> nn.Module:
        """
        Load the ranking model from disk or create new one.

        Returns:
            Loaded or newly created model
        """
        if self._model is None:
            self._model = ReelRanker()

            if os.path.exists(self.model_path):
                try:
                    self._model.load_state_dict(torch.load(self.model_path))
                    self._model.eval()
                except Exception as e:
                    print(f"Could not load model from {self.model_path}: {e}")

        return self._model

    def save_model(self, model: nn.Module, path: str) -> None:
        """
        Persist model to disk.

        Args:
            model: The model to save
            path: File path for saving
        """
        os.makedirs(os.path.dirname(path), exist_ok=True)
        torch.save(model.state_dict(), path)

    def is_model_trained(self) -> bool:
        """
        Check if a trained model exists.

        Returns:
            True if model file exists, False otherwise
        """
        return os.path.exists(self.model_path)

