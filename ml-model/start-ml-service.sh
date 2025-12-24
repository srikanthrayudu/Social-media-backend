#!/bin/bash

# ML Model Service Startup Script
# This script sets up and runs the FastAPI ML model service

set -e  # Exit on error

# Color codes for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  ML Model Service Startup${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

# Get the directory where the script is located
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
cd "$SCRIPT_DIR"

# Check if Python 3 is installed
if ! command -v python3 &> /dev/null; then
    echo -e "${RED}❌ Error: Python 3 is not installed${NC}"
    echo "Please install Python 3.10 or higher"
    exit 1
fi

PYTHON_VERSION=$(python3 --version | cut -d' ' -f2)
echo -e "${GREEN}✓ Python version: $PYTHON_VERSION${NC}"

# Check if virtual environment exists
if [ ! -d "venv" ]; then
    echo -e "${YELLOW}⚠ Virtual environment not found. Creating one...${NC}"
    python3 -m venv venv
    echo -e "${GREEN}✓ Virtual environment created${NC}"
else
    echo -e "${GREEN}✓ Virtual environment found${NC}"
fi

# Activate virtual environment
echo -e "${BLUE}Activating virtual environment...${NC}"
source venv/bin/activate

# Upgrade pip
echo -e "${BLUE}Upgrading pip...${NC}"
pip install --upgrade pip --quiet

# Install dependencies
echo -e "${BLUE}Installing dependencies...${NC}"
if [ -f "requirements.txt" ]; then
    # Install with PyTorch CPU-only to avoid huge downloads
    pip install --extra-index-url https://download.pytorch.org/whl/cpu -r requirements.txt
    echo -e "${GREEN}✓ Dependencies installed${NC}"
else
    echo -e "${RED}❌ Error: requirements.txt not found${NC}"
    exit 1
fi

# Check if main.py exists
if [ ! -f "main.py" ]; then
    echo -e "${RED}❌ Error: main.py not found${NC}"
    exit 1
fi

# Set environment variables
export PORT=${PORT:-5000}
export SKIP_DUMMY_TRAIN=${SKIP_DUMMY_TRAIN:-0}
export CORS_ALLOW_ORIGINS=${CORS_ALLOW_ORIGINS:-*}

echo ""
echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  Configuration${NC}"
echo -e "${BLUE}========================================${NC}"
echo -e "${GREEN}Port: $PORT${NC}"
echo -e "${GREEN}Skip Dummy Training: $SKIP_DUMMY_TRAIN${NC}"
echo -e "${GREEN}CORS Origins: $CORS_ALLOW_ORIGINS${NC}"
echo ""

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  Starting ML Model Service${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""
echo -e "${GREEN}Service will be available at:${NC}"
echo -e "${GREEN}  http://localhost:$PORT${NC}"
echo -e "${GREEN}  http://localhost:$PORT/docs (API Documentation)${NC}"
echo -e "${GREEN}  http://localhost:$PORT/health (Health Check)${NC}"
echo ""
echo -e "${YELLOW}Press Ctrl+C to stop the service${NC}"
echo ""

# Run the FastAPI application
python main.py

