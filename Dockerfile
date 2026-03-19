# Multi-stage Dockerfile to build and run the Spring Boot application
# Build stage: compile the project and produce the fat jar
FROM maven:3.9.4-eclipse-temurin-17 AS build
WORKDIR /workspace/app

# Copy only Maven config first to leverage layer cache
COPY pom.xml mvnw ./
COPY .mvn .mvn

# Copy sources
COPY src ./src

# Make mvnw executable if present
RUN if [ -f mvnw ]; then chmod +x mvnw; fi

# Build the application (skip tests to speed up local builds)
RUN mvn -B -DskipTests package

# Run stage: use a lightweight JRE image
FROM eclipse-temurin:17-jre
LABEL org.opencontainers.image.source="local"
WORKDIR /app

# Copy the built jar from the build stage. Adjust pattern if your artifactId/version differ.
COPY --from=build /workspace/app/target/*.jar app.jar

# Expose the port used by the Spring Boot application
EXPOSE 8080

# Default JVM options (override at runtime with -e JAVA_OPTS="...")
ENV JAVA_OPTS="-Xms128m -Xmx512m"

# Run the application
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]