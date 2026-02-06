# Use official Java 19 JDK
FROM eclipse-temurin:19-jdk

# Set working directory inside container
WORKDIR /app

# Copy Maven wrapper and pom.xml first
COPY mvnw pom.xml ./
COPY .mvn .mvn

# Make mvnw executable
RUN chmod +x mvnw

# Download dependencies (offline mode)
RUN ./mvnw dependency:go-offline -B

# Copy the source code
COPY src ./src

# Package the app (skip tests for faster build)
RUN ./mvnw package -DskipTests

# Expose port 8080 (your Spring Boot default)
EXPOSE 8080

# Run the jar
CMD ["java", "-jar", "target/bookmyservice-backend-0.0.1-SNAPSHOT.jar"]
