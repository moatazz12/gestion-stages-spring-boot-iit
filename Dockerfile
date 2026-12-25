# Étape 1 : Compilation Maven avec JDK 21
FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /app

COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B package -DskipTests

# Étape 2 : Image d'exécution légère avec JRE 21 Alpine et utilisateur non-root
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

RUN addgroup -S spring && adduser -S spring -G spring

COPY --from=builder /app/target/*.jar app.jar
RUN mkdir -p /app/uploads/livrables && chown -R spring:spring /app/app.jar /app/uploads

USER spring:spring

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
