
# Stage 1: Build Spring Boot application
FROM maven:3.9.9-eclipse-temurin-17 AS build

WORKDIR /workspace

COPY pom.xml .
COPY src ./src

RUN mvn -B -DskipTests package


# Stage 2: Lightweight Alpine Java runtime
FROM eclipse-temurin:17-jre-alpine

# Update Alpine packages and create a non-root user
RUN apk upgrade --no-cache \
    && addgroup -S appgroup \
    && adduser -S -D -H -u 10001 -G appgroup appuser

WORKDIR /app

# Copy application JAR with correct ownership
COPY --from=build --chown=appuser:appgroup /workspace/target/*.jar app.jar

# Run as non-root user
USER 10001

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
