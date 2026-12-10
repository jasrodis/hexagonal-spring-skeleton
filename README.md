# hexagonal-spring-skeleton

A skeleton for Spring Boot services that use a hexagonal architecture with a small, familiar package structure.

The sample feature is a Customer CRUD API.

## Architecture

Domain-driven design inside a clean (hexagonal) architecture. Each feature has five packages: `api`, `application`, `domain`, `infrastructure`, and `config`. Dependencies point inward: `api` and `infrastructure` depend on `application` and `domain`, never the other way around. `config` wires everything together.

```
io.github.jasrodis.blueprint
├── config               Application-wide wiring, grouped by concern: web, security
├── common               Shared helpers: search (filters, pages), web (error handling), persistence (JPA)
├── customer             Sample feature: flavors
│   ├── api              Driving adapters, one subpackage per flavor
│   │   ├── rest         Public resource API: controller, request/response records, mapper
│   │   ├── bff          Backend for a front end: screen-shaped endpoints and view models
│   │   └── cli          Command line (picocli): the same use cases from a terminal
│   ├── application      Input port (CustomerUseCases), commands, use case implementation (CustomerService)
│   ├── domain           Aggregate (Customer), value objects, domain service, exceptions, output ports
│   ├── infrastructure   Driven adapters and the ManagedCustomerUseCases decorator
│   │   └── persistence  One subpackage per flavor: hibernate (JPA), jooq, jdbc (plain SQL)
│   └── config           Wiring of the feature, grouped: web, cli, persistence, usecases
└── product              Sample feature: CQRS
    ├── api.rest         Command controller and query controller
    ├── application      command (ProductCommands, handlers) and query (ProductQueries, read model port)
    ├── domain           Aggregate (Product), value objects, domain service, exceptions, repository port
    ├── infrastructure   persistence.hibernate (write side), persistence.jooq (read side), managed decorators
    └── config           Wiring of the feature
```

```
api ──► application ──► domain ◄── infrastructure        config ──► everything
```

- **Aggregate and value objects:** `Customer` is the aggregate root. It enforces its invariants and changes state through methods (`register`, `rename`). `CustomerId` and `CustomerName` are immutable and always valid. Lombok removes the boilerplate, and the aggregate has no setters or builder.
- **Domain service:** `CustomerNameUniqueness` holds the rule "two customers cannot share a name". A database unique constraint backs it for concurrent requests.
- **Input port:** every API flavor calls `CustomerUseCases`. `CustomerService` implements it.
- **Output ports** are interfaces in `domain` (`CustomerRepository`, `CustomerIdGenerator`). **Adapters** implement them in `infrastructure`.
- **Framework-free core:** `domain` and `application` use no Spring, JPA, or Jackson. `ManagedCustomerUseCases` adds transactions and role checks around the use cases.
- **Programmatic configuration:** every bean is declared in a `config` package with `@Bean` and `@Import`, grouped by concern (`config.web`, `config.security`, `customer.config.persistence`). Only `Application` scans, and only the root `config` package.
- **Mappers** convert between an outer representation and the domain, so the domain never sees API or JPA types.
- `ArchitectureTest` enforces the dependency rules, the framework-free core, and the configuration rules.

### Two sample features

| Feature | Shows | Design |
| --- | --- | --- |
| `customer` | Flavors on one domain | Three API flavors and three persistence flavors on one aggregate. One model reads and writes. |
| `product` | CQRS | Separate command and query sides, each with its own input port, use case class, and storage port. |

### CQRS in `product`

```
commands ──► ProductCommands ──► Product (aggregate) ──► ProductRepository ──► Hibernate ┐
queries  ──► ProductQueries  ──► ProductView (read model) ──► ProductReadModel ──► jOOQ   ├── one database
```

- **Command side:** `ProductCommands` loads the `Product` aggregate, calls its behavior (`changePrice`, `discontinue`), and saves it. The aggregate guards the rules: the price is positive and keeps its currency, and a discontinued product no longer changes. Writes use Hibernate, with optimistic locking.
- **Query side:** `ProductQueries` reads display-ready `ProductView` objects straight from the database with jOOQ, with filters, sorting, and paging. It never loads the aggregate.
- **Separate by construction:** the command side cannot see the read model and the query side cannot see the aggregate or its repository. `ArchitectureTest` enforces both.
- **Consistent:** both sides use one database, so a query sees every committed command. If you split the stores later, you add domain events and a projection. The ports stay the same.
- **API:** `ProductCommandController` (`POST /products`, `PUT /products/{id}/price`, `POST /products/{id}/discontinue`) needs the ADMIN role. `ProductQueryController` (`GET /products`, `GET /products/{id}`) needs the USER role.

### API flavors (`customer`)

| Flavor | Use it for | Entry point |
| --- | --- | --- |
| `api.rest` | A public, stable, resource-oriented API validated against `openapi.yaml` | `/customers` |
| `api.bff` | The screens of one front end: one call returns what a screen needs, including what the user may do | `/bff/customers` |
| `api.cli` | Operators and scripts on the host | `--spring.profiles.active=cli` |

### Persistence flavors

Set `app.persistence` to `hibernate` (default), `jooq`, or `jdbc`. All three implement `CustomerRepository` and pass the same `CustomerRepositoryContract` test, so the behavior does not change. The jOOQ adapter uses the dynamic DSL, so it needs no code generation.

### Add a feature

1. Copy the `customer` package and rename it.
2. Replace the aggregate, value objects, rules, and ports in `domain`.
3. Adjust the use cases and commands, the API flavors you need, the persistence flavor you need, the feature configuration, and the Liquibase changelog.
4. Import the new feature configuration in `blueprint.config.ApplicationConfiguration`.
5. Add its paths to the security rules in `config.web.WebSecurityConfiguration` and, for a public API, to `openapi.yaml`.

## Features

- Java 21 and Spring Boot 4, virtual threads enabled
- REST API validated at runtime against `src/main/resources/api/openapi.yaml`. Swagger UI is at `/swagger-ui.html`.
- Security as an OAuth2 resource server (JWT). The `dev` and `test` profiles accept locally signed tokens, so no identity provider is needed.
- Errors as RFC 9457 problem details (Spring `ProblemDetail`)
- Observability with Spring Boot Actuator and OpenTelemetry. Export is off until `OTEL_EXPORT_ENABLED=true`.
- Three API flavors (public REST, BFF, CLI) and three persistence flavors (Hibernate, jOOQ, plain JDBC) on one domain
- Database migrations with Liquibase, integration tests on real PostgreSQL with Testcontainers
- Contract testing with [Pact](https://docs.pact.io/) and [Spring Cloud Contract](https://spring.io/projects/spring-cloud-contract)
- Architecture rules enforced by ArchUnit (`ArchitectureTest`)
- Formatting with Spotless, coverage with JaCoCo, analysis with SonarQube (`./gradlew sonar`)
- Container image with the `Dockerfile` (layered jar, non-root user)
- Architecture diagrams as code with [LikeC4](https://likec4.dev/)

## Getting started

- Build with `./gradlew build`. The integration tests (`*IT`) need Docker.
- Start the database with `docker compose up -d`.
- Launch the application with `./gradlew bootRun --args='--spring.profiles.active=test,postgres'`. Add `--app.persistence=jooq` or `--app.persistence=jdbc` to switch the persistence flavor.
- Use the command line: `java -jar build/libs/hexagonal-spring-skeleton.jar --spring.profiles.active=cli,postgres register Ada Lovelace`. Run it with `--help` to list the commands.
- Call the API with a bearer token. Under the `test` profile, sign an HS256 token with the secret in `WebSecurityConfiguration.DEV_JWT_SECRET` and a `roles` claim such as `["USER"]`.
- Try the API with the Postman collection in `docs/postman/postman_collection.json`.
- View the architecture diagrams with `npm install` and `npm run docs:architecture`.

## Tests

| Location | Scope |
| --- | --- |
| `src/test` | Unit tests, mapper tests, architecture rules, and integration tests (`*IT`) |
| `src/contractTest` | Consumer-driven contract tests (`./gradlew contractTest`) |
