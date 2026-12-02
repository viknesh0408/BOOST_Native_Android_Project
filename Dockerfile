# Multi-stage build for BOOST Classic Multiplayer Backend
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app

# Copy backend project
COPY backend/pom.xml ./
COPY backend/src ./src

# Build JAR package (skip unit tests for fast Docker build)
RUN apk add --no-cache maven && mvn clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
COPY BOOST-Classic-debug.apk /app/boost-latest.apk

# Render/Railway sets the PORT environment variable dynamically
ENV PORT=8085
EXPOSE 8085

ENTRYPOINT ["java", "-jar", "app.jar"]
