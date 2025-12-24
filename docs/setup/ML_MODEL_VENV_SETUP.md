# ✅ ML Model Virtual Environment Setup

## Summary

The `run-local-complete.sh` script now properly manages the ML model service using a Python virtual environment (venv).

## What Changed

### 1. ✅ Virtual Environment Creation
During the build phase, the script:
- Creates a Python virtual environment in `ml-model/venv` if it doesn't exist
- Activates the venv
- Installs all requirements from `requirements.txt` inside the venv
- Deactivates after installation

### 2. ✅ Virtual Environment Usage at Runtime
When starting the ML model service:
- Activates the virtual environment
- Runs `python main.py` from within the venv
- All dependencies are isolated in the venv

### 3. ✅ Proper Process Cleanup
When stopping services:
- Kills processes by pattern matching (`ml-model.*main.py`)
- Also kills `python.*main.py` to catch venv Python processes
- Ensures clean shutdown

## How It Works

### Build Phase
```bash
./run-local-complete.sh build
```

**What happens:**
1. Builds all Java services with Maven
2. Navigates to `ml-model/` directory
3. Creates `venv/` if not exists: `python3 -m venv venv`
4. Activates venv: `source venv/bin/activate`
5. Installs dependencies: `pip install -r requirements.txt`
6. Deactivates venv: `deactivate`

**Output:**
```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
  Building Services
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

ℹ Building all Java services with Maven...
Running: mvn clean install -DskipTests

[Maven build output...]

✓ All Java services built successfully

ℹ Setting up ML model Python environment...
ℹ Creating Python virtual environment for ML model...
✓ Virtual environment created
ℹ Installing Python dependencies in virtual environment...
✓ ML model dependencies installed in venv
```

### Start Phase
```bash
./run-local-complete.sh services
```

**When starting ML model:**
```
┌─────────────────────────────────────────────────────────────┐
│  Starting: ml-model (Port: 5000)
└─────────────────────────────────────────────────────────────┘

Command: source venv/bin/activate && python main.py
Log: /home/user/logs/local/ml-model.log

Process started (PID: 12345) using virtual environment

⏳ Waiting for health check...
   ......
   ✓ Health check passed after 12s

✓✓✓ ml-model is HEALTHY and RUNNING on port 5000 ✓✓✓
```

### Stop Phase
```bash
./run-local-complete.sh stop-services
```

**What happens:**
1. Stops all PIDs from `logs/local/pids.txt`
2. Kills Spring Boot processes
3. Kills ML model processes (both patterns):
   - `pkill -f "ml-model.*main.py"`
   - `pkill -f "python.*main.py"`
4. Verifies port 5000 is free

## Directory Structure

```
ml-model/
├── venv/                    ← Virtual environment (auto-created)
│   ├── bin/
│   │   ├── activate        ← Activation script
│   │   ├── python          ← Python interpreter
│   │   └── pip             ← Package manager
│   ├── lib/
│   │   └── python3.12/
│   │       └── site-packages/  ← All dependencies installed here
│   └── ...
├── requirements.txt         ← Dependencies list
├── main.py                  ← Entry point
└── ...
```

## Dependencies Installed in venv

From `ml-model/requirements.txt`:
```
fastapi
uvicorn[standard]
torch==2.5.1+cpu
numpy
pydantic
python-multipart==0.0.6
```

All these are installed **only** in the virtual environment, not system-wide.

## Benefits

### 1. ✅ Isolation
- ML model dependencies don't conflict with system Python packages
- Different projects can have different dependency versions
- Clean separation between services

### 2. ✅ Reproducibility
- Same environment every time
- Easy to recreate on different machines
- Consistent behavior across deployments

### 3. ✅ No System Pollution
- System Python remains clean
- No need for sudo to install packages
- Easy to delete and recreate

### 4. ✅ Version Control
- `requirements.txt` tracks all dependencies
- Can pin specific versions (e.g., `torch==2.5.1+cpu`)
- Easy to audit what's installed

## Commands

### Full Workflow
```bash
# 1. Build (creates venv and installs deps)
./run-local-complete.sh build

# 2. Start everything
./run-local-complete.sh start

# Or start just ML model after infrastructure is up
./run-local-complete.sh services
```

### Development Workflow
```bash
# Stop ML model to make changes
./run-local-complete.sh stop-services

# Manually activate venv to test changes
cd ml-model
source venv/bin/activate
python main.py  # Test manually

# Or restart through script
./run-local-complete.sh services
```

### Rebuild venv
```bash
# Remove existing venv
rm -rf ml-model/venv

# Rebuild
./run-local-complete.sh build
```

## Manual venv Management

### Activate venv manually:
```bash
cd ml-model
source venv/bin/activate
```

### Install additional packages:
```bash
cd ml-model
source venv/bin/activate
pip install some-package
pip freeze > requirements.txt  # Update requirements
deactivate
```

### Run ML model manually:
```bash
cd ml-model
source venv/bin/activate
python main.py
# Service starts on http://localhost:5000
```

### Deactivate venv:
```bash
deactivate
```

## Troubleshooting

### venv not found error
```
Virtual environment not found! Run build first.
```

**Solution:**
```bash
./run-local-complete.sh build
```

### Dependencies not installed
**Check installation log:**
```bash
cat logs/local/ml-model-install.log
```

**Manually reinstall:**
```bash
cd ml-model
source venv/bin/activate
pip install -r requirements.txt
deactivate
```

### Python version mismatch
**Check Python version in venv:**
```bash
cd ml-model
source venv/bin/activate
python --version  # Should be Python 3.12+
deactivate
```

**Recreate venv with specific Python:**
```bash
rm -rf ml-model/venv
python3.12 -m venv ml-model/venv
./run-local-complete.sh build
```

### Port 5000 already in use
**Find and kill process:**
```bash
lsof -i :5000
kill -9 $(lsof -t -i:5000)
```

### ML model won't start
**Check logs:**
```bash
tail -f logs/local/ml-model.log
```

**Common issues:**
- Missing dependencies: Rebuild venv
- Port conflict: Stop other services on 5000
- Python version: Use Python 3.8+

## Comparison: venv vs System Python

### With venv (Current Implementation) ✅
```bash
ml-model/venv/bin/python main.py
```
- ✅ Isolated dependencies
- ✅ No conflicts with system packages
- ✅ Easy to recreate
- ✅ Version controlled (requirements.txt)
- ✅ No sudo needed

### Without venv (Previous Implementation) ❌
```bash
python3 main.py
```
- ❌ Uses system Python
- ❌ Dependencies installed globally
- ❌ Potential conflicts
- ❌ Needs sudo for some packages
- ❌ Harder to track dependencies

## Integration with Script

The script automatically handles:

1. **Build time**: Creates venv, installs deps
2. **Start time**: Activates venv, runs service
3. **Stop time**: Kills venv Python processes
4. **Status**: Shows ML model status on port 5000

No manual intervention needed! Just run:
```bash
./run-local-complete.sh
```

And everything is handled automatically! 🚀

