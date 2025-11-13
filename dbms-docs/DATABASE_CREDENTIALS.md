# Database & Storage Credentials Reference

This file lists the current (development) usernames and passwords used across all databases / storage services in the project and provides recommended, more secure service-specific credentials. Replace defaults before any staging or production deployment.

> IMPORTANT: Do NOT keep real production secrets in source control. Use environment variables (.env), Docker secrets, Vault, AWS/GCP/GitHub Actions secrets, or Kubernetes Secrets.

## Overview
| Component              | Type        | Database / Bucket | Dev Host / Port                | Current Dev User | Current Dev Password | In Use Via |
|------------------------|------------|-------------------|--------------------------------|------------------|----------------------|------------|
| postgres-auth          | PostgreSQL | authdb            | localhost:5432 (container 5432)| postgres          | postgres              | `docker-compose.yml`, `auth-service` env |
| postgres-media         | PostgreSQL | mediadb           | localhost:5433 (container 5432)| postgres          | postgres              | `docker-compose.yml`, `media-service` env |
| postgres-user          | PostgreSQL | userdb            | localhost:5434 (container 5432)| postgres          | postgres              | `docker-compose.yml`, `user-service` env |
| messaging-service DB   | MongoDB    | messaging         | localhost:27017                | (none)           | (none)                | `SPRING_DATA_MONGODB_URI` default |
| Redis                  | Redis      | (n/a)             | localhost:6379                 | (none)           | (none)                | Cache / Sessions |
| MinIO                  | Object Store (S3) | (data)      | localhost:9000 / 9001          | minioadmin       | minioadmin            | Media storage |
| H2 (in-memory dev)     | H2         | authdb / mediadb (mem) | in-process                 | sa               | (empty)               | Local dev fallback |

## Recommended Credential Strategy
Use a distinct database user per service with only the required privileges for its schema. Example naming pattern:
- auth-service: `auth_app`
- media-service: `media_app`
- user-service: `user_app`
- messaging-service (MongoDB): `messaging_app`
- MinIO: change root user & create per-service buckets / policies
- Redis: enable a password or ACL users if exposed beyond local dev

Generate strong passwords (length ≥ 32, include upper/lower/digits/symbols). Example generation commands:
```bash
# 32-char random (alnum + symbols, safe quoting)
openssl rand -base64 48 | tr -d '\n' | cut -c1-32

# Using pwgen (if installed)
pwgen -s 32 1
```

## Proposed Secure Credentials (PLACEHOLDERS)
Replace the placeholders below in your secret management layer; do not commit real values.

| Component        | Suggested User | Suggested Password Placeholder | Notes |
|------------------|----------------|--------------------------------|-------|
| postgres-auth    | auth_app       | AUTH_DB_PASSWORD               | Create role: `CREATE ROLE auth_app LOGIN PASSWORD '...'`; grant on schema tables |
| postgres-media   | media_app      | MEDIA_DB_PASSWORD              | Limit to mediadb only |
| postgres-user    | user_app       | USER_DB_PASSWORD               | Limit to userdb only |
| MongoDB          | messaging_app  | MESSAGING_DB_PASSWORD          | Create user in `messaging` db: `db.createUser({...})` |
| Redis            | redis_app      | REDIS_PASSWORD                 | Use `requirepass` or ACL user (Redis 6+) |
| MinIO Root       | minio_root     | MINIO_ROOT_PASSWORD            | Change defaults; use policies for service accounts |
| MinIO Media Svc  | minio_media    | MINIO_MEDIA_PASSWORD           | Restrict to media bucket only |

## PostgreSQL Role & Database Setup (Example)
Run inside each Postgres container (or psql connected to it):
```sql
-- Auth DB
CREATE ROLE auth_app LOGIN PASSWORD '<AUTH_DB_PASSWORD>';\nGRANT CONNECT ON DATABASE authdb TO auth_app;\n\c authdb
GRANT USAGE ON SCHEMA public TO auth_app;\nGRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO auth_app;\nALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO auth_app;

-- Repeat similarly for mediadb -> media_app and userdb -> user_app
```

Update environment variables (Docker / Kubernetes) instead of hardcoding:
```yaml
# docker-compose override example
services:
  auth-service:
    environment:
      - SPRING_DATASOURCE_URL=jdbc:postgresql://postgres-auth:5432/authdb
      - SPRING_DATASOURCE_USERNAME=auth_app
      - SPRING_DATASOURCE_PASSWORD=${AUTH_DB_PASSWORD}
  media-service:
    environment:
      - SPRING_DATASOURCE_USERNAME=media_app
      - SPRING_DATASOURCE_PASSWORD=${MEDIA_DB_PASSWORD}
  user-service:
    environment:
      - SPRING_DATASOURCE_USERNAME=user_app
      - SPRING_DATASOURCE_PASSWORD=${USER_DB_PASSWORD}
```
Use a `.env` (not committed) or compose `env_file:` directive:
```
AUTH_DB_PASSWORD=changeme
MEDIA_DB_PASSWORD=changeme
USER_DB_PASSWORD=changeme
MESSAGING_DB_PASSWORD=changeme
REDIS_PASSWORD=changeme
MINIO_ROOT_PASSWORD=changeme
MINIO_MEDIA_PASSWORD=changeme
```

## MongoDB User Creation Example
From a Mongo shell connected to the server:
```javascript
use messaging;
db.createUser({
  user: 'messaging_app',
  pwd: '<MESSAGING_DB_PASSWORD>',
  roles: [ { role: 'readWrite', db: 'messaging' } ]
});
```
Then set `SPRING_DATA_MONGODB_URI=mongodb://messaging_app:<MESSAGING_DB_PASSWORD>@localhost:27017/messaging`.

## Redis (Optional Hardening)
In redis.conf or via command:
```
requirepass <REDIS_PASSWORD>
```
For ACL (Redis 6+):
```
ACL SETUSER redis_app on >$REDIS_PASSWORD ~* +@all
```
Update application env: `SPRING_REDIS_PASSWORD=${REDIS_PASSWORD}` (depending on starter configuration).

## MinIO Hardening
1. Change root credentials via environment variables:
```
MINIO_ROOT_USER=minio_root
MINIO_ROOT_PASSWORD=${MINIO_ROOT_PASSWORD}
```
2. Create a dedicated user for media operations:
```bash
mc admin user add local minio_media ${MINIO_MEDIA_PASSWORD}
mc admin policy attach local readwrite --user minio_media
```
3. Point media-service SDK config to use `minio_media`.

## Secret Rotation Checklist
- Generate new password
- Update secret store (Vault/K8s Secret/.env for dev)
- Restart dependent service containers or pods
- Verify connection logs & health endpoints
- Revoke old credentials (DROP ROLE / remove user / deactivate ACL)

## Tracking Changes
Keep this file as a reference only. For real secrets, maintain a separate secure document or secret management audit trail.

---
Last updated: 2025-11-11

