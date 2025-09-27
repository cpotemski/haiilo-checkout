# Haiilo Checkout

Haiilo Checkout is a Spring Boot 3 service that will expose a RESTful supermarket checkout system.
It is designed to manage per-session shopping carts, apply multi-buy offers, and calculate totals
against a product catalog stored in an in-memory H2 database.

## Highlights
- Java 21 + Spring Boot skeleton with Gradle build tooling.
- OpenAPI 3 contract stored at `api/openapi.yaml` and generated interfaces via the OpenAPI Generator plugin.
- In-memory H2 database bootstrapped with schema and seed data for products and offers.
- Development profile (`dev`) with H2 console enabled and explicit schema/data loading.

## Project Layout
- `src/main/java/com/haiilo/checkout/CheckoutApplication.java` – Spring Boot entry point.
- `src/main/resources/application.yml` – shared configuration (H2 datasource, SQL init, server port 3000).
- `src/main/resources/application-dev.yml` – development profile extras (H2 console, explicit SQL locations).
- `src/main/resources/schema.sql` – DDL for `products` and `offers` tables.
- `src/main/resources/data.sql` – seed products and multi-buy offers.
- `api/openapi.yaml` – REST API contract powering the generated interfaces.

## Prerequisites
- Java 21 (JDK) available on the PATH.
- Gradle is provided via the included `./gradlew` wrapper.

## Running Locally
Generate the API interfaces and start the application:
```bash
SPRING_PROFILES_ACTIVE=dev ./gradlew bootRun
```
The service listens on `http://localhost:3000`.

## Manual Testing via Swagger UI
- Keep the application running with the `dev` profile as shown above; the Swagger UI is only exposed for local development.
- Open `http://localhost:3000/swagger-ui/index.html` in a browser to explore the documented endpoints.
- Hit **Try it out** on `POST /session` to create a session, then copy the `sessionId` value from the JSON response (or the `Set-Cookie` header).
- For `POST /checkout/items` and `GET /checkout/summary`, paste that value into the `sessionId (cookie)` field before executing each request; Swagger UI does not automatically replay cookies, while real clients get the cookie set by the API.
- When you need a fresh cart, repeat the session creation step and update the cookie field with the new value.

## Testing
Run the tests with:
```bash
./gradlew test
```

## API Contract
The canonical definition of the HTTP interface lives in `api/openapi.yaml`. Update the
specification first, then regenerate the interfaces with:
```bash
./gradlew openApiGenerate
```
The task runs automatically during `compileJava`, so a separate invocation is required only
when inspecting the generated sources without compiling.

## Seed Data
The default dataset includes four products (Apple, Banana, Peach, Kiwi) and two multi-buy offers.
Edit `data.sql` to evolve the catalog or pricing. Both schema and data scripts are executed on
startup against the in-memory H2 database.
