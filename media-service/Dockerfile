# Multi-stage build for Media Service
FROM maven:3.9-amazoncorretto-25 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -e -DskipTests=true clean package

FROM amazoncorretto:25 AS runtime
ENV TZ=UTC \
    JAVA_OPTS="" \
    SPRING_PROFILES_ACTIVE=prod
WORKDIR /app
RUN yum install -y shadow-utils && \
    useradd -r -u 1001 -g root spring && \
    chown -R spring:root /app
COPY --from=build /workspace/target/*-SNAPSHOT.jar /app/app.jar
EXPOSE 8080
USER spring
ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar /app/app.jar"]
