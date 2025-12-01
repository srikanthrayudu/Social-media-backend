# ✅ Podman-Compose Now Independent from Docker

## What Was Done

Podman-Compose is now **completely independent** from Docker Compose. You can use it without Docker installed or any Docker Compose files.

## Files Created

### 1. Environment Configuration
- **`.env.podman`** - Podman-specific environment variables
  - Database credentials
  - Redis settings
  - MinIO S3 credentials
  - JWT and webhook secrets
  - RabbitMQ configuration

### 2. Convenience Scripts

All scripts automatically use `podman-compose.yml`:

| Script | Description |
|--------|-------------|
| **podman-up.sh** | Start all services |
| **podman-down.sh** | Stop all services |
| **podman-logs.sh** | View container logs |
| **podman-ps.sh** | Check container status |
| **podman-build.sh** | Build images |
| **podman-restart.sh** | Restart services |

### 3. Documentation
- **PODMAN_USAGE.md** - Complete usage guide

## Quick Start

### Start All Services
```bash
cd /home/srikanth-r/Desktop/social-media-backend
./podman-up.sh
```

### Stop All Services
```bash
./podman-down.sh
```

### View Logs (Follow Mode)
```bash
./podman-logs.sh -f
```

### Check Status
```bash
./podman-ps.sh
```

### Restart a Service
```bash
./podman-restart.sh api-gateway
```

## How Independence Works

### Before (Docker-dependent)
```bash
# Had to specify file every time
podman-compose -f docker-compose.yml up -d

# Used Docker Compose as primary
# Podman was secondary/alternative
```

### After (Fully Independent)
```bash
# Simple commands
./podman-up.sh

# Uses podman-compose.yml by default
# No Docker dependencies
# Separate environment file (.env.podman)
```

## Key Differences

| Aspect | Docker Compose | Podman-Compose |
|--------|---------------|----------------|
| Compose File | `docker-compose.yml` | `podman-compose.yml` |
| Environment | `.env` | `.env.podman` |
| Build Files | `Dockerfile` | `Containerfile` (both work) |
| Daemon | Required | Not required (rootless) |
| Scripts | N/A | `podman-*.sh` wrappers |

## Configuration

Edit `.env.podman` to change settings:

```bash
# Edit environment variables
nano .env.podman

# Restart services to apply
./podman-restart.sh
```

## IntelliJ Integration

Podman-Compose works seamlessly with IntelliJ:

1. **Enable socket:**
   ```bash
   systemctl --user enable --now podman.socket
   ```

2. **Configure IntelliJ:**
   - Settings → Docker → Add connection
   - Socket: `unix:///run/user/1000/podman/podman.sock`

3. **View containers:**
   - Open Services panel (Alt+8)
   - Right-click → Refresh

See: [INTELLIJ_PODMAN_QUICKSTART.md](./INTELLIJ_PODMAN_QUICKSTART.md)

## Troubleshooting

### Services won't start
```bash
# Check logs
./podman-logs.sh

# Rebuild images
./podman-build.sh --no-cache

# Restart
./podman-down.sh
./podman-up.sh
```

### Port conflicts
```bash
# Check what's using ports
sudo netstat -tulpn | grep -E ':(8080|8081|8082|8083|8084|8087)'

# Stop conflicting services
sudo systemctl stop <service-name>
```

### Clean slate
```bash
# Stop everything
./podman-down.sh

# Remove all containers, images, volumes
podman system reset

# Start fresh
./podman-up.sh
```

## Migration from Docker

If you were using Docker Compose:

1. **Old way (Docker):**
   ```bash
   docker-compose up -d
   ```

2. **New way (Podman):**
   ```bash
   ./podman-up.sh
   ```

Your old `docker-compose.yml` is backed up as:
- `docker-compose.yml.backup.YYYYMMDD_HHMMSS`

## Advanced Usage

### Direct podman-compose commands
```bash
# If you prefer not using wrapper scripts
podman-compose -f podman-compose.yml up -d
podman-compose -f podman-compose.yml logs -f api-gateway
podman-compose -f podman-compose.yml restart user-service
```

### Build specific service
```bash
./podman-build.sh api-gateway
```

### Start specific services only
```bash
./podman-up.sh postgres-auth redis minio
```

### View logs for specific service
```bash
./podman-logs.sh -f api-gateway
```

## Services Overview

When all services are running, you'll have:

### Infrastructure (7 containers)
1. **postgres-auth** - Auth service database (port 5432)
2. **postgres-media** - Media service database (port 5433)
3. **postgres-user** - User service database (port 5434)
4. **mongodb** - Messaging database (port 27017)
5. **redis** - Cache & sessions (port 6379)
6. **minio** - S3 storage (ports 9000, 9001)
7. **rabbitmq** - Message queue (ports 5672, 15672)

### Application (7 containers)
1. **api-gateway** - API Gateway (port 8080)
2. **auth-service** - Authentication (port 8084)
3. **user-service** - User management (port 8081)
4. **media-service** - Media handling (port 8082)
5. **feed-service** - Content feed (port 8083)
6. **messaging-service** - Real-time messaging (port 8087)
7. **ml-model** - ML recommendations (port 5000)

## Benefits of Independence

✅ **No Docker dependency** - Works without Docker installed  
✅ **Rootless by default** - More secure  
✅ **Separate configuration** - `.env.podman` vs `.env`  
✅ **Convenience scripts** - Simple `./podman-up.sh`  
✅ **Better for Kubernetes** - Similar container runtime  
✅ **IntelliJ compatible** - Full IDE integration  

## Next Steps

1. **Start services:**
   ```bash
   ./podman-up.sh
   ```

2. **Check they're running:**
   ```bash
   ./podman-ps.sh
   ```

3. **View logs:**
   ```bash
   ./podman-logs.sh -f
   ```

4. **Configure IntelliJ:**
   - See [INTELLIJ_PODMAN_QUICKSTART.md](./INTELLIJ_PODMAN_QUICKSTART.md)

## Documentation

- **[PODMAN_USAGE.md](./PODMAN_USAGE.md)** - Detailed usage guide
- **[INTELLIJ_PODMAN_QUICKSTART.md](./INTELLIJ_PODMAN_QUICKSTART.md)** - IntelliJ setup
- **[INTELLIJ_PODMAN_SETUP.md](./INTELLIJ_PODMAN_SETUP.md)** - Complete IntelliJ guide

## Support

For issues:
1. Check logs: `./podman-logs.sh`
2. See PODMAN_USAGE.md for troubleshooting
3. Verify socket: `systemctl --user status podman.socket`

---

**Podman-Compose is now independent and ready to use!** 🎉

Start your services: `./podman-up.sh`

