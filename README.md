# Ferretería Los Maestros — Backend

API REST de la tienda online de la Ferretería Los Maestros (DSY1104, Desarrollo Fullstack II).

**Stack:** Spring Boot 4 · Java 21 · Spring Data JPA · Flyway · PostgreSQL 16 · Spring Security + JWT (HS256) ·
MapStruct · springdoc-openapi (Swagger).

Todas las rutas están versionadas bajo `/api/v1/...`. Documentación interactiva en `/swagger-ui.html`.

## Roles

| Rol | Alcance |
|---|---|
| `ADMINISTRADOR` | Todo: catálogo, usuarios, pedidos, cuentas, reportes, contactos |
| `VENDEDOR` | Solo lectura de productos y pedidos |
| `CLIENTE` | Tienda: carrito, checkout, sus pedidos y su cuenta |

## Levantar en local

Requisitos: JDK 21 y Docker (para PostgreSQL).

```bash
docker compose up -d          # PostgreSQL 16 en localhost:5432 (ferreteria_db)
./mvnw spring-boot:run        # Flyway aplica V1–V4 al arrancar
```

- API: http://localhost:8080/api/v1/...
- Swagger: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health

Tests: `./mvnw test`. No necesitan PostgreSQL: el perfil `test` usa H2 en memoria (`src/test/resources/application-test.yaml`).
Incluye tests de servicios (reglas de negocio) y de seguridad por rol vía HTTP (`SeguridadPorRolTest`: 401/403/200).

## Variables de entorno

| Variable | Por defecto (local) | Producción |
|---|---|---|
| `PORT` | `8080` | la inyecta Render |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://${DB_HOST}:${DB_PORT}/${DB_NAME}` | opcional; si se define, debe ser formato **JDBC** |
| `DB_HOST` / `DB_PORT` / `DB_NAME` | `localhost` / `5432` / `ferreteria_db` | desde la BD de Render (`render.yaml`) |
| `SPRING_DATASOURCE_USERNAME` / `SPRING_DATASOURCE_PASSWORD` | los de `docker-compose.yml` | desde la BD de Render |
| `SPRING_PROFILES_ACTIVE` | — | `prod`: sin valores por defecto para `JWT_SECRET` ni `DEMO_PASSWORD` (si faltan, la app no arranca) |
| `JWT_SECRET` | clave de desarrollo | **obligatoria**, ≥ 32 caracteres (Render la genera) |
| `DEMO_PASSWORD` | valor de desarrollo de `application.yaml` (solo local) | **obligatoria** en `prod`: contraseña de los usuarios demo que crea `DataSeeder` |
| `JWT_EXPIRATION_MS` | `7200000` (2 h) | igual |
| `APP_CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | URL del front en Vercel; varias separadas por coma, admite patrones (`https://*-equipo.vercel.app`) |
| `JAVA_OPTS` | — | `-XX:MaxRAMPercentage=75 -XX:+UseSerialGC` (en el `Dockerfile`) |

No versionar `.env` (está en `.gitignore`).

## Postman

Colección en `postman/Ferreteria_Los_Maestros.postman_collection.json` (66 requests, todos los endpoints).
Importar en Postman junto con un entorno (`postman/Ferreteria_Local.postman_environment.json` o `Ferreteria_Render.postman_environment.json`) → completar la variable `password` del entorno → ejecutar la carpeta **0. Auth** (guarda un token por rol) →
el resto de las carpetas usa esos tokens. Incluye casos negativos (401, 403, 422). Para producción, cambiar `baseUrl`.

## Despliegue en Render

El repo trae `Dockerfile` (build multi-stage, JRE 21) y `render.yaml` (Blueprint).

1. Render → **New → Blueprint** → elegir este repositorio. Crea la base `ferreteria-db` (PostgreSQL) y el
   servicio web `ferreteria-backend` (Docker, health check `/actuator/health`).
2. Cuando lo pida, completar `APP_CORS_ALLOWED_ORIGINS` con la URL del front, ej.
   `https://<proyecto>.vercel.app`, y `DEMO_PASSWORD` con la contraseña que tendrán los usuarios demo.
3. Esperar el primer deploy (Flyway crea el esquema y carga el catálogo). Probar
   `https://ferreteria-backend.onrender.com/actuator/health` → `{"status":"UP"}`.
4. Copiar la URL del servicio al front (`VITE_API_BASE_URL` en Vercel).

Notas del plan gratuito: el servicio se duerme tras 15 min sin uso (el primer request tarda ~1 min;
despertarlo antes de la presentación) y la base gratuita de Render expira a los 30 días.
