# ML Model Service - DDD Architecture Visual Guide

## Layer Dependencies (Top-Down)

```
┌─────────────────────────────────────────────────────────┐
│                   Presentation Layer                    │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐ │
│  │     DTOs     │  │   Mappers    │  │   Endpoints  │ │
│  │  (api_dtos)  │  │(dto_mappers) │  │   (main.py)  │ │
│  └──────────────┘  └──────────────┘  └──────────────┘ │
└─────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────┐
│                  Application Layer                      │
│  ┌──────────────────────┐  ┌───────────────────────┐  │
│  │     Use Cases        │  │  Application Services  │  │
│  │ (RankReelsUseCase)   │  │ (ModelTrainingService) │  │
│  └──────────────────────┘  └───────────────────────┘  │
└─────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────┐
│                    Domain Layer                         │
│  ┌──────────┐ ┌──────────────┐ ┌──────────────────┐   │
│  │ Entities │ │Value Objects │ │ Domain Services  │   │
│  │  (Reel)  │ │(RankingParams│ │(RankingService)  │   │
│  └──────────┘ └──────────────┘ └──────────────────┘   │
│  ┌────────────────────────────────────────────────┐   │
│  │       Repository Interfaces                    │   │
│  │       (IRankerRepository)                      │   │
│  └────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────┘
                          ↑
┌─────────────────────────────────────────────────────────┐
│                Infrastructure Layer                     │
│  ┌──────────────────┐  ┌──────────────────────────┐   │
│  │   ML Models      │  │  Repository Impls         │   │
│  │  (ReelRanker)    │  │(TorchModelRepository)     │   │
│  └──────────────────┘  └──────────────────────────┘   │
└─────────────────────────────────────────────────────────┘
```

## Request Flow

```
1. HTTP Request (POST /rank)
         ↓
2. Presentation Layer
   ├── Receives RankRequestDTO
   └── Validates input
         ↓
3. Mapper Layer (Anti-Corruption)
   ├── ReelMapper.to_domain_list()
   └── RankingParametersMapper.to_domain()
         ↓
4. Application Layer (Use Case)
   ├── RankReelsUseCase.execute()
   ├── Validates domain rules
   └── Prepares features
         ↓
5. Domain Layer (Business Logic)
   ├── RankingService.prepare_features()
   └── RankingService.validate_ranking_input()
         ↓
6. Infrastructure Layer (ML Inference)
   ├── ReelRanker.forward()
   └── PyTorch computation
         ↓
7. Domain Layer (Assign Scores)
   ├── Reel.assign_score()
   └── RankingService.sort_reels_by_score()
         ↓
8. Mapper Layer (Back to DTO)
   └── ReelMapper.to_dto_list()
         ↓
9. Presentation Layer
   └── Return RankResponseDTO
         ↓
10. HTTP Response
```

## Component Relationships

```
┌──────────────────────────────────────────────────────┐
│                     main.py                          │
│  (Dependency Injection Container)                    │
│                                                      │
│  Creates & Wires:                                    │
│  • TorchModelRepository  ──────────┐                │
│  • ReelRanker (model)              │                │
│  • ModelTrainingService            │                │
│  • RankReelsUseCase ───────────────┼────┐          │
│  • FastAPI routes                  │    │          │
└────────────────────────────────────┼────┼──────────┘
                                     │    │
                    ┌────────────────┘    │
                    ↓                     ↓
        ┌───────────────────┐   ┌──────────────────┐
        │ Infrastructure    │   │  Application     │
        │   - ML Models     │   │   - Use Cases    │
        │   - Repositories  │   │   - Services     │
        └───────────────────┘   └──────────────────┘
                                         │
                                         ↓
                                ┌──────────────────┐
                                │   Domain         │
                                │   - Entities     │
                                │   - Value Objs   │
                                │   - Services     │
                                │   - Interfaces   │
                                └──────────────────┘
```

## File Organization Map

```
ml-model/
│
├── main.py ─────────────────── Entry Point & DI Container
│
├── presentation/ ───────────── API Layer
│   ├── dtos/
│   │   └── api_dtos.py ──────── DTOs (ReelDTO, RankRequestDTO, etc.)
│   └── mappers/
│       └── dto_mappers.py ───── DTO ↔ Domain conversion
│
├── application/ ────────────── Use Cases & Orchestration
│   ├── use_cases/
│   │   └── rank_reels_use_case.py ─ Main ranking workflow
│   └── services/
│       └── model_training_service.py ─ Training logic
│
├── domain/ ─────────────────── Core Business Logic
│   ├── entities/
│   │   └── reel.py ──────────── Core entity with rules
│   ├── value_objects/
│   │   └── ranking_parameters.py ─ Immutable weights
│   ├── services/
│   │   └── ranking_service.py ── Business operations
│   └── repositories/
│       └── ranker_repository.py ─ Abstract interface
│
└── infrastructure/ ─────────── External Concerns
    ├── ml/
    │   └── reelranker_model.py ── PyTorch model
    └── repositories/
        └── torch_model_repository.py ─ Concrete impl
```

## Key Design Patterns

### 1. Repository Pattern
```
┌──────────────────────┐
│  IRankerRepository   │ (Interface in Domain)
│   - load_model()     │
│   - save_model()     │
└──────────────────────┘
           ↑
           │ implements
           │
┌──────────────────────┐
│TorchModelRepository  │ (Concrete in Infrastructure)
│   - load_model()     │
│   - save_model()     │
└──────────────────────┘
```

### 2. Use Case Pattern
```
RankReelsUseCase
  ├── Receive domain entities
  ├── Validate (domain service)
  ├── Prepare features (domain service)
  ├── Run inference (infrastructure)
  ├── Assign scores (entity method)
  └── Sort results (domain service)
```

### 3. Anti-Corruption Layer
```
External API ─→ DTOs ─→ Mappers ─→ Domain Entities
                                       ↓
                                   Business Logic
                                       ↓
Domain Entities ─→ Mappers ─→ DTOs ─→ External API
```

### 4. Dependency Inversion
```
High Level (Use Case)
         ↓ depends on
    Interface (Repository)
         ↑ implements
Low Level (TorchRepository)
```

## Testing Structure

```
tests/
├── unit/
│   ├── domain/
│   │   ├── test_reel_entity.py
│   │   ├── test_ranking_parameters.py
│   │   └── test_ranking_service.py
│   ├── application/
│   │   └── test_rank_reels_use_case.py
│   └── presentation/
│       └── test_mappers.py
├── integration/
│   ├── test_infrastructure.py
│   └── test_api_endpoints.py
└── e2e/
    └── test_ranking_workflow.py
```

## Benefits Summary

```
┌─────────────────────────────────────────────────┐
│                 BENEFITS                        │
├─────────────────────────────────────────────────┤
│ 📦 Separation of Concerns                      │
│    Each layer has one responsibility           │
├─────────────────────────────────────────────────┤
│ 🧪 Testability                                 │
│    Easy to unit test domain logic              │
├─────────────────────────────────────────────────┤
│ 🔄 Flexibility                                 │
│    Swap implementations easily                 │
├─────────────────────────────────────────────────┤
│ 📚 Maintainability                             │
│    Clear structure, easy navigation            │
├─────────────────────────────────────────────────┤
│ 🎯 Domain Focus                                │
│    Business logic is explicit                  │
├─────────────────────────────────────────────────┤
│ 🛡️ Protection                                  │
│    Domain isolated from external changes       │
└─────────────────────────────────────────────────┘
```

## Quick Reference

### Adding a New Feature

1. **Add to Domain**: Define entity/value object/service
2. **Create Use Case**: In application layer
3. **Implement Infrastructure**: If needed
4. **Add API Endpoint**: In presentation layer
5. **Wire in main.py**: Dependency injection

### Understanding Flow

```
API Request → DTO → Mapper → Domain → Use Case → Domain Service
                                          ↓
                                   Infrastructure
                                          ↓
                                   Domain Entity
                                          ↓
                                    Mapper → DTO → API Response
```

## Common Questions

**Q: Why so many layers?**
A: Each layer has a specific responsibility. This makes the code easier to understand, test, and maintain.

**Q: Isn't this overkill for a simple ML service?**
A: The structure scales well. As the service grows, the architecture remains clean and manageable.

**Q: How do I add a new feature?**
A: Start with the domain (business logic), then create a use case, add infrastructure if needed, and finally expose via API.

**Q: Can I test without the ML model?**
A: Yes! The domain logic is independent. Mock the model in tests.

**Q: What if I want to change from PyTorch to TensorFlow?**
A: Just create a new repository implementation. The domain and application layers don't change.

