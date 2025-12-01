# Skintrades API

Este proyecto es una API REST de Spring Boot para la aplicación Skintrades, con PostgreSQL como base de datos.

## Requisitos
- Docker y Docker Compose instalados.
- Java 17 (opcional, ya que el JAR está incluido).

## Cómo ejecutar
1. Extrae el archivo `skintrades-api.tar.gz`.
2. Navega al directorio extraído (`api/`).
3. Ejecuta el script correspondiente:
   - **Linux/Mac**: `./build-and-run.sh`
   - **Windows**: `build-and-run.bat`

Esto construirá el JAR (si es necesario) y levantará los contenedores Docker.

## Servicios
- **API**: http://localhost:8080
- **Base de datos**: localhost:5432 (usuario: skintrades, password: password, db: skintrades)

## Notas
- El volumen de PostgreSQL es externo (`postgres_data`). Si no existe, créalo con: `docker volume create postgres_data`
- Para restaurar datos desde backup: `docker run --rm -v postgres_data:/data -v "$(pwd -W):/backup" alpine tar xzf /backup/postgres_backup.tar.gz -C /data`

## Desarrollo
- Para modificar el código: `./mvnw clean compile`
- Para ejecutar localmente: `./mvnw spring-boot:run` (requiere DB local)