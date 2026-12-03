# NetPilot-AI

Monorepo pentru platforma NetPilot-AI — sistem de network monitoring și management cu AI.

## Structura

```
NetPilot-AI/
├── netpilot-api/     # Backend Spring Boot (Java 21, Maven)
├── netpilot-client/  # Frontend web (placeholder)
├── netpilot-mobile/  # Aplicatie mobila (placeholder)
├── netpilot-db/      # Migrari / seed-uri DB (placeholder)
├── netpilot-docs/    # Documentatie (OpenAPI, PDF-uri arhitectura)
└── netpilot-ops/     # Infra: Docker Compose + Nginx
```

## netpilot-api

**Stack:** Spring Boot 4.1.2, Java 21, Maven, MySQL 8.4, Flyway, Lombok, SpringDoc OpenAPI, Testcontainers

**Rulare locala:**
```bash
cd netpilot-api
docker-compose -f docker-compose-local.yaml up -d   # porneste MySQL pe portul 4000
./mvnw spring-boot:run
```

**Teste:**
```bash
./mvnw test                     # unit tests
./mvnw verify                   # integration tests (IT suffix, Testcontainers)
```

**Conventii cod:**
- Pachet: `com.netpilot.api`
- Pattern CQRS per domeniu: `service/command/` si `service/query/`
- DTOs separate pentru request/response
- Exceptii custom in `common/error/` si per-domeniu
- Migrari Flyway in `src/main/resources/db/migration/`

## netpilot-ops

Deployment stack complet:
- MySQL 8.4 pe portul 4000
- netpilot-api (image: `vlad11ab/net-pilot-ai-api`)
- Nginx reverse proxy pe portul 80

```bash
cd netpilot-ops
docker-compose up -d
```

## Variabile de mediu

| Variabila | Default | Descriere |
|-----------|---------|-----------|
| `DB_URL` | `jdbc:mysql://127.0.0.1:4000/net_pilot_db` | URL conexiune MySQL |
| `DB_USER` | `root` | User DB |
| `DB_PASSWORD` | `root` | Parola DB |
| `SERVER_SERVLET_CONTEXT_PATH` | _(none)_ | Context path (ex: `/netpilot`) |
