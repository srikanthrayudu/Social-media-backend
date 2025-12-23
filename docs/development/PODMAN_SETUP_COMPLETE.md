# 🎯 System Podman Setup - Clean & Independent

## The Problem You Had

When you ran:
```bash
podman compose -f podman-compose.yml up -d
```

You got this error:
```
ERROR: adding volume to state: adding volume social-media-backend_postgres-auth-data 
config to database: attempt to write a readonly database
```

**Root Cause:** Podman was calling `/usr/bin/docker-compose` as a fallback, which tried to write to Podman's database using Docker's code, causing permission conflicts.

## ✅ Solution: System Podman Only

Docker and docker-compose have been **completely removed** from your system. You now have a clean setup with **system Podman only**.

---

## 🚀 Quick Start

### 1. Configure Podman (First Time Only)

```bash
./configure-podman-system.sh
```

This script will:
- ✅ Reset Podman database (fixes readonly error)
- ✅ Configure Podman to use native compose only
- ✅ Set proper permissions
- ✅ Create user-level configuration files

### 2. Start Services

```bash
./start-system-podman.sh
```

Or use Podman directly:
```bash
podman compose -f podman-compose.yml -p social-media-backend up -d
```

### 3. Verify Everything Works

```bash
podman ps
```

You should see all your containers running!

## 📋 What's Clean Now

### ✅ Removed from Your System
- ❌ Docker engine (no interference)
- ❌ docker-compose (no fallback issues)
- ❌ Isolated Podman files (simplified setup)

### ✅ What You Have Now
- ✅ System Podman only
- ✅ Native compose support
- ✅ Clean configuration
- ✅ No permission conflicts

## 💾 Storage Location
- **Containers/Images:** `~/.local/share/containers/storage/`
- **Configuration:** `~/.config/containers/`
- **Runtime data:** `~/.local/share/containers/storage/run/`

📖 **Full Guide:** See `SYSTEM_PODMAN_GUIDE.md`  
🧹 **Cleanup Details:** See `CLEANUP_COMPLETE.md`

---

## 📋 Quick Reference

### First Time Setup
```bash
./configure-podman-system.sh
```

### Start Services
```bash
./start-system-podman.sh
# or
podman compose -f podman-compose.yml -p social-media-backend up -d
```

### View Status
```bash
podman compose -f podman-compose.yml ps
# or
podman ps
```

### View Logs
```bash
podman compose -f podman-compose.yml logs -f
# or
podman logs <container-name>
```

### Stop Services
```bash
podman compose -f podman-compose.yml down
# or
podman stop -a
```

### Execute Commands in Container
```bash
podman exec -it <container-name> bash
```

### Clean Up
```bash
# Remove all containers
podman rm -af

# Remove all images
podman rmi -af

# Remove all volumes
podman volume prune -af

# Complete reset
podman system reset
```

---

## 🔧 What Was Fixed

### 1. Docker Completely Removed
- Docker daemon removed
- Docker socket removed
- docker-compose removed
- All Docker data directories cleaned

### 2. Isolated Podman Removed
- `.podman/` directory deleted
- All wrapper scripts removed
- Simplified to system Podman only

### 3. Database Issues Resolved
- Reset corrupted/locked databases
- Proper permissions set
- User-level configuration created

### 4. Native Compose Configured
- Podman uses its own compose
- No fallback to docker-compose
- Proper provider chain configured

---

## 🚀 Next Steps

To complete your setup and start using Podman:

1. **Configure system Podman:**
   ```bash
   ./configure-podman-system.sh
   ```

2. **Start your services:**
   ```bash
   ./start-system-podman.sh
   ```

3. **Verify it's working:**
   ```bash
   podman ps
   ```

That's it! Your Podman will now work independently without any Docker interference.

---

## 📚 Documentation

- **System Podman Guide:** `SYSTEM_PODMAN_GUIDE.md` (detailed usage)
- **Cleanup Report:** `CLEANUP_COMPLETE.md` (what was removed)
- **This File:** Quick setup and reference

## 🆘 Troubleshooting

### Readonly database error returns?
```bash
./configure-podman-system.sh
```

### Podman not installed?
```bash
sudo apt-get update
sudo apt-get install -y podman
```

### Need to reset everything?
```bash
podman system reset
```

### Check Podman status
```bash
podman info
podman --version
```

---

**✨ Your Podman is now configured to run independently on your system without any Docker interference!**

