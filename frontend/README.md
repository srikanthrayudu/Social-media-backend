# Frontend Module - Vaadin Application

This is the frontend module for the Social Media Backend application, built with Vaadin Framework and Spring Boot.

## Technology Stack

- **Vaadin 24.5.4** - Java web framework
- **Spring Boot 3.5.7** - Application framework
- **Spring Security** - Authentication & Authorization
- **JWT** - Token-based authentication
- **Spring Cloud** - Service discovery with Eureka
- **WebFlux** - Reactive HTTP client for backend communication

## Features

- Modern web UI built with pure Java
- Secure authentication with JWT
- Service discovery integration
- Responsive design
- Real-time updates support

## Project Structure

```
frontend/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/pm/frontend/
│   │   │       ├── config/          # Configuration classes
│   │   │       ├── dto/             # Data Transfer Objects
│   │   │       ├── security/        # Security components
│   │   │       ├── service/         # Business logic services
│   │   │       ├── views/           # Vaadin UI views
│   │   │       └── FrontendApplication.java
│   │   └── resources/
│   │       ├── META-INF/
│   │       │   └── resources/
│   │       │       └── themes/
│   │       │           └── social-app/  # Custom theme
│   │       └── application.yml
│   └── test/
├── pom.xml
└── Dockerfile
```

## Running the Application

### Prerequisites

- Java 21 or higher
- Maven 3.9+
- Node.js (for Vaadin frontend build)

### Development Mode

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8090`

### Production Build

```bash
mvn clean package -Pproduction
java -jar target/frontend-0.0.1-SNAPSHOT.jar
```

### Docker Build

```bash
docker build -t frontend:latest .
docker run -p 8090:8090 frontend:latest
```

## Configuration

The application can be configured via `application.yml`:

```yaml
server:
  port: 8090

# Backend service URLs
backend:
  services:
    auth-service: http://auth-service
    user-service: http://user-service
    feed-service: http://feed-service
    media-service: http://media-service
    messaging-service: http://messaging-service

# JWT Configuration
jwt:
  secret: ${JWT_SECRET}
  expiration: 86400000

# Eureka
eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
```

## Available Views

- **Login** (`/login`) - User authentication
- **Register** (`/register`) - User registration
- **Home** (`/`) - Dashboard/home page
- **Feed** (`/feed`) - Social media feed
- **Profile** (`/profile`) - User profile
- **Messages** (`/messages`) - Messaging interface

## Security

The application uses JWT-based authentication:

1. Users log in via the Login view
2. JWT token is received from auth-service
3. Token is stored in HTTP-only cookie
4. Token is validated on each request
5. Token is sent to backend services for API calls

## Development

### Adding a New View

1. Create a new class in `com.pm.frontend.views` package
2. Extend `VerticalLayout` or another Vaadin layout
3. Add `@Route` annotation with path and layout
4. Add security annotation (`@PermitAll` or `@RolesAllowed`)

Example:

```java
@Route(value = "my-view", layout = MainLayout.class)
@PageTitle("My View | Social App")
@PermitAll
public class MyView extends VerticalLayout {
    public MyView() {
        add(new H1("My Custom View"));
    }
}
```

### Customizing Theme

Edit the theme files in `src/main/resources/META-INF/resources/themes/social-app/`:

- `theme.json` - Theme configuration
- `styles.css` - Custom CSS styles

## API Integration

The frontend communicates with backend services using `WebClient`:

```java
@Service
public class MyService {
    private final WebClient.Builder webClientBuilder;
    
    @Value("${backend.services.my-service}")
    private String serviceUrl;
    
    public MyData fetchData() {
        return webClientBuilder.build()
            .get()
            .uri(serviceUrl + "/api/endpoint")
            .retrieve()
            .bodyToMono(MyData.class)
            .block();
    }
}
```

## Troubleshooting

### Port Already in Use

Change the port in `application.yml`:

```yaml
server:
  port: 8091
```

### Frontend Build Issues

Clear Vaadin frontend cache:

```bash
rm -rf node_modules
rm -rf frontend/generated
mvn clean
```

### Connection to Backend Services

Ensure Eureka server is running and backend services are registered:

```bash
# Check Eureka dashboard
http://localhost:8761
```

## Additional Resources

- [Vaadin Documentation](https://vaadin.com/docs)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Security Documentation](https://spring.io/projects/spring-security)

