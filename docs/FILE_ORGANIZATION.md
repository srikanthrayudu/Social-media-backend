# Project File Organization

This document describes the organized structure of the Social Media Backend project.

## 📁 Directory Structure

```
social-media-backend/
├── 📄 Root Files (Essential)
│   ├── build-and-run.sh          # Main build and deployment script
│   ├── docker-compose.yml         # Main Docker Compose configuration
│   ├── podman-compose.yml         # Main Podman Compose configuration
│   ├── podman-compose2.yml        # Alternative Podman Compose (pre-built JARs)
│   ├── pom.xml                    # Maven parent POM
│   └── README.md                  # Main project documentation
│
├── 📚 docs/
│   ├── README.md                  # Documentation index
│   ├── QUICK_START.md            # Quick start guide
│   ├── QUICK_REFERENCE.md        # Quick reference commands
│   ├── INFRA_QUICK_REF.md        # Infrastructure quick reference
│   │
│   ├── 📂 archive/                # Historical/status files
│   │   ├── COMPLETE_DOCKER_ANALYSIS.md
│   │   ├── CONFIG_CONSOLIDATION_COMPLETE.txt
│   │   ├── CONNECTIONS_READY.txt
│   │   ├── DOCKERFILE_SUMMARY.md
│   │   ├── DOCKER_SETUP_SUMMARY.md
│   │   ├── FINAL_SOLUTION_SUMMARY.txt
│   │   ├── INSTALL_POSTGRESQL_REQUIRED.txt
│   │   ├── LOCAL_CONFIG_FINAL_REPORT.txt
│   │   ├── LOCAL_INFRASTRUCTURE_CHECKLIST.txt
│   │   ├── LOG_ANALYSIS_*.txt/md
│   │   ├── MINIO_*.txt
│   │   ├── NATIVE_SETUP_CARD.txt
│   │   ├── POSTGRESQL_*.txt
│   │   ├── QUICK_START_*.txt
│   │   └── SETUP_COMPLETE.txt
│   │
│   ├── 📂 configuration/          # Configuration guides
│   │   ├── APPLICATION_CONFIG_GUIDE.md
│   │   ├── APPLICATION_PROPERTIES_VERIFIED.md
│   │   ├── CONFIG_FIX_SUMMARY.md
│   │   ├── CONFIG_QUICK_START.md
│   │   ├── CONTAINER_NETWORKING_EXPLAINED.md
│   │   ├── HOW_TO_VERIFY_ACTIVE_CONFIG.md
│   │   ├── MINIO_CONFIGURATION.md
│   │   ├── NETWORK_CONFIGURATION.md
│   │   ├── PORT_ALLOCATION.md
│   │   ├── RABBITMQ_CONFIGURATION.md
│   │   └── VERIFY_CONFIG_QUICK_GUIDE.txt
│   │
│   ├── 📂 setup/                  # Setup and deployment guides
│   │   ├── BUILD_AND_RUN_GUIDE.md
│   │   ├── INFRASTRUCTURE_SETUP_GUIDE.md
│   │   ├── LOCAL_DEVELOPMENT_GUIDE.md
│   │   ├── LOCAL_DEV_SETUP_COMPLETE.md
│   │   ├── NATIVE_LOCAL_GUIDE.md
│   │   ├── RUN_SERVICES_LOCALLY.md
│   │   └── STARTUP_SCRIPT_GUIDE.md
│   │
│   ├── 📂 troubleshooting/        # Troubleshooting guides
│   │   ├── FIX_POSTGRESQL_CONNECTION_ERROR.md
│   │   ├── JWT_SECRET_FIX.md
│   │   ├── MONGODB_CONNECTION_FIX.md
│   │   ├── NETWORK_FIX_QUICKREF.md
│   │   ├── NETWORK_FIX_SUMMARY.md
│   │   ├── SERVICES_STAY_RUNNING_FIX.md
│   │   └── TROUBLESHOOTING.md
│   │
│   ├── 📂 architecture/           # System architecture docs
│   ├── 📂 development/            # Development guides
│   ├── 📂 operations/             # Operations guides
│   └── 📂 migration/              # Migration guides
│
├── 🔧 scripts/
│   ├── setup-local-infra.sh       # Setup local infrastructure
│   ├── setup-minio.sh             # Setup MinIO
│   ├── setup-native-local.sh      # Setup native local environment
│   ├── install-postgresql.sh      # Install PostgreSQL
│   ├── fix-mongodb-connection.sh  # Fix MongoDB connection
│   ├── fix-postgresql.sh          # Fix PostgreSQL issues
│   ├── create-databases.sh        # Create databases
│   ├── diagnose-docker.sh         # Diagnose Docker issues
│   ├── check-active-config.sh     # Check active configuration
│   ├── preflight-check.sh         # Pre-flight checks
│   ├── test-app-connections.sh    # Test application connections
│   ├── test-network-isolation.sh  # Test network isolation
│   ├── verify-connections.sh      # Verify connections
│   ├── verify-minio.sh            # Verify MinIO setup
│   ├── rebuild-service.sh         # Rebuild a single service
│   ├── reload-idea-modules.sh     # Reload IntelliJ IDEA modules
│   ├── run-*.sh                   # Various run scripts
│   ├── start-*.sh                 # Various start scripts
│   └── stop-*.sh                  # Various stop scripts
│
├── ⚙️ config/
│   ├── docker-compose-infra.yml   # Infrastructure-only compose file
│   └── k8s-configmap-service-urls.yaml  # Kubernetes ConfigMap
│
├── 🏗️ Services/
│   ├── api-gateway/               # API Gateway service
│   ├── auth-service/              # Authentication service
│   ├── user-service/              # User management service
│   ├── media-service/             # Media storage service
│   ├── feed-service/              # Content feed service
│   ├── comment-service/           # Comment service
│   ├── social-graph-service/      # Social graph service
│   ├── messaging-service/         # Messaging service
│   └── ml-model/                  # ML recommendation model
│
├── 🚀 Deployment/
│   ├── argocd/                    # ArgoCD configurations
│   ├── helm/                      # Helm charts
│   ├── istio/                     # Istio service mesh configs
│   ├── k8s/                       # Kubernetes manifests
│   ├── quadlet/                   # Quadlet configurations
│   ├── terraform/                 # Terraform IaC
│   └── tofu/                      # OpenTofu IaC
│
└── 🧪 Testing/
    ├── postman/                   # Postman collections
    ├── content-generator-testing/ # Content generator tests
    └── content-viewer-testing/    # Content viewer tests
```

## 📋 File Categories

### Essential Root Files
Files that must remain in the root directory:
- **build-and-run.sh** - Main build and deployment script
- **docker-compose.yml** - Primary Docker Compose configuration
- **podman-compose.yml** - Primary Podman Compose configuration
- **podman-compose2.yml** - Alternative Podman Compose (uses pre-built JARs)
- **pom.xml** - Maven parent POM configuration
- **README.md** - Main project documentation
- **.env*** - Environment configuration files

### Documentation
All documentation is now organized under `docs/`:
- **Quick guides** - In the root of docs/
- **Configuration guides** - In docs/configuration/
- **Setup guides** - In docs/setup/
- **Troubleshooting guides** - In docs/troubleshooting/
- **Archive** - Historical files in docs/archive/

### Scripts
All executable scripts are organized under `scripts/`:
- Setup scripts (setup-*.sh)
- Fix scripts (fix-*.sh)
- Test/verification scripts (test-*.sh, verify-*.sh)
- Service management scripts (run-*.sh, start-*.sh, stop-*.sh)
- Diagnostic scripts (diagnose-*.sh, check-*.sh)

### Configuration
Additional configuration files are in `config/`:
- Alternative compose files
- Kubernetes ConfigMaps
- Other configuration artifacts

## 🔍 Finding Files

### Common Tasks

#### Starting the Application
```bash
./build-and-run.sh
```

#### Setup Infrastructure
```bash
./scripts/setup-local-infra.sh
```

#### View Documentation
```bash
# Main docs
cat README.md
cat docs/QUICK_START.md

# Setup guides
ls docs/setup/

# Troubleshooting
ls docs/troubleshooting/
```

#### Running Tests
```bash
./scripts/test-app-connections.sh
./scripts/verify-connections.sh
```

## 📝 Notes

- All Containerfile2 files have been removed (no longer needed)
- Scripts maintain backward compatibility with relative paths
- Documentation references have been preserved in archives
- Active development uses Dockerfile (not Containerfile2)

## 🔄 Migration

If you have scripts or documentation that reference old file locations, update them:

**Old:**
```bash
./setup-local-infra.sh
cat QUICK_START.md
```

**New:**
```bash
./scripts/setup-local-infra.sh
cat docs/QUICK_START.md
```

Main scripts in root (like `build-and-run.sh`) remain unchanged for convenience.

