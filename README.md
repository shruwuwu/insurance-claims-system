# Insurance Policy and Claims Management System

A student sized insurance management system built with Spring Boot, Java 21, MySQL, and a responsive HTML/CSS/JavaScript frontend. Spring Boot serves the frontend and REST API from one origin. It supports customer registration, products, policies, simulated payments, claims and documents, and admin review and security screens.

## Project Overview

Customers can register, manage their own profile, browse products, purchase policies, pay premiums using the simulated payment workflow, and submit and track claims. Administrators can manage customers and products, review policies and claims, inspect payments, and investigate security activity. The application preserves records with status changes where deleting them would damage policy, payment, claim, or audit history.

## Technology Stack

- Java 21, Spring Boot 3.4, Spring MVC, Spring Data JPA, Spring Security, Bean Validation
- MySQL 8
- HTML5, CSS, JavaScript, Bootstrap 5
- Maven

The current frontend is plain JavaScript, not Angular. There are no Angular Reactive Forms, Angular services, or Angular Router in this repository. Browser pages use `fetch` through `apiFetch`; the Spring API remains the source of persisted data. See [Angular and Spring Boot Integration](#angular-and-spring-boot-integration) for the current status.

## System Architecture

The browser loads static pages from Spring Boot. Pages call REST controllers; controllers validate request DTOs and delegate business rules to services. Services use Spring Data JPA repositories to read and write MySQL entities. Spring Security uses session authentication and role checks; customer-specific service methods enforce record ownership. Audit and security services persist activity records.

## Database Design

The schema is maintained in [`database/schema.sql`](database/schema.sql); local sample records are in [`database/sample-data.sql`](database/sample-data.sql). Tables include users, customers, insurance products, policies, payments, claims, claim documents, security events, login attempts, and audit logs. Policies refer to customers and products; payments refer to policies and customers; claims refer to policies and customers; documents refer to claims. User and customer profiles are linked. See [`docs/DATABASE.md`](docs/DATABASE.md).

## Entity and CRUD Mapping

“Delete” describes the implemented safe action. Financial and security history is immutable through the API; record status is used where appropriate.

| Entity | Create | Read | Update | Delete/Deactivate | API Endpoint |
|---|---|---|---|---|---|
| User | Register customer; admin-created customer creates a user | Current session via `/api/auth/me`; user details included in customer/security responses | No general user edit API; admin can unlock account | Customer deactivation disables associated user; no hard delete | `POST /api/auth/register`, `GET /api/auth/me`, `POST /api/customers`, `DELETE /api/customers/{id}`, `PUT /api/security/users/{userId}/unlock` |
| Customer | Admin create or registration | Admin list/detail; own profile | Admin detail or own profile | Admin deactivation; no hard delete | `/api/customers`, `/api/customers/{id}`, `/api/customers/me` |
| InsuranceProduct | Admin create | Public product catalog; detail | Admin edit/status | Delete unused product; deactivate if policies exist | `/api/products`, `/api/products/{id}`, `/api/products/{id}/status` |
| Policy | Customer purchase | Customer-owned or admin list/detail | Renew/cancel/approve/reject status transitions | Cancel; no hard delete | `/api/policies`, `/api/policies/{id}`, `/api/policies/{id}/renew`, `/cancel`, `/approve`, `/reject` |
| Payment | Simulated premium payment | Own payment history or admin ledger; receipt | No edit to financial records | No delete; immutable transaction record | `POST /api/payments`, `GET /api/payments`, `GET /api/payments/{id}/receipt` |
| Claim | Customer submits against own active policy | Own claims or admin list/detail | Admin review/approve/reject/settle status transitions | No hard delete; retains review history | `/api/claims`, `/api/claims/{id}`, `/api/claims/{id}/review`, `/approve`, `/reject`, `/settle` |
| ClaimDocument | Upload to an owned claim | Document metadata and authorized download | No edit | No delete API; kept with claim record | `POST /api/claims/{id}/documents`, `GET /api/claims/{id}/documents/{docId}` |
| SecurityEvent | Security service records events | Admin security dashboard | Admin marks investigated | No delete | `GET /api/security/dashboard`, `PUT /api/security/events/{eventId}/investigate` |
| LoginAttempt | Authentication service records success/failure | Admin security dashboard | Immutable | No delete | `GET /api/security/dashboard` (recent login attempts) |
| AuditLog | Services record business/security changes | Admin security dashboard; claim timeline | Immutable | No delete | `GET /api/security/dashboard` (recent audit logs) |

## Form Validation

Forms use native HTML required, email, numeric, pattern, and date constraints, with additional client checks for claim coverage and document type/size. Backend request DTOs use Jakarta Bean Validation; claim services also enforce active policy, incident dates within the policy period, ownership, requested amount within coverage, and settlement amount limits. Client checks improve feedback but are not trusted as security controls. Invalid server requests receive a 400 JSON response with field errors.

Validation is implemented for registration/login, customer profile and admin customer creation, product creation/editing, policy quote/purchase, payments, claims, and claim review. Passwords must have at least six characters including a letter and a number; phone values are checked against a practical phone-character pattern. Uploaded claim documents are limited to PDF/JPG/JPEG/PNG and 5 MB.

## Angular and Spring Boot Integration

The existing frontend is plain HTML, CSS, and JavaScript. It is served by Spring Boot and calls the real REST API using same-origin `fetch` (`apiFetch` in `static/js/app.js`). This keeps session cookies and role enforcement in place and reads/writes persisted data through backend services. CORS is not needed for this same-origin setup.

**Angular migration status: not implemented.** The current repository does not contain an Angular application, `HttpClient` services, Reactive Forms, or Angular route guards. The rubric explicitly requires Angular when the current frontend is plain JavaScript, so this criterion is not yet satisfied. The project pages and APIs are integrated and functional, but should not be described as Angular integration.

## Routing Implementation

The current frontend uses separate Spring-served HTML pages with `requireAuth()` and role checks in JavaScript. The backend independently enforces authorization on API requests. Detail screens pass IDs in query strings (for example, `claim-details.html?id=...` and `policy-details.html?id=...`), rather than Angular route parameters.

| User-facing route/page | Purpose |
|---|---|
| `/login.html`, `/register.html` | Public authentication |
| `/products.html` | Product browsing |
| `/customer-dashboard.html`, `/profile.html` | Customer dashboard and profile |
| `/purchase-policy.html`, `/policy-details.html` | Purchase and policy list/details |
| `/payment.html`, `/payment-history.html` | Payment and receipts |
| `/submit-claim.html`, `/claims.html`, `/claim-details.html` | Claim submission, list, tracking/review |
| `/admin-dashboard.html`, `/customers.html`, `/product-form.html` | Admin dashboard and management |
| `/security-dashboard.html` | Admin security monitoring |

This is not Angular Router: no SPA route guards, parameter routes, or custom 404 route are implemented. Direct API access remains protected by Spring Security.

## Additional Features

- Database-backed admin/customer dashboard counts and customer policy/payment/claim totals.
- Simulated payment processing with success/failure status and transaction references; no real gateway is configured.
- Printable policy receipt: use **Policy receipt** beside a policy and choose the browser's print or Save as PDF option.
- Claim tracking timeline built from persisted audit logs, plus supporting-document upload/download.
- Failed login tracking, account lockouts/unlock, suspicious event investigation, and audit history in the admin security dashboard.
- Product/customer deactivation and policy/claim status transitions preserve relationships and history.

## Java Concepts Implemented

Classes and objects, constructors, methods, method overloading, inheritance, method overriding, runtime polymorphism, interfaces, abstract classes, collections, generics, wrapper classes/autoboxing, packages, access modifiers, exception handling, and custom exceptions are used in the actual source. Examples and file references are in [`JAVA_CONCEPTS_GUIDE.md`](JAVA_CONCEPTS_GUIDE.md) and [`JAVA_SYLLABUS_MAPPING.md`](JAVA_SYLLABUS_MAPPING.md).

## API Endpoints

| Area | Endpoints |
|---|---|
| Authentication | `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/logout`, `GET /api/auth/me` |
| Customers | `GET/POST /api/customers`, `GET/PUT/DELETE /api/customers/{id}`, `GET/PUT /api/customers/me` |
| Products | `GET /api/products`, `GET /api/products/{id}`, `POST /api/products`, `PUT/DELETE /api/products/{id}`, `PUT /api/products/{id}/status` |
| Policies | `POST /api/policies/quote`, `POST/GET /api/policies`, `GET /api/policies/{id}`, `PUT /api/policies/{id}/renew|cancel|approve|reject`, `GET /api/policies/summary` |
| Payments | `POST/GET /api/payments`, `GET /api/payments/{id}/receipt` |
| Claims | `POST/GET /api/claims`, `GET /api/claims/{id}`, `PUT /api/claims/{id}/review|approve|reject|settle`, document upload/download routes under `/api/claims/{id}/documents` |
| Reports and security | `GET /api/reports/summary`, `GET /api/dashboard/customer`, `GET /api/security/dashboard`, `PUT /api/security/events/{id}/investigate`, `PUT /api/security/users/{id}/unlock` |

Role requirements and request details are documented in [`docs/API.md`](docs/API.md).

## Installation and Execution

Requirements: Java 21, Maven 3.10+, and MySQL 8.

1. Create the `insurance_db` database and a local `insurance_app` user with access to it.
2. Copy `src/main/resources/application.properties.example` to the git-ignored `src/main/resources/application-local.properties`; configure the local database password.
3. Run `database/schema.sql`. Optionally run `database/sample-data.sql` for demo accounts and records.
4. Start the application with `mvn spring-boot:run` and visit <http://localhost:8080/>.
5. Run the automated suite with `mvn test`.

Bootstrap is loaded from jsDelivr, so browser internet access is needed for the styling scripts and CSS.

## Test Credentials

Loaded by `database/sample-data.sql`; use only with a local demo database.

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `Admin@123` |
| Customer | `arjun` | `Customer@123` |

## Screenshots

No screenshots are checked into this repository yet. Capture the dashboards, customer purchase/payment flow, claim tracking, and admin claim/security screens during the live demo and add them here before submission.

## Evaluation and Demonstration

See [EVALUATION_RUBRIC_MAPPING.md](EVALUATION_RUBRIC_MAPPING.md) for criterion-by-criterion implementation status and a faculty demonstration checklist. The Angular and Angular Router rubric items are explicitly marked incomplete.
