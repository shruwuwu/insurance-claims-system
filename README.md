# Insurance Policy and Claims Management System

Semester III project using Java 21, Spring Boot, MySQL, and a separate Angular 22 client. The legacy Spring static frontend remains in `src/main/resources/static`; the Angular client is in `frontend/`.

## 1. Project Overview

Customers can register, browse products, and use customer policy, payment, profile, and claim API screens. Admin routes read database-backed reports and management records and expose initial review controls. Some screens are still generic API data views; the full rubric workflows are not complete (see the verification mapping).

## 2. Technology Stack

- Java 21, Spring Boot 3.4, Spring MVC, Spring Data JPA, Spring Security, Jakarta Bean Validation
- MySQL 8
- Angular 22, TypeScript, Angular Router, HttpClient, Reactive Forms, Bootstrap 5
- Maven and npm

## 3. System Architecture

Angular runs on port 4200 and calls Spring Boot at port 8080. Spring Security authenticates users with an HTTP session cookie. REST controllers validate request DTOs, services enforce business rules, repositories persist entities to MySQL. The Spring-served static client is retained as a legacy interface.

## 4. Database Design

See [`database/schema.sql`](database/schema.sql), [`database/sample-data.sql`](database/sample-data.sql), and [`docs/DATABASE.md`](docs/DATABASE.md). The schema covers users, customers, products, policies, payments, claims, claim documents, security events, login attempts, and audit logs.

## 5. Entity and CRUD Mapping

| Entity | Create | Read | Update | Delete/Deactivate | API endpoint and current Angular coverage |
|---|---|---|---|---|---|
| User | Registration; admin customer creation | `/api/auth/me`; customer/security views | Account unlock; no general edit | Customer deactivation disables account | Auth service and login/register UI; no user CRUD screen |
| Customer | Admin create or registration | List, detail, own profile | Admin or own profile | Admin deactivate; no hard delete | `/api/customers`; admin list/deactivate and customer profile view (admin create/edit form incomplete) |
| InsuranceProduct | Admin create | Public catalog and detail | Admin edit/status | Delete unused or deactivate in use | `/api/products`; Angular catalog read and purchase link; admin create/edit UI incomplete |
| Policy | Customer purchase | Own/admin list and detail | Renew, cancel, approve, reject status changes | Cancel; no hard delete | `/api/policies`; Angular purchase/list/renew/cancel; admin review controls present |
| Payment | Simulated payment | Customer history/admin ledger/receipt | Immutable | Append-only; no delete | `/api/payments`; Angular pay and list; receipt detail display incomplete |
| Claim | Submit claim on own active policy | Own/admin list/detail | Review, approve, reject, settle | Retained; no hard delete | `/api/claims`; Angular submit/list; admin controls present, timeline detail UI incomplete |
| ClaimDocument | Upload to claim | Metadata and authorized download | No edit | No delete endpoint; retained with claim | `/api/claims/{id}/documents`; upload UI not implemented |
| SecurityEvent | Security service | Admin security dashboard | Mark investigated | Append-only; no delete | `/api/security/dashboard`; dashboard read; investigate UI incomplete |
| LoginAttempt | Auth service | Security dashboard | Immutable | Append-only; no delete | `/api/security/dashboard`; display only through dashboard data |
| AuditLog | Services record changes | Security dashboard/claim timeline | Immutable | Append-only; no delete | `/api/security/dashboard`; display only through dashboard data |

## 6. Form Validation

The Angular login/register and basic customer/claim forms use Reactive Forms and field-level required checks; registration also checks email and password strength. Backend DTOs use Jakarta Bean Validation, and service rules enforce policy ownership, coverage period, claim coverage, and file constraints. Coverage-specific client checks, upload controls, and full field-level backend error mapping remain incomplete.

## 7. Angular and Spring Boot Integration

Angular uses `environment.apiUrl` and credentialed HttpClient requests. `AuthService`, `CustomerService`, `ProductService`, `PolicyService`, `PaymentService`, `ClaimService`, and `SecurityService` are provided in `frontend/src/app/app.ts`. Data is requested from REST APIs; the UI does not supply sample record arrays. CORS allows `http://localhost:4200` with credentials. CSRF is disabled in the existing API because authentication is cookie-backed session state and the project currently has no CSRF token exchange; same-site local development is assumed. For deployment beyond localhost, add a CSRF token flow.

## 8. Routing Implementation

Angular routes include `/login`, `/register`, `/products`, `/customer/dashboard`, `/customer/profile`, `/customer/policies`, `/customer/policies/:id`, `/customer/payments`, `/customer/claims`, `/customer/claims/:id`, `/customer/claims/new`, `/admin/dashboard`, `/admin/customers`, `/admin/products`, `/admin/policies`, `/admin/claims`, `/admin/security`, and `/admin/payments`. Auth and role guards restore session state through `/api/auth/me`; unknown paths use a not-found component. Browser refresh keeps the server session cookie, but no browser-driven route test was run.

## 9. Additional Features

The backend has simulated payments, report summaries, policy and claim status transitions, security monitoring, audit history, and claim document storage. Angular currently reads reports and provides starter purchase/payment/claim actions. Policy printing, claim timeline rendering, and document upload are not complete in Angular.

## 10. Java Concepts Implemented

See [`JAVA_CONCEPTS_GUIDE.md`](JAVA_CONCEPTS_GUIDE.md) and [`JAVA_SYLLABUS_MAPPING.md`](JAVA_SYLLABUS_MAPPING.md). They describe concepts verified in Java source; the Angular migration does not change those Java examples.

## 11. API Endpoints

- Auth: `POST /api/auth/register`, `/login`, `/logout`; `GET /api/auth/me`
- Customers: `GET/POST /api/customers`, `GET/PUT/DELETE /api/customers/{id}`, `GET/PUT /api/customers/me`
- Products: `GET /api/products[/{id}]`; `POST/PUT/DELETE /api/products[/{id}]`; `PUT /api/products/{id}/status`
- Policies: quote, purchase, list/detail, renew, cancel, approve, reject, summary under `/api/policies`
- Payments: `GET/POST /api/payments`, `GET /api/payments/{id}/receipt`
- Claims: list/create/detail, review/approve/reject/settle, document upload/download under `/api/claims`
- Reports/security: `GET /api/reports/summary`, `/api/dashboard/customer`, `/api/security/dashboard`; security event investigate and user unlock under `/api/security`

See [`docs/API.md`](docs/API.md) for payload and role details.

## 12. Installation and Execution

1. Configure MySQL and run `database/schema.sql`; optional demonstration data is in `database/sample-data.sql`.
2. Copy `src/main/resources/application.properties.example` to the ignored `application-local.properties` and configure local database settings.
3. Backend: `mvn spring-boot:run` (API on port 8080).
4. Frontend: `cd frontend`, `npm install` if needed, then `npm start` (Angular on port 4200).
5. Backend tests: `mvn test`; frontend production build: from `frontend`, `npm run build`.

## 13. Test Credentials

Demo account usernames are defined in the optional sample data. Passwords are intentionally not repeated in this documentation; configure local demo credentials privately.

## 14. Screenshots

No screenshots are included. Capture the Angular login, customer workflows, and admin dashboard after completing live browser verification.

## Verification summary

`mvn test` passed (9 tests). `npm run build` passed with a bundle budget warning. The UI has not been exercised in a browser, and the entity-by-entity CRUD audit against a live session was not completed. See [`EVALUATION_RUBRIC_MAPPING.md`](EVALUATION_RUBRIC_MAPPING.md) for honest criterion status and a demonstration checklist.
