# Construcción en dos etapas (ADR-005).
# Etapa 1: compila con Maven y el JDK completo. No llega a la imagen final.
FROM maven:3.9-eclipse-temurin-17 AS construccion
WORKDIR /fuente
COPY pom.xml .
COPY src ./src
# La caché de ~/.m2 se reutiliza entre construcciones (BuildKit), así no se descarga todo cada vez.
RUN --mount=type=cache,target=/root/.m2 mvn -B -q -DskipTests package && cp target/*.jar /fuente/app.jar

# Etapa 2: solo el JRE y el .jar. Corre con un usuario sin privilegios.
FROM eclipse-temurin:17-jre-alpine
RUN addgroup -S sic && adduser -S sic -G sic
WORKDIR /app
COPY --from=construccion /fuente/app.jar app.jar
USER sic
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
