# Spring Boot 4.x Modern Annotations Migration Summary

This document summarizes the migration to modern Spring Boot 4.x annotations across all services.

## JSpecify Null-Safety

Spring Boot 4.x / Spring Framework 7 uses **JSpecify** for null-safety annotations, replacing the deprecated `org.springframework.lang.Nullable`.

### Key Annotations

| Annotation | Description |
|------------|-------------|
| `@NullMarked` | Package-level annotation that marks all types as non-null by default |
| `@Nullable` | Marks a specific type use (parameter, return type, field) as nullable |
| `@NonNull` | Explicitly marks a type use as non-null (rarely needed with `@NullMarked`) |

### Package-Level Null-Safety

Each service has a `package-info.java` with `@NullMarked`:

```java
@NullMarked
package com.pm.authservice;

import org.jspecify.annotations.NullMarked;
```

This means:
- All parameters are non-null by default
- All return types are non-null by default
- All fields are non-null by default
- Use `@Nullable` to explicitly allow null

### Example Usage

```java
import org.jspecify.annotations.Nullable;

public class UserService {
    // userId cannot be null (default in @NullMarked package)
    public User findById(String userId) { ... }
    
    // Returns null if not found
    public @Nullable User findByEmail(String email) { ... }
    
    // email parameter can be null
    public List<User> search(@Nullable String email, @Nullable String name) { ... }
}
```

### Services with JSpecify

| Service | Package | package-info.java |
|---------|---------|-------------------|
| api-gateway | `com.pm.apigateway` | ✅ `@NullMarked` |
| auth-service | `com.pm.authservice` | ✅ `@NullMarked` |
| user-service | `com.pm.userservice` | ✅ `@NullMarked` |
| media-service | `com.pm.mediaservice` | ✅ `@NullMarked` |
| feed-service | `com.pm.feedservice` | ✅ `@NullMarked` |
| messaging-service | `com.pm.messagingservice` | ✅ `@NullMarked` |
| social-graph-service | `com.pm.socialgraph` | ✅ `@NullMarked` |
| comment-service | `com.pm.commentservice` | ✅ `@NullMarked` |

## Jackson 3.x Support

Spring Boot 4.0 includes **Jackson 3.0.x** which has significant changes from Jackson 2.x:

### Key Changes

1. **New Package Name**: Jackson 3 uses `tools.jackson` instead of `com.fasterxml.jackson`
   ```java
   // Jackson 2.x (old)
   import com.fasterxml.jackson.databind.ObjectMapper;
   
   // Jackson 3.x (new)
   import tools.jackson.databind.ObjectMapper;
   ```

2. **Builder Pattern for ObjectMapper**: Jackson 3 uses `JsonMapper.builder()` instead of `new ObjectMapper()`
   ```java
   // Jackson 3.x configuration
   ObjectMapper mapper = JsonMapper.builder()
       .addModule(new JavaTimeModule())
       .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
       .build();
   ```

3. **Updated Dependencies**:
   ```xml
   <dependency>
       <groupId>tools.jackson.core</groupId>
       <artifactId>jackson-databind</artifactId>
   </dependency>
   <dependency>
       <groupId>tools.jackson.datatype</groupId>
       <artifactId>jackson-datatype-jsr310</artifactId>
   </dependency>
   ```

### Updated Files

| Service | Files Updated |
|---------|---------------|
| auth-service | `JacksonConfig.java`, `LoginRequest.java`, `AuthEventWebhookService.java` |
| user-service | `JacksonConfig.java`, `AuthEventReceiverController.java` |
| messaging-service | `JacksonConfig.java`, `AuthEventReceiverController.java`, `UserSyncReceiverController.java`, `UserDTO.java` |
| media-service | `UserProfileDTO.java` |
| feed-service | `GlobalExceptionHandler.java` |
| content-viewer-testing | `AuthClient.java` |

## Hibernate 7 Configuration

Spring Boot 4.0 includes **Hibernate 7.1.x** which has significant changes from Hibernate 6.x:

### Key Changes

1. **Auto-Detected Dialect**: Hibernate 7 automatically detects the database dialect from the JDBC connection. Explicit `hibernate.dialect` configuration is no longer needed and has been removed from all services.

2. **Recommended Settings**:
   ```properties
   # Hibernate 7 auto-detects dialect - no explicit dialect needed
   spring.jpa.properties.hibernate.format_sql=true
   spring.jpa.properties.hibernate.jdbc.time_zone=UTC
   spring.jpa.properties.hibernate.id.new_generator_mappings=true
   spring.jpa.open-in-view=false
   ```

3. **Jakarta Persistence API 3.2**: Uses `jakarta.persistence` package (not `javax.persistence`)

4. **Hibernate Validator 9.0**: Compatible with Hibernate 7

### Removed Configuration (Deprecated)

The following environment variable has been removed from quadlet containers:
- `SPRING_JPA_HIBERNATE_DIALECT=org.hibernate.dialect.PostgreSQLDialect`

### Updated Files

| Service | Files Updated |
|---------|---------------|
| auth-service | `application.properties`, `application-*.yml`, `application-test.properties` |
| user-service | `application.properties`, `application-*.yml` |
| media-service | `application.properties`, `application-*.yml`, `application-test.properties` |
| quadlet | `social-auth-service.container`, `social-user-service.container`, `social-media-service.container` |

## Jakarta EE 10+ Namespace Migration

Spring Boot 4.x requires Jakarta EE 10+ namespaces. All `javax.*` Jakarta EE packages have been migrated to `jakarta.*`.

### Package Mappings

| Old (javax.*) | New (jakarta.*) | Used For |
|---------------|-----------------|----------|
| `javax.persistence.*` | `jakarta.persistence.*` | JPA/Hibernate entities |
| `javax.servlet.*` | `jakarta.servlet.*` | Servlet filters, requests |
| `javax.validation.*` | `jakarta.validation.*` | Bean Validation |
| `javax.annotation.*` | `jakarta.annotation.*` | Common annotations |
| `javax.transaction.*` | `jakarta.transaction.*` | Transaction management |
| `javax.inject.*` | `jakarta.inject.*` | Dependency injection |

### Important Note

**Java SE packages remain unchanged:**
- `javax.crypto.*` - Cryptography (part of JDK, not Jakarta EE)
- `javax.net.*` - Networking (part of JDK)
- `javax.sql.*` - JDBC extensions (part of JDK)

### Verified Migration

All services have been verified to use `jakarta.*` namespaces:
- ✅ `jakarta.persistence.*` - All JPA entities
- ✅ `jakarta.servlet.*` - All servlet filters
- ✅ `jakarta.validation.*` - All validation annotations

## AOT (Ahead-of-Time) Compilation

Spring Boot 4.x includes full support for GraalVM native image compilation through AOT processing.

### Entity Metadata Precomputation

The AOT configuration precomputes Hibernate/JPA entity metadata at build time:

- **Entity metadata**: Class structure and annotations
- **Table mappings**: `@Table`, `@Column` annotations resolved
- **Column mappings**: Field-to-column relationships
- **Association mappings**: `@OneToMany`, `@ManyToOne`, `@ManyToMany` relationships
- **Index and constraint definitions**: From `@Index`, `@UniqueConstraint`

This eliminates runtime reflection overhead for Hibernate, resulting in:
- Faster application startup
- Reduced memory footprint
- Better performance for first queries

### Configuration Added

1. **AOT Processing in Default Build**: All services now run `process-aot` goal during build:
   ```xml
   <plugin>
       <groupId>org.springframework.boot</groupId>
       <artifactId>spring-boot-maven-plugin</artifactId>
       <executions>
           <execution>
               <id>process-aot</id>
               <goals>
                   <goal>process-aot</goal>
               </goals>
           </execution>
       </executions>
   </plugin>
   ```

2. **Native Profile**: Each service has a `native` profile for GraalVM native image builds:
   ```bash
   mvn -Pnative package
   ```

3. **Runtime Hints Classes**: Each service has an `AotConfiguration.java` class that provides:
   - Resource hints for configuration files
   - Serialization hints for Jackson
   - Reflection hints for DTOs (where needed)

### Services with AOT Support

| Service | AOT Config Class | Native Profile |
|---------|------------------|----------------|
| api-gateway | `AotConfiguration.java` | ✅ |
| auth-service | `AotConfiguration.java` | ✅ |
| user-service | `AotConfiguration.java` | ✅ |
| media-service | `AotConfiguration.java` | ✅ |
| feed-service | `AotConfiguration.java` | ✅ |
| messaging-service | `AotConfiguration.java` | ✅ |
| social-graph-service | `AotConfiguration.java` | ✅ |
| comment-service | `AotConfiguration.java` | ✅ |
| ml-model-v1 | (existing) | ✅ |

### Building Native Images

```bash
# Build native image for a single service
cd auth-service
mvn -Pnative package -DskipTests

# Build native container image using Buildpacks
mvn -Pnative spring-boot:build-image -DskipTests
```

### Benefits of AOT

- **Faster Startup**: Native images start in milliseconds vs seconds
- **Lower Memory**: Reduced memory footprint (typically 50-70% less)
- **Smaller Images**: Container images are smaller
- **Instant Peak Performance**: No JIT warm-up time needed

## Annotations Used

### 1. `@SpringBootApplication`
Already present in all services - no changes needed.

### 2. `@ConfigurationPropertiesScan`
**Updated in all Application classes to automatically discover `@ConfigurationProperties` classes:**

- `api-gateway/ApiGatewayApplication.java`
- `auth-service/AuthServiceApplication.java` (replaced `@EnableConfigurationProperties`)
- `user-service/UserServiceApplication.java`
- `media-service/MediaServiceApplication.java` (already had it)
- `feed-service/FeedServiceApplication.java`
- `messaging-service/MessagingServiceApplication.java`
- `social-graph-service/SocialGraphServiceApplication.java`
- `comment-service/CommentServiceApplication.java`
- `content-generator-testing/ContentGeneratorTestingApplication.java` (already had it)
- `content-viewer-testing/ContentViewerTestingApplication.java` (already had it)

### 3. `@ConfigurationProperties`
**New configuration properties classes created:**

| Service | File | Prefix |
|---------|------|--------|
| api-gateway | `GatewayProperties.java` | `gateway` |
| auth-service | `AuthProperties.java`, `ServicesProperties.java` | `auth`, `services` |
| user-service | `UserServiceProperties.java` | `user-service` |
| media-service | `VideoUploadProperties.java` | `video.upload` |
| feed-service | `FeedServiceProperties.java` | `feed` |
| messaging-service | `MessagingServiceProperties.java` | `messaging` |
| social-graph-service | `SocialGraphProperties.java` | `social-graph` |
| comment-service | `CommentServiceProperties.java` | `comment` |

### 4. `@RestController`
Already properly used in all services - no changes needed.

### 5. `@Service`
Already properly used in all services - no changes needed.

### 6. `@HttpExchange`
**Created declarative HTTP client interfaces (modern replacement for RestTemplate/WebClient):**

| Service | Interface | Purpose |
|---------|-----------|---------|
| auth-service | `UserServiceHttpClient.java` | User sync operations |
| feed-service | `MediaServiceHttpClient.java` | Fetch reels from media-service |
| feed-service | `UserServiceHttpClient.java` | Fetch user category weights |
| feed-service | `MLModelHttpClient.java` | ML model ranking calls |

**Configuration class for proxy creation:**
- `feed-service/HttpClientConfig.java` - Creates proxy beans using `HttpServiceProxyFactory`

### 7. `@Observed`
**Added to service classes for Micrometer observability:**

| Service | Classes |
|---------|---------|
| auth-service | `AuthService`, `WebAuthnService`, `PasswordResetService`, `PasswordValidationService`, `SessionManagementService`, `EmailVerificationService`, `AccountSecurityService`, `AuthEventWebhookService`, `WebAuthnController` |
| user-service | `UserService`, `ProfileService`, `PreferencesService`, `WebhookService` |
| media-service | `ReelApplicationService`, `PostApplicationService` |
| feed-service | `FeedController` |
| messaging-service | `ConversationDomainService`, `UserSyncService` |
| social-graph-service | `FollowUserUseCase`, `UnfollowUserUseCase`, `GetUserConnectionsUseCase`, `GetMutualConnectionsUseCase`, `BlockUserUseCase` |
| comment-service | `CommentApplicationService` |

### 8. `@ServiceConnection`
**Created test configuration classes with Testcontainers support:**

| Service | Test Config | Container |
|---------|-------------|-----------|
| auth-service | `TestcontainersConfiguration.java` | PostgreSQL |
| user-service | `TestcontainersConfiguration.java` | PostgreSQL |
| media-service | `TestcontainersConfiguration.java` | PostgreSQL |
| messaging-service | `TestcontainersConfiguration.java` | MongoDB |

## Dependencies Added

### Micrometer Observation (all services)
```xml
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-observation</artifactId>
</dependency>
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-tracing</artifactId>
</dependency>
<!-- OTLP Tracing Bridge for OpenTelemetry Collector integration -->
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-tracing-bridge-otel</artifactId>
</dependency>
<dependency>
    <groupId>io.opentelemetry</groupId>
    <artifactId>opentelemetry-exporter-otlp</artifactId>
</dependency>
```

### ObservationConfiguration (Required for @Observed to work)

Each service must have an `ObservationConfiguration` class to enable `@Observed` annotation processing:

| Service | Configuration Class |
|---------|---------------------|
| auth-service | `com.pm.authservice.config.ObservationConfiguration` |
| user-service | `com.pm.userservice.config.ObservationConfiguration` |
| media-service | `com.pm.mediaservice.config.ObservationConfiguration` |
| feed-service | `com.pm.feedservice.config.ObservationConfiguration` |
| messaging-service | `com.pm.messagingservice.config.ObservationConfiguration` |
| social-graph-service | `com.pm.socialgraph.config.ObservationConfiguration` |
| comment-service | `com.pm.commentservice.config.ObservationConfiguration` |
| ml-model-v1 | `com.example.mlmodelv1.config.ObservationConfiguration` |

### Tracing Configuration (application.properties)

For distributed tracing integration with OpenTelemetry Collector:

```properties
# Distributed Tracing - OpenTelemetry Integration
management.tracing.sampling.probability=1.0
management.tracing.enabled=true
management.otlp.tracing.endpoint=http://otel-collector:4318/v1/traces
```

### Testcontainers (services with integration tests)
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-testcontainers</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>postgresql</artifactId> <!-- or mongodb -->
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>junit-jupiter</artifactId>
    <scope>test</scope>
</dependency>
```

### Dependency Management (BOM)
```xml
<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>testcontainers-bom</artifactId>
    <version>1.20.4</version>
    <type>pom</type>
    <scope>import</scope>
</dependency>
```

## Usage Examples

### Using @ConfigurationProperties
```java
@ConfigurationProperties(prefix = "feed")
public record FeedServiceProperties(
    MlConfig ml,
    UserConfig user,
    MediaConfig media
) {
    public record MlConfig(String baseUrl) {}
    // ...
}
```

### Using @HttpExchange
```java
@HttpExchange("/internal")
public interface MediaServiceHttpClient {
    @GetExchange("/reels/{id}")
    MediaReelDto fetchById(@PathVariable("id") String id);
}
```

### Using @Observed
```java
@Service
@Observed(name = "user.service")
public class UserService {
    // Methods will be automatically traced
}
```

### Using @ServiceConnection
```java
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {
    @Bean
    @ServiceConnection
    PostgreSQLContainer<?> postgresContainer() {
        return new PostgreSQLContainer<>("postgres:16-alpine");
    }
}
```

## Build Verification
All services compile successfully with:
```bash
mvn compile -DskipTests
```

## Modularized Auto-Configuration

Spring Boot 4.0 introduces **Modularized Auto-Configuration**, a major architectural change from previous versions. This affects how auto-configuration classes are discovered and loaded.

### Key Changes from Spring Boot 3.x

#### 1. Deprecation of `spring.factories` for Auto-Configuration

In Spring Boot 2.x and 3.x, auto-configuration classes were registered in:
```
META-INF/spring.factories
```

**Spring Boot 4.0 completely removes this mechanism for auto-configuration.** The `spring.factories` file is now only used for:
- `ApplicationContextInitializer`
- `ApplicationListener`
- `EnvironmentPostProcessor`
- Other non-auto-configuration SPI

#### 2. New `AutoConfiguration.imports` File

Auto-configuration classes must now be registered in:
```
META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
```

Each line in this file contains a fully qualified class name of an auto-configuration class:
```
com.example.mylib.MyAutoConfiguration
com.example.mylib.AnotherAutoConfiguration
```

#### 3. `@AutoConfiguration` Annotation

Spring Boot 4.0 introduces the `@AutoConfiguration` annotation (replaces `@Configuration` for auto-configuration classes):

```java
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;

@AutoConfiguration
@ConditionalOnClass(SomeClass.class)
public class MyAutoConfiguration {
    // Auto-configuration beans
}
```

Key attributes:
- `after`: Auto-configurations that should run before this one
- `before`: Auto-configurations that should run after this one
- `afterName`: Same as `after` but uses class names (for optional dependencies)
- `beforeName`: Same as `before` but uses class names (for optional dependencies)

```java
@AutoConfiguration(
    after = DataSourceAutoConfiguration.class,
    before = JpaRepositoriesAutoConfiguration.class
)
public class MyDatabaseAutoConfiguration {
    // ...
}
```

### Impact on This Project

Since this project uses Spring Boot 4.0 with standard services (not creating reusable auto-configuration libraries), the modularized auto-configuration primarily affects:

#### 1. Removed Auto-Configurations

Some auto-configurations that existed in Spring Boot 3.x have been moved or removed:

| Removed/Moved Class | Replacement |
|---------------------|-------------|
| `RestClientAutoConfiguration` | Manual `RestClient.Builder` bean required |
| Spring Cloud auto-configurations | Wait for compatible Spring Cloud version |

This is why services require explicit bean definitions:

```java
@Configuration
public class RestClientConfig {
    @Bean
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }
}
```

#### 2. Conditional Auto-Configuration Loading

Spring Boot 4.0 auto-configuration is now loaded in distinct phases:
1. **Infrastructure** - Core Spring infrastructure
2. **Data** - Data access (JPA, MongoDB, Redis, etc.)
3. **Web** - Web infrastructure (MVC, WebFlux)
4. **Integration** - External integrations

This improves startup time and reduces memory usage.

#### 3. AOT Compatibility

The modularized approach is designed for AOT (Ahead-of-Time) compilation:

```java
@Configuration
@ImportRuntimeHints(AotConfiguration.AuthServiceRuntimeHints.class)
public class AotConfiguration {
    static class AuthServiceRuntimeHints implements RuntimeHintsRegistrar {
        @Override
        public void registerHints(RuntimeHints hints, @Nullable ClassLoader classLoader) {
            // Register META-INF/spring/* for native image builds
            hints.resources()
                .registerPattern("META-INF/spring/*");
        }
    }
}
```

### Creating Custom Auto-Configuration (If Needed)

If you need to create a shared library with auto-configuration for this project:

#### Step 1: Create Auto-Configuration Class

```java
package com.pm.common.autoconfigure;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnClass(MyService.class)
public class MyServiceAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public MyService myService() {
        return new DefaultMyService();
    }
}
```

#### Step 2: Register in `AutoConfiguration.imports`

Create file `src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`:

```
com.pm.common.autoconfigure.MyServiceAutoConfiguration
```

#### Step 3: Add AOT Hints (for Native Images)

```java
@AutoConfiguration
@ImportRuntimeHints(MyServiceAutoConfiguration.RuntimeHints.class)
public class MyServiceAutoConfiguration {

    static class RuntimeHints implements RuntimeHintsRegistrar {
        @Override
        public void registerHints(org.springframework.aot.hint.RuntimeHints hints, 
                                  ClassLoader classLoader) {
            hints.resources()
                .registerPattern("META-INF/spring/*");
        }
    }
    
    // ... beans
}
```

### Excluding Auto-Configurations

Spring Boot 4.0 uses `excludeName` for excluding auto-configurations (useful when classes might not be on classpath):

```java
@SpringBootApplication(excludeName = {
    "org.springframework.cloud.autoconfigure.LifecycleMvcEndpointAutoConfiguration",
    "org.springframework.cloud.autoconfigure.RefreshAutoConfiguration"
})
public class MyApplication {
    public static void main(String[] args) {
        SpringApplication.run(MyApplication.class, args);
    }
}
```

Or in `application.properties`:

```properties
spring.autoconfigure.exclude=\
  org.springframework.cloud.autoconfigure.LifecycleMvcEndpointAutoConfiguration,\
  org.springframework.cloud.autoconfigure.RefreshAutoConfiguration
```

### Debugging Auto-Configuration

To see what auto-configurations are being applied:

```properties
# Log auto-configuration report
logging.level.org.springframework.boot.autoconfigure=DEBUG

# Or use the actuator endpoint
management.endpoints.web.exposure.include=conditions
```

Access the conditions report at: `GET /actuator/conditions`

### Services Updated for Modularized Auto-Configuration

| Service | Changes Applied |
|---------|-----------------|
| auth-service | Explicit `RestClient.Builder`, `ObjectMapper` beans |
| user-service | Explicit `RestClient.Builder`, `ObjectMapper` beans; Spring Cloud removed |
| media-service | Explicit bean configurations |
| feed-service | Spring Cloud auto-config exclusions |
| messaging-service | Explicit bean configurations |
| social-graph-service | Explicit bean configurations |
| comment-service | Explicit bean configurations |
| api-gateway | Reactive auto-configuration intact |

### Migration Checklist

When migrating custom auto-configuration from Spring Boot 3.x to 4.x:

- [ ] Replace `@Configuration` with `@AutoConfiguration` for auto-config classes
- [ ] Move entries from `META-INF/spring.factories` to `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`
- [ ] Update ordering using `@AutoConfiguration(after=..., before=...)`
- [ ] Add `@ImportRuntimeHints` for AOT/native image support
- [ ] Test with `mvn spring-boot:run` and check `/actuator/conditions`
- [ ] Verify native image build with `mvn -Pnative package`
