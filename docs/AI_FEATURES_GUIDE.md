# 🤖 AI/ML Features & Integration Guide

**Where and how AI/ML is used in the social-backend project**

---

## Current AI/ML Implementation

### 1. **ML-Based Feed Ranking** ⭐ (Implemented)

**Location:** `ml-model/` service

**Technology:** 
- FastAPI + PyTorch
- Neural network-based scoring
- Real-time inference

**What it does:**
- Ranks reels/content based on user preferences
- Predicts user engagement probability
- Personalizes feed for each user

**How it works:**
```
User requests feed
    ↓
Feed Service collects candidate reels
    ↓
ML Model Service (Port 5000)
    ├─ Loads user preference embeddings
    ├─ Extracts reel features (category, engagement stats)
    ├─ Neural network predicts engagement score
    └─ Returns ranked list
    ↓
Feed Service returns personalized feed
```

**Files:**
- `ml-model/infrastructure/ml/reelranker_model.py` - PyTorch model
- `ml-model/application/use_cases/rank_reels_use_case.py` - Ranking logic
- `ml-model/main.py` - FastAPI service

**API Endpoint:**
```http
POST http://localhost:5000/rank
Content-Type: application/json

{
  "userId": "user123",
  "candidates": [
    {"reelId": "reel1", "category": "TECH", "likes": 100},
    {"reelId": "reel2", "category": "GAMING", "likes": 50}
  ]
}
```

**Model Architecture:**
```python
ReelRankerModel(
  user_encoder: Linear(64 → 32)
  reel_encoder: Linear(128 → 32)
  scorer: Linear(64 → 1)
  activation: ReLU, Sigmoid
)
```

---

## Potential AI/ML Enhancements

### 2. **Content Moderation** 🔮 (Future)

**Purpose:** Automatically detect inappropriate content

**Technology Options:**
- **Text:** OpenAI GPT-4 API or local BERT models
- **Images:** AWS Rekognition or TensorFlow
- **Videos:** Google Video Intelligence API

**Use Cases:**
- Detect hate speech, violence, NSFW content
- Auto-flag suspicious content for review
- Real-time moderation during upload

**Implementation Plan:**
```python
# New service: moderation-service
from transformers import pipeline

classifier = pipeline("text-classification", 
                     model="unitary/toxic-bert")

def moderate_text(text: str) -> dict:
    results = classifier(text)
    return {
        "is_safe": results[0]["label"] == "non-toxic",
        "confidence": results[0]["score"]
    }
```

**Integration Point:** Media Service upload flow

---

### 3. **Recommendation Engine** 🔮 (Future)

**Purpose:** Suggest content users will like

**Technology Options:**
- Collaborative Filtering (User-User, Item-Item)
- Matrix Factorization (SVD, ALS)
- Deep Learning (Neural Collaborative Filtering)
- Hybrid approaches

**Features:**
- "Recommended for You" section
- "Similar Content" suggestions
- "Trending in Your Interests"

**Implementation:**
```python
# Add to ml-model service
from surprise import SVD
from surprise import Dataset

class RecommendationEngine:
    def __init__(self):
        self.model = SVD()
    
    def train(self, interactions: List[Interaction]):
        # Train on user-item interactions
        self.model.fit(Dataset.load_from_df(interactions))
    
    def recommend(self, user_id: str, n: int = 10):
        # Get top N recommendations
        return self.model.predict(user_id, n)
```

---

### 4. **Automatic Video Captioning** 🔮 (Future)

**Purpose:** Generate captions/descriptions for videos

**Technology:**
- OpenAI Whisper (speech-to-text)
- GPT-4 Vision API (video understanding)
- Local models: BLIP-2, GIT

**Features:**
- Auto-generate video titles
- Extract video transcripts
- Generate hashtags automatically
- Accessibility (subtitles)

**Integration:**
```python
# In media-service after upload
import whisper

model = whisper.load_model("base")

def generate_caption(video_path: str) -> str:
    result = model.transcribe(video_path)
    return result["text"]

# Or use OpenAI API
import openai

def generate_title(transcript: str) -> str:
    response = openai.ChatCompletion.create(
        model="gpt-4",
        messages=[{
            "role": "user",
            "content": f"Generate a catchy title for: {transcript}"
        }]
    )
    return response.choices[0].message.content
```

---

### 5. **Image/Video Tagging** 🔮 (Future)

**Purpose:** Auto-tag content for better discovery

**Technology:**
- TensorFlow/PyTorch image classifiers
- CLIP (Contrastive Language-Image Pre-training)
- AWS Rekognition

**Features:**
- Auto-detect objects in videos
- Recognize scenes, activities
- Extract dominant colors
- Identify faces (with consent)

**Implementation:**
```python
import torch
import clip

model, preprocess = clip.load("ViT-B/32")

def extract_tags(image_path: str) -> List[str]:
    image = preprocess(Image.open(image_path))
    
    tags = ["person", "nature", "technology", "food", "sport"]
    text = clip.tokenize(tags)
    
    with torch.no_grad():
        image_features = model.encode_image(image)
        text_features = model.encode_text(text)
        similarity = (image_features @ text_features.T).softmax(dim=-1)
    
    return [tags[i] for i in similarity.topk(3).indices]
```

---

### 6. **Sentiment Analysis** 🔮 (Future)

**Purpose:** Analyze user comments and feedback

**Technology:**
- HuggingFace Transformers (BERT, RoBERTa)
- VADER (simple rule-based)
- OpenAI API

**Features:**
- Detect comment sentiment (positive/negative/neutral)
- Track content mood
- Identify trending emotional responses
- Dashboard analytics

**Implementation:**
```python
from transformers import pipeline

sentiment_analyzer = pipeline("sentiment-analysis")

def analyze_comment(text: str) -> dict:
    result = sentiment_analyzer(text)[0]
    return {
        "sentiment": result["label"],  # POSITIVE/NEGATIVE
        "confidence": result["score"]
    }
```

---

### 7. **Chatbot/Virtual Assistant** 🔮 (Future)

**Purpose:** Help users navigate the platform

**Technology:**
- OpenAI GPT-4 API
- LangChain for context management
- Local LLMs (Llama 2, Mistral)

**Features:**
- Answer user questions
- Help with content discovery
- Troubleshooting assistance
- Personalized suggestions

**Implementation:**
```python
from langchain.chat_models import ChatOpenAI
from langchain.memory import ConversationBufferMemory

chat = ChatOpenAI(model="gpt-4")
memory = ConversationBufferMemory()

def chat_with_assistant(user_message: str, user_id: str) -> str:
    context = f"User {user_id} asks: {user_message}"
    response = chat.predict(context)
    memory.save_context({"input": user_message}, {"output": response})
    return response
```

---

### 8. **Duplicate Content Detection** 🔮 (Future)

**Purpose:** Prevent plagiarism and reposts

**Technology:**
- Perceptual hashing (pHash, dHash)
- Deep learning embeddings
- Video fingerprinting

**Implementation:**
```python
import imagehash
from PIL import Image

def get_video_hash(video_path: str) -> str:
    # Extract keyframe
    frame = extract_keyframe(video_path)
    img = Image.fromarray(frame)
    return str(imagehash.phash(img))

def is_duplicate(hash1: str, hash2: str, threshold: int = 5) -> bool:
    distance = imagehash.hex_to_hash(hash1) - imagehash.hex_to_hash(hash2)
    return distance < threshold
```

---

### 9. **Smart Notifications** 🔮 (Future)

**Purpose:** Send notifications at optimal times

**Technology:**
- Time series analysis
- User behavior modeling
- Reinforcement learning

**Features:**
- Predict best time to notify user
- Avoid notification fatigue
- Personalized notification frequency

---

### 10. **Content Quality Scoring** 🔮 (Future)

**Purpose:** Rank content by quality

**Technology:**
- Multi-modal neural networks
- Quality assessment models

**Features:**
- Video resolution/clarity score
- Audio quality score
- Content coherence
- Production value assessment

---

## How to Add New AI Features

### Step 1: Choose Integration Approach

**Option A: Extend ML Model Service** (Recommended for ML-heavy features)
```
ml-model/
├── application/use_cases/
│   ├── rank_reels_use_case.py
│   └── moderate_content_use_case.py  # NEW
├── infrastructure/ml/
│   ├── reelranker_model.py
│   └── moderation_model.py  # NEW
```

**Option B: Create New Service** (For independent features)
```
ai-services/
├── content-moderation/
├── recommendation-engine/
└── video-analysis/
```

**Option C: Add to Existing Service** (For simple integrations)
```
media-service/
├── src/main/java/.../infrastructure/ai/
│   └── CaptionGenerator.java
```

### Step 2: Add API Endpoints

**Python (FastAPI):**
```python
@router.post("/moderate")
async def moderate_content(request: ModerationRequest):
    result = moderation_service.analyze(request.content)
    return ModerationResponse(**result)
```

**Java (Spring Boot):**
```java
@PostMapping("/generate-caption")
public ResponseEntity<CaptionResponse> generateCaption(
    @RequestBody CaptionRequest request
) {
    String caption = aiService.generateCaption(request);
    return ResponseEntity.ok(new CaptionResponse(caption));
}
```

### Step 3: Update Dependencies

**Python:**
```txt
# requirements.txt
transformers==4.35.0
torch==2.1.0
openai==1.3.0
```

**Java:**
```xml
<!-- pom.xml -->
<dependency>
    <groupId>com.theokanning.openai-gpt3-java</groupId>
    <artifactId>service</artifactId>
    <version>0.18.0</version>
</dependency>
```

### Step 4: Configure Environment Variables

```yaml
# docker-compose.yml
ai-service:
  environment:
    - OPENAI_API_KEY=${OPENAI_API_KEY}
    - MODEL_PATH=/models/
```

---

## External AI Services Integration

### OpenAI API
```python
import openai

openai.api_key = os.getenv("OPENAI_API_KEY")

response = openai.ChatCompletion.create(
    model="gpt-4",
    messages=[{"role": "user", "content": "Analyze this content..."}]
)
```

### AWS AI Services
```python
import boto3

rekognition = boto3.client('rekognition')

response = rekognition.detect_labels(
    Image={'S3Object': {'Bucket': bucket, 'Name': key}},
    MaxLabels=10
)
```

### Google Cloud AI
```python
from google.cloud import videointelligence

client = videointelligence.VideoIntelligenceServiceClient()

response = client.annotate_video(
    request={"features": ["LABEL_DETECTION"], "input_uri": uri}
)
```

---

## AI/ML Best Practices

### 1. Model Versioning
- Track model versions
- A/B test new models
- Rollback capability

### 2. Monitoring
- Track inference latency
- Monitor accuracy metrics
- Log predictions for analysis

### 3. Caching
- Cache ML predictions
- Use Redis for frequent queries
- Batch processing when possible

### 4. Error Handling
- Graceful fallbacks
- Handle API rate limits
- Timeout management

### 5. Privacy & Ethics
- User consent for data usage
- Bias detection and mitigation
- Transparent AI decision-making

---

## Resources

### Learning
- **PyTorch:** https://pytorch.org/tutorials/
- **TensorFlow:** https://www.tensorflow.org/tutorials
- **HuggingFace:** https://huggingface.co/course

### APIs
- **OpenAI:** https://platform.openai.com/docs
- **AWS AI:** https://aws.amazon.com/machine-learning/
- **Google Cloud AI:** https://cloud.google.com/products/ai

### Models
- **HuggingFace Hub:** https://huggingface.co/models
- **TensorFlow Hub:** https://tfhub.dev/
- **PyTorch Hub:** https://pytorch.org/hub/

---

## Summary

**Current AI Features:**
- ✅ ML-based feed ranking (PyTorch)

**Ready to Implement:**
- 🔮 Content moderation
- 🔮 Recommendation engine
- 🔮 Video captioning
- 🔮 Image tagging
- 🔮 Sentiment analysis
- 🔮 Chatbot assistant
- 🔮 Duplicate detection
- 🔮 Smart notifications
- 🔮 Quality scoring

**Integration Points:**
- ml-model service (Python/FastAPI)
- media-service (Java/Spring Boot)
- New AI services

---

For implementation details, see:
- [ml-model/readme.md](../ml-model/readme.md)
- [docs/ARCHITECTURE.md](ARCHITECTURE.md)
- [TODO_ROADMAP.md](../TODO_ROADMAP.md)

