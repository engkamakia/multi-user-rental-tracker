# Stage 1: Build the application using Maven and Java 21
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

# Copy Maven configuration
COPY pom.xml .

# Download project dependencies
RUN mvn -B dependency:go-offline

# Copy application source code
COPY src ./src

# Compile, test and package the application
# Also copy runtime dependencies
RUN mvn -B clean package dependency:copy-dependencies -DincludeScope=runtime


# Stage 2: Run the application using Java 21
FROM eclipse-temurin:21-jre

# Copy compiled classes and dependencies
COPY --from=build /app/target/classes /app/classes
COPY --from=build /app/target/dependency /app/dependency

# SQLite will create its database in this directory
WORKDIR /data

# This directory will hold persistent application data
VOLUME ["/data"]

# Start the Rental Tracker
CMD ["java", "-cp", "/app/classes:/app/dependency/*", "com.rentaltracker.Main"]
