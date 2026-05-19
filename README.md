# SaparovAmir Online Course Platform

Backend API for student SaparovAmir, group SIS-2314.

## Requirements
- Java 17
- Maven 3.9+
- PostgreSQL 15+

## Local run
```powershell
mvn -q clean test
mvn -q spring-boot:run
```

Swagger UI: `http://localhost:8080/swagger-ui.html`

## Docker run
```powershell
docker compose up --build
```

## Notes
- File uploads are stored in `./uploads`.
- Logs are stored in `./logs`.

