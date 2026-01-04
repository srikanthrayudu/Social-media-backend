FROM docker.io/library/eclipse-temurin:25-jre

# Set working directory
WORKDIR /app

# Install curl for health checks and ffmpeg for video processing
RUN apt-get update && apt-get install -y curl ffmpeg && rm -rf /var/lib/apt/lists/*

# Copy the pre-built JAR file
COPY target/media-service-0.0.1-SNAPSHOT.jar app.jar

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8082/actuator/health || exit 1

# Set JVM options with container-aware defaults and Java 25 preview features
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -XX:+UseZGC -XX:+ZGenerational --enable-preview -Dspring.threads.virtual.enabled=true"

# Default to docker profile for container deployments
ENV SPRING_PROFILES_ACTIVE=docker

# Expose port
EXPOSE 8082

# Handle graceful shutdown
STOPSIGNAL SIGTERM

# Run the application - use exec form to properly handle signals
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
