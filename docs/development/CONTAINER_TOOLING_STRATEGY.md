# Container Tooling Strategy: Docker vs Podman

## 📋 Summary

**Answer**: The CI/CD pipeline uses **Docker** in GitHub Actions, but the project supports **both Docker and Podman** for local development.

---

## 🎯 Container Tool Usage

### ✅ GitHub Actions CI/CD (Production)
**Uses**: **Docker only**

All workflows use Docker because:
- ✅ Docker is pre-installed on GitHub Actions runners
- ✅ No additional setup required
- ✅ Native support from GitHub Actions
- ✅ Better caching with `docker/build-push-action`

**Workflows:**
- `.github/workflows/ci.yml` - Now uses `docker run` (FIXED)
- `.github/workflows/cd-k8s-complete.yml` - Uses `docker/build-push-action`
- `.github/workflows/canary-deployment.yml` - Uses Docker
- `.github/workflows/security-scan.yml` - Uses Docker

### ✅ Local Development (Developer Choice)
**Uses**: **Docker OR Podman**

Scripts automatically detect which tool is available:

```bash
# Auto-detection logic in scripts
if command -v podman &> /dev/null; then
    CONTAINER_CMD="podman"
elif command -v docker &> /dev/null; then
    CONTAINER_CMD="docker"
else
    echo "Neither podman nor docker found"
    exit 1
fi
```

**Files that support both:**
- `scripts/push-images.sh` - Push container images
- `scripts/build-all-images.sh` - Build all images
- `podman-compose.yml` - Can be used with `podman-compose` or `docker-compose`

---

## 🔧 What Was Fixed

### Before:
```yaml
# .github/workflows/ci.yml (LINE 92)
- name: Compare with baseline if present
  run: |
    podman run --rm -v "$PWD:/work" ghcr.io/openapitools/openapi-diff:latest \
      --base /work/api-gateway/openapi-baseline.json ...
```
❌ **Problem**: Podman is not available in GitHub Actions runners

### After:
```yaml
# .github/workflows/ci.yml (LINE 92)
- name: Compare with baseline if present
  run: |
    docker run --rm -v "$PWD:/work" ghcr.io/openapitools/openapi-diff:latest \
      --base /work/api-gateway/openapi-baseline.json ...
```
✅ **Fixed**: Now uses Docker which is pre-installed

---

## 📊 Container Tool Comparison

| Feature | Docker | Podman |
|---------|--------|--------|
| Daemon | ✅ Yes | ❌ No (daemonless) |
| Root required | ✅ Yes* | ❌ No (rootless) |
| Docker Compose | ✅ Native | ⚠️ Requires podman-compose |
| GitHub Actions | ✅ Pre-installed | ❌ Not available |
| OCI compatible | ✅ Yes | ✅ Yes |
| CLI compatibility | ✅ Standard | ✅ Drop-in replacement |
| Security | ✅ Good | ✅ Better (rootless) |

*Docker can run rootless with additional setup

---

## 🏗️ Architecture

### CI/CD Pipeline (GitHub Actions)
```
┌─────────────────────────────────────────┐
│     GitHub Actions Runner               │
│                                         │
│  ┌──────────────────────────────────┐  │
│  │   Docker Engine (Pre-installed)  │  │
│  └──────────────────────────────────┘  │
│                ↓                        │
│  ┌──────────────────────────────────┐  │
│  │   Build & Push Images            │  │
│  │   - docker/build-push-action     │  │
│  │   - docker run (OpenAPI diff)    │  │
│  └──────────────────────────────────┘  │
│                ↓                        │
│  ┌──────────────────────────────────┐  │
│  │   Push to Container Registry     │  │
│  │   (ghcr.io)                      │  │
│  └──────────────────────────────────┘  │
└─────────────────────────────────────────┘
```

### Local Development (Developer Machine)
```
┌─────────────────────────────────────────┐
│     Developer Laptop                    │
│                                         │
│  ┌──────────────────────────────────┐  │
│  │   Docker OR Podman               │  │
│  │   (Auto-detected by scripts)     │  │
│  └──────────────────────────────────┘  │
│                ↓                        │
│  ┌──────────────────────────────────┐  │
│  │   Build Images Locally           │  │
│  │   ./scripts/build-all-images.sh  │  │
│  └──────────────────────────────────┘  │
│                ↓                        │
│  ┌──────────────────────────────────┐  │
│  │   Run with Compose               │  │
│  │   podman-compose up              │  │
│  │   OR                             │  │
│  │   docker-compose up              │  │
│  └──────────────────────────────────┘  │
└─────────────────────────────────────────┘
```

---

## 🚀 Usage

### For CI/CD (GitHub Actions)
No action required - automatically uses Docker.

### For Local Development

#### Option 1: Using Docker
```bash
# Build images
./scripts/build-all-images.sh

# Run services
docker-compose up -d

# Check status
docker ps
```

#### Option 2: Using Podman
```bash
# Build images
./scripts/build-all-images.sh

# Run services
podman-compose up -d

# Check status
podman ps
```

#### Option 3: Build and push to registry
```bash
# Set registry
export REGISTRY=your-registry.com
export TAG=v1.0.0

# Build all images
./scripts/build-all-images.sh

# Push to registry
./scripts/push-images.sh
```

---

## 🔍 Verification

### Check what's installed on your machine:
```bash
# Check Docker
docker --version
# Output: Docker version 24.0.7, build afdd53b

# Check Podman
podman --version
# Output: podman version 4.7.2

# Check what the scripts will use
if command -v podman &> /dev/null; then
    echo "Will use: podman"
elif command -v docker &> /dev/null; then
    echo "Will use: docker"
fi
```

### Check GitHub Actions:
```bash
# View CI workflow
cat .github/workflows/ci.yml | grep -A5 "docker run"

# View CD workflow
cat .github/workflows/cd-k8s-complete.yml | grep -A5 "docker/"
```

---

## 📝 Best Practices

### ✅ DO:
- ✅ Use Docker in CI/CD pipelines (GitHub Actions)
- ✅ Support both Docker and Podman in local scripts
- ✅ Use official GitHub Actions for Docker operations
- ✅ Use OCI-compatible image formats
- ✅ Tag images properly for multi-platform support

### ❌ DON'T:
- ❌ Hardcode `podman` in CI workflows
- ❌ Assume a specific tool is available
- ❌ Use Docker-specific features in Containerfiles
- ❌ Forget to test with both tools locally

---

## 🎯 Why This Strategy?

### CI/CD: Docker Only
1. **Pre-installed**: No setup time
2. **Native Support**: GitHub Actions optimized for Docker
3. **Caching**: Better layer caching with `docker/build-push-action`
4. **Reliability**: Well-tested in production

### Local: Docker OR Podman
1. **Flexibility**: Developers can use their preferred tool
2. **Security**: Podman offers rootless containers
3. **Compatibility**: Both are OCI-compliant
4. **No vendor lock-in**: Works with any OCI-compatible tool

---

## 🔄 Migration Path

If you need to switch tools:

### From Docker to Podman (Local)
```bash
# Install Podman
sudo apt-get install podman podman-compose

# Existing scripts work automatically
./scripts/build-all-images.sh  # Auto-detects Podman
```

### From Podman to Docker (Local)
```bash
# Install Docker
sudo apt-get install docker.io docker-compose

# Existing scripts work automatically
./scripts/build-all-images.sh  # Auto-detects Docker
```

### For CI/CD
**No migration needed** - Already using Docker in GitHub Actions.

---

## 📚 References

- **Docker Documentation**: https://docs.docker.com/
- **Podman Documentation**: https://docs.podman.io/
- **GitHub Actions Docker**: https://github.com/docker/build-push-action
- **OCI Specification**: https://opencontainers.org/

---

## ✅ Status

| Component | Tool | Status |
|-----------|------|--------|
| GitHub Actions CI | Docker | ✅ Fixed |
| GitHub Actions CD | Docker | ✅ Correct |
| Local Scripts | Docker/Podman | ✅ Auto-detect |
| Containerfiles | OCI-compatible | ✅ Works with both |
| Compose Files | Both | ✅ Compatible |

**Overall**: ✅ **Properly configured for production CI/CD and flexible local development**

---

**Last Updated**: December 23, 2025  
**Status**: ✅ All container tooling properly configured

