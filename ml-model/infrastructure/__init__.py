"""
Infrastructure Layer
Contains implementations of external concerns: databases, ML models, APIs, etc.
"""
"""
ML Model Implementation: ReelRanker
Neural network model for ranking reels.
"""
import torch
import torch.nn as nn
import torch.nn.functional as F


class ReelRanker(nn.Module):
    """
    PyTorch neural network for reel ranking.
    Simple feed-forward network with 3 layers.
    """

    def __init__(self, input_size: int = 4, hidden_size: int = 8, hidden_size_2: int = 4):
        """
        Initialize the ranking model.

        Args:
            input_size: Number of input features (default: 4)
            hidden_size: Size of first hidden layer (default: 8)
            hidden_size_2: Size of second hidden layer (default: 4)
        """
        super().__init__()
        self.fc1 = nn.Linear(input_size, hidden_size)
        self.fc2 = nn.Linear(hidden_size, hidden_size_2)
        self.fc3 = nn.Linear(hidden_size_2, 1)

    def forward(self, x: torch.Tensor) -> torch.Tensor:
        """
        Forward pass through the network.

        Args:
            x: Input tensor of shape (batch_size, input_size)

        Returns:
            Predictions tensor of shape (batch_size, 1)
        """
        x = F.relu(self.fc1(x))
        x = F.relu(self.fc2(x))
        x = self.fc3(x)
        return x

