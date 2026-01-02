# Spring Boot 4.x Migration Plan - Social Media Backend

## Overview

This plan documents the fixes required to migrate the Social Media Backend microservices from Spring Boot 3.x to Spring Boot 4.x with Java 25. The primary issues encountered are:

1. **Spring Cloud Incompatibility** - Spring Cloud 2025.0.0 references classes that have been moved/removed in Spring Boot 4.x
2. **Missing Bean Definitions** - `RestClient.Builder` and `ObjectMapper` beans are no longer auto-configured
3. **Preview Features** - Java 25 preview features require `--enable-preview` flag at runtime
4. **Health Endpoint Validation** - Stricter validation of health contributor group membership
5. **Test Annotations** - `@AutoConfigureMockMvc` and `@DataJpaTest` patterns have changed

---

## Service-by-Service Fixes

### 1. auth-service ✅

#### pom.xml
- Add `jackson-datatype-jsr310` dependency
- Configure Spring Boot Maven plugin with `<mainClass>`

#### RestClientConfig.java
Add explicit `RestClient.Builder` bean:
```java
@Bean
public RestClient.Builder restClientBuilder() {
    return RestClient.builder();
}
```

#### JacksonConfig.java (NEW)
Create new configuration class:
```java
@Configuration
public class JacksonConfig {
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }
}
```

---

### 2. user-service ✅

#### pom.xml
- **Remove** `spring-cloud-starter-circuitbreaker-resilience4j` dependency
- **Remove** `spring-cloud.version` property
- **Remove** Spring Cloud from `dependencyManagement`
- Add `jackson-databind` and `jackson-datatype-jsr310` dependencies

#### RestClientConfig.java
Add explicit `RestClient.Builder` bean (same as auth-service)

#### JacksonConfig.java (NEW)
Create new configuration class (same as auth-service)

#### application.yml
```yaml
management:
  endpoint:
    health:
      validate-group-membership: false
      group:
        readiness:
          include: readinessState,db  # Remove redis
```

---

### 3. media-service

#### pom.xml
- Configure Spring Boot Maven plugin with `--enable-preview`:
```xml
<plugin>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-maven-plugin</artifactId>
    <configuration>
        <jvmArguments>--enable-preview</jvmArguments>
    </configuration>
</plugin>
```

#### MediaServiceProperties.java
Add null-safe defaults in the compact constructor:
```java
public MediaServiceProperties {
    if (s3 == null) {
        s3 = new S3Config(null, null, null, null, null, null, true);
    }
    if (ffmpeg == null) {
        ffmpeg = new FfmpegConfig(null, null);
    }
    if (userSync == null) {
        userSync = new UserSyncConfig(null);
    }
    if (services == null) {
        services = new ServicesConfig(new ServicesConfig.UserServiceConfig(null));
    }
    // ...existing cache and scheduling defaults...
}
```

#### application.properties
Add FFmpeg configuration:
```properties
media.ffmpeg.ffmpeg-path=ffmpeg
media.ffmpeg.ffprobe-path=ffprobe
```

#### application.yml
```yaml
management:
  endpoint:
    health:
      validate-group-membership: false
      group:
        readiness:
          include: readinessState,db  # Remove redis,rabbit
```

---

### 4. feed-service

#### pom.xml
- **Remove** `spring-cloud-starter-circuitbreaker-resilience4j` dependency
- **Remove** `spring-cloud.version` property
- **Remove** Spring Cloud from `dependencyManagement`

#### FeedServiceApplication.java
Exclude Spring Cloud auto-configurations (may come from spring-grpc transitive deps):
```java
@SpringBootApplication(excludeName = {
        "org.springframework.cloud.autoconfigure.LifecycleMvcEndpointAutoConfiguration",
        "org.springframework.cloud.autoconfigure.RefreshAutoConfiguration",
        "org.springframework.cloud.client.discovery.simple.SimpleDiscoveryClientAutoConfiguration",
        "org.springframework.cloud.client.discovery.composite.CompositeDiscoveryClientAutoConfiguration",
        "org.springframework.cloud.client.serviceregistry.ServiceRegistryAutoConfiguration",
        "org.springframework.cloud.client.CommonsClientAutoConfiguration",
        "org.springframework.cloud.commons.config.CommonsConfigAutoConfiguration"
})
@EnableScheduling
// ...rest of annotations...
```

#### application.yml
Fix health contributor validation (same pattern as other services)

---

### 5. social-graph-service ✅

#### pom.xml
- **Remove** `spring-boot-autoconfigure-webmvc` dependency (doesn't exist)
- **Remove** `spring-webmvc` test dependency

#### Test Files
Update tests to use manual MockMvc setup:
```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@ActiveProfiles("test")
class SocialGraphContractTest {
    private MockMvc mockMvc;
    private final WebApplicationContext webApplicationContext;

    SocialGraphContractTest(WebApplicationContext webApplicationContext) {
        this.webApplicationContext = webApplicationContext;
    }

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
            .webAppContextSetup(webApplicationContext)
            .apply(springSecurity())
            .build();
    }
}
```

---

### 6. ml-model-v1 ✅

#### pom.xml
- **Replace** `spring-boot-starter-aop` with `spring-aspects`:
```xml
<dependency>
    <groupId>org.springframework</groupId>
    <artifactId>spring-aspects</artifactId>
</dependency>
```

#### Parent pom.xml
Add `ml-model-v1` to modules list:
```xml
<modules>
    <!-- ...existing modules... -->
    <module>ml-model-v1</module>
    <!-- ...remaining modules... -->
</modules>
```

---

## Common Patterns for All Services

### 1. RestClient.Builder Bean
Spring Boot 4.x no longer auto-configures `RestClient.Builder`. Add to any service that uses `RestClient`:
```java
@Bean
public RestClient.Builder restClientBuilder() {
    return RestClient.builder();
}
```

### 2. ObjectMapper Bean
Add explicit Jackson configuration if service uses `ObjectMapper`:
```java
@Configuration
public class JacksonConfig {
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }
}
```

### 3. Health Endpoint Validation
Disable strict validation or remove unavailable health contributors:
```yaml
management:
  endpoint:
    health:
      validate-group-membership: false
```

### 4. Test Configuration
Replace `@AutoConfigureMockMvc` with manual MockMvc setup:
```java
@BeforeEach
void setUp() {
    mockMvc = MockMvcBuilders
        .webAppContextSetup(webApplicationContext)
        .apply(springSecurity())
        .build();
}
```

### 5. Preview Features
For services using Java 25 preview features, configure Maven plugins:
```xml
<plugin>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-maven-plugin</artifactId>
    <configuration>
        <jvmArguments>--enable-preview</jvmArguments>
    </configuration>
</plugin>
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-compiler-plugin</artifactId>
    <configuration>
        <compilerArgs>
            <arg>--enable-preview</arg>
        </compilerArgs>
    </configuration>
</plugin>
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-surefire-plugin</artifactId>
    <configuration>
        <argLine>--enable-preview</argLine>
    </configuration>
</plugin>
```

---

## Spring Cloud Compatibility

**Important:** Spring Cloud 2025.0.0 is NOT fully compatible with Spring Boot 4.x. The following auto-configuration classes reference removed/moved Spring Boot classes:

- `LifecycleMvcEndpointAutoConfiguration` → references `WebMvcAutoConfiguration`
- `RefreshAutoConfiguration` → references `HibernateJpaAutoConfiguration`
- `SimpleDiscoveryClientAutoConfiguration` → references `WebServerInitializedEvent`

### Solutions:
1. **Remove Spring Cloud dependencies** if not actively used
2. **Exclude auto-configurations** using `@SpringBootApplication(excludeName = {...})`
3. **Wait for Spring Cloud** to release a Spring Boot 4.x compatible version

---

## Testing Checklist

After applying fixes, verify each service:

1. [ ] `mvn clean compile` - Compilation succeeds
2. [ ] `mvn test` - Tests pass
3. [ ] `mvn spring-boot:run` - Service starts successfully
4. [ ] `curl http://localhost:PORT/actuator/health` - Health endpoint returns UP

---

## Files Modified Summary

| Service | Files Modified |
|---------|----------------|
| auth-service | `pom.xml`, `RestClientConfig.java`, `JacksonConfig.java` (new), `application-test.properties` |
| user-service | `pom.xml`, `RestClientConfig.java`, `JacksonConfig.java` (new), `UserServiceApplication.java`, `application.yml` |
| media-service | `pom.xml`, `MediaServiceProperties.java`, `application.properties`, `application.yml` |
| feed-service | `pom.xml`, `FeedServiceApplication.java`, `application.yml` |
| social-graph-service | `pom.xml`, `SocialGraphContractTest.java`, `SocialGraphIntegrationTest.java` |
| ml-model-v1 | `pom.xml` |
| Parent | `pom.xml` (add ml-model-v1 module) |

---

## Next Steps

1. Apply remaining fixes to `feed-service` and verify startup
2. Check `comment-service`, `messaging-service`, and `api-gateway` for similar issues
3. Run full integration test suite
4. Update CI/CD pipelines to use Java 25 with `--enable-preview`
5. Document any breaking changes for API consumers

