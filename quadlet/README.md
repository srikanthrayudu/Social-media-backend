# Quadlet (Podman + systemd)

This folder contains **Quadlet** units to run the stack via systemd.

Quadlet files are "source" units read by systemd and translated into regular `.service` units.

## Install (rootless / user services)

```bash
mkdir -p ~/.config/containers/systemd
cp -r quadlet/* ~/.config/containers/systemd/
systemctl --user daemon-reload
```

## Start everything

```bash
systemctl --user start social-backend.target
```

Enable auto-start on login:

```bash
systemctl --user enable social-backend.target
```

Check status:

```bash
systemctl --user status social-backend.target
systemctl --user list-units 'social-*.service'
```

Logs:

```bash
journalctl --user -u social-api-gateway.service -f
```

## Stop everything

```bash
systemctl --user stop social-backend.target
```

## Notes

- Images for app services are built locally by Quadlet using the `Build=` directive.
- Named volumes are created and managed by Podman.
- Services are ordered with systemd dependencies (datastores -> eureka -> api gateway -> services).

