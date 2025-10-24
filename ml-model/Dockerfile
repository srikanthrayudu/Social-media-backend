# Simple Dockerfile for the FastAPI ML model
FROM python:3.12-slim

# Avoids prompts during package installs
ENV PYTHONDONTWRITEBYTECODE=1 \
    PYTHONUNBUFFERED=1

WORKDIR /app

# System dependencies (optional; can help with numpy/scipy/pytorch wheels)
RUN apt-get update && apt-get install -y --no-install-recommends \
    build-essential \
    && rm -rf /var/lib/apt/lists/*

# Install Python dependencies
COPY requirements.txt ./
RUN pip install --no-cache-dir -r requirements.txt

# Copy app code (entire context to include packages and data)
COPY . ./

EXPOSE 5000

# Allow port override via PORT env
ENV PORT=5000

CMD ["sh", "-c", "uvicorn main:app --host 0.0.0.0 --port ${PORT}"]
