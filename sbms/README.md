# SBMS – Service Business Management System

A web-based management system for service businesses built with **Spring Boot, Thymeleaf, Spring Security, and MySQL**. It allows administrator users to manage customers and job orders and view dashboard statistics.

## Features

### Authentication and security
- Spring Security form-based authentication backed by the administrator database
- BCrypt password hashing for new administrator passwords
- Administrator-only access to application pages
- CSRF protection enabled by Spring Security
- Session timeout and HTTP-only session cookies
- Optional environment-variable-based initial administrator provisioning
- Startup migration of existing plaintext administrator passwords to BCrypt

### Dashboard
- Total customers and job orders
- Today's sales and monthly sales

### Customer management
- Add, edit, delete, and search customers by name/contact
- Name, contact number, address, and notes

### Job order management
- Customer, service type, description, status, amount, payment status, and date
- Status: Pending / In Progress / Done
- Payment status: Paid / Unpaid

## Prerequisites

- Java 17+
- Maven
- MySQL

## Run locally

1. Create the database:

```sql
CREATE DATABASE sbms_db;
```

2. Configure the environment variables before starting the app. Example for PowerShell:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3310/sbms_db"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your-database-password"

# Optional: provision the first administrator if one does not already exist.
$env:APP_ADMIN_USERNAME="your-admin-username"
$env:APP_ADMIN_PASSWORD="use-a-unique-password-at-least-12-characters-long"

mvn spring-boot:run
```

For macOS/Linux, use `export NAME=value` to set the same variables.

If `APP_ADMIN_USERNAME` and `APP_ADMIN_PASSWORD` are both omitted, the application will not create an administrator automatically. Set both together to provision the first administrator. The application does not reset an existing administrator's password on startup.

3. Open [http://localhost:8080](http://localhost:8080) and sign in with the provisioned administrator account.

## Existing database accounts

On startup, existing administrator passwords that are not recognized as BCrypt hashes are converted to BCrypt hashes. Back up the database before deploying this version. This migration does not recover or reset passwords; existing users continue using their current password after the hash is migrated.

## Configuration reference

| Environment variable | Purpose |
|---|---|
| `DB_URL` | JDBC URL (default: `jdbc:mysql://localhost:3310/sbms_db`) |
| `DB_USERNAME` | MySQL username (default: `root`) |
| `DB_PASSWORD` | MySQL password |
| `APP_ADMIN_USERNAME` | Optional initial administrator username |
| `APP_ADMIN_PASSWORD` | Optional initial administrator password (minimum 12 characters) |
| `SESSION_COOKIE_SECURE` | Set to `true` when serving over HTTPS |

For production, use HTTPS and set `SESSION_COOKIE_SECURE=true`. Keep all credentials in your deployment's secret manager or environment configuration, never in source control.

## Architecture and code organization

The application follows a layered Spring MVC structure:

- Controllers handle HTTP routes, form binding, and view models.
- Services contain business rules and transactional use cases.
- Repositories encapsulate database access through Spring Data JPA.
- Models represent persisted entities.
- Configuration classes define application and security setup.

Dashboard sales totals are aggregated in the database instead of loading every job order into application memory. Job-order customer lookup and default-date handling are performed by the service layer. Destructive customer and job-order actions use POST requests so they are protected by Spring Security's CSRF mechanism.

## Project structure

- `src/main/java/com/michael/sbms/controller` – Spring MVC controllers
- `src/main/java/com/michael/sbms/config` – security and application configuration
- `src/main/java/com/michael/sbms/model` – JPA entities
- `src/main/java/com/michael/sbms/repository` – Spring Data repositories
- `src/main/java/com/michael/sbms/service` – application services
- `src/main/resources/templates` – Thymeleaf pages

## Tests

Run the test suite with:

```bash
mvn test
```

## Author

Created by Michael Vern.
