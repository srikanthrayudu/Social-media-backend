# ML Model Improvement Guide - Without Changing Input/Output

## 📋 Overview

This guide explains how to create or improve the machine learning model in the `ml-model` service **without changing the input/output interface**. The current service has a well-defined API contract that other services depend on, so we'll keep that intact while enhancing the internal ML model.

---

## 🔍 Current Architecture

### Input Interface (Fixed)
```python
# API Request DTO
{
  "reels": [
    {
      "id": "reel1",
      "title": "Amazing Video",
      "views": 1000,
      "likes": 100,
      "watchTime": 45.5,
      "shares": 25,
      "category": "entertainment",
      "creatorId": "user1",
      "description": "Optional description"
    }
  ],
  "boxParams": {
    "wViews": 0.3,      # Weight for views
    "wLikes": 0.3,      # Weight for likes
    "wWatchTime": 0.3,  # Weight for watch time
    "wShares": 0.1      # Weight for shares
  }
}
```

### Output Interface (Fixed)
```python
# API Response DTO
{
  "ranked_reels": [
    {
      "id": "reel1",
      "title": "Amazing Video",
      "views": 1000,
      "likes": 100,
      "watchTime": 45.5,
      "shares": 25,
      "category": "entertainment",
      "score": 0.856,    # ML model assigns this score
      "creatorId": "user1",
      "description": "Optional description"
    }
  ]
}
```

**Key Constraint**: The model must accept these 4 basic features (views, likes, watchTime, shares) and output a ranking score.

---

## 🎯 What You CAN Change (Without Breaking Interface)

### 1. **Neural Network Architecture**
You can completely redesign the model's internal architecture:

#### Current Simple Model
```python
# File: ml-model/model/ranker.py
class ReelRanker(nn.Module):
    def __init__(self):
        super().__init__()
        self.fc1 = nn.Linear(4, 8)    # 4 input features
        self.fc2 = nn.Linear(8, 4)
        self.fc3 = nn.Linear(4, 1)    # 1 output score

    def forward(self, x):
        x = F.relu(self.fc1(x))
        x = F.relu(self.fc2(x))
        x = self.fc3(x)
        return x
```

#### Enhanced Model Options

**Option A: Deeper Neural Network**
```python
class EnhancedReelRanker(nn.Module):
    def __init__(self):
        super().__init__()
        self.fc1 = nn.Linear(4, 128)
        self.bn1 = nn.BatchNorm1d(128)
        self.dropout1 = nn.Dropout(0.3)
        
        self.fc2 = nn.Linear(128, 64)
        self.bn2 = nn.BatchNorm1d(64)
        self.dropout2 = nn.Dropout(0.3)
        
        self.fc3 = nn.Linear(64, 32)
        self.bn3 = nn.BatchNorm1d(32)
        
        self.fc4 = nn.Linear(32, 16)
        self.fc5 = nn.Linear(16, 1)

    def forward(self, x):
        x = self.dropout1(F.relu(self.bn1(self.fc1(x))))
        x = self.dropout2(F.relu(self.bn2(self.fc2(x))))
        x = F.relu(self.bn3(self.fc3(x)))
        x = F.relu(self.fc4(x))
        x = self.fc5(x)
        return x
```

**Option B: Residual Connections**
```python
class ResidualReelRanker(nn.Module):
    def __init__(self):
        super().__init__()
        self.input_layer = nn.Linear(4, 64)
        
        # Residual blocks
        self.res_block1 = ResidualBlock(64, 64)
        self.res_block2 = ResidualBlock(64, 64)
        
        self.output_layer = nn.Linear(64, 1)

    def forward(self, x):
        x = F.relu(self.input_layer(x))
        x = self.res_block1(x)
        x = self.res_block2(x)
        x = self.output_layer(x)
        return x

class ResidualBlock(nn.Module):
    def __init__(self, in_features, out_features):
        super().__init__()
        self.fc1 = nn.Linear(in_features, out_features)
        self.bn1 = nn.BatchNorm1d(out_features)
        self.fc2 = nn.Linear(out_features, out_features)
        self.bn2 = nn.BatchNorm1d(out_features)
        
    def forward(self, x):
        residual = x
        x = F.relu(self.bn1(self.fc1(x)))
        x = self.bn2(self.fc2(x))
        x = x + residual  # Skip connection
        return F.relu(x)
```

**Option C: Attention Mechanism**
```python
class AttentionReelRanker(nn.Module):
    def __init__(self):
        super().__init__()
        self.feature_embedding = nn.Linear(4, 64)
        
        # Self-attention layer
        self.attention = nn.MultiheadAttention(
            embed_dim=64, 
            num_heads=4, 
            batch_first=True
        )
        
        self.fc1 = nn.Linear(64, 32)
        self.fc2 = nn.Linear(32, 1)

    def forward(self, x):
        # Embed features
        x = self.feature_embedding(x)
        
        # Add batch dimension for attention
        x = x.unsqueeze(1)  # [batch, 1, 64]
        
        # Self-attention
        x, _ = self.attention(x, x, x)
        x = x.squeeze(1)  # [batch, 64]
        
        # Output layers
        x = F.relu(self.fc1(x))
        x = self.fc2(x)
        return x
```

---

### 2. **Feature Engineering** (Internal)

While the API only provides 4 features, you can engineer additional features internally:

```python
class FeatureEngineer:
    """Engineer additional features from the basic 4"""
    
    @staticmethod
    def engineer_features(views, likes, watch_time, shares):
        """
        Convert 4 input features to 10+ engineered features
        """
        # Original features
        f1 = views
        f2 = likes
        f3 = watch_time
        f4 = shares
        
        # Derived features
        f5 = likes / (views + 1)           # Like rate
        f6 = shares / (views + 1)          # Share rate
        f7 = likes * watch_time            # Engagement intensity
        f8 = np.log1p(views)               # Log-scaled views
        f9 = np.log1p(likes)               # Log-scaled likes
        f10 = np.sqrt(shares)              # Square root of shares
        
        # Interaction features
        f11 = f5 * f6                      # Like rate × Share rate
        f12 = (likes + shares) / (views + 1)  # Total engagement rate
        
        return np.array([f1, f2, f3, f4, f5, f6, f7, f8, f9, f10, f11, f12])


# Modified model to accept engineered features
class AdvancedReelRanker(nn.Module):
    def __init__(self, num_features=12):
        super().__init__()
        self.fc1 = nn.Linear(num_features, 64)  # Accept 12 features
        self.fc2 = nn.Linear(64, 32)
        self.fc3 = nn.Linear(32, 1)

    def forward(self, x):
        x = F.relu(self.fc1(x))
        x = F.relu(self.fc2(x))
        x = self.fc3(x)
        return x
```

**Update the ranking service:**
```python
# File: ml-model/domain/services/ranking_service.py

def prepare_features(self, reel: Reel, parameters: RankingParameters) -> list:
    """Prepare feature vector with engineering"""
    
    # Basic features
    views = reel.views
    likes = reel.likes
    watch_time = reel.watch_time
    shares = reel.shares
    
    # Engineer additional features
    engineered = FeatureEngineer.engineer_features(
        views, likes, watch_time, shares
    )
    
    return engineered.tolist()
```

---

### 3. **Training Strategy**

#### Current: Simple Dummy Training
```python
# File: ml-model/application/services/model_training_service.py
def train_with_dummy_data(self):
    """Basic training with random data"""
    # ... simple training
```

#### Enhanced: Advanced Training

**Option A: Real Data Training**
```python
class EnhancedTrainingService:
    def train_with_real_data(self, data_path: str):
        """Train with real user interaction data"""
        
        # Load data from CSV/JSON/Database
        df = pd.read_csv(data_path)
        
        # Features: views, likes, watchTime, shares
        X = df[['views', 'likes', 'watchTime', 'shares']].values
        
        # Target: actual engagement score (from user behavior)
        y = df['engagement_score'].values
        
        # Split data
        X_train, X_val, y_train, y_val = train_test_split(
            X, y, test_size=0.2, random_state=42
        )
        
        # Create dataloaders
        train_dataset = TensorDataset(
            torch.FloatTensor(X_train), 
            torch.FloatTensor(y_train)
        )
        train_loader = DataLoader(
            train_dataset, 
            batch_size=32, 
            shuffle=True
        )
        
        # Training loop
        optimizer = torch.optim.Adam(self.model.parameters(), lr=0.001)
        criterion = nn.MSELoss()
        
        for epoch in range(100):
            self.model.train()
            for batch_X, batch_y in train_loader:
                optimizer.zero_grad()
                predictions = self.model(batch_X)
                loss = criterion(predictions, batch_y.unsqueeze(1))
                loss.backward()
                optimizer.step()
            
            # Validation
            if epoch % 10 == 0:
                val_loss = self.evaluate(X_val, y_val)
                print(f"Epoch {epoch}, Val Loss: {val_loss:.4f}")
        
        # Save trained model
        self.model_repository.save_model(self.model)
```

**Option B: Online Learning**
```python
class OnlineLearningService:
    """Update model incrementally with new data"""
    
    def update_with_feedback(self, reel_id: str, actual_engagement: float):
        """Update model based on actual user engagement"""
        
        # Get reel features from database
        reel = self.get_reel_data(reel_id)
        
        # Prepare features
        X = self.prepare_features(reel)
        y_true = actual_engagement
        
        # Get current prediction
        with torch.no_grad():
            y_pred = self.model(X)
        
        # Calculate error
        error = y_true - y_pred
        
        # Update model if error is significant
        if abs(error) > 0.1:
            self.model.train()
            optimizer = torch.optim.SGD(self.model.parameters(), lr=0.001)
            criterion = nn.MSELoss()
            
            optimizer.zero_grad()
            prediction = self.model(X)
            loss = criterion(prediction, torch.FloatTensor([y_true]))
            loss.backward()
            optimizer.step()
            
            self.model.eval()
```

---

### 4. **Loss Functions**

Change the loss function to optimize for different objectives:

```python
# Option 1: MSE (Current)
criterion = nn.MSELoss()

# Option 2: Huber Loss (Robust to outliers)
criterion = nn.SmoothL1Loss()

# Option 3: Ranking Loss (Pairwise)
class RankingLoss(nn.Module):
    def forward(self, predictions, targets):
        """Optimize for correct ordering"""
        # ... pairwise ranking loss
        pass

# Option 4: Weighted Loss (Emphasize certain samples)
class WeightedMSELoss(nn.Module):
    def forward(self, predictions, targets, weights):
        mse = (predictions - targets) ** 2
        return torch.mean(mse * weights)

# Option 5: Multi-Task Loss
class MultiTaskLoss(nn.Module):
    def forward(self, pred_dict, target_dict):
        engagement_loss = F.mse_loss(pred_dict['engagement'], target_dict['engagement'])
        ctr_loss = F.binary_cross_entropy(pred_dict['ctr'], target_dict['ctr'])
        watch_time_loss = F.mse_loss(pred_dict['watch_time'], target_dict['watch_time'])
        
        # Weighted combination
        total_loss = 0.5 * engagement_loss + 0.3 * ctr_loss + 0.2 * watch_time_loss
        return total_loss
```

---

### 5. **Post-Processing**

Add post-processing to improve ranking quality:

```python
class RankingPostProcessor:
    """Improve ranking after model prediction"""
    
    @staticmethod
    def apply_diversity(reels: List[Reel]) -> List[Reel]:
        """Ensure diversity in ranked results"""
        ranked = []
        categories_seen = set()
        
        # First pass: one from each category
        for reel in reels:
            if reel.category not in categories_seen:
                ranked.append(reel)
                categories_seen.add(reel.category)
        
        # Second pass: add remaining by score
        remaining = [r for r in reels if r not in ranked]
        remaining.sort(key=lambda r: r.score, reverse=True)
        ranked.extend(remaining)
        
        return ranked
    
    @staticmethod
    def apply_freshness_boost(reels: List[Reel]) -> List[Reel]:
        """Boost recently created content"""
        import datetime
        
        for reel in reels:
            # Assume reel has created_at timestamp
            age_hours = (datetime.now() - reel.created_at).total_seconds() / 3600
            
            # Boost fresh content (< 24 hours)
            if age_hours < 24:
                freshness_boost = 1.0 + (0.2 * (24 - age_hours) / 24)
                reel.score *= freshness_boost
        
        # Re-sort
        reels.sort(key=lambda r: r.score, reverse=True)
        return reels
    
    @staticmethod
    def apply_mmr(reels: List[Reel], lambda_param: float = 0.5) -> List[Reel]:
        """Maximal Marginal Relevance for diversity"""
        if not reels:
            return []
        
        ranked = [reels[0]]  # Start with top-scored
        remaining = reels[1:]
        
        while remaining:
            best_idx = 0
            best_mmr = -float('inf')
            
            for i, candidate in enumerate(remaining):
                # Relevance score
                relevance = candidate.score
                
                # Diversity penalty (similar to already ranked)
                max_similarity = max(
                    calculate_similarity(candidate, ranked_reel)
                    for ranked_reel in ranked
                )
                
                # MMR score
                mmr = lambda_param * relevance - (1 - lambda_param) * max_similarity
                
                if mmr > best_mmr:
                    best_mmr = mmr
                    best_idx = i
            
            ranked.append(remaining.pop(best_idx))
        
        return ranked
```

---

## 🛠️ Step-by-Step Implementation

### Step 1: Create New Model Architecture

Create a new file: `ml-model/infrastructure/ml/custom_reelranker_model.py`

```python
import torch
import torch.nn as nn
import torch.nn.functional as F

class CustomReelRanker(nn.Module):
    """Your custom model architecture"""
    
    def __init__(self, input_size=4):
        super().__init__()
        
        # Define your architecture here
        self.fc1 = nn.Linear(input_size, 128)
        self.bn1 = nn.BatchNorm1d(128)
        self.dropout1 = nn.Dropout(0.3)
        
        self.fc2 = nn.Linear(128, 64)
        self.bn2 = nn.BatchNorm1d(64)
        self.dropout2 = nn.Dropout(0.3)
        
        self.fc3 = nn.Linear(64, 32)
        self.fc4 = nn.Linear(32, 1)
        
        self._initialize_weights()
    
    def _initialize_weights(self):
        for m in self.modules():
            if isinstance(m, nn.Linear):
                nn.init.kaiming_normal_(m.weight)
                if m.bias is not None:
                    nn.init.constant_(m.bias, 0)
    
    def forward(self, x):
        x = self.dropout1(F.relu(self.bn1(self.fc1(x))))
        x = self.dropout2(F.relu(self.bn2(self.fc2(x))))
        x = F.relu(self.fc3(x))
        x = self.fc4(x)
        return x
```

### Step 2: Update Model Repository

Modify: `ml-model/infrastructure/repositories/torch_model_repository.py`

```python
from infrastructure.ml.custom_reelranker_model import CustomReelRanker
# from infrastructure.ml.reelranker_model import ReelRanker  # Old model

class TorchModelRepository:
    def __init__(self, model_path: str = "model/weights/reelranker.pth"):
        self.model_path = model_path
        # self.model_class = ReelRanker  # Old
        self.model_class = CustomReelRanker  # New

    def load_model(self):
        """Load or initialize model"""
        model = self.model_class()
        
        if os.path.exists(self.model_path):
            try:
                model.load_state_dict(torch.load(self.model_path))
                print(f"✅ Loaded model from {self.model_path}")
            except Exception as e:
                print(f"⚠️ Could not load model: {e}. Using fresh model.")
        else:
            print("📝 Initializing fresh model")
        
        model.eval()
        return model
```

### Step 3: Improve Training (Optional)

Create: `ml-model/application/services/advanced_training_service.py`

```python
import torch
import torch.nn as nn
from torch.utils.data import DataLoader, TensorDataset
import numpy as np

class AdvancedTrainingService:
    def __init__(self, model, model_repository):
        self.model = model
        self.model_repository = model_repository
    
    def train_with_synthetic_data(self, num_samples=10000):
        """Generate better synthetic data for training"""
        
        # Generate realistic synthetic data
        X, y = self._generate_realistic_data(num_samples)
        
        # Split train/val
        split = int(0.8 * num_samples)
        X_train, X_val = X[:split], X[split:]
        y_train, y_val = y[:split], y[split:]
        
        # Create dataloaders
        train_dataset = TensorDataset(
            torch.FloatTensor(X_train), 
            torch.FloatTensor(y_train)
        )
        train_loader = DataLoader(train_dataset, batch_size=32, shuffle=True)
        
        # Training setup
        optimizer = torch.optim.Adam(self.model.parameters(), lr=0.001)
        criterion = nn.MSELoss()
        scheduler = torch.optim.lr_scheduler.ReduceLROnPlateau(
            optimizer, mode='min', patience=5
        )
        
        # Training loop
        best_val_loss = float('inf')
        patience_counter = 0
        
        for epoch in range(100):
            # Train
            self.model.train()
            train_loss = 0
            for batch_X, batch_y in train_loader:
                optimizer.zero_grad()
                predictions = self.model(batch_X)
                loss = criterion(predictions, batch_y.unsqueeze(1))
                loss.backward()
                optimizer.step()
                train_loss += loss.item()
            
            # Validate
            self.model.eval()
            with torch.no_grad():
                val_pred = self.model(torch.FloatTensor(X_val))
                val_loss = criterion(val_pred, torch.FloatTensor(y_val).unsqueeze(1))
            
            # Learning rate scheduling
            scheduler.step(val_loss)
            
            # Early stopping
            if val_loss < best_val_loss:
                best_val_loss = val_loss
                patience_counter = 0
                # Save best model
                self.model_repository.save_model(self.model)
            else:
                patience_counter += 1
                if patience_counter >= 10:
                    print(f"Early stopping at epoch {epoch}")
                    break
            
            if epoch % 10 == 0:
                print(f"Epoch {epoch}: Train Loss = {train_loss/len(train_loader):.4f}, "
                      f"Val Loss = {val_loss:.4f}")
    
    def _generate_realistic_data(self, num_samples):
        """Generate more realistic synthetic data"""
        np.random.seed(42)
        
        # Simulate realistic distributions
        views = np.random.lognormal(6, 2, num_samples)  # Log-normal distribution
        like_rate = np.random.beta(2, 10, num_samples)  # Beta distribution
        likes = (views * like_rate).astype(int)
        watch_time = np.random.gamma(2, 10, num_samples)
        share_rate = np.random.beta(1, 20, num_samples)
        shares = (views * share_rate).astype(int)
        
        X = np.column_stack([views, likes, watch_time, shares])
        
        # Generate target based on realistic engagement formula
        y = (
            0.3 * np.log1p(views) / 10 +
            0.4 * (likes / (views + 1)) +
            0.2 * watch_time / 60 +
            0.1 * (shares / (views + 1))
        )
        
        # Normalize
        y = (y - y.mean()) / y.std()
        
        return X, y
```

### Step 4: Update main.py (Optional)

If you created advanced training service:

```python
# ml-model/main.py

from application.services.advanced_training_service import AdvancedTrainingService

# ... existing code ...

# Replace old training with new
if os.getenv("SKIP_DUMMY_TRAIN", "0") not in {"1", "true", "TRUE", "yes", "YES"}:
    advanced_training = AdvancedTrainingService(model, model_repository)
    advanced_training.train_with_synthetic_data()
else:
    model.eval()
```

---

## 📊 Testing Your Changes

### 1. Test the Model Locally

```bash
cd ml-model
python main.py
```

### 2. Test API Request

```bash
curl -X POST http://localhost:5000/rank \
  -H "Content-Type: application/json" \
  -d '{
    "reels": [
      {
        "id": "1",
        "title": "Viral Video",
        "views": 10000,
        "likes": 1500,
        "watchTime": 55.0,
        "shares": 200,
        "category": "entertainment"
      },
      {
        "id": "2",
        "title": "Niche Content",
        "views": 100,
        "likes": 20,
        "watchTime": 30.0,
        "shares": 2,
        "category": "education"
      }
    ],
    "boxParams": {
      "wViews": 0.3,
      "wLikes": 0.3,
      "wWatchTime": 0.3,
      "wShares": 0.1
    }
  }'
```

### 3. Check Swagger UI

Open http://localhost:5000/docs and test interactively.

---

## 🎓 Best Practices

### 1. Version Your Models
```python
class CustomReelRankerV2(nn.Module):
    """Version 2 of the model"""
    pass
```

### 2. Track Experiments
Use MLflow or Weights & Biases:

```python
import mlflow

with mlflow.start_run():
    mlflow.log_param("learning_rate", 0.001)
    mlflow.log_param("batch_size", 32)
    mlflow.log_metric("val_loss", val_loss)
    mlflow.pytorch.log_model(model, "model")
```

### 3. A/B Testing
```python
class ModelSelector:
    def __init__(self):
        self.model_a = ReelRanker()  # Old model
        self.model_b = CustomReelRanker()  # New model
    
    def predict(self, features, user_id):
        # 50% of users get model A, 50% get model B
        if hash(user_id) % 2 == 0:
            return self.model_a(features)
        else:
            return self.model_b(features)
```

### 4. Monitor Performance
```python
class ModelMonitor:
    def log_prediction(self, reel_id, score, actual_engagement=None):
        """Log predictions for monitoring"""
        # Save to database or logging service
        pass
```

---

## 📚 Advanced Topics

### 1. Ensemble Models
```python
class EnsembleRanker(nn.Module):
    def __init__(self):
        self.model1 = CustomReelRankerV1()
        self.model2 = CustomReelRankerV2()
        self.model3 = EnhancedReelRanker()
    
    def forward(self, x):
        pred1 = self.model1(x)
        pred2 = self.model2(x)
        pred3 = self.model3(x)
        
        # Average ensemble
        return (pred1 + pred2 + pred3) / 3
```

### 2. Transfer Learning
```python
# Use pre-trained model as starting point
pretrained = torch.load('pretrained_ranker.pth')
model = CustomReelRanker()
model.load_state_dict(pretrained, strict=False)

# Fine-tune on your data
for param in model.fc1.parameters():
    param.requires_grad = False  # Freeze early layers

# Train only later layers
```

### 3. Neural Architecture Search
```python
# Automatically find best architecture
from ray import tune

def train_model(config):
    model = CustomReelRanker(
        hidden_size=config["hidden_size"],
        num_layers=config["num_layers"],
        dropout=config["dropout"]
    )
    # Train and return validation loss
    return {"val_loss": val_loss}

analysis = tune.run(
    train_model,
    config={
        "hidden_size": tune.choice([64, 128, 256]),
        "num_layers": tune.choice([2, 3, 4, 5]),
        "dropout": tune.uniform(0.1, 0.5)
    }
)
```

---

## 🚀 Summary

**What stays the same:**
- ✅ API endpoints (`/rank`, `/rank/batch`)
- ✅ Request DTOs (ReelDTO, RankRequestDTO)
- ✅ Response DTOs (RankResponseDTO)
- ✅ Input features (views, likes, watchTime, shares)
- ✅ Output (ranked list with scores)

**What you can improve:**
- 🔧 Neural network architecture (depth, width, activation functions)
- 🔧 Feature engineering (derive more features from the 4 inputs)
- 🔧 Training strategy (loss function, optimizer, learning rate)
- 🔧 Data generation (better synthetic or real data)
- 🔧 Post-processing (diversity, freshness, MMR)
- 🔧 Model ensembles
- 🔧 Regularization techniques

**Next Steps:**
1. Choose your architecture enhancement
2. Implement and test locally
3. Train with better data
4. Evaluate performance
5. Deploy without changing the API

Good luck with your ML model improvements! 🎉

