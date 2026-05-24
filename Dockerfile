# Multi-stage build for Seckill Application

# Stage 1: Build
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Runtime
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/seckill-app.jar app.jar

# Install Redis client for health check
RUN apk add --no-cache redis

# Expose port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
  CMD redis-cli -h redis ping || exit 1

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]