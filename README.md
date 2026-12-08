# hexagonal-spring-skeleton

A skeleton for Spring Boot services that use a hexagonal architecture with a small, familiar package structure.

The sample feature is a Customer CRUD API.

## Architecture

Domain-driven design inside a clean (hexagonal) architecture. Each feature has four packages. Dependencies point inward: `api` and `infrastructure` depend on `application` and `domain`, never the other way around.

```
io.github.jasrodis.blueprint.customer
├── api              REST controller, request/response records, API mapper, error mapping
├── application      Input port (CustomerUseCases), commands, use case implementation (CustomerService)
├── domain           Aggregate (Customer), value objects, domain service, exceptions, output ports
└── infrastructure   Adapters and Spring configuration
    └── persistence  JPA entity, Spring Data repository, repository adapter, persistence mapper
```

```
api ──► application ──► domain ◄── infrastructure
```

- **Aggregate and value objects:** `Customer` is the aggregate root. It enforces its invariants and changes state through methods (`register`, `rename`). `CustomerId` and `CustomerName` are immutable and always valid.
- **Domain service:** `CustomerNameUniqueness` holds the rule "two customers cannot share a name". A database unique constraint backs it for concurrent requests.
- **Input port:** the controller calls `CustomerUseCases`. `CustomerService` implements it.
- **Output ports** are interfaces in `domain` (`CustomerRepository`, `CustomerIdGenerator`). **Adapters** implement them in `infrastructure` (`CustomerRepositoryJpaAdapter`).
- **Framework-free core:** `domain` and `application` use no Spring, JPA, or Jackson. `GuardedCustomerUseCases` in `infrastructure` adds transactions and role checks around the use cases.
- **Mappers** convert between an outer representation and the domain, so the domain never sees API or JPA types:
  - `api/CustomerApiMapper`: `CustomerRequest`/`CustomerResponse` <-> commands and domain
  - `infrastructure/persistence/CustomerPersistenceMapper`: `JpaCustomer` <-> domain
- Application-wide configuration (security, request validation, error handling) is in `io.github.jasrodis.blueprint.infrastructure`.
- `ArchitectureTest` enforces the dependency rules.

### Add a feature

1. Copy the `customer` package and rename it.
2. Replace the aggregate, value objects, rules, and ports in `domain`.
3. Adjust the use cases and commands, the API objects and mapper, the JPA entity and mapper, and the Liquibase changelog.

## Features

- Java 21 and Spring Boot 4, virtual threads enabled
- REST API validated at runtime against `src/main/resources/api/openapi.yaml`. Swagger UI is at `/swagger-ui.html`.
- Security as an OAuth2 resource server (JWT). The `dev` and `test` profiles accept locally signed tokens, so no identity provider is needed.
- Errors as RFC 9457 problem details (Spring `ProblemDetail`)
- Observability with Spring Boot Actuator and OpenTelemetry. Export is off until `OTEL_EXPORT_ENABLED=true`.
- Database migrations with Liquibase, integration tests on real PostgreSQL with Testcontainers
- Contract testing with [Pact](https://docs.pact.io/) and [Spring Cloud Contract](https://spring.io/projects/spring-cloud-contract)
- Architecture rules enforced by ArchUnit (`ArchitectureTest`)
- Formatting with Spotless, coverage with JaCoCo, analysis with SonarQube (`./gradlew sonar`)
- Container image with the `Dockerfile` (layered jar, non-root user)
- Architecture diagrams as code with [LikeC4](https://likec4.dev/)

## Getting started

- Build with `./gradlew build`. The integration tests (`*IT`) need Docker.
- Start the database with `docker compose up -d`.
- Launch the application with `./gradlew bootRun --args='--spring.profiles.active=test,jpa,postgres'`.
- Call the API with a bearer token. Under the `test` profile, sign an HS256 token with the secret in `WebSecurityConfiguration.DEV_JWT_SECRET` and a `roles` claim such as `["USER"]`.
- Try the API with the Postman collection in `docs/postman/postman_collection.json`.
- View the architecture diagrams with `npm install` and `npm run docs:architecture`.

## Tests

| Location | Scope |
| --- | --- |
| `src/test` | Unit tests, mapper tests, architecture rules, and integration tests (`*IT`) |
| `src/contractTest` | Consumer-driven contract tests (`./gradlew contractTest`) |
