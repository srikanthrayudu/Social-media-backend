# Auth Service - Developer Mode JWT

This service supports a developer mode that issues a demo JWT for predefined credentials, useful for local testing without full user setup.

## Developer Mode Endpoints
- POST `/api/auth/login` (short-circuit in dev mode):
  - If `auth.dev.enabled=true` and the request's `identifier` equals `auth.dev.username` (or `auth.dev.email`) and `password` equals `auth.dev.password`, the service returns a JWT without accessing the database.
  - Response JSON: `{ token, userId }` where `userId` is taken from `auth.dev.user-id` (omitted if <= 0).
- GET `/api/auth/dev-token`:
  - If `auth.dev.enabled=true`, returns a demo token and metadata without credentials.

## Configuration
Properties (default values shown):
- `auth.dev.enabled` (default `false`) — enable developer mode.
- `auth.dev.username` (default `demo`) — accepted dev username.
- `auth.dev.email` (default empty) — optional accepted email alias.
- `auth.dev.password` (default `demo`) — accepted dev password.
- `auth.dev.user-id` (default `0`) — optional numeric user id to include as `uid` claim.
- `auth.dev.static-token` (default empty) — if set, returned verbatim as the token.
- `auth.jwt.secret` (default built-in) — HMAC secret used to sign generated tokens.

Notes:
- If `auth.dev.static-token` is set, ensure the token is a valid JWT signed with the same `auth.jwt.secret` that downstream services use, otherwise validation will fail.
- If `auth.dev.static-token` is empty, the service generates tokens with subject set to `auth.dev.username` and optional `uid` claim.

## Security
- Developer mode affects only the public `/api/auth` endpoints and is disabled by default. Keep it disabled in production.
- The signing secret can be overridden via `auth.jwt.secret` to align with other services.


