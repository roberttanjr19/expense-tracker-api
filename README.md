# Expense Tracker API

A RESTful API for tracking personal expenses, built with Spring Boot and Java 21. Users can organize spending into categories and record expenses tied to both a user and a category. Built as a backend portfolio project to demonstrate REST API design and JPA relationships.

## Tech Stack

- Java 21
- Spring Boot (Spring Web, Spring Data JPA)
- H2 Database (development)
- Bean Validation
- Maven

## Features

- CRUD-style endpoints for users, categories, and expenses
- JPA-mapped relationships between the three entities
- Response DTOs that keep sensitive data (like passwords) out of responses
- Input validation with clear `400 Bad Request` messages
- Centralized error handling that returns proper `404 Not Found` responses

## Getting Started

**Prerequisites:** Java 21 and Maven (or use the included `mvnw` wrapper).

```bash
git clone https://github.com/roberttanjr19/expense-tracker-api.git
cd expense-tracker-api
./mvnw spring-boot:run
```

The app runs on **http://localhost:8080**. While running, the H2 console is at `http://localhost:8080/h2-console`.

## API Endpoints

Base URL: `http://localhost:8080`

| Method | Endpoint                      | Description                   |
|--------|-------------------------------|-------------------------------|
| POST   | `/api/users`                  | Create a user                 |
| GET    | `/api/users`                  | Get all users                 |
| GET    | `/api/users/{id}`             | Get a user by id              |
| POST   | `/api/categories`             | Create a category             |
| GET    | `/api/categories`             | Get all categories            |
| POST   | `/api/expenses`               | Create an expense             |
| GET    | `/api/expenses`               | Get all expenses              |
| GET    | `/api/expenses/user/{userId}` | Get all expenses for a user   |

Endpoints can be tested with [Postman](https://www.postman.com/): create a user, then a category for that user, then expenses referencing both.

## Roadmap

- Budget entity for per-category spending limits
- Automated tests (JUnit)
- Swagger / OpenAPI documentation
- PostgreSQL + Docker deployment
- Authentication (JWT)

This API powers a separate React + TypeScript frontend: [expense-tracker-frontend](https://github.com/roberttanjr19/expense-tracker-frontend).

## Author

**Robert Ortiola Tan Jr.** — Software Engineering Technician student, Centennial College
GitHub: [@roberttanjr19](https://github.com/roberttanjr19)
