#!/bin/bash

echo "=================================================="
echo " Making Podman-Compose Independent from Docker"
echo "=================================================="
echo ""

cd /home/srikanth-r/Desktop/social-media-backend

# Step 1: Ensure docker-compose.yml doesn't interfere
if [ -f "docker-compose.yml" ]; then
    echo "1. Backing up existing docker-compose.yml..."
    mv docker-compose.yml docker-compose.yml.backup.$(date +%Y%m%d_%H%M%S)
    echo "   ✓ Backed up to docker-compose.yml.backup.*"
fi

# Step 2: Make podman-compose.yml the default
echo ""
echo "2. Setting podman-compose.yml as the primary compose file..."
if [ ! -f "podman-compose.yml" ]; then
    echo "   ✗ ERROR: podman-compose.yml not found!"
    exit 1
fi
echo "   ✓ podman-compose.yml exists"

# Step 3: Create a .env file for podman-compose specific settings
echo ""
echo "3. Creating .env file for Podman-specific settings..."
cat > .env.podman << 'EOF'
# Podman-Compose Environment Variables
# Use this file instead of .env for podman-compose

# Compose file to use
COMPOSE_FILE=podman-compose.yml

# Project name
COMPOSE_PROJECT_NAME=social-media-backend

# Podman-specific settings
PODMAN_USERNS=keep-id

# Database Credentials
POSTGRES_USER=postgres
POSTGRES_PASSWORD=postgres

# Redis (no password for dev)
REDIS_PASSWORD=

# MinIO S3
MINIO_ROOT_USER=minioadmin
MINIO_ROOT_PASSWORD=minioadmin

# JWT Secret
JWT_SECRET=a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ

# Webhook Secrets
AUTH_WEBHOOK_SECRET=production-auth-webhook-secret-2025
USER_SYNC_WEBHOOK_SECRET=production-user-sync-webhook-secret-2025
WEBHOOK_SECRET=production-webhook-secret-2025

# RabbitMQ
RABBITMQ_DEFAULT_USER=guest
RABBITMQ_DEFAULT_PASS=guest
EOF

echo "   ✓ Created .env.podman"

# Step 4: Create podman-compose wrapper scripts
echo ""
echo "4. Creating convenient wrapper scripts..."

# Create podman-up script
cat > podman-up.sh << 'EOF'
#!/bin/bash
# Start all services with podman-compose
cd "$(dirname "$0")"
export $(grep -v '^#' .env.podman | xargs)
podman-compose -f podman-compose.yml up -d "$@"
EOF
chmod +x podman-up.sh
echo "   ✓ Created podman-up.sh"

# Create podman-down script
cat > podman-down.sh << 'EOF'
#!/bin/bash
# Stop all services with podman-compose
cd "$(dirname "$0")"
export $(grep -v '^#' .env.podman | xargs)
podman-compose -f podman-compose.yml down "$@"
EOF
chmod +x podman-down.sh
echo "   ✓ Created podman-down.sh"

# Create podman-logs script
cat > podman-logs.sh << 'EOF'
#!/bin/bash
# View logs with podman-compose
cd "$(dirname "$0")"
export $(grep -v '^#' .env.podman | xargs)
podman-compose -f podman-compose.yml logs "$@"
EOF
chmod +x podman-logs.sh
echo "   ✓ Created podman-logs.sh"

# Create podman-ps script
cat > podman-ps.sh << 'EOF'
#!/bin/bash
# View container status with podman-compose
cd "$(dirname "$0")"
export $(grep -v '^#' .env.podman | xargs)
podman-compose -f podman-compose.yml ps "$@"
EOF
chmod +x podman-ps.sh
echo "   ✓ Created podman-ps.sh"

# Create podman-build script
cat > podman-build.sh << 'EOF'
#!/bin/bash
# Build images with podman-compose
cd "$(dirname "$0")"
export $(grep -v '^#' .env.podman | xargs)
podman-compose -f podman-compose.yml build "$@"
EOF
chmod +x podman-build.sh
echo "   ✓ Created podman-build.sh"

# Create podman-restart script
cat > podman-restart.sh << 'EOF'
#!/bin/bash
# Restart services with podman-compose
cd "$(dirname "$0")"
export $(grep -v '^#' .env.podman | xargs)
podman-compose -f podman-compose.yml restart "$@"
EOF
chmod +x podman-restart.sh
echo "   ✓ Created podman-restart.sh"

# Step 5: Create a README for Podman usage
echo ""
echo "5. Creating PODMAN_USAGE.md..."
cat > PODMAN_USAGE.md << 'EOF'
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
EOF

echo "   ✓ Created PODMAN_USAGE.md"

# Step 6: Update .gitignore
echo ""
echo "6. Updating .gitignore..."
if [ ! -f .gitignore ]; then
    touch .gitignore
fi

# Add Podman-specific ignores
cat >> .gitignore << 'EOF'

# Podman-Compose
docker-compose.yml.backup.*
.env.podman.local

# Container data
**/target/
**/build/
**/__pycache__/
EOF

echo "   ✓ Updated .gitignore"

echo ""
echo "=================================================="
echo " ✅ Podman-Compose Setup Complete!"
echo "=================================================="
echo ""
echo "Podman-Compose is now independent from Docker!"
echo ""
echo "Quick commands:"
echo "  ./podman-up.sh        # Start all services"
echo "  ./podman-down.sh      # Stop all services"
echo "  ./podman-logs.sh -f   # View logs"
echo "  ./podman-ps.sh        # Check status"
echo ""
echo "Files created:"
echo "  ✓ .env.podman         # Environment variables"
echo "  ✓ podman-*.sh         # Wrapper scripts (6 scripts)"
echo "  ✓ PODMAN_USAGE.md     # Usage documentation"
echo ""
echo "For IntelliJ integration, see: INTELLIJ_PODMAN_QUICKSTART.md"
echo ""
echo "Ready to start? Run: ./podman-up.sh"
echo ""

