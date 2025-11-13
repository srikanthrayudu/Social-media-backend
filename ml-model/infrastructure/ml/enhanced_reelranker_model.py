"""
Enhanced ML Model Implementation: Enhanced ReelRanker
Improved neural network model for ranking reels with deeper architecture,
batch normalization, dropout, and support for more features.

This is an improved version of the basic ReelRanker with:
- Deeper network (5 layers)
- Batch normalization for training stability
- Dropout for regularization
- Support for extended features (up to 20+ features)
- Better initialization
"""
import torch
import torch.nn as nn
import torch.nn.functional as F


class EnhancedReelRanker(nn.Module):
    """
    Enhanced PyTorch neural network for reel ranking.
    Deep feed-forward network with 5 layers, batch norm, and dropout.

    Architecture:
    - Input Layer: configurable features (default: 10)
    - Hidden Layer 1: 128 neurons (BatchNorm + ReLU + Dropout)
    - Hidden Layer 2: 64 neurons (BatchNorm + ReLU + Dropout)
    - Hidden Layer 3: 32 neurons (BatchNorm + ReLU + Dropout)
    - Hidden Layer 4: 16 neurons (BatchNorm + ReLU)
    - Output Layer: 1 neuron (ranking score)
    """

    def __init__(
        self,
        input_size: int = 10,
        hidden_layers: tuple = (128, 64, 32, 16),
        dropout_rate: float = 0.3,
        use_batch_norm: bool = True
    ):
        """
        Initialize the enhanced ranking model.

        Args:
            input_size: Number of input features (default: 10)
            hidden_layers: Tuple of hidden layer sizes (default: (128, 64, 32, 16))
            dropout_rate: Dropout probability (default: 0.3)
            use_batch_norm: Whether to use batch normalization (default: True)
        """
        super().__init__()

        self.input_size = input_size
        self.hidden_layers = hidden_layers
        self.dropout_rate = dropout_rate
        self.use_batch_norm = use_batch_norm

        # Build layers dynamically
        layers = []
        prev_size = input_size

        for i, hidden_size in enumerate(hidden_layers):
            # Linear layer
            layers.append(nn.Linear(prev_size, hidden_size))

            # Batch normalization
            if use_batch_norm:
                layers.append(nn.BatchNorm1d(hidden_size))

            # Activation
            layers.append(nn.ReLU())

            # Dropout (except for last hidden layer)
            if i < len(hidden_layers) - 1 and dropout_rate > 0:
                layers.append(nn.Dropout(dropout_rate))

            prev_size = hidden_size

        # Output layer
        layers.append(nn.Linear(prev_size, 1))

        # Combine all layers
        self.network = nn.Sequential(*layers)

        # Initialize weights
        self._initialize_weights()

    def _initialize_weights(self):
        """Initialize weights using Xavier/Kaiming initialization."""
        for m in self.modules():
            if isinstance(m, nn.Linear):
                nn.init.kaiming_normal_(m.weight, mode='fan_in', nonlinearity='relu')
                if m.bias is not None:
                    nn.init.constant_(m.bias, 0)
            elif isinstance(m, nn.BatchNorm1d):
                nn.init.constant_(m.weight, 1)
                nn.init.constant_(m.bias, 0)

    def forward(self, x: torch.Tensor) -> torch.Tensor:
        """
        Forward pass through the network.

        Args:
            x: Input tensor of shape (batch_size, input_size)

        Returns:
            Predictions tensor of shape (batch_size, 1)
        """
        return self.network(x)


class MultiTaskReelRanker(nn.Module):
    """
    Multi-task learning model for reel ranking.
    Predicts multiple objectives: engagement, CTR, watch time.

    Architecture:
    - Shared bottom layers (feature extraction)
    - Task-specific towers for each prediction task
    """

    def __init__(
        self,
        input_size: int = 10,
        shared_layers: tuple = (128, 64),
        task_layers: tuple = (32, 16),
        dropout_rate: float = 0.3
    ):
        """
        Initialize the multi-task ranking model.

        Args:
            input_size: Number of input features
            shared_layers: Sizes of shared bottom layers
            task_layers: Sizes of task-specific layers
            dropout_rate: Dropout probability
        """
        super().__init__()

        # Shared bottom layers
        shared = []
        prev_size = input_size
        for hidden_size in shared_layers:
            shared.extend([
                nn.Linear(prev_size, hidden_size),
                nn.BatchNorm1d(hidden_size),
                nn.ReLU(),
                nn.Dropout(dropout_rate)
            ])
            prev_size = hidden_size
        self.shared_bottom = nn.Sequential(*shared)

        # Task-specific towers
        self.engagement_tower = self._build_tower(prev_size, task_layers, dropout_rate)
        self.ctr_tower = self._build_tower(prev_size, task_layers, dropout_rate)
        self.watch_time_tower = self._build_tower(prev_size, task_layers, dropout_rate)

        self._initialize_weights()

    def _build_tower(self, input_size: int, layers: tuple, dropout_rate: float) -> nn.Module:
        """Build a task-specific tower."""
        tower = []
        prev_size = input_size
        for hidden_size in layers:
            tower.extend([
                nn.Linear(prev_size, hidden_size),
                nn.BatchNorm1d(hidden_size),
                nn.ReLU(),
                nn.Dropout(dropout_rate)
            ])
            prev_size = hidden_size
        # Output layer
        tower.append(nn.Linear(prev_size, 1))
        return nn.Sequential(*tower)

    def _initialize_weights(self):
        """Initialize weights."""
        for m in self.modules():
            if isinstance(m, nn.Linear):
                nn.init.kaiming_normal_(m.weight, mode='fan_in', nonlinearity='relu')
                if m.bias is not None:
                    nn.init.constant_(m.bias, 0)
            elif isinstance(m, nn.BatchNorm1d):
                nn.init.constant_(m.weight, 1)
                nn.init.constant_(m.bias, 0)

    def forward(self, x: torch.Tensor) -> dict:
        """
        Forward pass through the network.

        Args:
            x: Input tensor of shape (batch_size, input_size)

        Returns:
            Dictionary with predictions for each task
        """
        shared_features = self.shared_bottom(x)

        return {
            'engagement': self.engagement_tower(shared_features),
            'ctr': torch.sigmoid(self.ctr_tower(shared_features)),  # CTR in [0, 1]
            'watch_time': F.relu(self.watch_time_tower(shared_features))  # Watch time >= 0
        }


class WideAndDeepRanker(nn.Module):
    """
    Wide & Deep Learning model for recommendations.
    Combines memorization (wide) with generalization (deep).

    Reference: "Wide & Deep Learning for Recommender Systems" (Google, 2016)
    """

    def __init__(
        self,
        wide_features: int = 4,
        deep_features: int = 10,
        deep_layers: tuple = (128, 64, 32),
        dropout_rate: float = 0.3
    ):
        """
        Initialize the Wide & Deep model.

        Args:
            wide_features: Number of features for wide part (categorical/cross features)
            deep_features: Number of features for deep part (continuous features)
            deep_layers: Sizes of deep network layers
            dropout_rate: Dropout probability for deep part
        """
        super().__init__()

        # Wide part (linear model)
        self.wide = nn.Linear(wide_features, 1)

        # Deep part (neural network)
        deep = []
        prev_size = deep_features
        for hidden_size in deep_layers:
            deep.extend([
                nn.Linear(prev_size, hidden_size),
                nn.BatchNorm1d(hidden_size),
                nn.ReLU(),
                nn.Dropout(dropout_rate)
            ])
            prev_size = hidden_size
        deep.append(nn.Linear(prev_size, 1))
        self.deep = nn.Sequential(*deep)

        self._initialize_weights()

    def _initialize_weights(self):
        """Initialize weights."""
        for m in self.modules():
            if isinstance(m, nn.Linear):
                nn.init.kaiming_normal_(m.weight, mode='fan_in', nonlinearity='relu')
                if m.bias is not None:
                    nn.init.constant_(m.bias, 0)
            elif isinstance(m, nn.BatchNorm1d):
                nn.init.constant_(m.weight, 1)
                nn.init.constant_(m.bias, 0)

    def forward(self, wide_x: torch.Tensor, deep_x: torch.Tensor) -> torch.Tensor:
        """
        Forward pass through the Wide & Deep network.

        Args:
            wide_x: Wide features tensor of shape (batch_size, wide_features)
            deep_x: Deep features tensor of shape (batch_size, deep_features)

        Returns:
            Predictions tensor of shape (batch_size, 1)
        """
        wide_output = self.wide(wide_x)
        deep_output = self.deep(deep_x)

        # Combine wide and deep
        output = wide_output + deep_output

        return output


class AttentionReelRanker(nn.Module):
    """
    Attention-based ranking model.
    Uses self-attention to focus on important features.
    """

    def __init__(
        self,
        input_size: int = 10,
        hidden_size: int = 64,
        num_heads: int = 4,
        num_layers: int = 2,
        dropout_rate: float = 0.3
    ):
        """
        Initialize the attention-based ranking model.

        Args:
            input_size: Number of input features
            hidden_size: Hidden dimension size
            num_heads: Number of attention heads
            num_layers: Number of transformer layers
            dropout_rate: Dropout probability
        """
        super().__init__()

        # Feature embedding
        self.feature_embed = nn.Linear(input_size, hidden_size)

        # Positional encoding (for feature position)
        self.pos_encoding = nn.Parameter(torch.randn(1, input_size, hidden_size))

        # Transformer encoder layers
        encoder_layer = nn.TransformerEncoderLayer(
            d_model=hidden_size,
            nhead=num_heads,
            dim_feedforward=hidden_size * 4,
            dropout=dropout_rate,
            batch_first=True
        )
        self.transformer = nn.TransformerEncoder(encoder_layer, num_layers=num_layers)

        # Output layers
        self.fc_out = nn.Sequential(
            nn.Linear(hidden_size, 32),
            nn.ReLU(),
            nn.Dropout(dropout_rate),
            nn.Linear(32, 1)
        )

        self._initialize_weights()

    def _initialize_weights(self):
        """Initialize weights."""
        for m in self.modules():
            if isinstance(m, nn.Linear):
                nn.init.xavier_uniform_(m.weight)
                if m.bias is not None:
                    nn.init.constant_(m.bias, 0)

    def forward(self, x: torch.Tensor) -> torch.Tensor:
        """
        Forward pass through the attention network.

        Args:
            x: Input tensor of shape (batch_size, input_size)

        Returns:
            Predictions tensor of shape (batch_size, 1)
        """
        batch_size = x.size(0)

        # Reshape to (batch_size, num_features, 1)
        x = x.unsqueeze(2)

        # Embed features
        x = self.feature_embed(x.transpose(1, 2))  # (batch_size, 1, hidden_size)

        # Add positional encoding
        x = x + self.pos_encoding[:, :1, :]

        # Apply transformer
        x = self.transformer(x)

        # Global average pooling
        x = x.mean(dim=1)  # (batch_size, hidden_size)

        # Output
        output = self.fc_out(x)

        return output


# Model factory function
def create_model(model_type: str = "enhanced", **kwargs):
    """
    Factory function to create different model types.

    Args:
        model_type: Type of model to create
            - "basic": Original simple model
            - "enhanced": Enhanced deep model (default)
            - "multitask": Multi-task learning model
            - "wide_deep": Wide & Deep model
            - "attention": Attention-based model
        **kwargs: Additional arguments for model initialization

    Returns:
        Initialized model
    """
    if model_type == "enhanced":
        return EnhancedReelRanker(**kwargs)
    elif model_type == "multitask":
        return MultiTaskReelRanker(**kwargs)
    elif model_type == "wide_deep":
        return WideAndDeepRanker(**kwargs)
    elif model_type == "attention":
        return AttentionReelRanker(**kwargs)
    else:
        raise ValueError(f"Unknown model type: {model_type}")

