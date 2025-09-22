# syntax=docker/dockerfile:1.4

FROM maven:3.8.4-openjdk-17 AS builder

WORKDIR /app

COPY pom.xml .

RUN --mount=type=cache,target=/root/.m2 \
    mvn -B dependency:go-offline

COPY src src

RUN --mount=type=cache,target=/root/.m2 \
    mvn -B clean package -DskipTests

FROM openjdk:17-jdk-slim

WORKDIR /app

COPY --from=builder /app/target/*.jar order-service.jar

ENTRYPOINT ["java", "-jar", "order-service.jar"]