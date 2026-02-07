# Skill Exchange API (v1)

Backend API for a community skill swapping platform built with Spring Boot, Java 17, Maven, JPA, and JWT authentication.

## Stack
- Java 17, Spring Boot 3.2 (web, security, data-jpa, validation)
- PostgreSQL (or MySQL) + JPA/Hibernate
- JWT auth (HS256) with BCrypt password hashing
- Maven build

## Run locally
1) Install Java 17+ and Maven.
2) Create a PostgreSQL database:
```sql
CREATE DATABASE skillexchange;
CREATE USER skill_user WITH PASSWORD 'skill_password';
GRANT ALL PRIVILEGES ON DATABASE skillexchange TO skill_user;
```
3) Copy `application.yml` or set env vars:
```bash
export DB_URL=jdbc:postgresql://localhost:5432/skillexchange
export DB_USERNAME=skill_user
export DB_PASSWORD=skill_password
export JWT_SECRET=c2tpbGwtZXhjaGFuZ2Utc2VjcmV0LWtleS1zaG91bGQtYmUtYmFzZTY0LWVuY29kZWQ=  # change in real use
```
4) Build & run:
```bash
mvn spring-boot:run
# or
mvn clean package && java -jar target/skillexchange-0.0.1-SNAPSHOT.jar
```

## Configuration
See `src/main/resources/application.yml` for defaults. Key properties:
- `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` – database connection.
- `JWT_SECRET` – base64-encoded 32+ byte secret for HS256 signing.
- `JWT_EXPIRATION_MS` – token lifetime (default 1 day).

## Database seeding
`src/main/resources/data.sql` loads two demo users with skills:
- `alice@example.com` / `password`
- `bob@example.com` / `password`
These seed skills cover TEACH/LEARN combos for quick matching and swap tests.

## JWT flow
- Register/Login returns `{ userId, email, token }`.
- Use `Authorization: Bearer <token>` for all protected routes.
- Stateless filter validates token and attaches the user to the security context per request.

## API testing (quickstart)
OpenAPI spec: `src/main/resources/openapi.yaml` (import into Postman or Swagger UI).

Suggested order:
1) `POST /api/auth/register` with email/password/fullName (or use seeded accounts).
2) `POST /api/auth/login` to get a JWT.
3) `GET /api/profiles/me` and `PUT /api/profiles/me` to view/update your profile.
4) `POST /api/skills` to add TEACH/LEARN skills; `GET /api/skills` to list.
5) `GET /api/matches` to see people who want what you teach and can teach what you learn.
6) `POST /api/swaps` to send a swap request (teachSkillId from you, learnSkillId from the receiver's TEACH skills).
7) Receiver calls `POST /api/swaps/{id}/accept` or `/reject`; both parties list via `GET /api/swaps`.

## Project layout
- `src/main/java/org/example/skillexchange` – controllers, services, entities, security, DTOs.
- `src/main/resources/application.yml` – config with env overrides.
- `src/main/resources/openapi.yaml` – API contract.
- `src/main/resources/data.sql` – optional seed data for local testing.

## Notes
- Passwords are hashed with BCrypt.
- Validation errors and domain errors return JSON with HTTP-appropriate status codes.
- Matching logic is intentionally simple: string matches on skill names between TEACH/LEARN.
