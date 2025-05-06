# ── STAGE 1: build with Gradle ───────────────────────────────────────────
FROM gradle:8.4-jdk17 AS builder

WORKDIR /app

# copy only gradle wrapper & config first for better cache
COPY gradlew gradlew
COPY gradle gradle
COPY build.gradle settings.gradle ./

# download dependencies
RUN ./gradlew --no-daemon dependencies

# now copy the rest and build
COPY . .
RUN ./gradlew --no-daemon build -x test

# ── STAGE 2: runtime image ────────────────────────────────────────────────
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# copy fat-jar from builder
COPY --from=builder /app/build/libs/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java","-jar","app.jar"]
