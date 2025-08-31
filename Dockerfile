FROM eclipse-temurin:21-jdk-focal AS build
WORKDIR /workspace
FROM eclipse-temurin:21-jre-jammy
ARG JAR_FILE=build/libs/*.jar
WORKDIR /app
COPY ${JAR_FILE} app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]