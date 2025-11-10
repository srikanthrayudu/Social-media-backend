# Build stage
FROM eclipse-temurin:25-jdk AS build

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
# Copy Maven wrapper for consistency (though we manually installed Maven, allows wrapper config usage)
COPY .mvn/ .mvn
COPY mvnw pom.xml ./
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:25-jdk
WORKDIR /app
# Install wget for healthcheck
RUN apt-get update && apt-get install -y wget && rm -rf /var/lib/apt/lists/*

COPY --from=build /app/target/*.jar app.jar

RUN printf '#!/bin/sh\nif [ -d /opt/local-jdk-25 ]; then\n  export JAVA_HOME=/opt/local-jdk-25\n  export PATH="$JAVA_HOME/bin:$PATH"\nfi\nexec java -jar /app/app.jar\n' > /entrypoint.sh \
 && chmod +x /entrypoint.sh

HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8087/actuator/health || exit 1

EXPOSE 8087
ENTRYPOINT ["/entrypoint.sh"]
