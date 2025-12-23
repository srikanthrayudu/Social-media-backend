# 🚀 System Podman Setup (No Docker Interference)

## Overview

This setup configures your **system Podman** to run completely independently from Docker:

- ✅ Uses system-wide Podman installation
- ✅ Docker services disabled to prevent interference
- ✅ Podman uses native compose (not docker-compose)
- ✅ Database issues fixed permanently
- ✅ No permission conflicts

## Quick Start

### 1. Configure Podman (One-Time Setup)

```bash
chmod +x configure-podman-system.sh
./configure-podman-system.sh
```

This will:
- Disable Docker services to prevent interference
- Reset Podman's database (fixes readonly errors)
- Configure Podman to use native compose
- Set proper permissions

### 2. Start Your Services

```bash
chmod +x start-system-podman.sh
./start-system-podman.sh
```

This will start all services defined in `podman-compose.yml`.

## Manual Usage

### Using Podman Native Compose

Podman 4.0+ includes native compose support:

```bash
# Start services
podman compose -f podman-compose.yml -p social-media-backend up -d

# View status
podman compose -f podman-compose.yml ps

# View logs
podman compose -f podman-compose.yml logs -f

# Stop services
podman compose -f podman-compose.yml down

# Stop and remove volumes
podman compose -f podman-compose.yml down -v
```

### Using Regular Podman Commands

```bash
# List containers
podman ps -a

# List images
podman images

# List volumes
podman volume ls

# View logs
podman logs <container-name>

# Execute command in container
podman exec -it <container-name> bash

# Stop all containers
podman stop -a

# Remove all containers
podman rm -af

# Remove all images
podman rmi -af

# Remove all volumes
podman volume prune -af
```

## What This Setup Does

### 1. Disables Docker Interference

The original error occurred because `podman compose` was falling back to `/usr/bin/docker-compose`, which tried to modify Podman's database with Docker's code. This setup:

- Stops Docker daemon
- Disables Docker from auto-starting
- Configures Podman to use only native compose

### 2. Fixes Database Issues

Resets Podman's internal database that was locked/corrupted:
- Removes `bolt_state.db` (main database)
- Removes `db.sql` (SQLite database)
- Clears lock files

### 3. Configures Proper Permissions

Creates user-level configuration files:
- `~/.config/containers/containers.conf` - Runtime settings
- `~/.config/containers/storage.conf` - Storage settings

These ensure Podman runs with proper user permissions.

## Troubleshooting

### Issue: "readonly database" error returns

**Solution:** Run the configuration script again:
```bash
./configure-podman-system.sh
```

### Issue: Docker starts interfering again

**Solution:** Disable Docker permanently:
```bash
sudo systemctl disable --now docker docker.socket
```

### Issue: Permission denied on storage

**Solution:** Fix permissions:
```bash
chmod -R u+rwX ~/.local/share/containers
```

### Issue: Compose not working

**Solution:** Check what's available:
```bash
# Test native compose
podman compose version

# If not available, install
sudo apt-get install -y podman-compose
# or
pip3 install --user podman-compose
```

## Configuration Files

### ~/.config/containers/containers.conf

```conf
[engine]
compose_providers = ["podman-compose", "$PODMAN"]
runtime = "crun"
events_logger = "journald"
cgroup_manager = "systemd"

[containers]
netns = "private"
userns = "host"
```

This tells Podman to:
- Use its own compose implementation
- Not fall back to docker-compose
- Use proper runtime and cgroup managers

### ~/.config/containers/storage.conf

```conf
[storage]
driver = "overlay"
runroot = "$HOME/.local/share/containers/storage/run"
graphroot = "$HOME/.local/share/containers/storage"
```

This configures storage location with proper user permissions.

## System vs Isolated Podman

You now have two options in your project:

### Option 1: System Podman (Current Setup)
```bash
./configure-podman-system.sh   # Setup
./start-system-podman.sh        # Start services
podman compose ...              # Use directly
```

**Pros:**
- Uses system installation
- Shared across projects
- Integrates with system services

**Cons:**
- Shares data with other projects
- System-wide configuration

### Option 2: Isolated Podman
```bash
./setup-isolated-podman.sh     # Setup
./start-isolated.sh             # Start services
./podman-isolated ...           # Use wrapper
```

**Pros:**
- Project-specific
- No system interference
- Easy to reset (delete `.podman/`)

**Cons:**
- Separate for each project
- Uses more disk space

## Verifying Setup

Check that Docker is not interfering:

```bash
# Docker should not be running
systemctl status docker
# Should show: inactive (dead)

# Podman should work
podman info

# Compose should use Podman's native version
podman compose version
# Should NOT mention docker-compose
```

## Storage Locations

### System Podman stores data in:
- **Containers/Images:** `~/.local/share/containers/storage/`
- **Configuration:** `~/.config/containers/`
- **Runtime:** `~/.local/share/containers/storage/run/`

### Check disk usage:
```bash
du -sh ~/.local/share/containers/storage/
```

## Cleanup

### Remove all containers and data:
```bash
podman stop -a
podman rm -af
podman volume prune -af
podman rmi -af
```

### Reset Podman completely:
```bash
podman system reset
```

### Re-enable Docker (if needed later):
```bash
sudo systemctl enable --now docker docker.socket
```

## Support

If you encounter issues:

1. **Run configuration script:** `./configure-podman-system.sh`
2. **Check Podman status:** `podman info`
3. **Check Docker status:** `systemctl status docker`
4. **View compose provider:** `podman compose version`
5. **Check permissions:** `ls -la ~/.local/share/containers/storage/`

---

**Key Point:** Always use `podman compose` (not `podman-compose` with hyphen) for native support, or use `./start-system-podman.sh` which handles both.

