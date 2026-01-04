# Service Runner Scripts

Individual shell scripts for running each microservice locally for debugging purposes.

## Quick Start

```bash
# Make scripts executable (one-time)
chmod +x scripts/run/*.sh

# Run a service in foreground (debug mode - see all output)
./scripts/run/run-auth-service.sh

# Run a service in background
./scripts/run/run-auth-service.sh --background

# Check service status
./scripts/run/run-auth-service.sh --status

# View logs (for background mode)
./scripts/run/run-auth-service.sh --logs

# Stop a service
./scripts/run/run-auth-service.sh --stop
```

## Available Scripts

| Script | Service | Port |
|--------|---------|------|
| `run-auth-service.sh` | Auth Service | 8084 |
| `run-user-service.sh` | User Service | 8081 |
| `run-media-service.sh` | Media Service | 8082 |
| `run-feed-service.sh` | Feed Service | 8083 |
| `run-comment-service.sh` | Comment Service | 8085 |
| `run-social-graph-service.sh` | Social Graph Service | 8086 |
| `run-messaging-service.sh` | Messaging Service | 8087 |
| `run-api-gateway.sh` | API Gateway | 8080 |

## Command Options

All scripts support the same options:

| Option | Description |
|--------|-------------|
| (none) | Run in foreground (debug mode) |
| `--background`, `-b` | Run in background |
| `--stop`, `-s` | Stop the service |
| `--logs`, `-l` | Tail logs (background mode) |
| `--status` | Check service status |
| `--help`, `-h` | Show help |

## Prerequisites

Ensure infrastructure services are running:

```bash
# Start infrastructure (PostgreSQL, MongoDB, Redis, RabbitMQ)
./run-local-complete.sh --infra-only
```

## Debugging Tips

1. **Foreground Mode** (default): Best for debugging - you see all logs in real-time and can Ctrl+C to stop.

2. **Background Mode**: Good for running multiple services - logs go to `logs/local/<service>.log`

3. **Check Health**: Each script waits for `/actuator/health` to return 200 before reporting success.

## Example: Debug Auth Service

```bash
# Terminal 1: Start auth-service in foreground
./scripts/run/run-auth-service.sh

# Terminal 2: Make API calls
curl http://localhost:8084/actuator/health
```

## Service Dependencies

Recommended startup order:
1. Infrastructure (PostgreSQL, MongoDB, Redis, RabbitMQ)
2. auth-service
3. user-service
4. media-service
5. feed-service
6. comment-service
7. social-graph-service
8. messaging-service
9. api-gateway

## Log Files

When running in background mode, logs are stored in:
```
logs/local/
├── auth-service.log
├── user-service.log
├── media-service.log
├── feed-service.log
├── comment-service.log
├── social-graph-service.log
├── messaging-service.log
└── api-gateway.log
```

