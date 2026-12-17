# Money Manager API

Spring Boot 3.2 / Java 21 / PostgreSQL backend for the Money Manager web app (`AWS-Deployment-UI`).

## Run locally

```bash
createdb money_manager
export DB_PASSWORD=<your local postgres password>
export JWT_SECRET_KEY=$(openssl rand -base64 32)
./mvnw spring-boot:run
```

The API listens on `http://localhost:8090`. Tables are created on startup (`ddl-auto=update`).
See `.env-example` for every setting. Production uses `SPRING_PROFILES_ACTIVE=prod` (`application-prod.properties`), where all values must come from the environment.

## Endpoints

All responses are `{ success, message, data }`. Everything except signup/login needs `Authorization: Bearer <jwt>`.

| Method | Path | Notes |
|---|---|---|
| POST | `/user/signup` | `{name, email, password, currency?}` → `{jwt, user}`; seeds default categories |
| POST | `/user/login` | `{email, password}` → `{jwt, user}` |
| GET | `/user/me` | |
| GET/POST/PUT/DELETE | `/account/get-all`, `/account/create`, `/account/update/{id}`, `/account/{id}` | balance is computed from transactions |
| GET/POST/PUT/DELETE | `/category/get-all`, `/category/create`, `/category/update/{id}`, `/category/{id}` | type `INCOME` / `EXPENSE` |
| GET | `/transaction/get-all` | filters: `from`, `to`, `type`, `accountId`, `categoryId`, `q`, `page`, `size` |
| GET | `/transaction/summary?year=&month=` | balance, month totals, expense by category, 6-month trend, recent |
| POST/PUT/DELETE | `/transaction/create`, `/transaction/update/{id}`, `/transaction/{id}` | type `INCOME` / `EXPENSE` / `TRANSFER` |

## Deploy

`.github/workflows/deploy.yml` runs on push to `main` on a self-hosted runner labelled `aws`: Maven build + tests, Docker image, `docker compose up`. Add the repository secrets listed at the top of the workflow.
