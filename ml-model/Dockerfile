# syntax=docker/dockerfile:1
# Python ML Model Service
FROM docker.io/library/python:3.11-slim

WORKDIR /app

# Install curl for healthcheck
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

# Install dependencies
COPY requirements.txt .
# Use CPU-only PyTorch wheels to keep the image small and builds fast
RUN pip install --no-cache-dir --extra-index-url https://download.pytorch.org/whl/cpu -r requirements.txt

# Copy application code
COPY . .

# Expose the port
EXPOSE 5000

# Handle graceful shutdown
STOPSIGNAL SIGTERM

# Run the application - use exec to properly handle signals
ENTRYPOINT ["sh", "-c", "exec python main.py"]
