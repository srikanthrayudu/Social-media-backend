# Podman Installation Complete ✅

**Date:** December 23, 2025  
**System:** Ubuntu 24.04 LTS  
**Status:** Successfully Installed and Configured

---

## Installation Summary

### Components Installed

1. **Podman** - v4.9.3 (from Ubuntu official repository)
2. **Podman-Docker** - Docker compatibility layer
3. **Buildah** - v1.33.7 (container image builder)
4. **Skopeo** - v1.13.3 (container image operations)
5. **Podman-Compose** - Latest version via pip3
6. **Supporting Tools:**
   - crun (OCI runtime)
   - fuse-overlayfs (filesystem)
   - slirp4netns (networking)
   - uidmap (user namespace mapping)
   - conmon (container monitoring)
   - netavark & aardvark-dns (networking)

---

## Configuration Applied

### 1. Storage Configuration
**File:** `/etc/containers/storage.conf`

```ini
[storage]
driver = "overlay"
runroot = "/run/containers/storage"
graphroot = "/var/lib/containers/storage"

[storage.options]
additionalimagestores = []

[storage.options.overlay]
mountopt = "nodev,metacopy=on"
```

### 2. Container Registries
**File:** `/etc/containers/registries.conf`

```toml
unqualified-search-registries = ["docker.io", "quay.io"]

[[registry]]
prefix = "docker.io"
location = "docker.io"

[[registry]]
prefix = "quay.io"
location = "quay.io"
```

### 3. Image Policy
**File:** `/etc/containers/policy.json`

```json
{
    "default": [
        {
            "type": "insecureAcceptAnything"
        }
    ],
    "transports": {
        "docker-daemon": {
            "": [{"type":"insecureAcceptAnything"}]
        }
    }
}
```

### 4. Rootless Configuration
- **Subuid/Subgid:** Configured for user namespace mapping
- **User:** Added to `/etc/subuid` and `/etc/subgid` with range 100000:65536
- **Linger:** Enabled for user to allow services to run without login

### 5. Docker Compatibility
- **Podman Socket:** Enabled and running
- **Docker Socket Symlink:** Created at `/var/run/docker.sock` → `/run/podman/podman.sock`
- **Podman-Docker Package:** Provides `docker` command aliased to `podman`

---

## Verification Commands

Run these commands to verify your installation:

```bash
# Check versions
podman --version
podman-compose --version
buildah --version
skopeo --version

# Get system information
podman info

# Test container execution
podman run --rm hello-world

# Test Alpine Linux
podman run --rm -it alpine sh

# List containers
podman ps -a

# List images
podman images

# Test Docker compatibility
docker --version  # Should show Podman
docker ps
```

---

## Quick Start Guide

### 1. Running Containers

```bash
# Pull an image
podman pull docker.io/library/nginx:latest

# Run a container
podman run -d --name mynginx -p 8080:80 nginx

# Check running containers
podman ps

# Stop a container
podman stop mynginx

# Remove a container
podman rm mynginx
```

### 2. Building Images

```bash
# Build from Containerfile
podman build -t myapp:latest .

# Build with Buildah
buildah bud -t myapp:latest .
```

### 3. Using Podman Compose

```bash
# Start services
podman-compose up -d

# View logs
podman-compose logs -f

# Stop services
podman-compose down

# Rebuild and start
podman-compose up -d --build
```

### 4. Managing Images

```bash
# List images
podman images

# Remove an image
podman rmi image-name

# Tag an image
podman tag source-image:tag target-image:tag

# Push to registry
podman push myimage:tag registry.example.com/myimage:tag

# Inspect image with Skopeo
skopeo inspect docker://docker.io/library/nginx:latest
```

---

## Rootless vs Rootful

### Rootless Mode (Default - Recommended)
```bash
# Run as regular user (no sudo)
podman run --rm alpine echo "Rootless!"

# User-specific storage
~/.local/share/containers/storage

# User-specific configuration
~/.config/containers/
```

### Rootful Mode (Run with sudo)
```bash
# Run as root
sudo podman run --rm alpine echo "Rootful!"

# System-wide storage
/var/lib/containers/storage

# System-wide configuration
/etc/containers/
```

---

## Docker Compatibility

Podman is designed as a drop-in replacement for Docker. You can use most Docker commands directly:

```bash
# These work identically with Podman
docker run -d nginx
docker ps
docker images
docker build -t myapp .
docker-compose up -d  # Uses podman-compose

# Or use Podman explicitly
podman run -d nginx
podman ps
podman images
podman build -t myapp .
podman-compose up -d
```

---

## Networking

### Create a network
```bash
podman network create mynetwork
podman network ls
```

### Run containers on custom network
```bash
podman run -d --name db --network mynetwork postgres
podman run -d --name app --network mynetwork myapp
```

### Port mapping
```bash
# Map host port 8080 to container port 80
podman run -d -p 8080:80 nginx

# Map to localhost only
podman run -d -p 127.0.0.1:8080:80 nginx

# Random port mapping
podman run -d -P nginx
```

---

## Volume Management

### Create and use volumes
```bash
# Create a volume
podman volume create mydata

# List volumes
podman volume ls

# Run container with volume
podman run -d -v mydata:/data alpine

# Bind mount host directory
podman run -d -v /path/on/host:/path/in/container:Z alpine
```

**Note:** The `:Z` flag is important for SELinux systems to properly label the volume.

---

## Pods (Unique to Podman)

Podman supports Kubernetes-style pods:

```bash
# Create a pod
podman pod create --name mypod -p 8080:80

# Add containers to the pod
podman run -d --pod mypod nginx
podman run -d --pod mypod redis

# Manage the pod
podman pod ps
podman pod stop mypod
podman pod start mypod
podman pod rm mypod

# Generate Kubernetes YAML
podman generate kube mypod > mypod.yaml
```

---

## Systemd Integration

Generate systemd service files for containers:

```bash
# Generate service file
podman generate systemd --name mycontainer > ~/.config/systemd/user/mycontainer.service

# Reload systemd
systemctl --user daemon-reload

# Enable and start
systemctl --user enable --now mycontainer.service

# Check status
systemctl --user status mycontainer.service
```

---

## Troubleshooting

### Issue: Permission denied
```bash
# For rootless, ensure subuid/subgid are configured
cat /etc/subuid | grep $USER
cat /etc/subgid | grep $USER

# If missing, run:
echo "$USER:100000:65536" | sudo tee -a /etc/subuid
echo "$USER:100000:65536" | sudo tee -a /etc/subgid

# Reset storage
podman system reset
```

### Issue: Network connectivity problems
```bash
# Check network configuration
podman network ls

# Recreate default network
podman network rm podman
podman network create podman
```

### Issue: Storage issues
```bash
# Clean up unused resources
podman system prune -a

# Check storage info
podman system df

# Reset everything (WARNING: deletes all containers/images)
podman system reset
```

### Issue: Can't pull images
```bash
# Check registry configuration
cat /etc/containers/registries.conf

# Try with full registry path
podman pull docker.io/library/nginx:latest

# Check DNS
ping docker.io
```

---

## Best Practices

1. **Use Rootless Mode:** Safer and doesn't require sudo
2. **Use Pods for Multi-Container Apps:** Better than docker-compose for Kubernetes compatibility
3. **Tag Your Images:** Use semantic versioning
4. **Clean Up Regularly:** Use `podman system prune` to free space
5. **Use Health Checks:** Define health checks in Containerfiles
6. **Security:** Run containers with `--read-only` when possible
7. **Resource Limits:** Use `--memory`, `--cpus` flags to limit resources
8. **Logging:** Configure proper logging drivers

---

## Integration with Your Project

For your social-media-backend project, you can now:

### 1. Build Services
```bash
cd /home/srikanth-r/Desktop/social-media-backend
./build-all-services.sh
```

### 2. Run with Podman Compose
```bash
# Using podman-compose.yml
podman-compose -f podman-compose.yml up -d

# Or podman-compose2.yml
podman-compose -f podman-compose2.yml up -d
```

### 3. Build Individual Service
```bash
cd api-gateway
podman build -f Containerfile2 -t api-gateway:latest .
```

### 4. Run Services Script
```bash
./run-services-podman.sh
```

---

## Additional Resources

- **Official Documentation:** https://docs.podman.io/
- **Podman vs Docker:** https://docs.podman.io/en/latest/Introduction.html
- **Tutorials:** https://github.com/containers/podman/tree/main/docs/tutorials
- **Community:** https://podman.io/community/

---

## Important Notes

### Post-Installation Steps

1. **Log out and log back in** for group changes to take effect
2. **Verify rootless works:** `podman run --rm alpine echo "Success!"`
3. **Test your project:** Build and run your services
4. **Configure registries:** If using private registries, update `/etc/containers/registries.conf`

### Differences from Docker

- **Daemonless:** Podman doesn't use a daemon
- **Rootless by default:** Better security
- **Pods support:** Native Kubernetes pod support
- **Systemd integration:** Better integration with systemd
- **Fork-exec model:** Each container is a child process

### Security Advantages

- ✅ Rootless containers (no daemon running as root)
- ✅ SELinux integration
- ✅ User namespace separation
- ✅ No single point of failure (no daemon)
- ✅ Compatible with security scanning tools

---

## Next Steps

1. ✅ Podman installed and configured
2. ✅ Podman Compose installed
3. ✅ Docker compatibility enabled
4. ✅ Rootless support configured
5. 📋 Test your project services
6. 📋 Migrate existing docker-compose files if needed
7. 📋 Set up automated builds with Podman
8. 📋 Integrate with CI/CD pipelines

---

**Installation Script:** `install-podman.sh`  
**Status:** ✅ Complete and Ready to Use

Run `podman --version` to confirm installation!

