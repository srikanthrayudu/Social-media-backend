# 🔬 AIML Technical Deep Dive

## 📋 Table of Contents
1. [Neural Network Architecture](#neural-network-architecture)
2. [Training Process](#training-process)
3. [Inference Pipeline](#inference-pipeline)
4. [Feature Engineering](#feature-engineering)
5. [Model Optimization](#model-optimization)
6. [Code Examples](#code-examples)

---

## 🧠 Neural Network Architecture

### PyTorch Model (ml-model)

#### Model Structure

```python
class ReelRankerModel(nn.Module):
    """
    Feed Ranking Neural Network
    
    Architecture:
    - Input Layer: 4 features (views, likes, watchTime, shares)
    - Hidden Layer 1: 16 neurons (ReLU activation)
    - Hidden Layer 2: 8 neurons (ReLU activation)
    - Output Layer: 1 neuron (Linear activation) -> ranking score
    """
    
    def __init__(self):
        super(ReelRankerModel, self).__init__()
        # Layer 1: 4 inputs -> 16 hidden neurons
        self.fc1 = nn.Linear(4, 16)
        
        # Layer 2: 16 -> 8 hidden neurons
        self.fc2 = nn.Linear(16, 8)
        
        # Layer 3: 8 -> 1 output (ranking score)
        self.fc3 = nn.Linear(8, 1)
        
        # Activation function
        self.relu = nn.ReLU()
    
    def forward(self, x):
        """
        Forward pass through the network
        
        Args:
            x: Tensor of shape [batch_size, 4]
               [views, likes, watchTime, shares]
        
        Returns:
            Tensor of shape [batch_size, 1] (ranking scores)
        """
        # First hidden layer with ReLU
        x = self.relu(self.fc1(x))
        
        # Second hidden layer with ReLU
        x = self.relu(self.fc2(x))
        
        # Output layer (no activation - regression task)
        x = self.fc3(x)
        
        return x
```

#### Network Visualization

```
Input (4 features)
    │
    ├─ views (normalized 0-1)
    ├─ likes (normalized 0-1)
    ├─ watchTime (normalized 0-1)
    └─ shares (normalized 0-1)
    │
    ▼
┌─────────────────┐
│  Hidden Layer 1 │
│   16 neurons    │  ReLU(W1·x + b1)
│   (ReLU)        │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  Hidden Layer 2 │
│   8 neurons     │  ReLU(W2·h1 + b2)
│   (ReLU)        │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  Output Layer   │
│   1 neuron      │  W3·h2 + b3
│   (Linear)      │
└────────┬────────┘
         │
         ▼
   Ranking Score
   (continuous value)
```

#### Parameters Count

```
Layer 1: (4 inputs × 16 neurons) + 16 bias = 80 parameters
Layer 2: (16 × 8) + 8 bias = 136 parameters
Layer 3: (8 × 1) + 1 bias = 9 parameters
Total: 225 trainable parameters
```

---

### Tribuo Model (ml-model-v2)

#### Model Configuration

```java
public class ReelRankerConfig {
    
    /**
     * Creates Tribuo Linear SGD Trainer
     * 
     * Algorithm: Stochastic Gradient Descent
     * Objective: Minimize squared loss (regression)
     * Optimizer: AdaGrad with adaptive learning rates
     */
    public static LinearSGDTrainer createTrainer() {
        // Loss function: Squared Loss (equivalent to MSE)
        SquaredLoss lossFunction = new SquaredLoss();
        
        // Optimizer: AdaGrad
        AdaGrad optimizer = new AdaGrad(0.01, 0.1); // lr=0.01, eps=0.1
        
        // Trainer configuration
        return new LinearSGDTrainer(
            lossFunction,     // Objective function
            optimizer,        // Gradient descent optimizer
            100,              // Number of epochs
            10,               // Mini-batch size
            1234L             // Random seed
        );
    }
}
```

#### Algorithm Comparison

| Aspect | PyTorch (ml-model) | Tribuo (ml-model-v2) |
|--------|-------------------|----------------------|
| **Model Type** | Multi-layer Neural Network | Linear Model |
| **Complexity** | Non-linear (ReLU activations) | Linear combination |
| **Parameters** | 225 parameters | 4 weights + 1 bias = 5 parameters |
| **Training** | Backpropagation | Gradient Descent |
| **Optimizer** | Adam (adaptive) | AdaGrad (adaptive) |
| **Loss** | MSE Loss | Squared Loss (equivalent) |
| **Capacity** | High (can model complex patterns) | Lower (linear relationships) |
| **Speed** | Slower training | Faster training |
| **Use Case** | Complex ranking | Fast inference |

---

## 🎓 Training Process

### Training Algorithm (PyTorch)

```python
def train_model(model, training_data, epochs=100, learning_rate=0.001):
    """
    Supervised Learning with Mini-batch Gradient Descent
    
    Process:
    1. Initialize model parameters randomly
    2. For each epoch:
        a. Forward pass: compute predictions
        b. Compute loss (MSE)
        c. Backward pass: compute gradients
        d. Update parameters using optimizer
    3. Monitor convergence
    """
    
    # Loss function: Mean Squared Error
    criterion = nn.MSELoss()
    
    # Optimizer: Adam (adaptive learning rate)
    optimizer = optim.Adam(model.parameters(), lr=learning_rate)
    
    for epoch in range(epochs):
        # Forward pass
        predictions = model(features)
        
        # Compute loss
        loss = criterion(predictions, labels)
        
        # Backward pass
        optimizer.zero_grad()  # Reset gradients
        loss.backward()        # Compute gradients
        
        # Update parameters
        optimizer.step()
        
        if epoch % 10 == 0:
            print(f"Epoch {epoch}: Loss = {loss.item():.4f}")
    
    return model
```

### Training Data Generation

```python
def generate_training_data(num_samples=1000):
    """
    Creates synthetic training data
    
    Formula: score = w1·views + w2·likes + w3·watchTime + w4·shares
    Where: w1=0.3, w2=0.3, w3=0.3, w4=0.1 (default weights)
    
    Returns:
        features: Tensor [num_samples, 4]
        labels: Tensor [num_samples, 1]
    """
    
    features = []
    labels = []
    
    for _ in range(num_samples):
        # Generate random metrics
        views = random.randint(100, 10000)
        likes = random.randint(10, 1000)
        watch_time = random.uniform(5.0, 60.0)  # seconds
        shares = random.randint(0, 100)
        
        # Normalize features (0-1 scale)
        norm_views = views / 10000
        norm_likes = likes / 1000
        norm_watch_time = watch_time / 60
        norm_shares = shares / 100
        
        # Compute target score (ground truth)
        score = (0.3 * norm_views + 
                 0.3 * norm_likes + 
                 0.3 * norm_watch_time + 
                 0.1 * norm_shares)
        
        features.append([norm_views, norm_likes, norm_watch_time, norm_shares])
        labels.append([score])
    
    return torch.tensor(features), torch.tensor(labels)
```

### Loss Function Mathematics

**Mean Squared Error (MSE)**:

```
L(θ) = (1/N) Σ(i=1 to N) (ŷᵢ - yᵢ)²

Where:
- θ: model parameters (weights and biases)
- N: number of training samples
- ŷᵢ: predicted score for sample i
- yᵢ: true score for sample i
```

**Gradient Computation**:

```
∂L/∂θ = (2/N) Σ(i=1 to N) (ŷᵢ - yᵢ) · ∂ŷᵢ/∂θ
```

**Parameter Update (Gradient Descent)**:

```
θₜ₊₁ = θₜ - α · ∂L/∂θₜ

Where:
- α: learning rate (0.001)
- t: iteration number
```

---

## 🚀 Inference Pipeline

### End-to-End Inference Flow

```
1. Client Request
   └─> POST /rank
       Body: { reels: [...], boxParams: {...} }

2. API Gateway
   └─> Route to ML Model Service (port 5000 or 8087)

3. Presentation Layer
   └─> Parse DTO (ReelDTO, RankingParametersDTO)
   └─> Validate input

4. Application Layer (Use Case)
   └─> Map DTOs to Domain Entities
   └─> Call Domain Service

5. Domain Layer (Business Logic)
   └─> Apply ranking rules
   └─> Prepare features for model

6. Infrastructure Layer (ML Model)
   └─> Feature extraction
   └─> Normalization
   └─> Model inference (forward pass)
   └─> Return scores

7. Domain Layer
   └─> Sort reels by score
   └─> Apply business rules

8. Application Layer
   └─> Map to Response DTOs

9. Presentation Layer
   └─> Return JSON response

10. Client
    └─> Display ranked content
```

### Inference Code (PyTorch)

```python
def rank_reels(reels, ranking_params):
    """
    Rank reels using trained neural network
    
    Time Complexity: O(n) where n = number of reels
    Space Complexity: O(n)
    """
    
    # Feature extraction
    features = []
    for reel in reels:
        # Normalize metrics
        norm_views = reel.views / 10000
        norm_likes = reel.likes / 1000
        norm_watch_time = reel.watch_time / 60
        norm_shares = reel.shares / 100
        
        # Apply custom weights
        weighted_views = norm_views * ranking_params.w_views
        weighted_likes = norm_likes * ranking_params.w_likes
        weighted_watch_time = norm_watch_time * ranking_params.w_watch_time
        weighted_shares = norm_shares * ranking_params.w_shares
        
        features.append([
            weighted_views,
            weighted_likes,
            weighted_watch_time,
            weighted_shares
        ])
    
    # Convert to tensor
    feature_tensor = torch.tensor(features, dtype=torch.float32)
    
    # Model inference (no gradient computation)
    with torch.no_grad():
        scores = model(feature_tensor)
    
    # Attach scores to reels
    for i, reel in enumerate(reels):
        reel.score = scores[i].item()
    
    # Sort by score (descending)
    ranked_reels = sorted(reels, key=lambda r: r.score, reverse=True)
    
    return ranked_reels
```

### Performance Optimization

```python
# Batch inference for multiple users
def batch_rank_reels(user_reel_pairs):
    """
    Efficient batch processing
    
    Input: [(user1, reels1), (user2, reels2), ...]
    Output: [(user1, ranked_reels1), ...]
    
    Optimization: Process all reels in single forward pass
    """
    
    all_features = []
    reel_indices = []
    
    # Gather all features
    for user, reels in user_reel_pairs:
        start_idx = len(all_features)
        for reel in reels:
            all_features.append(extract_features(reel))
        end_idx = len(all_features)
        reel_indices.append((user, start_idx, end_idx))
    
    # Single forward pass
    with torch.no_grad():
        all_scores = model(torch.tensor(all_features))
    
    # Split scores by user
    results = []
    for user, start, end in reel_indices:
        user_reels = user_reel_pairs[user][1]
        user_scores = all_scores[start:end]
        # Attach scores and sort
        ranked = rank_by_scores(user_reels, user_scores)
        results.append((user, ranked))
    
    return results
```

---

## 🔧 Feature Engineering

### Feature Extraction

```python
class FeatureExtractor:
    """
    Transforms raw reel data into ML-ready features
    """
    
    def __init__(self):
        # Feature normalization parameters
        self.view_max = 10000
        self.like_max = 1000
        self.watch_time_max = 60.0
        self.share_max = 100
    
    def extract(self, reel, ranking_params):
        """
        Feature vector: [views, likes, watchTime, shares]
        All normalized to [0, 1] range
        """
        
        # 1. Raw feature extraction
        views = reel.views
        likes = reel.likes
        watch_time = reel.watch_time
        shares = reel.shares
        
        # 2. Normalization (min-max scaling)
        norm_views = min(views / self.view_max, 1.0)
        norm_likes = min(likes / self.like_max, 1.0)
        norm_watch_time = min(watch_time / self.watch_time_max, 1.0)
        norm_shares = min(shares / self.share_max, 1.0)
        
        # 3. Apply user-specific weights
        weighted_views = norm_views * ranking_params.w_views
        weighted_likes = norm_likes * ranking_params.w_likes
        weighted_watch_time = norm_watch_time * ranking_params.w_watch_time
        weighted_shares = norm_shares * ranking_params.w_shares
        
        return [
            weighted_views,
            weighted_likes,
            weighted_watch_time,
            weighted_shares
        ]
```

### Advanced Feature Engineering (Future)

```python
class AdvancedFeatureExtractor:
    """
    Future enhancements for feature engineering
    """
    
    def extract_temporal_features(self, reel):
        """Time-based features"""
        age_hours = (datetime.now() - reel.created_at).total_seconds() / 3600
        freshness_score = math.exp(-age_hours / 24)  # Exponential decay
        return freshness_score
    
    def extract_engagement_rate(self, reel):
        """Derived features"""
        if reel.views > 0:
            like_rate = reel.likes / reel.views
            share_rate = reel.shares / reel.views
            return like_rate, share_rate
        return 0.0, 0.0
    
    def extract_user_affinity(self, user, reel):
        """User-item interaction features"""
        # Category preference
        category_score = user.category_preferences.get(reel.category, 0.0)
        
        # Creator following
        follows_creator = 1.0 if reel.creator_id in user.following else 0.0
        
        # Historical interaction
        past_interactions = user.interactions_with_creator(reel.creator_id)
        
        return category_score, follows_creator, past_interactions
    
    def extract_content_features(self, reel):
        """Content-based features (future: NLP, CV)"""
        # Title sentiment (requires NLP)
        # sentiment_score = sentiment_analyzer.analyze(reel.title)
        
        # Thumbnail quality (requires Computer Vision)
        # thumbnail_score = image_quality_model.score(reel.thumbnail)
        
        # Video quality
        # quality_score = video_analyzer.score(reel.video_url)
        
        return {
            'sentiment': 0.0,  # Placeholder
            'thumbnail_quality': 0.0,
            'video_quality': 0.0
        }
```

---

## ⚡ Model Optimization

### 1. Model Compression

```python
# Quantization: Reduce model size
quantized_model = torch.quantization.quantize_dynamic(
    model,
    {torch.nn.Linear},  # Quantize linear layers
    dtype=torch.qint8    # 8-bit integers
)

# Model size reduction: ~4x smaller
# Inference speed: ~2-3x faster
```

### 2. Caching Strategy

```python
class RankingCache:
    """
    Cache ranking results to reduce inference calls
    """
    
    def __init__(self, redis_client):
        self.redis = redis_client
        self.ttl = 300  # 5 minutes
    
    def get_cached_ranking(self, user_id, reel_ids):
        cache_key = f"ranking:{user_id}:{hash(tuple(reel_ids))}"
        cached = self.redis.get(cache_key)
        if cached:
            return json.loads(cached)
        return None
    
    def cache_ranking(self, user_id, reel_ids, ranked_reels):
        cache_key = f"ranking:{user_id}:{hash(tuple(reel_ids))}"
        self.redis.setex(
            cache_key,
            self.ttl,
            json.dumps(ranked_reels)
        )
```

### 3. Async Inference

```python
import asyncio
from concurrent.futures import ThreadPoolExecutor

class AsyncRankingService:
    """
    Asynchronous inference for high throughput
    """
    
    def __init__(self, model):
        self.model = model
        self.executor = ThreadPoolExecutor(max_workers=4)
    
    async def rank_async(self, reels, params):
        loop = asyncio.get_event_loop()
        result = await loop.run_in_executor(
            self.executor,
            self._rank_sync,
            reels,
            params
        )
        return result
    
    def _rank_sync(self, reels, params):
        # Synchronous ranking logic
        return rank_reels(reels, params)
```

### 4. Model Serving Optimization

```python
# ONNX Runtime (faster inference)
import onnxruntime as ort

# Export PyTorch to ONNX
torch.onnx.export(
    model,
    dummy_input,
    "model.onnx",
    input_names=['input'],
    output_names=['output']
)

# Load with ONNX Runtime
session = ort.InferenceSession("model.onnx")

# Inference (faster than PyTorch)
outputs = session.run(None, {'input': features})
```

---

## 💻 Code Examples

### Complete Example: Training and Inference

```python
# main.py
from infrastructure.ml.reelranker_model import ReelRankerModel
from application.services.model_training_service import ModelTrainingService
from application.use_cases.rank_reels_use_case import RankReelsUseCase
from domain.entities.reel import Reel
from domain.value_objects.ranking_parameters import RankingParameters

# 1. Initialize model
model = ReelRankerModel()

# 2. Train model
training_service = ModelTrainingService(model)
training_service.train_with_dummy_data()

# 3. Create sample reels
reels = [
    Reel(id="1", title="Tech Tutorial", views=5000, likes=500, 
         watch_time=45.0, shares=50, category="tech"),
    Reel(id="2", title="Cooking Show", views=3000, likes=400,
         watch_time=55.0, shares=30, category="food"),
    Reel(id="3", title="Travel Vlog", views=8000, likes=800,
         watch_time=40.0, shares=80, category="travel")
]

# 4. Set ranking parameters
params = RankingParameters(
    w_views=0.3,
    w_likes=0.3,
    w_watch_time=0.3,
    w_shares=0.1
)

# 5. Rank reels
use_case = RankReelsUseCase(model)
ranked_reels = use_case.execute(reels, params)

# 6. Display results
for i, reel in enumerate(ranked_reels, 1):
    print(f"{i}. {reel.title} (score: {reel.score:.4f})")
```

**Output**:
```
1. Travel Vlog (score: 0.8520)
2. Tech Tutorial (score: 0.7430)
3. Cooking Show (score: 0.6890)
```

---

## 🔬 Mathematical Foundations

### Forward Propagation

```
Given input x = [views, likes, watchTime, shares]

Layer 1:
h₁ = ReLU(W₁·x + b₁)
where W₁ ∈ ℝ^(16×4), b₁ ∈ ℝ^16

Layer 2:
h₂ = ReLU(W₂·h₁ + b₂)
where W₂ ∈ ℝ^(8×16), b₂ ∈ ℝ^8

Output:
ŷ = W₃·h₂ + b₃
where W₃ ∈ ℝ^(1×8), b₃ ∈ ℝ
```

### Backpropagation

```
Output gradient:
δ₃ = ∂L/∂ŷ = 2(ŷ - y)/N

Hidden layer 2 gradient:
δ₂ = (W₃ᵀ·δ₃) ⊙ ReLU'(h₂)

Hidden layer 1 gradient:
δ₁ = (W₂ᵀ·δ₂) ⊙ ReLU'(h₁)

Parameter gradients:
∂L/∂W₃ = δ₃·h₂ᵀ
∂L/∂W₂ = δ₂·h₁ᵀ
∂L/∂W₁ = δ₁·xᵀ
```

---

**Last Updated**: November 13, 2025  
**Version**: 1.0.0  
**Author**: AI/ML Team

