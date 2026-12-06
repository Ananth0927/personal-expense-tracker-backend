# Personal Expense Tracker Backend

A REST API for managing personal income, expenses, categories, budgets and monthly summaries.

## Stack
- Java 25
- Spring Boot 3.5.6
- Spring Web, Spring Data JPA, Spring Security, Validation
- MySQL
- JWT authentication (JJWT)
- Maven

## Implemented modules
- Registration and login with JWT bearer tokens
- Password hashing with BCrypt
- User-owned income and expense transactions
- User-owned categories
- Monthly and category budgets
- Monthly dashboard totals and expense-by-category breakdown
- Request validation and centralized API error responses

## Prerequisites
- JDK 25
- MySQL 8.x
- Maven 3.9+ (or Maven Wrapper)

## Run locally

1. Create the database:
   ```sql
   CREATE DATABASE expense_tracker;
   ```
2. Configure environment variables if required:
   - `DB_URL` (default `jdbc:mysql://localhost:3306/expense_tracker?createDatabaseIfNotExist=true`)
   - `DB_USERNAME` (default `root`)
   - `DB_PASSWORD` (default empty)
   - `JWT_SECRET` (replace the development default with a secure secret)
3. Build:
   ```bash
   mvn clean package
   ```
4. Run:
   ```bash
   mvn spring-boot:run
   ```

API base URL: `http://localhost:8080`

## Authentication

Register or log in to receive a JWT. Send it on protected requests:

```http
Authorization: Bearer <token>
```

### Register
`POST /api/auth/register`

```json
{
  "name": "Ananth",
  "email": "ananth@example.com",
  "password": "StrongPass123"
}
```

### Login
`POST /api/auth/login`

```json
{
  "email": "ananth@example.com",
  "password": "StrongPass123"
}
```

## API endpoints

| Method | Endpoint | Description | Authentication |
|---|---|---|---|
| POST | `/api/auth/register` | Register | No |
| POST | `/api/auth/login` | Login | No |
| GET | `/api/transactions` | List current user's transactions | Yes |
| POST | `/api/transactions` | Create income or expense | Yes |
| PUT | `/api/transactions/{id}` | Update owned transaction | Yes |
| DELETE | `/api/transactions/{id}` | Delete owned transaction | Yes |
| GET | `/api/categories` | List current user's categories | Yes |
| POST | `/api/categories` | Create category | Yes |
| GET | `/api/budgets?month=2026-12` | List budgets for month | Yes |
| POST | `/api/budgets` | Create budget | Yes |
| DELETE | `/api/budgets/{id}` | Delete owned budget | Yes |
| GET | `/api/dashboard/summary?month=2026-12` | Monthly summary | Yes |

### Create a transaction

`POST /api/transactions`

```json
{
  "type": "EXPENSE",
  "amount": 250.00,
  "description": "Groceries",
  "transactionDate": "2026-12-04",
  "categoryId": 1
}
```

For income, use `"type": "INCOME"` and an income category. `categoryId` may be null.

### Create a category

`POST /api/categories`

```json
{
  "name": "Food",
  "type": "EXPENSE"
}
```

### Create a budget

`POST /api/budgets`

```json
{
  "amountLimit": 5000.00,
  "month": "2026-12",
  "categoryId": 1
}
```

Set `categoryId` to null for an overall monthly budget.

## Important notes
- Transactions are stored in one table and distinguished by `INCOME` or `EXPENSE`.
- Every protected operation uses the authenticated user's identity; clients do not send a user ID to select whose records to access.
- Category IDs must belong to the current user and match the transaction type.
- The sample JWT secret is for local development only. Set a strong secret through `JWT_SECRET` before deployment.
- CORS allows `http://localhost:4200` for local Angular development. Change this for your deployed frontend.
- Hibernate `ddl-auto=update` is for local development. Use reviewed database migrations (Flyway or Liquibase) in production.
- Configure TLS/HTTPS, secret management, backups, monitoring, and security review before handling real financial data.

## Current scope / future work
This backend provides core REST APIs. Further production work can include pagination and filtering, recurring transactions, export to PDF/Excel, email reminders, budget-spend alerts, refresh-token/logout strategy, rate limiting, audit logs, database migrations, and automated integration tests.
