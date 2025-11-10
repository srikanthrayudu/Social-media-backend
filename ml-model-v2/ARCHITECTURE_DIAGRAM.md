# ML Model V2 - Architecture Diagram

## System Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                     ML Model V2 Service                          │
│                  (Java + Spring Boot + Tribuo)                   │
│                         Port: 8087                               │
└─────────────────────────────────────────────────────────────────┘
```

## Layer Architecture (DDD)

```
┌────────────────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                               │
│  ┌──────────────────────────────────────────────────────────────┐  │
│  │  RankingController (REST API)                                │  │
│  │  • GET /health                                               │  │
│  │  • POST /rank                                                │  │
│  └──────────────────────────────────────────────────────────────┘  │
│  ┌─────────────────┐  ┌──────────────────────────────────────┐    │
│  │  DTOs           │  │  Mappers                             │    │
│  │  • ReelDTO      │  │  • ReelMapper                        │    │
│  │  • Request/Resp │  │  • RankingParametersMapper           │    │
│  └─────────────────┘  └──────────────────────────────────────┘    │
└────────────────────────────────────────────────────────────────────┘
                              ↓↑
┌────────────────────────────────────────────────────────────────────┐
│                   APPLICATION LAYER                                 │
│  ┌──────────────────────────────────────────────────────────────┐  │
│  │  RankReelsUseCase                                            │  │
│  │  • execute(reels, parameters, model)                         │  │
│  │  • Orchestrates ranking workflow                             │  │
│  └──────────────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────────────┐  │
│  │  ModelTrainingService                                         │  │
│  │  • trainWithDummyData()                                      │  │
│  │  • Manages model training                                    │  │
│  └──────────────────────────────────────────────────────────────┘  │
└────────────────────────────────────────────────────────────────────┘
                              ↓↑
┌────────────────────────────────────────────────────────────────────┐
│                      DOMAIN LAYER                                   │
│  ┌──────────────┐  ┌─────────────────┐  ┌──────────────────────┐  │
│  │  Entities    │  │  Value Objects  │  │  Domain Services     │  │
│  │              │  │                 │  │                      │  │
│  │  Reel        │  │  Ranking        │  │  RankingService      │  │
│  │  • id        │  │  Parameters     │  │  • sortByScore()     │  │
│  │  • views     │  │  • weights      │  │  • prepareFeatures() │  │
│  │  • likes     │  │  • immutable    │  │  • validateInput()   │  │
│  │  • score     │  │                 │  │                      │  │
│  └──────────────┘  └─────────────────┘  └──────────────────────┘  │
│  ┌──────────────────────────────────────────────────────────────┐  │
│  │  Repository Interface                                         │  │
│  │  IRankerRepository                                           │  │
│  │  • loadModel()                                               │  │
│  │  • saveModel()                                               │  │
│  └──────────────────────────────────────────────────────────────┘  │
└────────────────────────────────────────────────────────────────────┘
                              ↓↑
┌────────────────────────────────────────────────────────────────────┐
│                  INFRASTRUCTURE LAYER                               │
│  ┌──────────────────────────────────────────────────────────────┐  │
│  │  TribuoModelRepository                                        │  │
│  │  • Implements IRankerRepository                              │  │
│  │  • Handles model persistence                                 │  │
│  │  • Caches trained model                                      │  │
│  └──────────────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────────────┐  │
│  │  ReelRankerConfig                                            │  │
│  │  • Tribuo ML configuration                                   │  │
│  │  • Linear SGD Trainer                                        │  │
│  │  • Squared Loss                                              │  │
│  │  • AdaGrad optimizer                                         │  │
│  └──────────────────────────────────────────────────────────────┘  │
└────────────────────────────────────────────────────────────────────┘
```

## Request Flow

```
┌─────────┐
│ Client  │
└────┬────┘
     │ POST /rank
     ↓
┌────────────────────┐
│ RankingController  │  [PRESENTATION]
│ • Validates request│
│ • Maps DTOs        │
└────┬───────────────┘
     │ ReelDTO[] → Reel[]
     ↓
┌────────────────────┐
│ RankReelsUseCase   │  [APPLICATION]
│ • Orchestrates     │
│ • Calls services   │
└────┬───────────────┘
     │
     ├────────────────────────┐
     │                        │
     ↓                        ↓
┌────────────────┐    ┌──────────────────┐
│ RankingService │    │ TribuoRepository │  [DOMAIN + INFRASTRUCTURE]
│ • Validates    │    │ • Loads model    │
│ • Prepares     │    │ • Caches model   │
│   features     │    └──────────────────┘
└────┬───────────┘
     │ features[]
     ↓
┌────────────────────┐
│ Tribuo ML Model    │  [INFRASTRUCTURE]
│ • Predicts scores  │
│ • Linear SGD       │
└────┬───────────────┘
     │ scores[]
     ↓
┌────────────────────┐
│ RankingService     │  [DOMAIN]
│ • Assigns scores   │
│ • Sorts by score   │
└────┬───────────────┘
     │ Reel[] (sorted)
     ↓
┌────────────────────┐
│ ReelMapper         │  [PRESENTATION]
│ • Maps to DTOs     │
└────┬───────────────┘
     │ ReelDTO[] (ranked)
     ↓
┌─────────┐
│ Client  │
└─────────┘
```

## Training Flow

```
┌────────────────────┐
│ Application Start  │
└────┬───────────────┘
     │
     ↓
┌────────────────────────┐
│ MlModelV2Application   │
│ • Initializes beans    │
│ • Runs CommandLineRunner│
└────┬───────────────────┘
     │
     ↓
┌────────────────────────┐
│ ModelTrainingService   │  [APPLICATION]
│ • Generates dummy data │
│ • Creates dataset      │
│ • Trains model         │
└────┬───────────────────┘
     │
     ↓
┌────────────────────────┐
│ ReelRankerConfig       │  [INFRASTRUCTURE]
│ • Creates trainer      │
│ • Configures SGD       │
└────┬───────────────────┘
     │
     ↓
┌────────────────────────┐
│ Tribuo Trainer         │
│ • train(dataset)       │
│ • Returns Model        │
└────┬───────────────────┘
     │
     ↓
┌────────────────────────┐
│ TribuoModelRepository  │  [INFRASTRUCTURE]
│ • setCachedModel()     │
│ • Ready for inference  │
└────────────────────────┘
```

## Component Dependencies

```
┌──────────────────────────────────────────────────────────┐
│                    Spring Boot                            │
│  ┌────────────┐  ┌────────────┐  ┌────────────────────┐  │
│  │ Controller │→│  UseCase   │→│  Service/Repository │  │
│  └────────────┘  └────────────┘  └────────────────────┘  │
└──────────────────────────────────────────────────────────┘
                        ↓
┌──────────────────────────────────────────────────────────┐
│                    Tribuo 4.3.1                          │
│  ┌─────────────┐  ┌──────────┐  ┌──────────────┐        │
│  │ tribuo-core │  │ regression│  │ regression-  │        │
│  │             │  │ -core     │  │ sgd          │        │
│  └─────────────┘  └──────────┘  └──────────────┘        │
└──────────────────────────────────────────────────────────┘
```

## Data Flow

```
External Request (JSON)
        ↓
┌─────────────────┐
│  ReelDTO        │
│  • id           │
│  • views        │
│  • likes        │
│  • watchTime    │
│  • shares       │
└────────┬────────┘
         │ ReelMapper.toDomain()
         ↓
┌─────────────────┐
│  Reel (Entity)  │
│  • Domain obj   │
│  • Validated    │
│  • Score: null  │
└────────┬────────┘
         │ RankingService.prepareFeatures()
         ↓
┌─────────────────┐
│  double[]       │
│  [weighted      │
│   features]     │
└────────┬────────┘
         │ Model.predict()
         ↓
┌─────────────────┐
│  Prediction     │
│  • score value  │
└────────┬────────┘
         │ Reel.assignScore()
         ↓
┌─────────────────┐
│  Reel (scored)  │
│  • Score: 82.3  │
└────────┬────────┘
         │ RankingService.sortByScore()
         ↓
┌─────────────────┐
│  List<Reel>     │
│  [sorted]       │
└────────┬────────┘
         │ ReelMapper.toDtoList()
         ↓
┌─────────────────┐
│  List<ReelDTO>  │
│  [ranked_reels] │
└────────┬────────┘
         │
         ↓
External Response (JSON)
```

## Class Relationships

```
┌──────────────────────────────────────────────────────────┐
│                   RankingController                       │
│  - rankReelsUseCase: RankReelsUseCase                    │
│  - modelRepository: TribuoModelRepository                │
│  + health(): HealthResponseDTO                           │
│  + rankReels(request): RankResponseDTO                   │
└──────────────────┬───────────────────────────────────────┘
                   │ uses
                   ↓
┌──────────────────────────────────────────────────────────┐
│                   RankReelsUseCase                        │
│  - rankingService: RankingService                        │
│  + execute(reels, params, model): List<Reel>            │
└──────────────────┬───────────────────────────────────────┘
                   │ uses
                   ↓
┌──────────────────────────────────────────────────────────┐
│                   RankingService                          │
│  + sortReelsByScore(reels): List<Reel>                  │
│  + validateRankingInput(reels, params): void             │
│  + prepareFeatures(reel, params): double[]              │
└───────────────────────────────────────────────────────────┘
                   │ operates on
                   ↓
┌──────────────────┐        ┌─────────────────────┐
│      Reel        │        │ RankingParameters   │
│  - id: String    │        │ - viewsWeight       │
│  - views: int    │        │ - likesWeight       │
│  - likes: int    │        │ - watchTimeWeight   │
│  - score: Double │        │ - sharesWeight      │
└──────────────────┘        └─────────────────────┘
```

## Technology Stack

```
┌─────────────────────────────────────────────────────────┐
│                    Application                           │
│                  ml-model-v2.jar                        │
└─────────────────────┬───────────────────────────────────┘
                      │
     ┌────────────────┼────────────────┐
     │                │                │
     ↓                ↓                ↓
┌──────────┐  ┌─────────────┐  ┌────────────┐
│  Java 25 │  │ Spring Boot │  │  Tribuo    │
│          │  │   3.5.7     │  │  4.3.1     │
└──────────┘  └─────────────┘  └────────────┘
     │                │                │
     ↓                ↓                ↓
┌──────────┐  ┌─────────────┐  ┌────────────┐
│   JVM    │  │   Tomcat    │  │  OLCUT     │
│          │  │  (embedded) │  │  (config)  │
└──────────┘  └─────────────┘  └────────────┘
```

## Comparison: Python ml-model vs Java ml-model-v2

```
┌─────────────────────────────────────────────────────────────┐
│                    Python ml-model                           │
│  ┌──────────┐  ┌─────────┐  ┌─────────┐  ┌──────────┐      │
│  │ FastAPI  │→│ PyTorch │→│ NumPy   │→│ Uvicorn  │      │
│  └──────────┘  └─────────┘  └─────────┘  └──────────┘      │
│  Port: 8080   Neural Net   Python 3.x   Async             │
└─────────────────────────────────────────────────────────────┘
                          ≈ (same DDD structure)
┌─────────────────────────────────────────────────────────────┐
│                  Java ml-model-v2                            │
│  ┌──────────┐  ┌─────────┐  ┌─────────┐  ┌──────────┐      │
│  │ Spring   │→│ Tribuo  │→│ Java    │→│ Tomcat   │      │
│  │ Boot     │  │         │  │  Math   │  │          │      │
│  └──────────┘  └─────────┘  └─────────┘  └──────────┘      │
│  Port: 8087   Linear SGD  Java 25      Sync              │
└─────────────────────────────────────────────────────────────┘
```

## Deployment View

```
┌──────────────────────────────────────────────────────────┐
│                    Docker Container                       │
│  ┌────────────────────────────────────────────────────┐  │
│  │         ml-model-v2:latest                         │  │
│  │  ┌──────────────────────────────────────────────┐  │  │
│  │  │  Java Application                            │  │  │
│  │  │  • Spring Boot embedded Tomcat               │  │  │
│  │  │  • Tribuo ML models                          │  │  │
│  │  │  • Port 8087                                 │  │  │
│  │  └──────────────────────────────────────────────┘  │  │
│  └────────────────────────────────────────────────────┘  │
└──────────────────────────────────────────────────────────┘
                        ↓↑ HTTP
┌──────────────────────────────────────────────────────────┐
│                    API Gateway                            │
│                    (Port 8080)                           │
└──────────────────────────────────────────────────────────┘
                        ↓↑
┌──────────────────────────────────────────────────────────┐
│                   Feed Service                            │
│                   (Client)                               │
└──────────────────────────────────────────────────────────┘
```

---

**Architecture**: Domain-Driven Design (DDD)  
**Pattern**: Layered Architecture with Clean Architecture principles  
**Framework**: Spring Boot with Dependency Injection  
**ML**: Tribuo (Oracle's Java ML Library)  
**Compatibility**: 100% API compatible with Python ml-model

