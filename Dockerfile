# syntax=docker/dockerfile:1
# Ek hi Dockerfile sab services ke liye. SERVICE naam docker-compose.yml se aata hai.

FROM maven:3.9-eclipse-temurin-21 AS build
ARG SERVICE
WORKDIR /app
COPY ${SERVICE}/pom.xml .
COPY ${SERVICE}/src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -q -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
ENV JAVA_TOOL_OPTIONS="-Xmx256m"
ENTRYPOINT ["java", "-jar", "app.jar"]
