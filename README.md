
# Arka User Service — Bundle listo para presentar

Este paquete incluye:
- **Microservicio `user-service` (Spring Boot 3.5 / Java 21)** con **Swagger/OpenAPI** muy completo.
- **Seguridad JWT** con secreto configurable vía `SECURITY_JWT_SECRET`.
- **Dockerfile** y **docker-compose** (incluye Postgres).
- **CI/CD** con **GitHub Actions** para compilar, testear y publicar imagen Docker.
- **Presentación técnica** en `docs/Presentacion_ArkaUser.md`.
- **Diagrama de flujos** en `docs/diagramas/flujo_arkauser.mmd` (Mermaid).

## Swagger (OpenAPI)
- UI: `http://localhost:8080/swagger-ui.html`
- JSON: `http://localhost:8080/v3/api-docs`

## Arranque rápido (Docker Compose)

```bash
docker compose up -d --build
# Espera a que user-service esté healthy y prueba:
curl -H "Authorization: Bearer <JWT>" http://localhost:8080/api/users
```

### JWT mínimo de prueba
El recurso está protegido por roles **ADMIN/USER**. Firma HS256 con `SECURITY_JWT_SECRET`. Claims sugeridos:
```json
{
  "sub": "tester",
  "scope": "ROLE_ADMIN",
  "roles": ["ROLE_ADMIN"],
  "iss": "arka-issuer"
}
```

## Estructura
```
ArkaUserBundle/
├─ user-service/
│  ├─ build.gradle.kts
│  ├─ settings.gradle
│  ├─ src/main/java/com/example/userservice/...
│  ├─ src/main/resources/application.yml
│  └─ Dockerfile
├─ docker-compose.yml
├─ docs/
│  ├─ Presentacion_ArkaUser.md
│  └─ diagramas/flujo_arkauser.mmd
└─ user-service/.github/workflows/ci-cd.yml
```
