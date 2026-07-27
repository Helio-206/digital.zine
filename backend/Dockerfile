# ============================================================================
# Stage 1 - Build (Maven + JDK 21)
# ============================================================================
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Cache dependencies before copying sources
COPY pom.xml .
RUN mvn -q dependency:go-offline

COPY src ./src
RUN mvn -q package -DskipTests

# ============================================================================
# Stage 2 - Runtime (JRE 21 only)
# ============================================================================
FROM eclipse-temurin:21-jre
WORKDIR /app

# Native tools for flipbook generation: pdftoppm (poppler-utils) + cwebp (webp)
RUN apt-get update \
    && apt-get install -y --no-install-recommends poppler-utils webp \
    && rm -rf /var/lib/apt/lists/*

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
