# Podman-Compose Usage Guide

This project now uses Podman-Compose exclusively, independent of Docker Compose.

## Quick Start

### Start All Services
```bash
./podman-up.sh
```

### Stop All Services
```bash
./podman-down.sh
```

### View Logs
```bash
./podman-logs.sh          # All services
./podman-logs.sh -f       # Follow logs
./podman-logs.sh api-gateway  # Specific service
```

### Check Status
```bash
./podman-ps.sh
```

### Build Images
```bash
./podman-build.sh
./podman-build.sh --no-cache  # Force rebuild
```

### Restart Services
```bash
./podman-restart.sh
./podman-restart.sh api-gateway  # Restart specific service
```

## Manual Commands

If you prefer to use podman-compose directly:

```bash
# Start services
podman-compose -f podman-compose.yml up -d

# Stop services
podman-compose -f podman-compose.yml down

# View logs
podman-compose -f podman-compose.yml logs -f

# Check status
podman-compose -f podman-compose.yml ps

# Build images
podman-compose -f podman-compose.yml build

# Restart services
podman-compose -f podman-compose.yml restart
```

## File Structure

- **podman-compose.yml** - Main compose file (Podman-specific)
- **.env.podman** - Environment variables for Podman
- **podman-*.sh** - Convenience wrapper scripts
- **docker-compose.yml.backup.\*** - Backup of old Docker Compose files

## Configuration

Edit `.env.podman` to change:
- Database credentials
- Redis password
- MinIO credentials
- JWT secrets
- Webhook secrets

## IntelliJ Integration

To see containers in IntelliJ IDEA:

1. Enable Podman socket:
   ```bash
   systemctl --user enable --now podman.socket
   ```

2. In IntelliJ: **Settings** → **Docker** → Add connection
3. Use socket path: `unix:///run/user/1000/podman/podman.sock`

See [INTELLIJ_PODMAN_QUICKSTART.md](./INTELLIJ_PODMAN_QUICKSTART.md) for details.

## Differences from Docker Compose

Podman-Compose is now completely independent:
- Uses `podman-compose.yml` instead of `docker-compose.yml`
- Uses `.env.podman` for environment variables
- Containerfiles instead of Dockerfiles (both work)
- Rootless by default (more secure)
- No Docker daemon required

## Troubleshooting

### Containers not starting
```bash
# Check logs
./podman-logs.sh

# Rebuild images
./podman-build.sh --no-cache
./podman-up.sh
```

### Port conflicts
Check if ports are already in use:
```bash
sudo netstat -tulpn | grep -E ':(8080|8081|8082|8083|8084|8087|5432|5433|5434|6379|9000|9001|27017|5672|15672)'
```

### Clean restart
```bash
./podman-down.sh
podman system prune -f
./podman-up.sh
```

## Additional Resources

- [Podman Documentation](https://docs.podman.io/)
- [Podman-Compose GitHub](https://github.com/containers/podman-compose)
- [INTELLIJ_PODMAN_SETUP.md](./INTELLIJ_PODMAN_SETUP.md)
