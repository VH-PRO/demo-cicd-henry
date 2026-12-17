# Étape 1 : construction de l'application
FROM maven:3.9-eclipse-temurin-25 AS build

WORKDIR /app

COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B clean package -DskipTests

# Étape 2 : environnement d'exécution
FROM eclipse-temurin:25-jre-noble

WORKDIR /app

COPY --from=build /app/target/demo-cicd-*.jar app.jar

USER 1000:1000

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
