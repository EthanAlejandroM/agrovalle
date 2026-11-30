# El Dockerfile se queda en la raíz porque Render construye la imagen con
# ./Dockerfile y el repositorio completo como contexto; el código del backend
# está en backend/.

# ETAPA 1: compilar
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY backend/pom.xml .
COPY backend/src ./src
RUN mvn -q -DskipTests package

# ETAPA 2: ejecutar
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/agrovalle-connect-1.0-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
