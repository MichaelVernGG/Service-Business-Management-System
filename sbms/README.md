# SBMS – Service Business Management System

A service-business management application with a **React + Vite frontend** and a **Spring Boot REST API** backed by MySQL.

## Features

- Administrator login with Spring Security and BCrypt password hashing
- Session-based authentication with CSRF protection
- Dashboard with customer, job-order, and sales summaries
- Customer create, read, update, delete, and name search
- Job-order create, read, update, and delete
- Request validation and consistent REST error responses

## Technology stack

- Backend: Java 17, Spring Boot 3.5.10, Spring Security, Spring Data JPA
- Frontend: React 18, Vite, React Router, Lucide icons
- Database: MySQL
- API: JSON REST endpoints under `/api`

## Prerequisites

- Java 17+
- Maven
- Node.js 20+ and npm
- MySQL

## Database setup

Create the database:

```sql
CREATE DATABASE sbms_db;
```

Set your environment variables. PowerShell example:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3310/sbms_db"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your-database-password"

# Optional: provision the first administrator if one does not exist.
$env:APP_ADMIN_USERNAME="your-admin-username"
$env:APP_ADMIN_PASSWORD="use-a-unique-password-at-least-12-characters-long"
```

For macOS/Linux, use `export NAME=value`.

## Run in development

Open two terminals.

**Terminal 1 – Spring Boot API** (from the `sbms` directory):

```bash
mvn spring-boot:run
```

The backend runs at `http://localhost:8080`. Vite proxies `/api` requests to this server.

**Terminal 2 – React frontend** (from the `sbms/frontend` directory):

```bash
npm install
npm run dev
```

Open the Vite URL shown in the terminal, normally `http://localhost:5173`.

## Build for deployment

From `sbms/frontend`:

```bash
npm install
npm run build
```

Vite writes the production bundle into `src/main/resources/static`. Then, from the `sbms` directory:

```bash
mvn clean package
java -jar target/sbms-0.0.1-SNAPSHOT.jar
```

The Spring Boot application serves the compiled React application and REST API from the same origin.

## Authentication and security notes

- Login is handled by Spring Security at `POST /api/auth/login` using URL-encoded username and password fields.
- Authentication uses a server-side HTTP session; the browser sends the session cookie with API requests.
- The frontend obtains a CSRF token from `GET /api/auth/csrf` and sends it in the `X-XSRF-TOKEN` header for state-changing requests.
- `GET /api/auth/me` returns the authenticated administrator.
- Logout uses `POST /api/auth/logout`.
- All business endpoints under `/api/**` require the ADMIN role.
- Existing plaintext administrator passwords are migrated to BCrypt on startup. Back up the database before deploying.
- If both `APP_ADMIN_USERNAME` and `APP_ADMIN_PASSWORD` are omitted, no administrator is provisioned automatically. The password must be at least 12 characters.

For production, use HTTPS and set `SESSION_COOKIE_SECURE=true`. Store credentials in environment variables or a secrets manager, never in source control.

## REST endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/auth/csrf` | Initialize CSRF token |
| POST | `/api/auth/login` | Sign in |
| GET | `/api/auth/me` | Current administrator |
| POST | `/api/auth/logout` | Sign out |
| GET | `/api/dashboard` | Dashboard statistics |
| GET | `/api/customers` | List/search customers |
| POST | `/api/customers` | Create customer |
| GET | `/api/customers/{id}` | Get customer |
| PUT | `/api/customers/{id}` | Update customer |
| DELETE | `/api/customers/{id}` | Delete customer |
| GET | `/api/jobs` | List job orders |
| POST | `/api/jobs` | Create job order |
| GET | `/api/jobs/{id}` | Get job order |
| PUT | `/api/jobs/{id}` | Update job order |
| DELETE | `/api/jobs/{id}` | Delete job order |

## Tests

Run backend tests from `sbms`:

```bash
mvn test
```

Run frontend production build from `sbms/frontend`:

```bash
npm run build
```

## Project structure

```text
sbms/
├── frontend/                  # React + Vite application
│   └── src/
│       ├── api.js              # API and CSRF/session handling
│       ├── App.jsx             # React routes and screens
│       └── styles.css
└── src/main/java/com/michael/sbms/
    ├── config/                 # Spring Security and app configuration
    ├── controller/api/         # REST API controllers and DTOs
    ├── model/                  # JPA entities
    ├── repository/             # Spring Data repositories
    └── service/                # Business logic
```

## Author

Created by Michael Vern.
