# Étape 1 : Construction avec Gradle
FROM gradle:8.4-jdk17 AS builder

WORKDIR /app

COPY . .

RUN ./gradlew build -x test

FROM openjdk:17-jdk-slim

WORKDIR /app

COPY --from=builder /app/build/libs/*.jar app.jar

RUN java -version

EXPOSE 8080

# Point d'entrée pour l'application Java
ENTRYPOINT ["java", "-jar", "app.jar"]
