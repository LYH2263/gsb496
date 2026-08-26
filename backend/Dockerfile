# syntax=docker/dockerfile:1.4
FROM maven:3.9.5-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml settings.xml ./
RUN --mount=type=cache,target=/root/.m2 \
    mvn -s settings.xml -B dependency:go-offline -DskipTests
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 \
    mvn -s settings.xml -B package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*
RUN mkdir -p /data/uploads
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
