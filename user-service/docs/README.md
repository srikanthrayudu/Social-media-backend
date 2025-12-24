# User Service

Spring Boot microservice for user profiles, preferences, and personalized category weights.

- User profiles are stored via JPA (users table)
- Category weights are stored as a JSON/JSONB column on the `users` table:
  - In PostgreSQL, it maps to JSONB (via Hibernate SqlTypes.JSON)
  - In local dev/tests (H2), it is stored as a CLOB but behaves as JSON logically

## Flow Diagram

See the Mermaid flowchart describing endpoints, services, repositories, caches, and events:
- `./flow.mmd`

Tips to view:
- Many IDEs/renderers preview Mermaid directly.
- Or paste the file contents into https://mermaid.live to render.

## Run (Dev)

Uses H2 in-memory DB and security disabled by default.

**Windows:**
```cmd
cd C:\Users\srika\Desktop\sp\social-full\social-backend\user-service
mvnw.cmd clean package
mvnw.cmd spring-boot:run
```

**Linux/macOS:**
```bash
cd ~/startup/social-backend/user-service
./mvnw clean package
./mvnw spring-boot:run
```

Service: http://localhost:8080

## Swagger / OpenAPI

- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

JWT mode (resource server) can be enabled; Swagger endpoints are whitelisted, and a Bearer JWT security scheme is declared. Click "Authorize" in Swagger UI and paste your `Bearer <token>`.

Enable JWT mode via environment variables (example):

**Windows:**
```cmd
set APP_SECURITY_ENABLED=true
set SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI=http://auth-service/.well-known/openid-configuration
mvnw.cmd spring-boot:run
```

**Linux/macOS (bash):**
```bash
export APP_SECURITY_ENABLED=true
export SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI=http://auth-service/.well-known/openid-configuration
./mvnw spring-boot:run
```

## PostgreSQL (Recommended for JSONB)

To use PostgreSQL JSONB in dev/prod, set datasource env vars. Hibernate maps `@JdbcTypeCode(SqlTypes.JSON)` to JSONB automatically when using the PostgreSQL dialect.

```cmd
set SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/userdb
set SPRING_DATASOURCE_USERNAME=postgres
set SPRING_DATASOURCE_PASSWORD=postgres
set SPRING_JPA_HIBERNATE_DDL_AUTO=update
mvnw.cmd spring-boot:run
```

## Redis Caching (Optional)

```cmd
set SPRING_CACHE_TYPE=redis
set SPRING_DATA_REDIS_HOST=localhost
set SPRING_DATA_REDIS_PORT=6379
mvnw.cmd spring-boot:run
```

## Run Tests

**Windows:**
```cmd
cd C:\Users\srika\Desktop\sp\social-full\social-backend\user-service
mvnw.cmd -DskipTests=false clean test
```

**Linux/macOS:**
```bash
cd ~/startup/social-backend/user-service
./mvnw -DskipTests=false clean test
```

- Integration tests use H2 and MockMvc.
- Categories tests validate JSONB-backed map merge/replace semantics.

Reports: `target/surefire-reports/`.

## Endpoints

Users:
- `POST /users` → create user
- `GET /users/{id}` → get user by id

Category Weights (JSONB-backed on users table):
- `GET /users/{id}/categories` → returns `{ userId, categoryWeights: { "category": number, ... } }`
- `POST /users/{id}/categories` → upsert/replace category weights
  - Request body:
    ```json
    {
      "categoryWeights": { "tech": 0.7, "sports": 0.2 },
      "replace": false
    }
    ```
  - When `replace` is true, the entire map is replaced. When false or omitted, provided entries are merged/upserted.

Preferences (optional sample):
- `GET /users/{id}/preferences`
- `PUT /users/{id}/preferences`

**Note:** Legacy priority endpoints (`GET/PUT /users/{id}/priority`) have been removed.
All category weight functionality is now available through the `/preferences/categories` endpoints.

## Quick Try (Dev)

**Windows (cmd):**
```cmd
curl -s -X POST http://localhost:8080/users -H "Content-Type: application/json" ^
  -d "{\"name\":\"Alice\",\"email\":\"alice@example.com\",\"username\":\"alice\"}"

curl -s http://localhost:8080/users/1/categories

curl -s -X POST http://localhost:8080/users/1/categories -H "Content-Type: application/json" ^
  -d "{\"categoryWeights\":{\"tech\":0.8,\"sports\":0.1},\"replace\":false}"
```

**Linux/macOS (bash):**
```bash
curl -s -X POST http://localhost:8080/users -H "Content-Type: application/json" \
  -d '{"name":"Alice","email":"alice@example.com","username":"alice"}'

curl -s http://localhost:8080/users/1/categories

curl -s -X POST http://localhost:8080/users/1/categories -H "Content-Type: application/json" \
  -d '{"categoryWeights":{"tech":0.8,"sports":0.1},"replace":false}'
```
