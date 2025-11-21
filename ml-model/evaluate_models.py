"""
Model Comparison and Evaluation Script
Compare different model architectures and evaluate their performance.
"""
import torch
import torch.nn as nn
import torch.optim as optim
import numpy as np
import time
from typing import Dict, List, Tuple
from datetime import datetime, timedelta
import random

from infrastructure.ml.reelranker_model import ReelRanker
from infrastructure.ml.enhanced_reelranker_model import (
    EnhancedReelRanker,
    MultiTaskReelRanker,
    WideAndDeepRanker,
    create_model
)
from domain.entities.enhanced_reel import EnhancedReel, UserContext


class ModelEvaluator:
    """
    Evaluates and compares different model architectures.
    """

    def __init__(self, device: str = "cpu"):
        self.device = torch.device(device)
        self.models = {}
        self.results = {}

    def add_model(self, name: str, model: nn.Module):
        """Add a model to the comparison."""
        model = model.to(self.device)
        self.models[name] = model
        print(f"Added model: {name}")
        print(f"  Parameters: {self._count_parameters(model):,}")

    def _count_parameters(self, model: nn.Module) -> int:
        """Count trainable parameters."""
        return sum(p.numel() for p in model.parameters() if p.requires_grad)

    def train_model(
        self,
        name: str,
        train_data: Tuple[torch.Tensor, torch.Tensor],
        epochs: int = 100,
        learning_rate: float = 0.001,
        batch_size: int = 32,
        verbose: bool = True
    ) -> Dict:
        """
        Train a model and return training metrics.
        """
        model = self.models[name]
        model.train()

        features, labels = train_data
        features = features.to(self.device)
        labels = labels.to(self.device)

        # Create data loader
        dataset = torch.utils.data.TensorDataset(features, labels)
        loader = torch.utils.data.DataLoader(
            dataset, batch_size=batch_size, shuffle=True
        )

        # Setup optimizer and loss
        optimizer = optim.Adam(model.parameters(), lr=learning_rate)
        criterion = nn.MSELoss()

        # Training loop
        losses = []
        start_time = time.time()

        for epoch in range(epochs):
            epoch_loss = 0.0
            for batch_features, batch_labels in loader:
                optimizer.zero_grad()

                # Forward pass
                predictions = model(batch_features)
                loss = criterion(predictions, batch_labels)

                # Backward pass
                loss.backward()
                optimizer.step()

                epoch_loss += loss.item()

            avg_loss = epoch_loss / len(loader)
            losses.append(avg_loss)

            if verbose and (epoch + 1) % 20 == 0:
                print(f"  Epoch {epoch+1}/{epochs}, Loss: {avg_loss:.6f}")

        training_time = time.time() - start_time

        # Training metrics
        metrics = {
            'final_loss': losses[-1],
            'training_time': training_time,
            'losses': losses,
            'epochs': epochs
        }

        self.results[name] = metrics

        if verbose:
            print(f"\nTraining completed for {name}")
            print(f"  Final Loss: {metrics['final_loss']:.6f}")
            print(f"  Training Time: {training_time:.2f}s")

        return metrics

    def evaluate_model(
        self,
        name: str,
        test_data: Tuple[torch.Tensor, torch.Tensor],
        verbose: bool = True
    ) -> Dict:
        """
        Evaluate model on test data.
        """
        model = self.models[name]
        model.eval()

        features, labels = test_data
        features = features.to(self.device)
        labels = labels.to(self.device)

        with torch.no_grad():
            start_time = time.time()
            predictions = model(features)
            inference_time = time.time() - start_time

            # Calculate metrics
            mse = nn.MSELoss()(predictions, labels).item()
            mae = nn.L1Loss()(predictions, labels).item()

            # R² score
            ss_res = torch.sum((labels - predictions) ** 2).item()
            ss_tot = torch.sum((labels - labels.mean()) ** 2).item()
            r2 = 1 - (ss_res / ss_tot) if ss_tot > 0 else 0

        metrics = {
            'mse': mse,
            'rmse': np.sqrt(mse),
            'mae': mae,
            'r2': r2,
            'inference_time': inference_time,
            'samples': len(features),
            'throughput': len(features) / inference_time
        }

        if verbose:
            print(f"\nEvaluation results for {name}")
            print(f"  MSE: {metrics['mse']:.6f}")
            print(f"  RMSE: {metrics['rmse']:.6f}")
            print(f"  MAE: {metrics['mae']:.6f}")
            print(f"  R²: {metrics['r2']:.6f}")
            print(f"  Inference Time: {metrics['inference_time']:.4f}s")
            print(f"  Throughput: {metrics['throughput']:.1f} samples/sec")

        self.results[name].update(metrics)
        return metrics

    def compare_models(self):
        """
        Print comparison table of all models.
        """
        print("\n" + "="*80)
        print("MODEL COMPARISON SUMMARY")
        print("="*80)

        # Header
        print(f"{'Model':<20} {'Params':>12} {'Train Time':>12} {'RMSE':>10} {'R²':>8} {'Throughput':>12}")
        print("-"*80)

        # Sort by R² score
        sorted_models = sorted(
            self.results.items(),
            key=lambda x: x[1].get('r2', 0),
            reverse=True
        )

        for name, metrics in sorted_models:
            model = self.models[name]
            params = self._count_parameters(model)
            train_time = metrics.get('training_time', 0)
            rmse = metrics.get('rmse', 0)
            r2 = metrics.get('r2', 0)
            throughput = metrics.get('throughput', 0)

            print(f"{name:<20} {params:>12,} {train_time:>11.2f}s {rmse:>10.6f} {r2:>8.4f} {throughput:>10.1f}/s")

        print("="*80)

    def get_best_model(self, metric: str = 'r2') -> Tuple[str, nn.Module]:
        """
        Get the best model based on a metric.
        """
        best_name = max(
            self.results.items(),
            key=lambda x: x[1].get(metric, 0)
        )[0]

        return best_name, self.models[best_name]


def generate_enhanced_training_data(
    num_samples: int = 1000,
    num_features: int = 10
) -> Tuple[torch.Tensor, torch.Tensor]:
    """
    Generate synthetic training data with enhanced features.

    Args:
        num_samples: Number of training samples
        num_features: Number of features

    Returns:
        Tuple of (features, labels)
    """
    features = []
    labels = []

    # Define feature importance weights
    feature_weights = np.random.uniform(0.5, 2.0, num_features)
    feature_weights = feature_weights / feature_weights.sum()  # Normalize

    for _ in range(num_samples):
        # Generate random normalized features [0, 1]
        feature_vec = np.random.uniform(0, 1, num_features)

        # Add some correlations
        if num_features >= 4:
            feature_vec[1] = feature_vec[0] * 0.7 + np.random.uniform(0, 0.3)  # Likes correlated with views
            feature_vec[2] = feature_vec[0] * 0.5 + np.random.uniform(0, 0.5)  # Shares correlated with views

        # Compute target score (weighted sum with some non-linearity)
        score = np.dot(feature_vec, feature_weights)

        # Add non-linear interactions
        if num_features >= 4:
            score += 0.1 * feature_vec[0] * feature_vec[1]  # Interaction: views * likes
            score += 0.05 * feature_vec[2] ** 2  # Non-linear: shares squared

        # Add noise
        score += np.random.normal(0, 0.05)

        # Clip to [0, 1]
        score = np.clip(score, 0, 1)

        features.append(feature_vec)
        labels.append([score])

    return torch.FloatTensor(features), torch.FloatTensor(labels)


def generate_enhanced_reels(num_reels: int = 100) -> List[EnhancedReel]:
    """
    Generate synthetic EnhancedReel objects for testing.
    """
    categories = [
        "Photography",
        "Technology",
        "Travel",
        "Food",
        "Fashion",
        "Gaming",
        "Sports",
        "Health",
        "Education",
        "ArtAndDesign",
        "Business",
        "Music",
        "Science",
        "Politics",
        "Lifestyle",
    ]
    reels = []

    base_time = datetime.now()

    for i in range(num_reels):
        # Random metrics
        views = random.randint(100, 100000)
        likes = int(views * random.uniform(0.01, 0.15))
        shares = int(likes * random.uniform(0.05, 0.3))
        comments = int(likes * random.uniform(0.1, 0.5))
        watch_time = random.uniform(10, 50)
        duration = random.uniform(15, 120)

        # Temporal
        hours_ago = random.uniform(0, 168)  # 0-7 days
        created_at = base_time - timedelta(hours=hours_ago)

        # Content
        category = random.choice(categories)
        has_audio = random.random() > 0.1  # 90% have audio
        creator_id = f"creator_{random.randint(1, 50)}"
        creator_followers = random.randint(100, 1000000)

        reel = EnhancedReel(
            id=f"reel_{i}",
            views=views,
            likes=likes,
            watch_time=watch_time,
            shares=shares,
            created_at=created_at,
            duration=duration,
            category=category,
            has_audio=has_audio,
            creator_id=creator_id,
            creator_followers=creator_followers,
            comments_count=comments,
            title=f"Video {i}: Amazing {category} content"
        )

        reels.append(reel)

    return reels


def main():
    """
    Main evaluation script.
    """
    print("="*80)
    print("ML MODEL EVALUATION & COMPARISON")
    print("="*80)

    # Initialize evaluator
    evaluator = ModelEvaluator(device="cpu")

    # Generate training data
    print("\nGenerating training data...")
    train_features, train_labels = generate_enhanced_training_data(
        num_samples=2000, num_features=10
    )
    test_features, test_labels = generate_enhanced_training_data(
        num_samples=500, num_features=10
    )
    print(f"  Training samples: {len(train_features)}")
    print(f"  Test samples: {len(test_features)}")
    print(f"  Features: {train_features.shape[1]}")

    # Add models to compare
    print("\n" + "-"*80)
    print("Adding models...")
    print("-"*80)

    # 1. Basic model (original)
    evaluator.add_model("Basic (3-layer)", ReelRanker(input_size=10, hidden_size=16, hidden_size_2=8))

    # 2. Enhanced model (deep)
    evaluator.add_model("Enhanced (5-layer)", EnhancedReelRanker(
        input_size=10,
        hidden_layers=(128, 64, 32, 16),
        dropout_rate=0.3
    ))

    # 3. Enhanced without batch norm
    evaluator.add_model("Enhanced (no BN)", EnhancedReelRanker(
        input_size=10,
        hidden_layers=(128, 64, 32, 16),
        dropout_rate=0.3,
        use_batch_norm=False
    ))

    # 4. Smaller enhanced model
    evaluator.add_model("Enhanced (small)", EnhancedReelRanker(
        input_size=10,
        hidden_layers=(64, 32, 16),
        dropout_rate=0.2
    ))

    # 5. Larger enhanced model
    evaluator.add_model("Enhanced (large)", EnhancedReelRanker(
        input_size=10,
        hidden_layers=(256, 128, 64, 32),
        dropout_rate=0.4
    ))

    # Train all models
    print("\n" + "-"*80)
    print("Training models...")
    print("-"*80)

    for name in evaluator.models.keys():
        print(f"\nTraining {name}...")
        evaluator.train_model(
            name,
            (train_features, train_labels),
            epochs=100,
            learning_rate=0.001,
            batch_size=32,
            verbose=True
        )

    # Evaluate all models
    print("\n" + "-"*80)
    print("Evaluating models...")
    print("-"*80)

    for name in evaluator.models.keys():
        evaluator.evaluate_model(
            name,
            (test_features, test_labels),
            verbose=True
        )

    # Compare models
    evaluator.compare_models()

    # Get best model
    best_name, best_model = evaluator.get_best_model(metric='r2')
    print(f"\n🏆 Best Model: {best_name} (R² = {evaluator.results[best_name]['r2']:.6f})")

    # Test with EnhancedReel objects
    print("\n" + "-"*80)
    print("Testing with EnhancedReel objects...")
    print("-"*80)

    reels = generate_enhanced_reels(num_reels=20)
    print(f"\nGenerated {len(reels)} test reels")

    # Score reels with best model
    best_model.eval()
    with torch.no_grad():
        for reel in reels:
            features = torch.FloatTensor([reel.get_feature_vector()])
            score = best_model(features).item()
            reel.assign_score(score)

    # Show top 5 ranked reels
    ranked = sorted(reels, key=lambda r: r.score, reverse=True)
    print("\nTop 5 Ranked Reels:")
    for i, reel in enumerate(ranked[:5], 1):
        print(f"{i}. {reel.id} (category: {reel.category})")
        print(f"   Score: {reel.score:.4f}, Views: {reel.views:,}, Likes: {reel.likes:,}")
        print(f"   Engagement: {reel.engagement_rate:.3f}, Recency: {reel.recency_score:.3f}")

    print("\n" + "="*80)
    print("Evaluation completed!")
    print("="*80)


if __name__ == "__main__":
    main()
