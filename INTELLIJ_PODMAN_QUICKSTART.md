# 🚀 Quick Fix: IntelliJ + Podman Integration

## Problem
Can't see Podman containers in IntelliJ IDEA.

## Quick Solution (3 Steps)

### 1️⃣ Enable Podman Socket
```bash
systemctl --user enable --now podman.socket
```

### 2️⃣ Get Your Socket Path
```bash
echo "unix://$XDG_RUNTIME_DIR/podman/podman.sock"
```

Typical output: `unix:///run/user/1000/podman/podman.sock`

### 3️⃣ Configure IntelliJ IDEA

1. **File** → **Settings** → **Build, Execution, Deployment** → **Docker**
2. Click **`+`** button
3. Select **Unix socket**
4. Paste: `unix:///run/user/1000/podman/podman.sock` (use your actual path from step 2)
5. Click **OK**
6. Open **Services** panel (`Alt+8` or `View` → `Tool Windows` → `Services`)

---

## Automated Setup

Run this script to set everything up:

```bash
cd /home/srikanth-r/Desktop/social-media-backend
chmod +x setup-podman-intellij.sh
./setup-podman-intellij.sh
```

This will:
- ✅ Enable Podman socket
- ✅ Show you the exact path to use in IntelliJ
- ✅ Verify everything is working

---

## Verification

After configuration, check if it works:

```bash
# 1. Verify socket is running
systemctl --user status podman.socket

# 2. Check containers exist
podman ps

# 3. If no containers, start them
podman-compose up -d
```

In IntelliJ, press `Alt+8` to open Services panel. You should see:
- 📦 **Containers** (14 total when all services running)
- 🖼️ **Images**
- 💾 **Volumes**

---

## Common Issues

| Problem | Solution |
|---------|----------|
| "Cannot connect" | Run: `systemctl --user start podman.socket` |
| Socket not found | Run: `systemctl --user enable --now podman.socket` |
| No containers shown | Run: `podman-compose up -d` to start containers |
| "Permission denied" | Check socket permissions: `ls -la $XDG_RUNTIME_DIR/podman/` |
| **Connection OK but no containers** | **Right-click Docker in Services → Refresh** |

### 🔥 Connection Successful But No Containers?

If IntelliJ shows "Connection successful" but containers don't appear:

1. **Refresh:** Right-click on "Docker" in Services panel → **Refresh**
2. **Check filters:** Look for filter icon (funnel) in Services toolbar → disable all filters
3. **Restart:** File → Invalidate Caches / Restart
4. **See detailed fix:** [INTELLIJ_NO_CONTAINERS_FIX.md](./INTELLIJ_NO_CONTAINERS_FIX.md)

---

## Need More Help?

See the complete guide: **[INTELLIJ_PODMAN_SETUP.md](./INTELLIJ_PODMAN_SETUP.md)**

---

## Your Socket Path

**Most likely:** `unix:///run/user/1000/podman/podman.sock`

To find your exact path:
```bash
echo "unix://$XDG_RUNTIME_DIR/podman/podman.sock"
```

**Use this exact path in IntelliJ!** ✅

