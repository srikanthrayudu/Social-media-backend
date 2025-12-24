# ML Model Input/Output Contract - Visual Guide

## 🎨 Visual Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                         API LAYER (FIXED)                        │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │  POST /rank                                              │   │
│  │  {                                                       │   │
│  │    "reels": [...],                                       │   │
│  │    "boxParams": {...}                                    │   │
│  │  }                                                       │   │
│  └─────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────────┐
│                      PRESENTATION LAYER (FIXED)                  │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │  ReelDTO                                                 │   │
│  │  - id: string                                            │   │
│  │  - views: int                                            │   │
│  │  - likes: int                                            │   │
│  │  - watchTime: float                                      │   │
│  │  - shares: int                                           │   │
│  │  - category: string                                      │   │
│  │  - score: float (output)                                 │   │
│  └─────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────────┐
│                      MAPPING LAYER (FIXED)                       │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │  ReelMapper.to_domain_list()                             │   │
│  │  RankingParametersMapper.to_domain()                     │   │
│  └─────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────────┐
│                   APPLICATION LAYER (FIXED INTERFACE)            │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │  RankReelsUseCase.execute(reels, parameters)             │   │
│  └─────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────────┐
│              DOMAIN SERVICE (CUSTOMIZABLE ✨)                    │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │  RankingService.prepare_features()                       │   │
│  │                                                          │   │
│  │  ┌────────────────────────────────────────────────┐     │   │
│  │  │  YOU CAN CHANGE THIS!                          │     │   │
│  │  │                                                │     │   │
│  │  │  Basic Features (4):                           │     │   │
│  │  │  - views                                       │     │   │
│  │  │  - likes                                       │     │   │
│  │  │  - watchTime                                   │     │   │
│  │  │  - shares                                      │     │   │
│  │  │                                                │     │   │
│  │  │  Engineer More Features (optional):            │     │   │
│  │  │  - like_rate = likes / views                   │     │   │
│  │  │  - share_rate = shares / views                 │     │   │
│  │  │  - log_views = log(views + 1)                  │     │   │
│  │  │  - engagement = likes * watchTime              │     │   │
│  │  │  - ... any derived features you want!          │     │   │
│  │  └────────────────────────────────────────────────┘     │   │
│  └─────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────────┐
│                  ML MODEL (FULLY CUSTOMIZABLE ✨✨✨)            │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                                                          │   │
│  │  ┌────────────────────────────────────────────────┐     │   │
│  │  │  YOU CAN COMPLETELY CHANGE THIS!               │     │   │
│  │  │                                                │     │   │
│  │  │  Option 1: Simple Neural Network              │     │   │
│  │  │  Input(4) → FC(8) → FC(4) → FC(1)             │     │   │
│  │  │                                                │     │   │
│  │  │  Option 2: Deep Neural Network                │     │   │
│  │  │  Input(4) → FC(128) → BN → Dropout            │     │   │
│  │  │           → FC(64) → BN → Dropout             │     │   │
│  │  │           → FC(32) → FC(16) → FC(1)           │     │   │
│  │  │                                                │     │   │
│  │  │  Option 3: With Attention                     │     │   │
│  │  │  Input(4) → Embedding → Self-Attention        │     │   │
│  │  │           → FC(64) → FC(32) → FC(1)           │     │   │
│  │  │                                                │     │   │
│  │  │  Option 4: Residual Network                   │     │   │
│  │  │  Input(4) → FC(64) → ResBlock × 3             │     │   │
│  │  │           → FC(32) → FC(1)                    │     │   │
│  │  │                                                │     │   │
│  │  │  Option 5: Your Custom Architecture!          │     │   │
│  │  │  ... anything you want ...                    │     │   │
│  │  │                                                │     │   │
│  │  │  Requirements:                                 │     │   │
│  │  │  ✓ Input: Tensor of shape (batch_size, N)     │     │   │
│  │  │    where N >= 4 (can be more with features)   │     │   │
│  │  │  ✓ Output: Tensor of shape (batch_size, 1)    │     │   │
│  │  │  ✓ Implements forward(x) method                │     │   │
│  │  └────────────────────────────────────────────────┘     │   │
│  └─────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
                              ↓
                     [Predictions: scores]
                              ↓
┌─────────────────────────────────────────────────────────────────┐
│                   DOMAIN LAYER (FIXED)                           │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │  reel.assign_score(score)                                │   │
│  │  RankingService.sort_reels_by_score()                    │   │
│  └─────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────────┐
│                   MAPPING LAYER (FIXED)                          │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │  ReelMapper.to_dto_list()                                │   │
│  └─────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────────┐
│                      API RESPONSE (FIXED)                        │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │  {                                                       │   │
│  │    "ranked_reels": [                                     │   │
│  │      {                                                   │   │
│  │        "id": "...",                                      │   │
│  │        "views": 1000,                                    │   │
│  │        "likes": 100,                                     │   │
│  │        "score": 0.856  ← Your model's prediction        │   │
│  │      }                                                   │   │
│  │    ]                                                     │   │
│  │  }                                                       │   │
│  └─────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
```

---

## 🔒 What's FIXED (Contract)

```python
# Input Contract
class ReelDTO:
    id: str
    views: int          # ← REQUIRED
    likes: int          # ← REQUIRED
    watchTime: float    # ← REQUIRED
    shares: int         # ← REQUIRED
    category: str
    # ... other fields

# Output Contract
class ReelDTO:
    # ... same fields as input
    score: float        # ← YOUR MODEL SETS THIS

# API Endpoints
POST /rank
POST /rank/batch

# Response Format
{
  "ranked_reels": [...]  # Same structure, sorted by score
}
```

**These CANNOT be changed** - other services depend on them!

---

## ✨ What's CUSTOMIZABLE

### 1. Feature Engineering
```python
# File: domain/services/ranking_service.py

def prepare_features(self, reel, parameters):
    # Start with required 4 features
    views = reel.views
    likes = reel.likes
    watch_time = reel.watch_time
    shares = reel.shares
    
    # ✨ ADD YOUR OWN FEATURES HERE!
    like_rate = likes / (views + 1)
    share_rate = shares / (views + 1)
    log_views = np.log1p(views)
    engagement = likes * watch_time
    
    # Return 4 features (simple)
    return [views, likes, watch_time, shares]
    
    # OR return 8+ features (advanced)
    return [
        views, likes, watch_time, shares,
        like_rate, share_rate, log_views, engagement
    ]
```

### 2. Model Architecture
```python
# File: infrastructure/ml/my_custom_model.py

class MyCustomRanker(nn.Module):
    def __init__(self, input_size=4):  # Or 8, 12, etc.
        super().__init__()
        
        # ✨ DESIGN YOUR ARCHITECTURE HERE!
        
        # Simple
        self.fc1 = nn.Linear(input_size, 64)
        self.fc2 = nn.Linear(64, 1)
        
        # OR Complex
        self.layers = nn.Sequential(
            nn.Linear(input_size, 256),
            nn.BatchNorm1d(256),
            nn.ReLU(),
            nn.Dropout(0.3),
            # ... more layers
            nn.Linear(16, 1)
        )
        
        # OR Attention-based
        self.attention = nn.MultiheadAttention(...)
        
        # OR Anything you want!
    
    def forward(self, x):
        # ✨ IMPLEMENT YOUR FORWARD PASS!
        
        # Must return: Tensor of shape (batch_size, 1)
        return output
```

### 3. Training Process
```python
# File: application/services/my_training_service.py

class MyTrainingService:
    def train(self):
        # ✨ CUSTOMIZE EVERYTHING!
        
        # Data
        X, y = self.load_data()  # Your data source
        
        # Optimizer
        optimizer = torch.optim.AdamW(...)  # Your choice
        
        # Loss
        criterion = nn.MSELoss()  # Your choice
        
        # Training loop
        for epoch in range(100):  # Your choice
            # Your training code
            pass
```

---

## 📊 Comparison Table

| Component | Fixed? | Can Change? | Example Changes |
|-----------|--------|-------------|-----------------|
| **API Endpoint** | ✅ Fixed | ❌ No | Must be `/rank` |
| **Request DTO** | ✅ Fixed | ❌ No | Must have `reels` and `boxParams` |
| **Response DTO** | ✅ Fixed | ❌ No | Must return `ranked_reels` |
| **Minimum Features** | ✅ Fixed | ❌ No | Must accept views, likes, watchTime, shares |
| **Feature Engineering** | ❌ Flexible | ✅ Yes | Add like_rate, log_views, etc. |
| **Model Architecture** | ❌ Flexible | ✅ Yes | 3 layers → 10 layers, add attention, etc. |
| **Model Parameters** | ❌ Flexible | ✅ Yes | 225 → 12,000 → 100,000+ |
| **Activation Functions** | ❌ Flexible | ✅ Yes | ReLU → LeakyReLU, ELU, Swish |
| **Regularization** | ❌ Flexible | ✅ Yes | Add Dropout, BatchNorm, L2 |
| **Training Data** | ❌ Flexible | ✅ Yes | Dummy → Realistic → Real data |
| **Loss Function** | ❌ Flexible | ✅ Yes | MSE → Huber, Ranking loss |
| **Optimizer** | ❌ Flexible | ✅ Yes | Adam → AdamW, SGD |
| **Learning Rate** | ❌ Flexible | ✅ Yes | 0.001 → 0.0001 + scheduling |
| **Batch Size** | ❌ Flexible | ✅ Yes | 10 → 32, 64, 128 |
| **Epochs** | ❌ Flexible | ✅ Yes | 100 → 50, 200, 1000 |

---

## 🎯 Key Insight

```
┌─────────────────────────────────────────────┐
│  API Contract (External Interface)          │
│  ────────────────────────────────           │
│  Input: ReelDTO[] + RankingParams           │
│  Output: RankedReelDTO[]                    │
│  ✅ FIXED - Don't change                    │
└─────────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────────┐
│  Internal Implementation (ML Model)          │
│  ────────────────────────────────           │
│  - Feature engineering                       │
│  - Neural network architecture               │
│  - Training strategy                         │
│  - Data processing                           │
│  ✨ FLEXIBLE - Change anything!             │
└─────────────────────────────────────────────┘
```

**Analogy:**
- The API is like a car's **steering wheel** and **pedals** - users depend on them
- The model is like the car's **engine** - you can swap a 4-cylinder for a V8, and users won't notice

---

## 🔄 Data Flow Example

### Input (API Request)
```json
{
  "reels": [
    {"id": "1", "views": 1000, "likes": 100, "watchTime": 45, "shares": 10}
  ],
  "boxParams": {"wViews": 0.3, "wLikes": 0.3, "wWatchTime": 0.3, "wShares": 0.1}
}
```

### Internal Processing (Customizable)
```python
# Step 1: Feature Engineering (You control this)
features = prepare_features(reel)
# → [1000, 100, 45, 10] (simple)
# → [1000, 100, 45, 10, 0.1, 0.01, 6.9, 4500] (engineered)

# Step 2: Model Inference (You control this)
tensor = torch.tensor(features)
score = model(tensor)
# → 0.856

# Step 3: Assign Score
reel.score = 0.856
```

### Output (API Response)
```json
{
  "ranked_reels": [
    {"id": "1", "views": 1000, "likes": 100, "watchTime": 45, 
     "shares": 10, "score": 0.856}
  ]
}
```

**Note:** Only `score` is added - everything else passes through unchanged!

---

## ✅ Quick Decision Tree

```
Do you want to change...

┌─ API endpoint path? (e.g., /rank → /score)
│  └─→ ❌ NO - This breaks other services
│
┌─ Request format? (e.g., add new required field)
│  └─→ ❌ NO - This breaks API contract
│
┌─ Response format? (e.g., change field names)
│  └─→ ❌ NO - This breaks API contract
│
┌─ Remove required features? (e.g., don't use watchTime)
│  └─→ ❌ NO - You must accept all 4 features
│
┌─ Add derived features? (e.g., calculate like_rate)
│  └─→ ✅ YES - Add in prepare_features()
│
┌─ Model architecture? (e.g., add more layers)
│  └─→ ✅ YES - Change model class
│
┌─ Training data? (e.g., use real data)
│  └─→ ✅ YES - Change training service
│
┌─ Loss function? (e.g., use ranking loss)
│  └─→ ✅ YES - Change in training service
│
└─ Any internal implementation?
   └─→ ✅ YES - As long as input/output stays same
```

---

## 🎓 Remember

**The Golden Rule:**

> "You can change ANYTHING inside the box,  
> as long as the box's INPUT and OUTPUT stay the same."

**The Box:**
- **Input:** 4+ numbers (features)
- **Output:** 1 number (score)
- **Inside:** Your magic! ✨

---

## 📚 Next Steps

1. **Understand the contract** (this document) ✅
2. **See practical example** → Read `PRACTICAL_EXAMPLE.md`
3. **Build your model** → Follow the step-by-step guide
4. **Test thoroughly** → Verify API still works
5. **Deploy** → Replace old model with new one

**Time to first custom model:** ~1 hour  
**Difficulty:** Beginner-friendly  
**Required knowledge:** Basic PyTorch, Python  

Happy model building! 🚀

