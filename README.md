# wajba-api
Backend REST API for Wajba, a restaurant ordering platform — Spring Boot, PostgreSQL, and Redis, built with idempotent checkout, optimistic/pessimistic concurrency control, and stateless JWT auth. 
Wajba API

Backend REST API for Wajba, a restaurant ordering and management platform. Built as a production-style backend project — not a CRUD exercise — with deliberate attention to concurrency correctness, statelessness, and API design that can support real horizontal scaling later.

Tech stack
Java 21 (LTS) + Spring Boot 4.1.1
Spring Security — stateless JWT auth, role-based access (ADMIN / CUSTOMER)
Spring Data JPA + PostgreSQL — system of record
Redis — sessions, refresh-token tracking, distributed locks, idempotency keys, caching
Liquibase — versioned, reviewable schema migrations
Stripe — tokenized payments (card data never touches this backend)
WebSocket (STOMP) + Redis Pub/Sub — real-time order status
Spring Boot Actuator — health/readiness for load balancers and orchestrators
springdoc-openapi — generated OpenAPI/Swagger contract, kept in sync with the code
Documentation

Full design documentation lives in /docs:

Document	Covers
01-wajba-architecture.docx	System architecture, request lifecycle, security/token model, concurrency strategy, database physical design (indexing, constraints, migration policy)
02-wajba-api-specification.docx	Every endpoint's contract — request, response, exceptions, and acceptance criteria — plus the customer and admin user journeys

These are the design source of truth. If code and docs disagree, that's a bug in one of them — open an issue.

Getting started
Prerequisites
Java 21
Maven 3.9+
Docker (for Postgres + Redis locally)
1. Start dependencies
bash
docker compose up -d

docker-compose.yml (add to project root if not already present):

yaml
services:
  postgres:
    image: postgres:16
    environment:
      POSTGRES_DB: wajba
      POSTGRES_USER: wajba
      POSTGRES_PASSWORD: wajba
    ports:
      - "5432:5432"
  redis:
    image: redis:7
    ports:
      - "6379:6379"
2. Configure environment

Copy .env.example to .env (never commit the real .env):

bash
DB_URL=jdbc:postgresql://localhost:5432/wajba
DB_USERNAME=wajba
DB_PASSWORD=wajba
REDIS_HOST=localhost
REDIS_PORT=6379
JWT_SECRET=change-me-in-every-real-environment
STRIPE_SECRET_KEY=sk_test_xxx
3. Run
bash
./mvnw spring-boot:run

The app starts on :8080. Actuator health/info run on the separate management port :9001 (see architecture doc §1.10) — never expose this port publicly.

bash
curl http://localhost:9001/actuator/health
4. API docs (once springdoc is wired up)
Swagger UI: http://localhost:8080/swagger-ui.html
Raw OpenAPI spec: http://localhost:8080/v3/api-docs
Project structure
com.wajba.api
├── controller/    REST endpoints only — no business logic
├── service/       business rules, transactions, orchestration
├── repository/    Spring Data JPA interfaces
├── model/         JPA entities
├── dto/           request/response objects
├── mapper/        entity <-> DTO conversion
├── config/        security, Redis, rate limiter, Stripe, CORS, OpenAPI
├── filter/        rate limiter filter, JWT filter
├── exception/     custom exceptions + a single @ControllerAdvice handler
└── util/          shared helpers
Testing
Unit tests: JUnit + Mockito, service layer is the primary target
Slice tests: @WebMvcTest for controllers
Integration tests: Testcontainers (real Postgres + Redis, not mocks) for concurrency-sensitive flows — checkout idempotency, the stock-contention race, token refresh rotation
bash
./mvnw test
Build status

This project is under active development. See the Issues tab for what's built, in progress, or planned, organized by build phase.

License

Add your chosen license here (MIT is a common default for a portfolio project — decide deliberately, don't leave this blank).
