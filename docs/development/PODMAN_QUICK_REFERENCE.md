# 🚀 Podman Quick Reference Card

**Last Updated:** December 23, 2025  
**System:** Ubuntu 24.04 | Podman v4.9.3

---

## 📋 Essential Commands

### Container Management
```bash
# Run a container
podman run -d --name myapp nginx:latest

# Run with port mapping
podman run -d -p 8080:80 nginx

# Run interactively
podman run -it alpine sh

# List running containers
podman ps

# List all containers (including stopped)
podman ps -a

# Stop a container
podman stop myapp

# Start a container
podman start myapp

# Restart a container
podman restart myapp

# Remove a container
podman rm myapp

# Remove all stopped containers
podman container prune

# View container logs
podman logs -f myapp

# Execute command in container
podman exec -it myapp bash

# Inspect container
podman inspect myapp

# Get container stats
podman stats
```

---

## 🖼️ Image Management

```bash
# Pull an image
podman pull nginx:latest

# List images
podman images

# Build an image
podman build -t myapp:latest .

# Build with specific file
podman build -f Containerfile2 -t myapp:v2 .

# Tag an image
podman tag myapp:latest myapp:v1.0.0

# Remove an image
podman rmi myapp:latest

# Remove all unused images
podman image prune -a

# Save image to file
podman save -o myapp.tar myapp:latest

# Load image from file
podman load -i myapp.tar

# Push to registry
podman push myapp:latest registry.example.com/myapp:latest

# Inspect image
podman inspect nginx:latest

# View image history
podman history nginx:latest
```

---

## 🌐 Network Management

```bash
# List networks
podman network ls

# Create a network
podman network create mynetwork

# Inspect network
podman network inspect mynetwork

# Connect container to network
podman network connect mynetwork myapp

# Disconnect container from network
podman network disconnect mynetwork myapp

# Remove network
podman network rm mynetwork

# Remove unused networks
podman network prune
```

---

## 💾 Volume Management

```bash
# List volumes
podman volume ls

# Create a volume
podman volume create mydata

# Inspect volume
podman volume inspect mydata

# Remove volume
podman volume rm mydata

# Remove unused volumes
podman volume prune

# Run with volume
podman run -v mydata:/data alpine

# Run with bind mount
podman run -v /host/path:/container/path:Z alpine
```

---

## 🎯 Podman Compose

```bash
# Start services
podman-compose up -d

# Start specific services
podman-compose up -d api-gateway auth-service

# View logs
podman-compose logs -f

# View logs for specific service
podman-compose logs -f api-gateway

# Stop services
podman-compose down

# Stop and remove volumes
podman-compose down -v

# Rebuild and start
podman-compose up -d --build

# Scale a service
podman-compose up -d --scale api-gateway=3

# View service status
podman-compose ps

# Execute command in service
podman-compose exec api-gateway bash
```

---

## 🏗️ Building Your Project

```bash
# Navigate to project
cd /home/srikanth-r/Desktop/social-media-backend

# Build all services
./build-all-services.sh

# Build specific service
cd api-gateway
podman build -f Containerfile2 -t api-gateway:latest .

# Run with compose
podman-compose -f podman-compose2.yml up -d

# View all service logs
podman-compose -f podman-compose2.yml logs -f

# Stop all services
podman-compose -f podman-compose2.yml down
```

---

## 🔍 Debugging & Troubleshooting

```bash
# View system information
podman info

# View system events
podman events

# Check disk usage
podman system df

# View detailed container info
podman inspect myapp | less

# Get container processes
podman top myapp

# View resource usage
podman stats --no-stream

# Export container filesystem
podman export myapp > myapp.tar

# Copy files from container
podman cp myapp:/path/to/file ./local/path

# Copy files to container
podman cp ./local/file myapp:/path/to/

# View Podman version info
podman version

# Check for errors in logs
podman logs myapp 2>&1 | grep -i error
```

---

## 🧹 Cleanup Commands

```bash
# Remove all stopped containers
podman container prune

# Remove all unused images
podman image prune -a

# Remove all unused volumes
podman volume prune

# Remove all unused networks
podman network prune

# Complete cleanup (WARNING: removes everything)
podman system prune -a --volumes

# Reset Podman (WARNING: deletes all data)
podman system reset
```

---

## 🎭 Pods (Kubernetes-style)

```bash
# Create a pod
podman pod create --name mypod -p 8080:80

# List pods
podman pod ls

# Add container to pod
podman run -d --pod mypod nginx

# Start pod
podman pod start mypod

# Stop pod
podman pod stop mypod

# Remove pod
podman pod rm mypod

# Inspect pod
podman pod inspect mypod

# Generate Kubernetes YAML
podman generate kube mypod > mypod.yaml

# Play Kubernetes YAML
podman play kube mypod.yaml
```

---

## 🔐 Security & Best Practices

```bash
# Run as read-only
podman run --read-only nginx

# Limit memory
podman run --memory=512m nginx

# Limit CPUs
podman run --cpus=2 nginx

# Drop capabilities
podman run --cap-drop=ALL --cap-add=NET_BIND_SERVICE nginx

# Run with specific user
podman run --user 1000:1000 nginx

# Set security labels (SELinux)
podman run -v /path:/data:Z nginx

# Scan image for vulnerabilities (with external tool)
podman save myapp | trivy image --input -
```

---

## 📊 Monitoring & Logging

```bash
# Real-time stats
podman stats

# Container logs with timestamps
podman logs --timestamps myapp

# Follow logs from last 100 lines
podman logs --tail 100 -f myapp

# Export logs to file
podman logs myapp > myapp.log

# View journald logs
journalctl --user -xeu podman

# Monitor events
podman events --filter container=myapp
```

---

## 🔄 Systemd Integration

```bash
# Generate systemd unit file
podman generate systemd --name myapp --new > ~/.config/systemd/user/myapp.service

# Reload systemd
systemctl --user daemon-reload

# Enable service
systemctl --user enable myapp.service

# Start service
systemctl --user start myapp.service

# Check status
systemctl --user status myapp.service

# View logs
journalctl --user -u myapp.service
```

---

## 🐳 Docker Compatibility

```bash
# All these work identically with Podman:
docker ps              → podman ps
docker images          → podman images
docker run            → podman run
docker build          → podman build
docker-compose up     → podman-compose up
docker pull           → podman pull
docker push           → podman push
docker logs           → podman logs
docker exec           → podman exec
docker inspect        → podman inspect
```

---

## 🛠️ Advanced Operations

```bash
# Export container as image
podman commit myapp myapp:snapshot

# Create image from tar
podman import myapp.tar myapp:imported

# Diff container changes
podman diff myapp

# Wait for container to exit
podman wait myapp

# Attach to running container
podman attach myapp

# Pause container
podman pause myapp

# Unpause container
podman unpause myapp

# Rename container
podman rename oldname newname

# Update container resources
podman update --memory=1g myapp
```

---

## 📍 Your Project Shortcuts

```bash
# Quick start all services
cd ~/Desktop/social-media-backend && podman-compose -f podman-compose2.yml up -d

# View API Gateway logs
podman-compose -f podman-compose2.yml logs -f api-gateway

# Restart specific service
podman-compose -f podman-compose2.yml restart auth-service

# Rebuild and restart
podman-compose -f podman-compose2.yml up -d --build api-gateway

# Stop everything
podman-compose -f podman-compose2.yml down

# Clean rebuild
podman-compose -f podman-compose2.yml down -v && \
podman system prune -f && \
podman-compose -f podman-compose2.yml up -d --build
```

---

## 🆘 Common Issues & Solutions

### Issue: Permission denied
```bash
# Check user namespaces
cat /etc/subuid | grep $USER
cat /etc/subgid | grep $USER

# If missing, add:
echo "$USER:100000:65536" | sudo tee -a /etc/subuid
echo "$USER:100000:65536" | sudo tee -a /etc/subgid
```

### Issue: Port already in use
```bash
# Find process using port
sudo netstat -tulpn | grep :8080

# Use different port
podman run -p 8081:80 nginx
```

### Issue: Storage full
```bash
# Check usage
podman system df

# Clean up
podman system prune -a --volumes
```

### Issue: Network connectivity
```bash
# Recreate network
podman network rm podman
podman network create podman
```

### Issue: Container won't start
```bash
# Check logs
podman logs myapp

# Inspect for errors
podman inspect myapp | grep -i error

# Try running interactively
podman run -it myapp bash
```

---

## 📚 Documentation Links

- **Official Docs**: https://docs.podman.io/
- **GitHub**: https://github.com/containers/podman
- **Tutorials**: https://github.com/containers/podman/tree/main/docs/tutorials
- **Man Pages**: `man podman`, `man podman-run`, etc.

---

## 💡 Pro Tips

1. **Use `.containerignore`** like `.dockerignore` to speed up builds
2. **Tag images with versions** for better tracking
3. **Use named volumes** instead of bind mounts when possible
4. **Always specify resource limits** in production
5. **Use pods** for multi-container apps instead of compose for K8s compatibility
6. **Enable health checks** in Containerfiles
7. **Clean up regularly** with prune commands
8. **Use rootless mode** for better security
9. **Leverage build cache** with `--cache-from`
10. **Use multi-stage builds** to reduce image size

---

**Quick Help:**
- `podman --help` - General help
- `podman COMMAND --help` - Command-specific help
- `man podman-COMMAND` - Detailed man page

---

**Status:** ✅ Ready to use  
**Version:** Podman 4.9.3  
**Mode:** Rootless (default)

