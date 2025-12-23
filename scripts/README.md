# Scripts Directory

This directory contains all operational scripts organized by function.

## Structure

- **`build/`** - Scripts for building services and containers
- **`deploy/`** - Scripts for deploying and starting services
- **`test/`** - Scripts for testing and validation
- **`maintenance/`** - Scripts for system maintenance and fixes

## Usage

All scripts should be run from the project root directory:

```bash
# Build
./scripts/build/build-all-services.sh

# Deploy
./scripts/deploy/start-all-services-direct.sh

# Test
./scripts/test/test-backend.sh

# Maintenance
./scripts/maintenance/cleanup-podman.sh
```

## Categories

### Build Scripts
Build and compile services into containers or JAR files.

### Deployment Scripts
Start, stop, and manage running services.

### Test Scripts
Validate functionality, health, and integration.

### Maintenance Scripts
Clean up resources, fix issues, and maintain system health.
