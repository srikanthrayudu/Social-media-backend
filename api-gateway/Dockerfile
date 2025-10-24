# Multi-stage build for API Gateway
# Using Java 25 for build/runtime to match project source compatibility
FROM maven:3.9-amazoncorretto-25 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
# Build with Java 25 source compatibility
RUN mvn -e -DskipTests=true clean package

FROM amazoncorretto:25 AS runtime
ENV TZ=UTC \
    JAVA_OPTS="" \
    SPRING_PROFILES_ACTIVE=docker
WORKDIR /app
RUN yum install -y shadow-utils && \
    useradd -r -u 1001 -g root spring && \
    chown -R spring:root /app
COPY --from=build /workspace/target/*-SNAPSHOT.jar /app/app.jar
EXPOSE 8080
USER spring
ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar /app/app.jar"]
