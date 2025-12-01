# Podman guide (Linux)

This repo ships a `docker-compose.yml`. Podman can run it in 2 main ways:

1. **podman-compose** (closest to Docker Compose; best for dev)
2. **Quadlet (systemd)** (best for always-on services / autostart)

---

## Ubuntu notes (recommended)

For Ubuntu, rootless Podman + systemd user units is the smoothest setup.

Install:

```bash
sudo apt-get update
sudo apt-get install -y podman
```

Optional but recommended:

```bash
sudo apt-get install -y podman-compose
```

(If Ubuntu’s package for `podman-compose` is too old on your version, `pipx install podman-compose` works well.)

---

## Option A: podman-compose (recommended for dev)

### 1) Install

- Fedora/RHEL:
  - `sudo dnf install -y podman podman-compose`
- Ubuntu/Debian:
  - `sudo apt-get update && sudo apt-get install -y podman podman-compose`
  - If your distro package is old: `pipx install podman-compose`

### 2) Run

```bash
./run-podman-compose.sh
```

Stop:

```bash
./stop-podman-compose.sh
```

### Notes

- Rootless Podman is recommended. Ports in `compose.podman.override.yml` explicitly bind to `0.0.0.0`.
- Named volumes (like `postgres-auth-data:`) work well in rootless mode.
- If you start using **bind mounts** (host paths), add `:Z` (SELinux) on Fedora/RHEL.

---

## Option B: Quadlet (systemd-native, production-like)

This repo includes Quadlet units under `quadlet/`.

### Install the units (user/rootless)

```bash
./install-quadlet-user.sh
systemctl --user daemon-reload
```

### Start/stop

Start everything:

```bash
systemctl --user start social-backend.target
```

Enable autostart (on user login):

```bash
systemctl --user enable social-backend.target
```

Stop:

```bash
systemctl --user stop social-backend.target
```

### Logs

```bash
journalctl --user -u social-api-gateway.service -f
```

### Troubleshooting

- If `systemctl --user` commands fail, ensure your user session has a running user manager:
  - `loginctl enable-linger $USER` (keeps user services running without an active login session)
- If ports are already in use, stop old Docker containers/services first.
