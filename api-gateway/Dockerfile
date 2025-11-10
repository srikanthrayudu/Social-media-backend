# Build stage
FROM eclipse-temurin:25-jdk AS build

# Install Maven manually
ARG MAVEN_VERSION=3.9.9
ENV MAVEN_HOME=/opt/maven \
    MAVEN_CONFIG=/root/.m2
RUN apt-get update && apt-get install -y curl tar gzip && rm -rf /var/lib/apt/lists/* \
 && curl -fsSL https://archive.apache.org/dist/maven/maven-3/${MAVEN_VERSION}/binaries/apache-maven-${MAVEN_VERSION}-bin.tar.gz -o maven.tar.gz \
 && tar -xf maven.tar.gz -C /opt \
 && mv /opt/apache-maven-${MAVEN_VERSION} ${MAVEN_HOME} \
 && ln -s ${MAVEN_HOME}/bin/mvn /usr/bin/mvn \
 && rm maven.tar.gz

WORKDIR /app
COPY pom.xml .
# Pre-fetch dependencies for better build caching
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:25-jdk
WORKDIR /app
# Install curl for healthcheck
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*
COPY --from=build /app/target/*.jar app.jar

# Add flexible entrypoint script to use mounted JDK if present
RUN printf '#!/bin/sh\nif [ -d /opt/local-jdk-25 ]; then\n  export JAVA_HOME=/opt/local-jdk-25\n  export PATH="$JAVA_HOME/bin:$PATH"\nfi\nexec java -jar /app/app.jar\n' > /entrypoint.sh \
 && chmod +x /entrypoint.sh
EXPOSE 8080
ENTRYPOINT ["/entrypoint.sh"]
