# hexagonal-spring-skeleton

Skeleton for Spring Boot services with a hexagonal architecture. Java 21, Spring Boot 4, Gradle.

## Architecture rules

Domain-driven design inside a clean (hexagonal) architecture. Each feature (for example `customer`) has four packages. Dependencies point inward.

```
api ──► application ──► domain ◄── infrastructure
```

- `domain`: the model and its rules, in plain Java. It contains:
  - the aggregate root (`Customer`) with behavior (`register`, `rename`) and invariants,
  - value objects (`CustomerId`, `CustomerName`) that are immutable and always valid,
  - domain services for rules that span aggregates (`CustomerNameUniqueness`),
  - domain exceptions,
  - output ports (interfaces such as `CustomerRepository`, `CustomerIdGenerator`).
- `application`: use cases, in plain Java. It contains the input port (`CustomerUseCases`), commands (`RegisterCustomerCommand`), and the implementation (`CustomerService`). Use cases load aggregates, call their behavior, and store them. They hold no business rules.
- `api`: driving adapter. REST controller, request/response records, `*ApiMapper`, exception handler. It depends on the input port, never on `CustomerService`.
- `infrastructure`: driven adapters (`*Adapter`), persistence entities, `*PersistenceMapper`, Spring configuration, and decorators that add Spring features (`GuardedCustomerUseCases` adds transactions and role checks).
- `domain` and `application` import no framework: no Spring, no JPA, no Jackson.
- Put business rules in the aggregate or a domain service, not in the controller, the use case, or the adapter.
- Repositories load and save whole aggregates. Change state through aggregate methods, never through setters.
- Convert at the boundary with a mapper. Never pass an API or JPA type into the domain.
- `ArchitectureTest` enforces these rules. Fix the code, not the test.

To add a feature, copy the `customer` package and rename it.

## Commands

- Build and test: `./gradlew build`. The `*IT` tests need Docker (Testcontainers, PostgreSQL).
- Format: `./gradlew spotlessApply`.
- Contract tests only: `./gradlew contractTest`.
- Run locally: `docker compose up -d`, then `./gradlew bootRun --args='--spring.profiles.active=test,jpa,postgres'`.
- Architecture diagrams: `npm install`, then `npm run docs:architecture` (LikeC4, model in `docs/architecture`).

## Conventions

- Errors are RFC 9457 `ProblemDetail` responses. Map domain exceptions in the feature's `*ExceptionHandler`.
- `src/main/resources/api/openapi.yaml` is the API contract. It validates requests at runtime and feeds Swagger UI. Update it with every API change.
- Security: OAuth2 resource server with JWT. Roles come from the `roles` claim. The `dev` and `test` profiles accept HS256 tokens signed with the development secret. Mint test tokens with `TestJwt`.
- Database changes go in a new Liquibase changelog under `src/main/resources/db/changelog`. Never edit an applied changelog.
- Commit messages follow `commitlint.config.js`.
- Test domain rules and use cases with plain unit tests (no Spring, no database). See `CustomerTest` and `CustomerServiceTest`.
- Use parameterized tests when several inputs share one behavior.
- Back a domain uniqueness rule with a database constraint, and map the violation to HTTP 409.
