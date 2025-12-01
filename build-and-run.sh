#!/bin/bash
echo "Building the JAR..."
./mvnw clean package -DskipTests
if [ $? -ne 0 ]; then
    echo "Build failed!"
    exit 1
fi
echo "Build successful. Starting Docker Compose..."
docker-compose up --build