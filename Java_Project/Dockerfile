# Build Stage
FROM maven:3.9.6-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Runtime Stage (Lightweight JRE)
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=builder /app/target/gearshare-p2p-app-1.0.0.jar app.jar
COPY src/main/resources/web ./src/main/resources/web

# Cloud port configuration
ENV PORT=8080
EXPOSE 8080

CMD ["java", "-Djava.awt.headless=true", "-jar", "app.jar"]
