FROM gradle:jdk21-alpine AS builder

WORKDIR /app

COPY . .

RUN chmod +x ./gradlew

RUN ./gradlew bootJar --no-daemon

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY --from=builder /app/build/libs/*.jar AlertaAPI.jar

EXPOSE 9103

ENTRYPOINT ["java", "-jar", "AlertaAPI.jar"]
