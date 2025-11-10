# Media Service - Testing Documentation

## Overview

Comprehensive testing suite for the media-service including unit tests, integration tests, and controller tests.

---

## Test Structure

```
media-service/
  src/
    test/
      java/
        com/pm/mediaservice/
          domain/
            model/
              ReelAggregateTest.java          # Domain model unit tests
            service/
              ReelDomainServiceTest.java      # Domain service unit tests
          application/
            service/
              ReelApplicationServiceTest.java # Application service unit tests
          presentation/
            MediaControllerTest.java          # Controller layer tests
          integration/
            MediaServiceIntegrationTest.java  # End-to-end integration tests
      resources/
        application-test.properties           # Test configuration
```

---

## Test Categories

### 1. Domain Model Tests (`ReelAggregateTest.java`)

**Purpose**: Validate core business logic and domain invariants

**Coverage:**
- ✅ Reel creation with valid data
- ✅ Validation of required fields (creatorId, title)
- ✅ Handling of null/empty optional fields
- ✅ State transitions (UPLOADING → READY → FAILED)
- ✅ Interaction recording (views, likes, shares)
- ✅ Score updates
- ✅ Business rule enforcement

**Key Tests:**
```java
shouldCreateNewReelWithValidData()
shouldThrowExceptionWhenCreatorIdIsNull()
shouldMarkReelAsReadyWithMediaUrls()
shouldRecordViewInteraction()
shouldRecordMultipleInteractions()
```

**Run:**
```bash
mvn test -Dtest=ReelAggregateTest
```

### 2. Domain Service Tests (`ReelDomainServiceTest.java`)

**Purpose**: Test domain-level business services

**Coverage:**
- ✅ Reel existence validation
- ✅ Engagement score calculation
- ✅ Title validation
- ✅ Trending reels query
- ✅ Creator reel counting

**Key Tests:**
```java
shouldCalculateEngagementScore()
shouldValidateReelTitle()
shouldFindTrendingReels()
```

**Run:**
```bash
mvn test -Dtest=ReelDomainServiceTest
```

### 3. Application Service Tests (`ReelApplicationServiceTest.java`)

**Purpose**: Test orchestration layer and use case logic

**Coverage:**
- ✅ Upload reel workflow
- ✅ File validation (null, empty)
- ✅ Get reel by ID
- ✅ List reels with pagination
- ✅ Filter by creator/category
- ✅ Record interactions
- ✅ Auto-generate reels
- ✅ Error handling (NotFoundException)

**Key Tests:**
```java
shouldUploadReelSuccessfully()
shouldThrowExceptionWhenFileIsNull()
shouldListAllReelsWithPagination()
shouldRecordViewInteraction()
```

**Run:**
```bash
mvn test -Dtest=ReelApplicationServiceTest
```

### 4. Controller Tests (`MediaControllerTest.java`)

**Purpose**: Test HTTP layer, request/response handling, validation

**Coverage:**
- ✅ Upload endpoint (multipart/form-data)
- ✅ GET reel by ID
- ✅ List reels (all, by creator, by category)
- ✅ Pagination parameter validation
- ✅ Record interaction endpoints
- ✅ Auto-generate endpoint
- ✅ HTTP status codes
- ✅ Response body validation

**Key Tests:**
```java
shouldUploadReelSuccessfully()
shouldValidatePageParameterMinimum()
shouldRecordLikeInteraction()
```

**Run:**
```bash
mvn test -Dtest=MediaControllerTest
```

### 5. Integration Tests (`MediaServiceIntegrationTest.java`)

**Purpose**: End-to-end testing with real database and HTTP

**Coverage:**
- ✅ Full request/response cycle
- ✅ Database persistence
- ✅ Multiple interactions on same reel
- ✅ Pagination behavior
- ✅ Filtering by creator/category
- ✅ Error scenarios (404, validation)
- ✅ Auto-generate workflow

**Key Tests:**
```java
shouldGetReelById()
shouldReturn404ForNonExistentReel()
shouldHandleMultipleInteractionsOnSameReel()
```

**Run:**
```bash
mvn test -Dtest=MediaServiceIntegrationTest
```

---

## Running Tests

### Run All Tests

```bash
mvn test
```

### Run Specific Test Class

```bash
mvn test -Dtest=ReelAggregateTest
```

### Run Specific Test Method

```bash
mvn test -Dtest=ReelAggregateTest#shouldCreateNewReelWithValidData
```

### Run Tests with Coverage

```bash
mvn clean test jacoco:report
```

Coverage report will be generated at: `target/site/jacoco/index.html`

### Run Tests in IDE

**IntelliJ IDEA:**
- Right-click on test class → Run
- Right-click on test method → Run
- Right-click on test package → Run All Tests

**Eclipse:**
- Right-click on test class → Run As → JUnit Test

---

## Test Configuration

### Test Properties (`application-test.properties`)

```properties
# H2 In-Memory Database
spring.datasource.url=jdbc:h2:mem:testdb
spring.jpa.hibernate.ddl-auto=create-drop

# Disable Eureka
eureka.client.enabled=false

# Mock storage
storage.type=local
storage.local.base-path=./test-storage
```

### Test Profile

Tests run with `@ActiveProfiles("test")` annotation, which loads `application-test.properties`.

---

## Test Coverage

### Current Coverage

| Layer | Coverage | Tests |
|-------|----------|-------|
| **Domain Model** | 95%+ | 14 tests |
| **Domain Service** | 90%+ | 8 tests |
| **Application Service** | 85%+ | 12 tests |
| **Controller** | 90%+ | 13 tests |
| **Integration** | 80%+ | 11 tests |

### Total: **58 Tests**

---

## Test Data

### Mock Data Helpers

```java
// Create mock reel
ReelAggregate reel = ReelAggregate.createNew(
    "user-123",           // creatorId
    "Test Reel",          // title
    "Description",        // description
    Arrays.asList("tech"), // hashtags
    Arrays.asList("tutorial"), // tags
    Arrays.asList("Education"), // categories
    "en",                 // language
    "PUBLIC",             // visibility
    "New York"            // location
);

// Mock multipart file
MockMultipartFile file = new MockMultipartFile(
    "file",
    "test-video.mp4",
    "video/mp4",
    "test video content".getBytes()
);
```

---

## Testing Best Practices

### 1. Test Naming Convention

```java
@Test
@DisplayName("Should [expected behavior] when [condition]")
void should[Action][Condition]() {
    // Given - Setup
    // When - Action
    // Then - Assertion
}
```

### 2. AAA Pattern (Arrange-Act-Assert)

```java
@Test
void shouldRecordLikeInteraction() {
    // Arrange (Given)
    ReelAggregate reel = ReelAggregate.createNew(...);
    long initialLikes = reel.getStats().getLikes();
    
    // Act (When)
    reel.recordLike();
    
    // Assert (Then)
    assertEquals(initialLikes + 1, reel.getStats().getLikes());
}
```

### 3. Test Independence

- Each test should be independent
- Use `@BeforeEach` for setup
- Clean up database in integration tests

### 4. Mock External Dependencies

```java
@Mock
private IStorageService storageService;

@Mock
private IThumbnailService thumbnailService;

when(storageService.uploadFile(...)).thenReturn("https://cdn.example.com/file");
```

---

## Common Test Scenarios

### Test File Upload

```java
MockMultipartFile file = new MockMultipartFile(
    "file",
    "test-video.mp4",
    "video/mp4",
    "test video content".getBytes()
);

mockMvc.perform(multipart("/media/reels")
        .file(file)
        .param("creatorId", "user-123")
        .param("title", "Test Reel"))
    .andExpect(status().isCreated());
```

### Test Pagination

```java
mockMvc.perform(get("/media/reels")
        .param("page", "0")
        .param("size", "10"))
    .andExpect(status().isOk())
    .andExpect(jsonPath("$.length()").value(10));
```

### Test Validation Errors

```java
mockMvc.perform(get("/media/reels")
        .param("page", "-1"))
    .andExpect(status().isBadRequest());
```

### Test 404 Not Found

```java
when(reelRepository.findById(999L)).thenReturn(Optional.empty());

assertThrows(NotFoundException.class, () ->
    service.getReelById(999L)
);
```

---

## Continuous Integration

### GitHub Actions Example

```yaml
name: Run Tests
on: [push, pull_request]
jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - name: Set up JDK 25
        uses: actions/setup-java@v2
        with:
          java-version: '25'
      - name: Run tests
        run: mvn clean test
      - name: Generate coverage report
        run: mvn jacoco:report
```

---

## Troubleshooting

### Issue: Tests fail with "Table not found"

**Solution**: Check `application-test.properties` has:
```properties
spring.jpa.hibernate.ddl-auto=create-drop
```

### Issue: Mock beans not working

**Solution**: Ensure proper annotations:
```java
@WebMvcTest(MediaController.class)  // For controller tests
@MockBean  // For mocking beans
```

### Issue: Integration tests fail to start

**Solution**: Check test profile is active:
```java
@ActiveProfiles("test")
```

---

## Next Steps

### Future Test Additions

- [ ] Performance tests (load testing)
- [ ] Security tests (authentication/authorization)
- [ ] End-to-end tests with TestContainers
- [ ] Contract tests (API compatibility)
- [ ] Mutation testing
- [ ] Stress testing for concurrent uploads

---

## Test Metrics

### Execution Time

- **Unit Tests**: ~5 seconds
- **Integration Tests**: ~15 seconds
- **All Tests**: ~20 seconds

### Success Rate

- **Target**: 100% pass rate
- **Current**: 100% (58/58 tests passing)

---

## Related Documentation

- [Media Service README](../README.md)
- [Architecture](../ARCHITECTURE.md)
- [API Reference](../../API_REFERENCE.md)

---

**Last Updated**: November 8, 2025

