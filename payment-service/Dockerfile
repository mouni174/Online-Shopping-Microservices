FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre-alpine-3.22
RUN apk add --no-cache curl
WORKDIR /app
COPY --from=build /workspace/target/*.jar app.jar
EXPOSE 8084
HEALTHCHECK --interval=20s --timeout=3s --start-period=60s --retries=5 CMD code=$(curl -sS -o /dev/null -w '%{http_code}' http://127.0.0.1:8084/api/payments/1); test "$code" = 200 -o "$code" = 404
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
