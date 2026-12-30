# syntax=docker/dockerfile:1
FROM --platform=$BUILDPLATFORM maven:3.10.3-eclipse-temurin-25-alpine AS deps
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

FROM deps AS source
COPY src src

FROM source AS build
RUN mvn -B -q package -DskipTests && java -Djarmode=tools -jar target/app.jar extract --layers --destination extracted

FROM eclipse-temurin:25-jre-alpine
# Base image tags lag behind Alpine security fixes.
RUN apk upgrade --no-cache
WORKDIR /app
RUN addgroup -S app && adduser -S app -G app
COPY --from=build /app/extracted/dependencies/ ./
COPY --from=build /app/extracted/spring-boot-loader/ ./
COPY --from=build /app/extracted/snapshot-dependencies/ ./
COPY --from=build /app/extracted/application/ ./
USER app
EXPOSE 8080
HEALTHCHECK --interval=10s --timeout=3s --start-period=30s --retries=10 \
  CMD wget -qO- http://127.0.0.1:8080/actuator/health/readiness || exit 1
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
