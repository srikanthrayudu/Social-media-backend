# Build and run api-gateway with Java 25

# ---- Build stage ----
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /workspace

# Copy only gateway module to keep context small
COPY pom.xml /workspace/pom.xml
COPY src /workspace/src

# Build
RUN mvn -f /workspace/pom.xml -DskipTests package

# ---- Run stage ----
FROM eclipse-temurin:25-jre
WORKDIR /app

# Install curl for health checks
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

COPY --from=build /workspace/target/api-gateway-*.jar /app/app.jar

EXPOSE 8080
ENV JAVA_OPTS=""
CMD ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]

