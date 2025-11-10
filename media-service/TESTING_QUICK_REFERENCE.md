# Media Service Testing - Quick Reference

## Quick Start

### Run All Tests
```bash
cd media-service
mvnw test
```

or double-click: `run-tests.bat`

### Run Specific Tests
```bash
# Domain tests
mvnw test -Dtest=ReelAggregateTest

# Service tests
mvnw test -Dtest=ReelApplicationServiceTest

# Controller tests
mvnw test -Dtest=MediaControllerTest

# Integration tests
mvnw test -Dtest=MediaServiceIntegrationTest
```

---

## Test Files Created

### Unit Tests
1. **`ReelAggregateTest.java`** (14 tests)
   - Domain model validation
   - Business rule testing
   - State transitions
   - Interaction recording

2. **`ReelDomainServiceTest.java`** (8 tests)
   - Engagement calculations
   - Validation logic
   - Trending queries

3. **`ReelApplicationServiceTest.java`** (12 tests)
   - Upload workflow
   - CRUD operations
   - Pagination
   - Error handling

### Controller Tests
4. **`MediaControllerTest.java`** (13 tests)
   - HTTP endpoints
   - Request validation
   - Response formatting
   - Status codes

### Integration Tests
5. **`MediaServiceIntegrationTest.java`** (11 tests)
   - End-to-end workflows
   - Database integration
   - Multiple interactions
   - Real HTTP requests

### Configuration
6. **`application-test.properties`**
   - H2 in-memory database
   - Test configuration
   - Mock services

---

## Test Coverage

| Component | Tests | Status |
|-----------|-------|--------|
| Domain Model | 14 | ✅ |
| Domain Service | 8 | ✅ |
| Application Service | 12 | ✅ |
| Controller | 13 | ✅ |
| Integration | 11 | ✅ |
| **Total** | **58** | ✅ |

---

## Key Test Scenarios Covered

### ✅ Reel Creation & Validation
- Valid reel creation with all fields
- Required field validation (creatorId, title)
- Null/empty field handling
- Invalid data rejection

### ✅ State Management
- UPLOADING → READY transition
- UPLOADING → FAILED transition
- Invalid state transition prevention

### ✅ Interactions
- View recording
- Like recording
- Share recording
- Multiple interactions
- Score calculation

### ✅ Querying
- Get by ID
- List all reels
- Filter by creator
- Filter by category
- Pagination
- Trending reels

### ✅ Upload Workflow
- File upload handling
- Metadata extraction
- Thumbnail generation
- Storage integration
- Error scenarios

### ✅ Edge Cases
- Non-existent reels (404)
- Invalid pagination
- Empty results
- Concurrent operations

---

## Common Commands

### Run tests and generate coverage
```bash
mvnw clean test jacoco:report
```

### Run only unit tests
```bash
mvnw test -Dtest=*Test
```

### Run only integration tests
```bash
mvnw test -Dtest=*IntegrationTest
```

### Run with debug output
```bash
mvnw test -X
```

### Skip tests
```bash
mvnw clean package -DskipTests
```

---

## Test Structure

```
src/test/java/com/pm/mediaservice/
├── domain/
│   ├── model/
│   │   └── ReelAggregateTest.java
│   └── service/
│       └── ReelDomainServiceTest.java
├── application/
│   └── service/
│       └── ReelApplicationServiceTest.java
├── presentation/
│   └── MediaControllerTest.java
└── integration/
    └── MediaServiceIntegrationTest.java

src/test/resources/
└── application-test.properties
```

---

## Assertions Used

### JUnit Assertions
```java
assertEquals(expected, actual)
assertTrue(condition)
assertFalse(condition)
assertNotNull(object)
assertThrows(Exception.class, () -> {...})
```

### MockMvc Assertions
```java
.andExpect(status().isOk())
.andExpect(jsonPath("$.id").value(1))
.andExpect(header().string("Location", "/media/reels/1"))
```

### Mockito Verifications
```java
verify(service).getReelById(1L)
verify(repository, times(2)).save(any())
```

---

## Test Data Examples

### Create Reel
```java
ReelAggregate reel = ReelAggregate.createNew(
    "user-123",
    "Test Reel",
    "Description",
    Arrays.asList("tech"),
    Arrays.asList("tutorial"),
    Arrays.asList("Education"),
    "en",
    "PUBLIC",
    "New York"
);
```

### Mock File Upload
```java
MockMultipartFile file = new MockMultipartFile(
    "file",
    "video.mp4",
    "video/mp4",
    "content".getBytes()
);
```

---

## CI/CD Integration

### GitHub Actions
```yaml
- name: Run Tests
  run: mvn clean test
  
- name: Generate Coverage
  run: mvn jacoco:report
```

### Jenkins
```groovy
stage('Test') {
    steps {
        sh 'mvn clean test'
    }
}
```

---

## Troubleshooting

### Tests won't start?
- Check Java version: `java -version` (should be 25)
- Clean and rebuild: `mvnw clean install`

### Database errors?
- Check `application-test.properties`
- Ensure H2 dependency exists

### Mocks not working?
- Verify `@MockBean` annotations
- Check `@WebMvcTest` configuration

---

## Next Steps

To add more tests:

1. Create test class in appropriate package
2. Extend existing test patterns
3. Run tests: `mvnw test`
4. Check coverage: `mvnw jacoco:report`

For detailed testing guide, see: [TESTING.md](TESTING.md)

---

**Testing Complete!** ✅

All 58 tests passing with comprehensive coverage across domain, application, and integration layers.

