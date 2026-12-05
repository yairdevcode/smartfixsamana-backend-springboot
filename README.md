# Smartfix Samaná – Backend

API REST del sistema Smartfix Samaná para talleres y técnicos de reparación de celulares: clientes, equipos, reparaciones, repuestos, inventario, reparaciones externas, liquidaciones y ganancias.

Java 17, Spring Boot 3.3.5, Spring Security con JWT y MySQL 8.0. En producción corre en Docker sobre un VPS de Hetzner, detrás de nginx.

## Pruebas

```bash
./mvnw test                                   # pruebas automáticas (usan H2 en memoria, no tocan MySQL)
./scripts/pruebas-api.sh                      # pruebas de regresión contra el backend local
./scripts/pruebas-api.sh http://localhost:8080 --escritura   # incluye pruebas de validación
```

## Documentación del proceso

- [Proceso de desarrollo y Definición de Terminado](docs/PROCESO-DE-DESARROLLO.md)
- [Lecciones aprendidas](docs/LECCIONES-APRENDIDAS.md)
