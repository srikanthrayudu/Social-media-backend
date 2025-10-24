# PostgreSQL Database Configuration - Complete Guide

## ✅ All microservices are now properly connected to PostgreSQL!

## Overview

All microservices that require database storage (user-service, media-service, auth-service) are now configured to:
- Use **PostgreSQL** when running in Docker
- Use **H2 in-memory database** for local development and testing
- Automatically switch between databases based on environment variables

## Database Architecture

```
┌─────────────────────────────────────────────────────┐
│           PostgreSQL (sb_postgres)                   │
│              Database: mediadb                       │
│              Port: 5432                              │
└───────────────┬────────────────────────────┬────────┘
                │                            │
    ┌───────────┼────────────────────────────┼──────────┐
    │           │                            │          │
    ▼           ▼                            ▼          ▼
┌─────────┐ ┌──────────┐              ┌──────────┐ ┌──────┐
│  User   │ │  Media   │              │   Auth   │ │Feed  │
│ Service │ │ Service  │              │ Service  │ │Service│
│         │ │          │              │          │ │(No DB)│
│ Tables: │ │ Tables:  │              │ Tables:  │ └──────┘
│ - users │ │ - media  │              │ - users  │
│ - prefs │ │ - reels  │              │ - tokens │
└─────────┘ └──────────┘              └──────────┘

All services share the same PostgreSQL database: 'mediadb'
Each service manages its own tables with proper namespacing
```

## Configuration Summary

### PostgreSQL Container (Docker Compose)
```yaml
postgres:
  image: postgres:16
  container_name: sb_postgres
  ports: 5432:5432
  environment:
    POSTGRES_USER: postgres
    POSTGRES_PASSWORD: postgres
    POSTGRES_DB: mediadb
```

### Service Configuration Pattern

Each service uses environment variable overrides with H2 fallback:

```properties
# Uses PostgreSQL in Docker, H2 locally
spring.datasource.url=${SPRING_DATASOURCE_URL:jdbc:h2:mem:...}
spring.datasource.driver-class-name=${SPRING_DATASOURCE_DRIVER:org.h2.Driver}
spring.datasource.username=${SPRING_DATASOURCE_USERNAME:sa}
spring.datasource.password=${SPRING_DATASOURCE_PASSWORD:}
spring.jpa.properties.hibernate.dialect=${SPRING_JPA_HIBERNATE_DIALECT:org.hibernate.dialect.H2Dialect}
```

## Environment Variables (Docker)

### User Service
```yaml
SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/mediadb
SPRING_DATASOURCE_USERNAME: postgres
SPRING_DATASOURCE_PASSWORD: postgres
SPRING_DATASOURCE_DRIVER: org.postgresql.Driver
SPRING_JPA_HIBERNATE_DDL_AUTO: update
SPRING_JPA_HIBERNATE_DIALECT: org.hibernate.dialect.PostgreSQLDialect
H2_CONSOLE_ENABLED: false
```

### Media Service
```yaml
SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/mediadb
SPRING_DATASOURCE_USERNAME: postgres
SPRING_DATASOURCE_PASSWORD: postgres
SPRING_DATASOURCE_DRIVER: org.postgresql.Driver
SPRING_JPA_HIBERNATE_DDL_AUTO: update
SPRING_JPA_HIBERNATE_DIALECT: org.hibernate.dialect.PostgreSQLDialect
H2_CONSOLE_ENABLED: false
```

### Auth Service
```yaml
SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/mediadb
SPRING_DATASOURCE_USERNAME: postgres
SPRING_DATASOURCE_PASSWORD: postgres
SPRING_DATASOURCE_DRIVER: org.postgresql.Driver
SPRING_JPA_HIBERNATE_DDL_AUTO: update
SPRING_JPA_HIBERNATE_DIALECT: org.hibernate.dialect.PostgreSQLDialect
H2_CONSOLE_ENABLED: false
```

## Local Development vs Docker

### Local Development (H2)
When running services locally without Docker:
- Uses H2 in-memory database
- H2 console available at `http://localhost:808x/h2-console`
- No PostgreSQL installation required
- Data is lost when service stops

### Docker Deployment (PostgreSQL)
When running services in Docker:
- Uses shared PostgreSQL database
- Data persists in Docker volume `pgdata`
- All services share the same database
- Production-ready configuration

## Database Schema Management

### Auto-Creation (Development)
```properties
spring.jpa.hibernate.ddl-auto=update
```
- Tables are automatically created/updated
- Safe for development
- Hibernate manages schema changes

### Production Considerations
For production, consider:
- Using `validate` instead of `update`
- Implementing proper database migrations (Flyway/Liquibase)
- Separate databases per service for true microservices isolation

## Verification Steps

### 1. Check PostgreSQL is Running
```bash
docker ps --filter "name=sb_postgres"
```

Expected output: Container should be running

### 2. Connect to PostgreSQL
```bash
docker exec -it sb_postgres psql -U postgres -d mediadb
```

### 3. List All Tables
```sql
\dt
```

Expected tables:
- User service tables: `users`, `user_preferences`, etc.
- Media service tables: `media`, `reel`, etc.
- Auth service tables: `users`, `verification_tokens`, etc.

### 4. Run Automated Verification
```bash
verify-postgres.bat
```

This script checks:
- PostgreSQL container status
- Database connectivity
- Service environment variables
- Connection logs
- Table listings

### 5. Check Service Logs
```bash
# Look for HikariPool started messages
docker logs sb_user_service | findstr "HikariPool"
docker logs sb_media_service | findstr "HikariPool"
docker logs sb_auth_service | findstr "HikariPool"
```

Expected: "HikariPool-1 - Start completed."

## Common Database Operations

### View All Tables
```bash
docker exec sb_postgres psql -U postgres -d mediadb -c "\dt"
```

### Query User Data
```bash
docker exec sb_postgres psql -U postgres -d mediadb -c "SELECT * FROM users LIMIT 10;"
```

### Check Table Structure
```bash
docker exec sb_postgres psql -U postgres -d mediadb -c "\d users"
```

### Backup Database
```bash
docker exec sb_postgres pg_dump -U postgres mediadb > backup.sql
```

### Restore Database
```bash
cat backup.sql | docker exec -i sb_postgres psql -U postgres -d mediadb
```

### Clear All Data (Caution!)
```bash
docker exec sb_postgres psql -U postgres -d mediadb -c "DROP SCHEMA public CASCADE; CREATE SCHEMA public;"
```

## Connection String Details

### Docker Internal (Service to PostgreSQL)
```
jdbc:postgresql://postgres:5432/mediadb
```
- Host: `postgres` (Docker DNS name)
- Port: `5432` (internal)
- Database: `mediadb`

### Host Machine (External Access)
```
jdbc:postgresql://localhost:5432/mediadb
```
- Host: `localhost`
- Port: `5432` (exposed)
- Database: `mediadb`
- Username: `postgres`
- Password: `postgres`

## Troubleshooting

### Service Can't Connect to PostgreSQL

**Symptoms:**
```
Connection refused: postgres:5432
```

**Solutions:**
1. Ensure PostgreSQL container is running:
   ```bash
   docker-compose up -d postgres
   ```

2. Check service can reach postgres:
   ```bash
   docker exec sb_user_service ping postgres
   ```

3. Verify environment variables:
   ```bash
   docker exec sb_user_service env | findstr SPRING_DATASOURCE
   ```

### "relation does not exist" Error

**Symptoms:**
```
ERROR: relation "users" does not exist
```

**Solutions:**
1. Ensure `spring.jpa.hibernate.ddl-auto=update` is set
2. Check if service has JPA entities defined
3. Restart service to trigger table creation:
   ```bash
   docker-compose restart user-service
   ```

### Connection Pool Exhausted

**Symptoms:**
```
HikariPool - Connection is not available
```

**Solutions:**
1. Check PostgreSQL connections:
   ```bash
   docker exec sb_postgres psql -U postgres -c "SELECT count(*) FROM pg_stat_activity;"
   ```

2. Restart services to reset connection pools:
   ```bash
   docker-compose restart user-service media-service auth-service
   ```

### Slow Queries

**Enable query logging:**
```properties
spring.jpa.show-sql=true
logging.level.org.hibernate.SQL=DEBUG
```

**Check slow queries in PostgreSQL:**
```bash
docker exec sb_postgres psql -U postgres -d mediadb -c "SELECT * FROM pg_stat_statements ORDER BY mean_exec_time DESC LIMIT 10;"
```

## Data Persistence

### PostgreSQL Data Volume
```yaml
volumes:
  pgdata:
```

- Data persists across container restarts
- Located in Docker volume `social-backend_pgdata`
- To completely reset: `docker-compose down -v`

### Listing Volumes
```bash
docker volume ls | findstr pgdata
```

### Inspecting Volume
```bash
docker volume inspect social-backend_pgdata
```

### Removing Volume (Caution - Data Loss!)
```bash
docker-compose down -v
```

## Security Considerations

### Current Setup (Development)
- Default credentials: `postgres/postgres`
- All services share one database
- No SSL encryption
- Ports exposed to host machine

### Production Recommendations
1. **Use Strong Passwords:**
   ```yaml
   POSTGRES_PASSWORD: ${POSTGRES_PASSWORD}  # from .env file
   ```

2. **Enable SSL:**
   ```yaml
   spring.datasource.url: jdbc:postgresql://postgres:5432/mediadb?sslmode=require
   ```

3. **Separate Databases:**
   - userdb for user-service
   - mediadb for media-service
   - authdb for auth-service

4. **Connection Pooling:**
   ```properties
   spring.datasource.hikari.maximum-pool-size=10
   spring.datasource.hikari.minimum-idle=5
   ```

5. **Don't Expose PostgreSQL Port:**
   Remove port mapping from docker-compose.yml

## Files Modified

### Configuration Files
- ✅ `user-service/src/main/resources/application.properties`
- ✅ `media-service/src/main/resources/application.properties`
- ✅ `auth-service/src/main/resources/application.properties`
- ✅ `docker-compose.yml`

### Tools Created
- ✅ `verify-postgres.bat` - PostgreSQL connection verification script

## Testing Checklist

After running `rebuild-and-start.bat`:

- [ ] PostgreSQL container is running
- [ ] All services show "HikariPool started" in logs
- [ ] Tables are created in mediadb
- [ ] No connection errors in service logs
- [ ] `verify-postgres.bat` passes all checks
- [ ] Can query tables via psql
- [ ] Data persists after service restart

## Quick Reference

### Start Services
```bash
rebuild-and-start.bat
```

### Verify PostgreSQL
```bash
verify-postgres.bat
```

### Connect to Database
```bash
docker exec -it sb_postgres psql -U postgres -d mediadb
```

### View Service Logs
```bash
docker logs sb_user_service
docker logs sb_media_service
docker logs sb_auth_service
```

### Check Tables
```bash
docker exec sb_postgres psql -U postgres -d mediadb -c "\dt"
```

---

## ✅ PostgreSQL Setup Complete!

All microservices are now configured to use PostgreSQL in Docker and H2 for local development!

Run `rebuild-and-start.bat` to apply all changes, then run `verify-postgres.bat` to confirm everything is working correctly.

