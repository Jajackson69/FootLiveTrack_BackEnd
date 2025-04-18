FROM gradle:8.4-jdk17 AS builder
WORKDIR /app
COPY . .
RUN ./gradlew build -x test

FROM gradle:8.4-jdk17
WORKDIR /app
RUN apt-get update && apt-get install -y wget apt-transport-https software-properties-common
RUN wget -q "https://packages.microsoft.com/config/ubuntu/20.04/prod.list" -O /etc/apt/sources.list.d/microsoft-prod.list
RUN wget -q "https://packages.microsoft.com/keys/microsoft.asc" -O- | apt-key add -
RUN apt-get update && apt-get install -y powershell

COPY . .
RUN ./gradlew build -x test

FROM openjdk:17-jdk-slim
WORKDIR /app
COPY --from=builder /app/build/libs/*.jar app.jar

RUN java -version

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
