# Expense Tracker API

A secured REST API for tracking personal expenses, built with Spring Boot. Users register, log in, and manage their own categories and expenses — with all data scoped to the authenticated user.

**Live API:** https://expense-tracker-api-uxwq.onrender.com
**Frontend repo:** https://github.com/roberttanjr19/expense-tracker-frontend
**Live demo:** https://expense-tracker-frontend-seven-green.vercel.app

> Note: the API is hosted on Render's free tier, which sleeps after 15 minutes of inactivity. The first request may take 30–60 seconds while the service wakes up. Subsequent requests are fast.

---

## Tech Stack

- **Java 21**, **Spring Boot**, **Maven**
- **Spring Data JPA** / Hibernate
- **Spring Security** with **JWT** (jjwt) and **BCrypt** password hashing
- **PostgreSQL** in production (Neon), **H2** for local development
- **Docker** (multi-stage build) for deployment

---

## Architecture

The app is deployed as three independent services:

```
React frontend (Vercel)
        │  HTTPS + Bearer token
        ▼
Spring Boot API (Render, Docker)
        │  JDBC over SSL
        ▼
PostgreSQL (Neon)
```

Internally it follows a layered structure — controllers handle HTTP, services hold business logic, repositories handle persistence:

```
Request → JWT Filter → Controller → Service → Repository → Database
```

---

## Security

Authentication and authorization are both implemented:

- **Passwords** are hashed with BCrypt and never stored in plain text
- **Login** issues a signed JWT (HS512) containing the user's email, with a 24-hour expiry
- **A custom `OncePerRequestFilter`** validates the token on every request and populates the security context
- **All endpoints except `/api/auth/**` require a valid token**
- **The user is derived from the token, never from the request body** — a client cannot claim to be someone else by sending a different user id
- **Reads and writes are scoped to the authenticated user**, so users cannot see or modify each other's data
- **Ownership is verified** before attaching an expense to a category or deleting an expense
- **Category names are unique per user** — enforced both in the service layer (for a readable error) and by a composite database constraint on `(user_id, name)`

---

## API Endpoints

### Public

| Method | Endpoint | Body |
|---|---|---|
| POST | `/api/auth/register` | `{ name, email, password }` |
| POST | `/api/auth/login` | `{ email, password }` → returns `{ token }` |

### Protected — require `Authorization: Bearer <token>`

| Method | Endpoint | Body |
|---|---|---|
| GET | `/api/categories` | — (returns only your categories) |
| POST | `/api/categories` | `{ name }` |
| GET | `/api/expenses` | — (returns only your expenses) |
| POST | `/api/expenses` | `{ amount, description, expenseDate, categoryId }` |
| DELETE | `/api/expenses/{id}` | — (204 on success) |

### Example

```bash
# Register
curl -X POST https://expense-tracker-api-uxwq.onrender.com/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Demo","email":"demo@example.com","password":"demo1234"}'

# Log in
curl -X POST https://expense-tracker-api-uxwq.onrender.com/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"demo@example.com","password":"demo1234"}'

# Use the token
curl https://expense-tracker-api-uxwq.onrender.com/api/expenses \
  -H "Authorization: Bearer <your-token>"
```

---

## Error Handling

A `@RestControllerAdvice` handler returns consistent JSON errors rather than stack traces:

| Situation | Status |
|---|---|
| Resource not found | 404 |
| Validation failure or duplicate category | 400 |
| Missing/invalid token, bad credentials | 401 |
| Acting on another user's resource | 403 |

---

## Running Locally

**Requirements:** Java 21, Maven (the wrapper is included)

```bash
git clone https://github.com/roberttanjr19/expense-tracker-api.git
cd expense-tracker-api
./mvnw spring-boot:run
```

Runs on `http://localhost:8080` using a local H2 file database — no setup required.

### Configuration

All configuration is environment-driven with local defaults, so the same build runs locally and in production:

| Variable | Default | Purpose |
|---|---|---|
| `DATABASE_URL` | local H2 file | JDBC connection string |
| `DATABASE_USERNAME` | `sa` | Database user |
| `DATABASE_PASSWORD` | *(empty)* | Database password |
| `JWT_SECRET` | dev placeholder | Signing key for tokens |
| `JWT_EXPIRATION` | `86400000` | Token lifetime in ms (24h) |
| `PORT` | `8080` | Server port |

To run against PostgreSQL instead:

```bash
export DATABASE_URL="jdbc:postgresql://<host>/<db>?sslmode=require"
export DATABASE_USERNAME="<user>"
export DATABASE_PASSWORD="<password>"
./mvnw spring-boot:run
```

No real secrets are committed to this repository.

---

## Deployment

Built as a multi-stage Docker image (Maven + JDK 21 to compile, JRE-only image to run) and deployed on Render, which redeploys automatically on every push to `main`. Configuration and secrets are supplied as environment variables in the Render dashboard.

---

## Roadmap

- [ ] Unit and integration tests (JUnit, MockMvc)
- [ ] OpenAPI / Swagger documentation
- [ ] Update (PUT) endpoint for expenses
- [ ] Monthly and per-category spending summaries
- [ ] Budgets with per-category limits
- [ ] Pagination and filtering on expense queries
- [ ] Flyway migrations in place of `ddl-auto=update`
- [ ] Refresh tokens

---

## Author

**Robert Ortiola Tan Jr.** — Software Engineering Technician student, Centennial College
[GitHub](https://github.com/roberttanjr19) · [LinkedIn](https://linkedin.com/in/robert-tan-jr-313a57386)
