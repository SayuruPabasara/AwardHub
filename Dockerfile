# ==============================================================================
# Stage 1: Build React + Vite Frontend
# ==============================================================================
FROM node:20-alpine AS frontend-build
WORKDIR /frontend

COPY awardhub-frontend/package.json awardhub-frontend/package-lock.json* ./
RUN npm ci

COPY awardhub-frontend/ ./
RUN npm run build

# ==============================================================================
# Stage 2: Build Spring Boot Fat JAR (with bundled SPA static assets)
# ==============================================================================
FROM maven:3.9-eclipse-temurin-17-alpine AS backend-build
WORKDIR /app

# Copy POM first to leverage Docker layer caching
COPY pom.xml ./
RUN mvn -B dependency:go-offline

# Copy backend source & bundle built frontend assets into Spring Boot static/
COPY src/ src/
COPY --from=frontend-build /frontend/dist/ src/main/resources/static/

RUN mvn -B package -DskipTests

# ==============================================================================
# Stage 3: Minimal Production Runtime
# ==============================================================================
FROM eclipse-temurin:17-jre-alpine AS runtime
WORKDIR /app

# Create writable directory for nominee document uploads (ephemeral on free tier)
RUN mkdir -p /tmp/awardhub-uploads

COPY --from=backend-build /app/target/*.jar app.jar

# Expose 8080 for local Docker runs and 10000 for Render's default PORT
EXPOSE 8080 10000

# Tune JVM heap for Render's 512 MB free-tier container
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -XX:+UseSerialGC -Djava.security.egd=file:/dev/./urandom"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]

