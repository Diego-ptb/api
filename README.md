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

## Pruebas Unitarias

### Ejemplo de Test Unitario para PublicController

A continuación, se muestra un ejemplo de test unitario para el endpoint `GET /` del `PublicController`, que devuelve estadísticas de la base de datos. Este test utiliza JUnit 5 y Mockito para mockear los repositorios.

```java
package com.skintrades.api.infrastructure.controller;

import com.skintrades.api.domain.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PublicControllerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ListingRepository listingRepository;

    @Mock
    private SkinRepository skinRepository;

    @Mock
    private CrateRepository crateRepository;

    @Mock
    private AgentRepository agentRepository;

    @Mock
    private StickerRepository stickerRepository;

    @Mock
    private SoundtrackRepository soundtrackRepository;

    @InjectMocks
    private PublicController publicController;

    @Test
    void hello_ReturnsCorrectResponse() {
        // Arrange
        when(userRepository.count()).thenReturn(10L);
        when(listingRepository.count()).thenReturn(5L);
        when(skinRepository.count()).thenReturn(20L);
        when(crateRepository.count()).thenReturn(3L);
        when(agentRepository.count()).thenReturn(2L);
        when(stickerRepository.count()).thenReturn(15L);
        when(soundtrackRepository.count()).thenReturn(1L);

        // Act
        ResponseEntity<Map<String, Object>> response = publicController.hello();

        // Assert
        assertEquals(200, response.getStatusCodeValue());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals("Hello World from SkinTrades API!", body.get("message"));
        assertEquals("1.0.0", body.get("version"));
        assertEquals("running", body.get("status"));

        @SuppressWarnings("unchecked")
        Map<String, Long> stats = (Map<String, Long>) body.get("databaseStats");
        assertNotNull(stats);
        assertEquals(10L, stats.get("users"));
        assertEquals(5L, stats.get("listings"));
        assertEquals(20L, stats.get("skins"));
        assertEquals(3L, stats.get("crates"));
        assertEquals(2L, stats.get("agents"));
        assertEquals(15L, stats.get("stickers"));
        assertEquals(1L, stats.get("soundtracks"));
    }
}
```

Este test verifica que el endpoint devuelva la respuesta correcta con las estadísticas mockeadas.