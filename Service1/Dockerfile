# --- Build Stage ----
FROM maven:3.9.11-amazoncorretto-17-alpine AS build-stage

# Cache layer (dependencies),
WORKDIR /build
COPY pom.xml .

# Pre-download dependencies to build later
# -B : dont prompt for user input
RUN mvn dependency:go-offline -B

COPY . .

# Build the project 
RUN mvn clean package -DskipTests

# --- Run Stage ---
FROM amazoncorretto:17-alpine AS runtime
WORKDIR /app

COPY --from=build-stage /build/target/number-processor-*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java -jar /app/app.jar"]