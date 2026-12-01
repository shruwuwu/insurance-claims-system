# Insurance Policy and Claims Management System

A small Spring Boot and MySQL application for browsing insurance products, purchasing policies, recording simulated premium payments, and handling claims. The browser pages are served by Spring Boot from `src/main/resources/static`.

## Requirements

- Java 21
- Maven 3.10+
- MySQL 8

## Local setup

1. Create MySQL database `insurance_db` and user `insurance_app`, then grant that user access to the database.
2. Copy `src/main/resources/application.properties.example` to the git-ignored `src/main/resources/application-local.properties` and enter your local database password there. Do not commit that file.
3. Initialize using `database/schema.sql`, then load `database/sample-data.sql` if you want the sample accounts and records. Check the SQL file for sample BCrypt hashes and account names.
4. Start the application with `mvn spring-boot:run`.
5. Open `http://localhost:8080/`.

The Spring Boot app serves both REST endpoints and the static frontend. Bootstrap CSS/JS is loaded from jsDelivr, so those assets need an internet connection. For tests run `mvn test`.

## Demo accounts

The supplied local sample data includes these demo accounts:

| Role | Username | Local demo password |
|---|---|---|
| Administrator | `admin` | `Admin@123` |
| Customer | `arjun` | `Customer@123` |

These credentials are for the local sample database only. `SecurityModuleTest` logs in as both accounts and verifies their roles. Do not use these passwords outside the local demo. Customer registration is also available on the login screen.

## Roles and main workflows

- ADMIN: dashboard, customers (list/add/edit/deactivate), products, all policies, claims review, payment ledger, security events.
- CUSTOMER: dashboard, product browsing, policy purchase, simulated payments, own claims and payment history, profile.
- A policy purchase creates a pending policy; premium payment is simulated and recorded by the backend.
- Upload a supporting file from the claim detail page after submitting a claim. (Claim documents are attached through the authenticated document API.)
- Admin profile displays the authenticated username, email, and role as read-only details. Editing is unavailable because the current backend has no administrator profile update endpoint.

## API and database docs

- [API endpoints](docs/API.md)
- [Database schema notes and ER diagram](docs/DATABASE.md)
- [Security design](docs/SECURITY.md)
- [Testing notes](docs/TESTING.md)
- [Java syllabus mapping](JAVA_SYLLABUS_MAPPING.md)
- [Viva questions](docs/VIVA.md)

## Screenshots

Add screenshots captured from a locally running instance before submitting a report:

- `docs/screenshots/login.png` — Login
- `docs/screenshots/admin-dashboard.png` — Admin dashboard
- `docs/screenshots/customer-dashboard.png` — Customer dashboard
- `docs/screenshots/claims-management.png` — Claim review

