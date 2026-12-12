# Artefacto p�blico generado por GitHub Actions tras aprobar todas las pruebas.
# Para compilar �ntegramente desde fuentes: docker build -f Dockerfile.fuentes .
FROM eclipse-temurin:21-jre
RUN groupadd --system app && useradd --system --gid app app
WORKDIR /app
ADD https://github.com/JDavid182004/arquitectura-software-ef-2026-soto-astocaza/releases/download/render-runtime-v1/soporte-ef-1.0.0.jar /app/app.jar
RUN chmod 644 /app/app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java","-XX:MaxRAMPercentage=60","-XX:ActiveProcessorCount=2","-jar","app.jar"]
