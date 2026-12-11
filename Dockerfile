# Stage 1: Build classes and collect runtime dependencies
FROM maven:3.9.9-eclipse-temurin-17 AS builder
WORKDIR /app

COPY pom.xml .
RUN mvn -B dependency:go-offline || true

COPY src/main ./src/main
RUN mvn -B compile dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=target/dependency

# Stage 2: Lightweight JRE 17 runtime (fits comfortably within Render Free 512MB RAM)
FROM eclipse-temurin:17-jre
WORKDIR /app

COPY --from=builder /app/src/main/webapp ./src/main/webapp
COPY --from=builder /app/target/classes ./target/classes
COPY --from=builder /app/target/dependency ./target/dependency

ENV PORT=8080
EXPOSE 8080

ENTRYPOINT ["java", "-Xms64m", "-Xmx256m", "-cp", "target/classes:target/dependency/*", "com.demo.AppServer"]
