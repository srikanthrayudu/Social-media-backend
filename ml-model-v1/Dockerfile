FROM docker.io/library/eclipse-temurin:25-jre

# Set working directory
WORKDIR /app

# Install curl for health checks
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

# Copy the pre-built JAR file
COPY target/ml-model-v1-0.0.1-SNAPSHOT.jar app.jar

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:5000/health || exit 1

# Set JVM options with container-aware defaults
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -XX:+UseG1GC"

# Default to docker profile for container deployments
ENV SPRING_PROFILES_ACTIVE=docker

# Expose port (same as Python ml-model for compatibility)
EXPOSE 5000

# Handle graceful shutdown
STOPSIGNAL SIGTERM

# Run the application - use exec form to properly handle signals
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]

