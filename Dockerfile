# Dockerfile for Spring Boot Application (SDM)
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/sdm-1.0.0.jar sdm.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "sdm.jar"]
