"""
Application Service: Model Training Service
Handles model training operations.
"""
import os
import logging
import numpy as np
import torch
import torch.nn as nn

logger = logging.getLogger(__name__)


class ModelTrainingService:
    """
    Application service for training the ML model.
    Encapsulates training logic and configuration.
    """

    def __init__(self, model: nn.Module):
        self.model = model

    def train_with_dummy_data(self) -> None:
        """
        Train model with synthetic data for demo purposes.
        In production, this would load real training data.
        """
        seed = int(os.getenv("DUMMY_TRAIN_SEED", "1337"))
        np.random.seed(seed)
        torch.manual_seed(seed)

        n_samples = int(os.getenv("DUMMY_TRAIN_SAMPLES", "100"))
        epochs = int(os.getenv("DUMMY_TRAIN_EPOCHS", "100"))

        # Generate synthetic training data
        X = np.random.rand(n_samples, 4) * np.array([5000, 500, 300, 50])
        y = X[:, 0] * 0.2 + X[:, 1] * 0.3 + X[:, 2] * 0.4 + X[:, 3] * 0.1

        X_tensor = torch.tensor(X, dtype=torch.float32)
        y_tensor = torch.tensor(y, dtype=torch.float32).unsqueeze(1)

        # Training loop
        optimizer = torch.optim.Adam(self.model.parameters(), lr=0.01)
        loss_fn = nn.MSELoss()

        for epoch in range(epochs):
            optimizer.zero_grad()
            outputs = self.model(X_tensor)
            loss = loss_fn(outputs, y_tensor)
            loss.backward()
            optimizer.step()

            if (epoch + 1) % 20 == 0:
                logger.info(f"Epoch [{epoch+1}/{epochs}], Loss: {loss.item():.4f}")

        logger.info("Model training completed successfully.")
        self.model.eval()

