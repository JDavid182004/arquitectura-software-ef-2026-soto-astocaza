FROM maven:3.9.11-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY maven-render-settings.xml /build/maven-settings.xml
RUN mvn -B -U -s /build/maven-settings.xml -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -B -U -s /build/maven-settings.xml -Dmaven.test.skip=true package
FROM eclipse-temurin:21-jre
RUN groupadd --system app && useradd --system --gid app app
WORKDIR /app
COPY --from=build /build/target/soporte-ef-1.0.0.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java","-XX:MaxRAMPercentage=60","-XX:ActiveProcessorCount=2","-jar","app.jar"]
