FROM openjdk:17-jdk-slim AS build

WORKDIR /app

# Copie des fichiers Maven
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

# Téléchargement des dépendances
RUN chmod +x mvnw
RUN ./mvnw dependency:go-offline -B

# Copie du code source
COPY src src

# Construction de l'application
RUN ./mvnw package -DskipTests

# Image d'exécution
FROM openjdk:17-jdk-slim

WORKDIR /app

# Copie du JAR depuis l'étape de build
COPY --from=build /app/target/*.jar app.jar

# Exposition du port
EXPOSE 8081

# Commande de démarrage
ENTRYPOINT ["java", "-jar", "app.jar"]