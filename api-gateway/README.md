# API Gateway

Spring Cloud API Gateway module (with Eureka Server dependency present).

Current repo state:
- Spring Boot app exists, but no Gateway route configuration files are provided in `src/main/resources`.
- Eureka Server dependency is present; enabling it typically requires `@EnableEurekaServer` and appropriate properties.

This README provides guidance/examples to wire it up when you are ready.

## Tech stack
- Java 25
- Spring Boot 3.5
- Spring Cloud 2025.0 (Gateway MVC, Eureka Server)
- Spring Security (dependency is present; no explicit config yet)

## Getting started
Prerequisites:
- JDK 25

Run from Windows cmd.exe:

```
cd api-gateway
mvnw.cmd spring-boot:run
```

By default, no routes are configured. Add configuration before using it as a gateway.

## Configure as a Gateway
Create `src/main/resources/application.yml` and define routes, for example:

```
spring:
  application:
    name: api-gateway
  cloud:
    gateway:
      routes:
        - id: feed
          uri: http://localhost:8081
          predicates:
            - Path=/feed/**
        - id: media
          uri: http://localhost:8082
          predicates:
            - Path=/media/**
        - id: auth
          uri: http://localhost:8083
          predicates:
            - Path=/api/auth/**
        - id: webauthn
          uri: http://localhost:8083
          predicates:
            - Path=/api/webauthn/**
server:
  port: 8080
```

Adjust ports to match your services. In this repo:
- feed-service defaults to 8081
- media-service defaults to 8082
- auth-service defaults to 8083
- gateway runs on 8080

## Configure as a Eureka Server (optional)
1) Add annotation to your main class:

```java
// import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;
//@EnableEurekaServer
@SpringBootApplication
public class ApiGatewayApplication { ... }
```

2) Add properties (either properties or YAML):

```
server.port=8761
spring.application.name=eureka-server

# Eureka server settings
eureka.client.register-with-eureka=false
eureka.client.fetch-registry=false
```

3) Visit http://localhost:8761 after starting.

## Security (placeholder)
`spring-boot-starter-security` is present, but no security configuration is currently provided. Define a SecurityFilterChain as needed for your routes.

## API Docs
- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

Docs include:
- Global Bearer JWT security scheme (Authorize button -> paste `Bearer <token>`)
- Reusable error responses: 401 (Unauthorized), 403 (Forbidden), 429 (Too Many Requests)

## Flow diagram
`flow.mmd` contains a simple conceptual diagram showing the Gateway routing to services.
