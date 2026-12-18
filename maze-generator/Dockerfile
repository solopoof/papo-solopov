FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B clean package

FROM eclipse-temurin:17-jre AS runtime
WORKDIR /app
COPY --from=build /app/target/maze-generator.jar ./maze-generator.jar
ENTRYPOINT ["java", "-jar", "/app/maze-generator.jar"]
