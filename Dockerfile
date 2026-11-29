# ---- Etapa 1: construir el .jar ----
FROM eclipse-temurin:21-jdk AS construir
WORKDIR /app
COPY . .

# Arregla el formato de gradlew si se editó en Windows y le da permiso de ejecución
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew
RUN ./gradlew bootJar --no-daemon

# ---- Etapa 2: ejecutar ----
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=construir /app/build/libs/*.jar app.jar

# Credenciales de Neon (la API las lee de este archivo, igual que en tu computador)
COPY --from=construir /app/.env .env

# Render indica el puerto en la variable PORT
CMD ["sh", "-c", "java -XX:MaxRAMPercentage=75 -Dserver.port=${PORT:-8080} -jar app.jar"]