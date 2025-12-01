# Scripts Directory

This directory contains all build and deployment scripts for the Social Media Backend platform.

## 📝 Available Scripts

| Script | Purpose | Safety Level |
|--------|---------|--------------|
| `quick-start.sh` | One-command setup (build + run) | 🟢 Safe |
| `build-all-services.sh` | Build all services locally | 🟢 Safe |
| `run-docker.sh` | Build Docker images and start services | 🟢 Safe |
| `stop-docker.sh` | Stop all containers | 🟢 Safe |
| `clear-volumes.sh` | Clear this project's volumes | 🟡 Caution |
| `clean-docker.sh` | Clean ALL Docker resources | 🔴 Danger |

## 🚀 Quick Start

For first-time setup:
```bash
cd /home/srikanth-r/Desktop/social-media-backend
./scripts/quick-start.sh
```

## 📚 Documentation

- **[SCRIPTS_GUIDE.md](SCRIPTS_GUIDE.md)** - Detailed usage guide for each script
- **[SCRIPTS_CLEANUP_COMPLETE.md](SCRIPTS_CLEANUP_COMPLETE.md)** - History and cleanup report

## ⚠️ Important Notes

- All scripts **automatically change to the project root directory**
- You can run scripts from **anywhere** using the path: `./scripts/script-name.sh`
- Scripts are now location-independent and will always find the correct directories
- Make sure scripts are executable: `chmod +x scripts/*.sh`

## 🔄 Common Workflows

### Daily Development
```bash
# Make code changes, then:
./scripts/build-all-services.sh
./scripts/run-docker.sh
```

### Stop Working
```bash
./scripts/stop-docker.sh
```

### Fresh Start (This Project)
```bash
./scripts/clear-volumes.sh
./scripts/quick-start.sh
```

### Nuclear Reset (All Docker)
```bash
./scripts/clean-docker.sh  # ⚠️ Affects ALL projects!
./scripts/quick-start.sh
```

## 🎯 Script Details

### build-all-services.sh
Builds all 7 microservices using Maven:
- eureka-server
- api-gateway
- auth-service
- user-service
- media-service
- feed-service
- messaging-service

### quick-start.sh
Combines build and run in one command. Best for first-time setup.

### run-docker.sh
Checks prerequisites, builds Docker images, and starts all services via docker-compose.

### stop-docker.sh
Gracefully stops all running containers for this project.

### clear-volumes.sh
⚠️ **Warning**: Deletes all data!
- PostgreSQL databases
- MongoDB data
- Redis cache
- MinIO storage

### clean-docker.sh
🚨 **Extreme Warning**: System-wide operation!
- Removes ALL Docker containers
- Removes ALL Docker images
- Removes ALL volumes (optional)
- Affects ALL projects on your machine

## 📞 Support

For issues or questions, refer to:
- [Project README](../README.md)
- [SCRIPTS_GUIDE.md](SCRIPTS_GUIDE.md)
- [Main Documentation](../docs/README.md)

