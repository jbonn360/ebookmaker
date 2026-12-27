FROM maven:3.9.9-eclipse-temurin-11 AS build
WORKDIR /build
COPY pom.xml .
COPY src/main src/main
COPY deployment/lightsail/application.properties src/main/resources/application.properties
RUN mvn -B -Dmaven.test.skip=true package

FROM eclipse-temurin:11-jre-jammy
WORKDIR /app
COPY --from=build /build/target/ebookmaker-0.0.1-SNAPSHOT.jar /app/ebookmaker.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=65.0", "-jar", "/app/ebookmaker.jar"]
