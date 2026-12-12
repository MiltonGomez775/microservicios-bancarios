# syntax=docker/dockerfile:1
# El contexto de construcción es la raíz del repositorio.
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
COPY clientes-service/build.gradle clientes-service/
COPY cuentas-service/build.gradle cuentas-service/
COPY clientes-service/src clientes-service/src
RUN --mount=type=cache,target=/root/.gradle,sharing=locked \
    sh gradlew :clientes-service:bootJar --no-daemon

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --no-create-home app
COPY --from=build /workspace/clientes-service/build/libs/*.jar app.jar
USER app
EXPOSE 8081
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
