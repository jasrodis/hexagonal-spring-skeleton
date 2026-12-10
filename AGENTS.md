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
- `api`: driving adapters, one subpackage per flavor, all calling the same input port (never `CustomerService`): `api.rest` (public resource API), `api.bff` (screen-shaped endpoints for a front end), and `api.cli` (picocli command line). Flavors do not depend on each other. `CustomerExceptionHandler` maps domain exceptions for the web flavors.
- `infrastructure`: driven adapters (`*Adapter`) and decorators that add Spring features (`ManagedCustomerUseCases` adds transactions and role checks). `persistence` has one subpackage per flavor, all implementing `CustomerRepository`: `hibernate` (JPA), `jooq`, and `jdbc` (plain SQL). Flavors do not depend on each other. `app.persistence=hibernate|jooq|jdbc` selects one.
- `config`: the composition root. Every `@Configuration` class lives in a `config` package, grouped by concern: `blueprint.config.web`, `blueprint.config.security`, and per feature `customer.config.{web,cli,persistence,usecases}`. A feature has one entry point (`CustomerConfiguration`) that imports its groups. Beans are declared with `@Bean` and `@Import`, never by scanning. Only `Application` scans, and only the root `config` package. Do not use `@Component`, `@Service`, or `@Repository`.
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
- Run locally: `docker compose up -d`, then `./gradlew bootRun --args='--spring.profiles.active=test,postgres'`. Add `--app.persistence=jooq` or `jdbc` to switch the persistence flavor.
- Run the CLI: `java -jar build/libs/hexagonal-spring-skeleton.jar --spring.profiles.active=cli,postgres register Ada Lovelace`. Subcommands: `register`, `rename`, `get`, `list`, `remove`, and `--help`.
- Architecture diagrams: `npm install`, then `npm run docs:architecture` (LikeC4, model in `docs/architecture`).

## Conventions

- Errors are RFC 9457 `ProblemDetail` responses. Map domain exceptions in the feature's `*ExceptionHandler`.
- `src/main/resources/api/openapi.yaml` is the API contract. It validates requests at runtime and feeds Swagger UI. Update it with every API change.
- Security: OAuth2 resource server with JWT. Roles come from the `roles` claim. The `dev` and `test` profiles accept HS256 tokens signed with the development secret. Mint test tokens with `TestJwt`.
- Database changes go in a new Liquibase changelog under `src/main/resources/db/changelog`. Never edit an applied changelog.
- Commit messages follow `commitlint.config.js`.
- Test domain rules and use cases with plain unit tests (no Spring, no database). See `CustomerTest` and `CustomerServiceTest`.
- Every persistence flavor passes the same `CustomerRepositoryContract`. A new adapter extends it.
- Filters (`?filter=`) accept only the fields in `CustomerFilterFields`. Add a field there, for every flavor.
- The OpenAPI contract covers the public API (`/customers`). The BFF (`/bff`) is not a contract and is not validated against it.
- `product` is the CQRS example. Commands go through the aggregate (`product.application.command`). Queries read a read model with its own port (`product.application.query`) and never load the aggregate. Keep the two sides apart: `ArchitectureTest` enforces it. Use it as the template for a feature with heavy reads.
- Features do not depend on each other.
- `common` holds only shared technical helpers (`common.search`, `common.web`, `common.persistence`), never business rules.
- Use Lombok in every layer. `lombok.config` is at the repository root only. Add `@Accessors(fluent = true)` to domain and application classes. Keep aggregates free of setters and builders, so state changes go through their methods.
- Use parameterized tests when several inputs share one behavior.
- Back a domain uniqueness rule with a database constraint, and map the violation to HTTP 409.
