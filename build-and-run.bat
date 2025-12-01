@echo off
echo Building the JAR...
call mvnw.cmd clean package -DskipTests
if %errorlevel% neq 0 (
    echo Build failed!
    exit /b 1
)
echo Build successful. Starting Docker Compose...
docker-compose up --build
pause