# syntax=docker/dockerfile:1.7
# -----------------------------------------------------------------------------
# RelayForge backend: multi-stage build
#   build   : compiles with the project's Maven Wrapper and extracts Spring Boot layers
#   runtime : minimal JRE image running as an unprivileged user
# -----------------------------------------------------------------------------

FROM eclipse-temurin:21-jdk-noble AS build
WORKDIR /workspace

# Resolve dependencies first so they are cached independently of source changes.
COPY mvnw ./
COPY .mvn .mvn
COPY pom.xml ./
RUN chmod +x mvnw
# The Maven distribution (via the wrapper) and dependencies are cached in /root/.m2.
RUN --mount=type=cache,target=/root/.m2 ./mvnw -B -q dependency:go-offline

COPY src src
RUN --mount=type=cache,target=/root/.m2 ./mvnw -B -q package -DskipTests \
    && cp target/relayforge-backend-*.jar app.jar \
    && java -Djarmode=tools -jar app.jar extract --layers --launcher --destination extracted


FROM eclipse-temurin:21-jre-alpine AS runtime

RUN addgroup -S relayforge && adduser -S -G relayforge -H -s /sbin/nologin relayforge
WORKDIR /app

# Layers ordered from least to most frequently changing.
COPY --from=build --chown=relayforge:relayforge /workspace/extracted/dependencies/ ./
COPY --from=build --chown=relayforge:relayforge /workspace/extracted/spring-boot-loader/ ./
COPY --from=build --chown=relayforge:relayforge /workspace/extracted/snapshot-dependencies/ ./
COPY --from=build --chown=relayforge:relayforge /workspace/extracted/application/ ./

USER relayforge

ENV SPRING_PROFILES_ACTIVE=prod \
    SERVER_PORT=8080 \
    MANAGEMENT_SERVER_PORT=8081 \
    JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError -Duser.timezone=UTC"

EXPOSE 8080 8081

HEALTHCHECK --interval=15s --timeout=5s --start-period=60s --retries=5 \
    CMD wget -q -O /dev/null "http://127.0.0.1:${MANAGEMENT_SERVER_PORT}/actuator/health/readiness" || exit 1

ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
