# DTO and JSON Handling Guide for Spring Boot 4 / Java 25

## Overview

This guide documents the production-grade patterns for DTOs and JSON handling in our Spring Boot 4.x application using Java 25 and Jackson 3, following strict requirements:

- **NO Jackson annotations** (`@JsonProperty`, `@JsonIgnore`, etc.)
- **NO Lombok**
- **NO reflection-heavy or implicit magic**
- **Immutable DTOs** using Java records
- **AOT- and native-image friendly** code
- **Explicit configuration** over auto-configuration

## Architecture Principles

```
HTTP Request (JSON) → DTO → Mapper → Domain Model
Domain Model → Mapper → DTO → HTTP Response (JSON)
```

### Layer Responsibilities

| Layer | Responsibility | Allowed Annotations |
|-------|----------------|---------------------|
| **DTO** | External API contract (HTTP boundary) | Jakarta Validation only |
| **Mapper** | Translation between DTO and Domain | Spring `@Component` only |
| **Domain** | Business logic and rules | None (framework-agnostic) |
| **Controller** | HTTP handling | Spring Web annotations |
| **Configuration** | Jackson/JsonMapper setup | Spring `@Configuration` |

---

## DTO Design Patterns

### 1. Basic Request/Response DTOs

Use Java records for immutable, concise DTOs:

```java
package com.example.service.application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;

/**
 * Request DTO for creating a user.
 * 
 * Design decisions:
 * - Record provides immutability, equals/hashCode, toString
 * - Jakarta Validation for input validation
 * - No Jackson annotations - field names match JSON keys
 */
public record CreateUserRequest(
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be 3-50 characters")
    String username,
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    String email,
    
    @NotBlank(message = "Display name is required")
    @Size(max = 100)
    String displayName
) {}

/**
 * Response DTO for user data.
 * 
 * Immutable record - safe to return from controllers.
 */
public record UserResponse(
    Long id,
    String username,
    String email,
    String displayName,
    Instant createdAt,
    Instant updatedAt
) {}
```

### 2. Nested DTOs for Complex Structures

```java
package com.example.service.application.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Request with nested objects - validation cascades with @Valid.
 */
public record CreatePostRequest(
    @NotBlank String title,
    @NotBlank @Size(max = 10000) String content,
    @Valid @NotNull AuthorInfo author,
    @Valid List<TagInfo> tags
) {
    /**
     * Nested record for author information.
     */
    public record AuthorInfo(
        @NotNull Long userId,
        String displayName
    ) {}
    
    /**
     * Nested record for tag information.
     */
    public record TagInfo(
        @NotBlank String name,
        String category
    ) {}
}
```

### 3. DTOs with Optional Fields

```java
package com.example.service.application.dto;

import jakarta.validation.constraints.Size;
import java.util.Optional;

/**
 * Update request with optional fields.
 * 
 * Pattern: Use nullable fields (not Optional) for JSON DTOs.
 * Jackson handles null values correctly with records.
 * The mapper layer interprets null as "do not update".
 */
public record UpdateUserRequest(
    @Size(max = 100) String displayName,   // null = don't update
    @Size(max = 500) String bio,           // null = don't update
    @Size(max = 200) String avatarUrl      // null = don't update
) {
    /**
     * Compact constructor for validation/normalization.
     */
    public UpdateUserRequest {
        // Normalize empty strings to null
        if (displayName != null && displayName.isBlank()) {
            displayName = null;
        }
        if (bio != null && bio.isBlank()) {
            bio = null;
        }
    }
}
```

### 4. Page/Collection Response Wrapper

```java
package com.example.service.application.dto;

import java.util.List;

/**
 * Generic page response wrapper.
 * 
 * Provides consistent pagination structure across all endpoints.
 */
public record PageResponse<T>(
    List<T> content,
    int page,
    int size,
    long totalElements,
    int totalPages,
    boolean first,
    boolean last
) {
    /**
     * Factory method to create from Spring Page.
     */
    public static <T> PageResponse<T> from(
            List<T> content, 
            int page, 
            int size, 
            long totalElements
    ) {
        int totalPages = (int) Math.ceil((double) totalElements / size);
        return new PageResponse<>(
            content,
            page,
            size,
            totalElements,
            totalPages,
            page == 0,
            page >= totalPages - 1
        );
    }
}
```

### 5. Error Response DTO

```java
package com.example.service.application.dto;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Standardized error response for all API errors.
 */
public record ErrorResponse(
    String errorCode,
    String message,
    Instant timestamp,
    String path,
    List<FieldError> fieldErrors
) {
    public record FieldError(
        String field,
        String message,
        Object rejectedValue
    ) {}
    
    /**
     * Factory for simple errors without field errors.
     */
    public static ErrorResponse of(String errorCode, String message, String path) {
        return new ErrorResponse(
            errorCode,
            message,
            Instant.now(),
            path,
            List.of()
        );
    }
    
    /**
     * Factory for validation errors.
     */
    public static ErrorResponse validation(String path, List<FieldError> fieldErrors) {
        return new ErrorResponse(
            "VALIDATION_ERROR",
            "Request validation failed",
            Instant.now(),
            path,
            fieldErrors
        );
    }
}
```

---

## Handling Field Name Differences

**Without annotations**, field name differences between JSON and domain must be handled in the mapper layer:

### Scenario: API uses snake_case, Domain uses camelCase

**Option 1: Configure JsonMapper for Property Naming**

```java
package com.example.service.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class JacksonConfig {

    @Bean
    public ObjectMapper objectMapper() {
        return JsonMapper.builder()
            // Use snake_case in JSON, camelCase in Java
            .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .build();
    }
}
```

**Option 2: Use Separate DTOs with Explicit Mapping**

When you need different naming only for specific fields:

```java
// API DTO - matches external JSON contract
public record ExternalUserResponse(
    Long userId,          // JSON: userId
    String userName,      // JSON: userName  
    String emailAddress   // JSON: emailAddress
) {}

// Internal DTO - matches internal naming
public record InternalUserResponse(
    Long id,
    String username,
    String email
) {}

// Mapper handles the translation
@Component
public class UserResponseMapper {
    
    public ExternalUserResponse toExternal(InternalUserResponse internal) {
        return new ExternalUserResponse(
            internal.id(),
            internal.username(),
            internal.email()
        );
    }
}
```

---

## Mapper Layer Patterns

### 1. Simple Domain-to-DTO Mapper

```java
package com.example.service.application.mapper;

import com.example.service.application.dto.UserResponse;
import com.example.service.domain.model.User;
import org.springframework.stereotype.Component;

/**
 * Maps between User domain model and UserResponse DTO.
 * 
 * Design decisions:
 * - Stateless, thread-safe component
 * - No framework dependencies in domain
 * - Explicit mapping - no reflection magic
 */
@Component
public final class UserMapper {

    /**
     * Maps domain User to UserResponse DTO.
     */
    public UserResponse toResponse(User user) {
        if (user == null) {
            return null;
        }
        
        return new UserResponse(
            user.id().value(),
            user.username().value(),
            user.email().value(),
            user.displayName(),
            user.createdAt(),
            user.updatedAt()
        );
    }
    
    /**
     * Maps a list of domain Users to UserResponse DTOs.
     */
    public List<UserResponse> toResponseList(List<User> users) {
        if (users == null) {
            return List.of();
        }
        return users.stream()
            .map(this::toResponse)
            .toList();
    }
}
```

### 2. DTO-to-Domain Command Mapper

```java
package com.example.service.application.mapper;

import com.example.service.application.dto.CreateUserRequest;
import com.example.service.domain.command.CreateUserCommand;
import com.example.service.domain.valueobject.Email;
import com.example.service.domain.valueobject.Username;
import org.springframework.stereotype.Component;

/**
 * Maps request DTOs to domain commands.
 * 
 * This layer translates API-level data into domain-level concepts.
 */
@Component
public final class UserCommandMapper {

    /**
     * Maps CreateUserRequest DTO to CreateUserCommand.
     * 
     * Converts primitive types to value objects here.
     */
    public CreateUserCommand toCommand(CreateUserRequest request) {
        return new CreateUserCommand(
            Username.of(request.username()),
            Email.of(request.email()),
            request.displayName()
        );
    }
}
```

### 3. Partial Update Mapper

```java
package com.example.service.application.mapper;

import com.example.service.application.dto.UpdateUserRequest;
import com.example.service.domain.model.User;
import org.springframework.stereotype.Component;

/**
 * Handles partial updates where null means "don't change".
 */
@Component
public final class UserUpdateMapper {

    /**
     * Applies partial update to existing user.
     * 
     * Only non-null fields from the request are applied.
     */
    public User applyUpdate(User existing, UpdateUserRequest request) {
        String newDisplayName = request.displayName() != null 
            ? request.displayName() 
            : existing.displayName();
            
        String newBio = request.bio() != null 
            ? request.bio() 
            : existing.bio();
            
        String newAvatarUrl = request.avatarUrl() != null 
            ? request.avatarUrl() 
            : existing.avatarUrl();
        
        return existing.withUpdates(newDisplayName, newBio, newAvatarUrl);
    }
}
```

---

## Controller Patterns

### 1. Standard CRUD Controller

```java
package com.example.service.presentation.controller;

import com.example.service.application.dto.*;
import com.example.service.application.mapper.UserCommandMapper;
import com.example.service.application.mapper.UserMapper;
import com.example.service.application.mapper.UserUpdateMapper;
import com.example.service.domain.model.User;
import com.example.service.domain.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;
    private final UserCommandMapper commandMapper;
    private final UserUpdateMapper updateMapper;

    // Constructor injection - explicit dependencies
    public UserController(
            UserService userService,
            UserMapper userMapper,
            UserCommandMapper commandMapper,
            UserUpdateMapper updateMapper
    ) {
        this.userService = userService;
        this.userMapper = userMapper;
        this.commandMapper = commandMapper;
        this.updateMapper = updateMapper;
    }

    @PostMapping
    public ResponseEntity<UserResponse> createUser(
            @RequestBody @Valid CreateUserRequest request
    ) {
        // DTO → Command → Domain → Response DTO
        var command = commandMapper.toCommand(request);
        User user = userService.createUser(command);
        UserResponse response = userMapper.toResponse(user);
        
        URI location = URI.create("/api/v1/users/" + user.id().value());
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(@PathVariable Long id) {
        return userService.findById(id)
            .map(userMapper::toResponse)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<PageResponse<UserResponse>> listUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        var pageResult = userService.findAll(page, size);
        var responses = userMapper.toResponseList(pageResult.content());
        
        return ResponseEntity.ok(PageResponse.from(
            responses,
            page,
            size,
            pageResult.totalElements()
        ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @RequestBody @Valid UpdateUserRequest request
    ) {
        return userService.findById(id)
            .map(existing -> updateMapper.applyUpdate(existing, request))
            .map(userService::save)
            .map(userMapper::toResponse)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long id) {
        userService.deleteById(id);
    }
}
```

### 2. Exception Handler with Error DTOs

```java
package com.example.service.presentation.exception;

import com.example.service.application.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        List<ErrorResponse.FieldError> fieldErrors = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(error -> new ErrorResponse.FieldError(
                error.getField(),
                error.getDefaultMessage(),
                error.getRejectedValue()
            ))
            .toList();

        return ResponseEntity
            .badRequest()
            .body(ErrorResponse.validation(request.getRequestURI(), fieldErrors));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
            ConstraintViolationException ex,
            HttpServletRequest request
    ) {
        List<ErrorResponse.FieldError> fieldErrors = ex.getConstraintViolations()
            .stream()
            .map(violation -> new ErrorResponse.FieldError(
                violation.getPropertyPath().toString(),
                violation.getMessage(),
                violation.getInvalidValue()
            ))
            .toList();

        return ResponseEntity
            .badRequest()
            .body(ErrorResponse.validation(request.getRequestURI(), fieldErrors));
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            EntityNotFoundException ex,
            HttpServletRequest request
    ) {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse.of("NOT_FOUND", ex.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericError(
            Exception ex,
            HttpServletRequest request
    ) {
        // Log the actual error, return generic message
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ErrorResponse.of(
                "INTERNAL_ERROR",
                "An unexpected error occurred",
                request.getRequestURI()
            ));
    }
}
```

---

## Jackson 3 Configuration

### Production-Grade JsonMapper Configuration

```java
package com.example.service.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Jackson 3 configuration for JSON serialization/deserialization.
 * 
 * Design decisions:
 * - Explicit configuration over auto-configuration
 * - AOT/native-image friendly (no annotation scanning)
 * - Production-safe defaults
 * - Java Time support is built into Jackson 3
 */
@Configuration
public class JacksonConfig {

    /**
     * Primary ObjectMapper bean for the application.
     * 
     * Configuration rationale:
     * - FAIL_ON_UNKNOWN_PROPERTIES disabled: Forward compatibility
     * - WRITE_DATES_AS_TIMESTAMPS disabled: ISO-8601 format
     * - WRITE_DURATIONS_AS_TIMESTAMPS disabled: Human-readable durations
     * - SORT_PROPERTIES_ALPHABETICALLY: Consistent output
     */
    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        return JsonMapper.builder()
            // Serialization settings
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(SerializationFeature.WRITE_DURATIONS_AS_TIMESTAMPS)
            .enable(SerializationFeature.INDENT_OUTPUT) // Remove in production for size
            
            // Deserialization settings
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
            .enable(DeserializationFeature.FAIL_ON_NUMBERS_FOR_ENUMS)
            
            // Mapper features
            .enable(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY)
            
            // Record handling - Jackson 3 has built-in record support
            // No additional configuration needed for records
            
            .build();
    }
    
    /**
     * Strict ObjectMapper for internal service-to-service communication.
     * 
     * Fails fast on any unexpected input.
     */
    @Bean("strictObjectMapper")
    public ObjectMapper strictObjectMapper() {
        return JsonMapper.builder()
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
            .build();
    }
}
```

### Custom Serializers Without Annotations

When you need custom serialization behavior without annotations:

```java
package com.example.service.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.core.JsonGenerator;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.SerializerProvider;
import tools.jackson.databind.deser.std.StdDeserializer;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;
import tools.jackson.databind.ser.std.StdSerializer;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Configuration
public class CustomSerializersConfig {

    /**
     * Example: Custom date format for a specific type.
     * 
     * Use modules to register custom serializers instead of annotations.
     */
    @Bean
    public ObjectMapper objectMapper() {
        SimpleModule customModule = new SimpleModule("CustomSerializers");
        
        // Register custom serializer
        customModule.addSerializer(
            CustomDate.class, 
            new CustomDateSerializer()
        );
        customModule.addDeserializer(
            CustomDate.class, 
            new CustomDateDeserializer()
        );
        
        return JsonMapper.builder()
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .addModule(customModule)
            .build();
    }
    
    /**
     * Custom serializer example.
     */
    static class CustomDateSerializer extends StdSerializer<CustomDate> {
        private static final DateTimeFormatter FORMATTER = 
            DateTimeFormatter.ofPattern("dd-MM-yyyy");
        
        public CustomDateSerializer() {
            super(CustomDate.class);
        }
        
        @Override
        public void serialize(
                CustomDate value, 
                JsonGenerator gen, 
                SerializerProvider provider
        ) throws IOException {
            gen.writeString(value.date().format(FORMATTER));
        }
    }
    
    /**
     * Custom deserializer example.
     */
    static class CustomDateDeserializer extends StdDeserializer<CustomDate> {
        private static final DateTimeFormatter FORMATTER = 
            DateTimeFormatter.ofPattern("dd-MM-yyyy");
        
        public CustomDateDeserializer() {
            super(CustomDate.class);
        }
        
        @Override
        public CustomDate deserialize(
                JsonParser p, 
                DeserializationContext ctxt
        ) throws IOException {
            String dateStr = p.getValueAsString();
            LocalDate date = LocalDate.parse(dateStr, FORMATTER);
            return new CustomDate(date);
        }
    }
}

// Value object that needs custom serialization
record CustomDate(LocalDate date) {}
```

---

## Domain Model Guidelines

### Keep Domain Models Clean

```java
package com.example.service.domain.model;

import java.time.Instant;
import java.util.Objects;

/**
 * User domain aggregate root.
 * 
 * IMPORTANT: No framework annotations!
 * - No Jackson annotations
 * - No JPA annotations
 * - No Spring annotations
 * - Only pure Java domain logic
 */
public final class User {
    
    private final UserId id;
    private final Username username;
    private final Email email;
    private String displayName;
    private String bio;
    private String avatarUrl;
    private final Instant createdAt;
    private Instant updatedAt;
    
    private User(
            UserId id,
            Username username,
            Email email,
            String displayName,
            Instant createdAt
    ) {
        this.id = Objects.requireNonNull(id);
        this.username = Objects.requireNonNull(username);
        this.email = Objects.requireNonNull(email);
        this.displayName = displayName;
        this.createdAt = createdAt;
        this.updatedAt = createdAt;
    }
    
    /**
     * Factory method for creating new users.
     */
    public static User create(Username username, Email email, String displayName) {
        return new User(
            UserId.generate(),
            username,
            email,
            displayName,
            Instant.now()
        );
    }
    
    /**
     * Factory for reconstituting from persistence.
     */
    public static User reconstitute(
            UserId id,
            Username username,
            Email email,
            String displayName,
            String bio,
            String avatarUrl,
            Instant createdAt,
            Instant updatedAt
    ) {
        User user = new User(id, username, email, displayName, createdAt);
        user.bio = bio;
        user.avatarUrl = avatarUrl;
        user.updatedAt = updatedAt;
        return user;
    }
    
    /**
     * Create a new user with updates applied.
     * Returns a new instance (immutability for aggregates).
     */
    public User withUpdates(String newDisplayName, String newBio, String newAvatarUrl) {
        User updated = new User(this.id, this.username, this.email, newDisplayName, this.createdAt);
        updated.bio = newBio;
        updated.avatarUrl = newAvatarUrl;
        updated.updatedAt = Instant.now();
        return updated;
    }
    
    // Getters - no setters for immutability
    public UserId id() { return id; }
    public Username username() { return username; }
    public Email email() { return email; }
    public String displayName() { return displayName; }
    public String bio() { return bio; }
    public String avatarUrl() { return avatarUrl; }
    public Instant createdAt() { return createdAt; }
    public Instant updatedAt() { return updatedAt; }
}
```

### Value Objects

```java
package com.example.service.domain.valueobject;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Email value object with domain validation.
 */
public record Email(String value) {
    
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    
    public Email {
        Objects.requireNonNull(value, "Email cannot be null");
        if (!EMAIL_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException("Invalid email format: " + value);
        }
    }
    
    public static Email of(String value) {
        return new Email(value.toLowerCase().trim());
    }
}

/**
 * Username value object with domain validation.
 */
public record Username(String value) {
    
    private static final Pattern USERNAME_PATTERN = 
        Pattern.compile("^[a-zA-Z0-9_]{3,50}$");
    
    public Username {
        Objects.requireNonNull(value, "Username cannot be null");
        if (!USERNAME_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException(
                "Username must be 3-50 alphanumeric characters or underscore"
            );
        }
    }
    
    public static Username of(String value) {
        return new Username(value.trim());
    }
}

/**
 * Strongly-typed user ID.
 */
public record UserId(Long value) {
    
    public UserId {
        Objects.requireNonNull(value, "UserId cannot be null");
        if (value <= 0) {
            throw new IllegalArgumentException("UserId must be positive");
        }
    }
    
    public static UserId of(Long value) {
        return new UserId(value);
    }
    
    public static UserId generate() {
        // In real app, use proper ID generation
        return new UserId(System.nanoTime());
    }
}
```

---

## Testing Patterns

### DTO Serialization Tests

```java
package com.example.service.application.dto;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class UserResponseSerializationTest {

    private final ObjectMapper objectMapper = JsonMapper.builder().build();

    @Test
    void shouldSerializeUserResponse() throws Exception {
        // Given
        var response = new UserResponse(
            1L,
            "johndoe",
            "john@example.com",
            "John Doe",
            Instant.parse("2025-01-01T00:00:00Z"),
            Instant.parse("2025-01-08T12:00:00Z")
        );
        
        // When
        String json = objectMapper.writeValueAsString(response);
        
        // Then
        assertThat(json)
            .contains("\"id\":1")
            .contains("\"username\":\"johndoe\"")
            .contains("\"email\":\"john@example.com\"");
    }

    @Test
    void shouldDeserializeCreateUserRequest() throws Exception {
        // Given
        String json = """
            {
                "username": "johndoe",
                "email": "john@example.com",
                "displayName": "John Doe"
            }
            """;
        
        // When
        var request = objectMapper.readValue(json, CreateUserRequest.class);
        
        // Then
        assertThat(request.username()).isEqualTo("johndoe");
        assertThat(request.email()).isEqualTo("john@example.com");
        assertThat(request.displayName()).isEqualTo("John Doe");
    }
}
```

---

## Migration Checklist

When migrating existing code:

- [ ] Replace all `@JsonProperty` with matching field names or mapper layer
- [ ] Replace all `@JsonIgnore` with separate DTOs or mapper filtering
- [ ] Replace all `@JsonFormat` with Jackson module configuration
- [ ] Replace all `@JsonAlias` with mapper layer handling
- [ ] Remove all Lombok annotations and use records
- [ ] Move validation to Jakarta Validation annotations only
- [ ] Create explicit mappers for DTO ↔ Domain translation
- [ ] Update Jackson configuration to use `JsonMapper.builder()`
- [ ] Verify all tests pass with new structure
- [ ] Verify native image compilation succeeds

---

## Summary

| Requirement | Solution |
|-------------|----------|
| No Jackson annotations | Field names match JSON; use mappers for translation |
| No Lombok | Use Java records |
| Immutable DTOs | Records are immutable by design |
| AOT-friendly | Explicit configuration, no reflection-based discovery |
| Validation | Jakarta Validation annotations only |
| Field naming differences | Mapper layer or PropertyNamingStrategy |
| Custom serialization | SimpleModule with explicit serializers |
| Domain isolation | Mappers translate between layers |

This guide ensures production-grade, maintainable, and AOT-compatible code.

