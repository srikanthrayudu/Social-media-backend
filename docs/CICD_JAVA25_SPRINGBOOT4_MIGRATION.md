# CI/CD Migration Guide: Java 25 / Spring Boot 4 / Spring 7

This document summarizes the CI/CD pipeline updates for the migration to Java 25, Spring Boot 4.0, and Spring Framework 7.

## Overview

All CI/CD workflows have been updated to support:
- **Java 25** (with preview features enabled)
- **Spring Boot 4.0**
- **Spring Framework 7**
- **Virtual Threads** (enabled by default)
- **GraalVM Native Images** (new workflow)

## Updated Workflow Files

### Core CI Workflows

| File | Description | Key Changes |
|------|-------------|-------------|
| `ci.yml` | Basic CI pipeline | Java 25, virtual threads, all 8 services |
| `ci-improved.yml` | Complete CI pipeline | SAST uses `java-kotlin`, Spring Boot 4 optimizations |
| `integration-tests.yml` | Integration & E2E tests | Virtual threads, updated service list |

### CD Workflows

| File | Description | Key Changes |
|------|-------------|-------------|
| `cd-gitops-improved.yml` | GitOps deployment | Added Java/Spring version env vars |
| `cd-k8s-complete.yml` | K8s deployment | Added Helm version and Java env vars |
| `canary-deployment.yml` | Canary releases | Added social-graph-service, comment-service |

### Security Workflows

| File | Description | Key Changes |
|------|-------------|-------------|
| `security.yml` | Security scanning | Java 25, all 8 services |
| `security-scan.yml` | Vulnerability scans | `java-kotlin` for CodeQL, all services |

### New Workflows

| File | Description |
|------|-------------|
| `native-image-build.yml` | GraalVM native image builds for Spring Boot 4 |

## Key Configuration Changes

### Environment Variables

All workflows now use centralized environment variables:

```yaml
env:
  JAVA_VERSION: '25'
  JAVA_DISTRIBUTION: 'temurin'
  MAVEN_OPTS: '--enable-preview -Dspring.threads.virtual.enabled=true'
```

### Virtual Threads Support

Spring Boot 4 enables virtual threads by default. The pipelines pass:

```yaml
-Dspring.threads.virtual.enabled=true
-Dspring-boot.run.jvmArguments="--enable-preview"
```

### CodeQL Language Update

For Java 17+ with CodeQL, use `java-kotlin` instead of `java`:

```yaml
strategy:
  matrix:
    language: [ 'java-kotlin', 'python' ]
```

## Updated Container Images (Containerfiles)

All service Containerfiles have been updated with:

1. **ZGC Garbage Collector** (optimized for low-latency):
   ```dockerfile
   -XX:+UseZGC -XX:+ZGenerational
   ```

2. **Preview Features**:
   ```dockerfile
   --enable-preview
   ```

3. **Virtual Threads**:
   ```dockerfile
   -Dspring.threads.virtual.enabled=true
   ```

### Complete JVM Options

```dockerfile
ENV JAVA_OPTS="-XX:+UseContainerSupport \
  -XX:MaxRAMPercentage=75.0 \
  -XX:+UseZGC \
  -XX:+ZGenerational \
  --enable-preview \
  -Dspring.threads.virtual.enabled=true"
```

## Services Included

All 8 Java services are now included in the CI/CD pipelines:

1. `api-gateway`
2. `auth-service`
3. `user-service`
4. `media-service`
5. `feed-service`
6. `messaging-service`
7. `social-graph-service` (NEW)
8. `comment-service` (NEW)

Plus the ML model service:
- `ml-model-v1` (Java/Spring Boot)

## Native Image Build (GraalVM)

The new `native-image-build.yml` workflow provides:

- GraalVM Java 25 setup
- Native compilation with Spring Boot 4 AOT
- Native container image builds
- Trivy security scanning for native images

Benefits of native images:
- Sub-second startup time
- Reduced memory footprint
- Smaller attack surface

## Dependabot Updates

`dependabot.yml` has been updated to include:
- `social-graph-service`
- `comment-service`

## Running Locally

To test with Java 25 / Spring Boot 4 locally:

```bash
# Build with preview features
mvn clean package -DskipTests

# Run with virtual threads enabled
java --enable-preview \
  -Dspring.threads.virtual.enabled=true \
  -jar target/*.jar
```

## Migration Checklist

- [x] Updated all CI workflows to Java 25
- [x] Added virtual threads support
- [x] Updated CodeQL to use `java-kotlin`
- [x] Added social-graph-service and comment-service
- [x] Updated all Containerfiles with ZGC and virtual threads
- [x] Created native image build workflow
- [x] Updated dependabot.yml
- [x] Added comprehensive testing pipeline

## Comprehensive Testing Pipeline

A new `comprehensive-testing.yml` workflow has been added with 11 types of tests:

### Testing Types

| # | Test Type | Description | Tools |
|---|-----------|-------------|-------|
| 1 | **Unit Tests** | Isolated tests for individual components | JUnit 5, Mockito, JaCoCo |
| 2 | **Integration Tests** | Tests with real dependencies (DB, Redis, MongoDB) | Testcontainers, Spring Test |
| 3 | **Contract Tests** | Consumer-driven contract verification | Spring Cloud Contract, Pact |
| 4 | **API Schema Tests** | OpenAPI specification validation | OpenAPI Diff, Redocly |
| 5 | **Component Tests** | Full Spring context with MockMvc | @SpringBootTest, MockMvc |
| 6 | **E2E Tests** | Full stack user journey tests | Podman Compose, Newman |
| 7 | **Performance Tests** | Load, stress, and spike testing | k6 |
| 8 | **Security Tests** | OWASP ZAP, SQL injection, XSS tests | OWASP ZAP, custom scripts |
| 9 | **Mutation Tests** | Test quality verification | PIT Mutation Testing |
| 10 | **Chaos Tests** | Resilience and recovery testing | Custom chaos scenarios |
| 11 | **Accessibility Tests** | API response format validation | Custom validators |

### Test Pyramid

```
                    ┌─────────┐
                    │   E2E   │  ← Few, expensive, slow
                    ├─────────┤
                 ┌──┴─────────┴──┐
                 │  Integration  │
                 ├───────────────┤
              ┌──┴───────────────┴──┐
              │    Component/API    │
              ├─────────────────────┤
           ┌──┴─────────────────────┴──┐
           │        Unit Tests         │  ← Many, cheap, fast
           └───────────────────────────┘
```

### Running Specific Test Types

```bash
# Run all tests
gh workflow run comprehensive-testing.yml -f test_type=all

# Run only unit tests
gh workflow run comprehensive-testing.yml -f test_type=unit

# Run only integration tests
gh workflow run comprehensive-testing.yml -f test_type=integration

# Run only performance tests
gh workflow run comprehensive-testing.yml -f test_type=performance

# Run only security tests
gh workflow run comprehensive-testing.yml -f test_type=security
```

### Test Annotations

Use JUnit 5 tags to categorize tests:

```java
// Unit test (default)
@Test
void shouldValidateUser() { }

// Integration test
@Tag("integration")
@Test
void shouldSaveUserToDatabase() { }

// Component test
@Tag("component")
@SpringBootTest
@AutoConfigureMockMvc
void shouldHandleHttpRequest() { }

// Slow test (excluded from fast runs)
@Tag("slow")
@Test
void shouldProcessLargeDataset() { }
```

### Coverage Requirements

| Test Type | Minimum Coverage |
|-----------|-----------------|
| Unit Tests | 80% line coverage |
| Integration Tests | 60% branch coverage |
| Mutation Tests | 60% mutation score |

### Test Dependencies

Add to `pom.xml` for comprehensive testing:

```xml
<!-- Testcontainers for Integration Tests -->
<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>testcontainers</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>postgresql</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>mongodb</artifactId>
    <scope>test</scope>
</dependency>

<!-- Contract Testing -->
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-contract-verifier</artifactId>
    <scope>test</scope>
</dependency>

<!-- PIT Mutation Testing Plugin -->
<plugin>
    <groupId>org.pitest</groupId>
    <artifactId>pitest-maven</artifactId>
    <version>1.15.0</version>
    <dependencies>
        <dependency>
            <groupId>org.pitest</groupId>
            <artifactId>pitest-junit5-plugin</artifactId>
            <version>1.2.1</version>
        </dependency>
    </dependencies>
</plugin>
```

## Troubleshooting

### CodeQL Issues
If CodeQL fails with Java 25, ensure you're using `java-kotlin` language:
```yaml
languages: [ 'java-kotlin', 'python' ]
```

### Container Build Issues
Ensure the base image supports Java 25:
```dockerfile
FROM docker.io/library/maven:3.9-eclipse-temurin-25 AS build
FROM docker.io/library/eclipse-temurin:25-jre
```

### Virtual Threads
If virtual threads cause issues, disable temporarily:
```yaml
-Dspring.threads.virtual.enabled=false
```

## Related Documentation

- [Spring Boot 4 Migration Guide](./SPRING_BOOT_4_MIGRATION.md)
- [CI/CD Flow Diagram](./CICD_FLOW_DIAGRAM.md)

