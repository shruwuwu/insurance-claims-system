# BMSCE Evaluation Rubric Mapping

This document records only behavior present in the repository. Build status is reported separately from workflows that need a configured MySQL database and browser session.

## 1. Entities and CRUD Operations — 10 marks

**Implemented features:** Ten requested entity types are mapped to MySQL with JPA entities and repositories. Business records use appropriate status changes or immutable history. Customer-owned policies, claims, payments, and documents are checked against the signed-in customer. Admin management endpoints use Spring Security and/or method security.

**Relevant source:** `entity/`, `repository/`, `controller/`, `service/`, `security/SecurityConfig.java`, `database/schema.sql`.

**APIs:** Customers `/api/customers`; products `/api/products`; policies `/api/policies`; payments `/api/payments`; claims `/api/claims`; security `/api/security/dashboard`; report `/api/reports/summary`; authentication `/api/auth`.

**Demonstrate:** Register or sign in, edit own profile, create/edit/deactivate a customer as admin, create/edit/deactivate a product, purchase a policy, make a simulated payment, file/track a claim with a document, then review/settle or reject it as admin. Inspect the security dashboard for persisted login attempts, events, and audit records.

**Verification status:** `mvn test` passed against the configured MySQL 8 database: 9 tests, 0 failures/errors/skips. This validates the existing automated integration/security/customer/Java concept suite. Not every entity exposes unrestricted CRUD: payment, login attempt, and audit history are intentionally immutable; claim documents have no delete endpoint; user is managed through registration/customer lifecycle/security unlock. The detailed mapping is in README.

## 2. Form-Level Validation — 5 marks

**Implemented features:** HTML required/type/min/pattern/date browser validation, claim amount/file checks in JavaScript, Jakarta Bean Validation on request DTOs, and service-level ownership/date/coverage/settlement rules. Uploads enforce extension/content type and 5 MB size on the server.

**Relevant source:** `dto/AuthDto.java`, `dto/CustomerDto.java`, `dto/ProductDto.java`, `dto/PolicyDto.java`, `dto/PaymentDto.java`, `dto/ClaimDto.java`, `service/ClaimService.java`, `exception/GlobalExceptionHandler.java`, `static/register.html`, `static/js/pages.js`.

**APIs:** Validated endpoints include `/api/auth/register`, `/api/customers`, `/api/customers/me`, `/api/products`, `/api/policies/quote`, `/api/policies`, `/api/payments`, `/api/claims`, `/api/claims/{id}/approve`, and `/api/claims/{id}/reject`.

**Demonstrate:** Try blank/invalid registration, weak password, invalid phone, nonpositive product values, future incident date, a claim amount over coverage, and an unsupported or oversized file; then submit valid values and observe API results.

**Verification status:** Implemented in current JavaScript frontend and backend. Angular Reactive Forms are absent because this is not an Angular application. Full invalid/valid browser workflow verification requires running with MySQL.

## 3. Angular to Backend Integration — 5 marks

**Implemented features:** Existing JavaScript pages use same-origin `fetch` through `apiFetch`; the UI reads and writes actual API data and relies on session cookies. There is no hardcoded data substituted for the API.

**Relevant source:** `src/main/resources/static/js/app.js`, `static/js/pages.js`, page-specific scripts, `controller/`, `service/`.

**APIs:** All `/api/**` endpoints listed in README and `docs/API.md` are called by the relevant pages.

**Demonstrate:** Use the forms and dashboards to observe real API data; verify MySQL changes after customer/product/policy/payment/claim operations.

**Verification status: NOT SATISFIED.** The rubric specifically calls for Angular migration when the current frontend is plain JavaScript. This repository has no Angular project, `HttpClient` services, Angular Reactive Forms, or Angular Router. The existing JS-to-Spring integration works as an application pattern but does not earn the requested Angular-specific criterion. Do not describe it as Angular integration.

## 4. Routing — 5 marks

**Implemented features:** Separate Spring-served pages, login redirect and role-aware page checks via `requireAuth`, role-restricted API operations, and query-string IDs for policy/claim detail. Backend security remains the actual authority boundary.

**Relevant source:** `static/*.html`, `static/js/app.js`, `security/SecurityConfig.java`, controller method authorization.

**APIs:** `/api/auth/me` supports login state; protected `/api/**` endpoints reject anonymous requests and admin endpoints reject customer roles.

**Demonstrate:** Sign in as customer and admin and follow each role's navigation. As a customer, try opening the admin pages/API; confirm the UI redirects and protected APIs return 403. Refresh a detail page with its `?id=` query parameter.

**Verification status: PARTIAL.** Existing page navigation and backend access control are implemented. Angular Router, `:id` path routes, SPA guards, custom 404 handling, and refresh fallback for SPA routes are not implemented.

## 5. Additional Features — 5 marks

**Implemented features:** Simulated payment processing; database-derived dashboard statistics; printable policy receipt via browser print/Save as PDF; claim status timeline and settlement/rejection information; persisted security events, failed logins, locked accounts, audit log, investigation, and unlock actions.

**Relevant source:** `PaymentServiceImpl.java`, `ReportController.java`, `SecurityAuditService.java`, `ClaimService.java`, `static/policy-details.html`, `static/security-dashboard.html`.

**APIs:** `/api/payments`, `/api/payments/{id}/receipt`, `/api/reports/summary`, `/api/dashboard/customer`, `/api/claims/{id}`, `/api/security/dashboard`, `/api/security/events/{id}/investigate`, `/api/security/users/{id}/unlock`.

**Demonstrate:** Complete a simulated payment; print a policy receipt to PDF; file a claim and inspect its timeline as customer; review it as admin and show status/settlement; generate failed logins and inspect/unlock in security dashboard.

**Verification status:** Implemented in source. Gateway is simulated, not a real payment provider. Policy receipt uses browser printing, not a server-generated PDF. Database-backed behavior must be demonstrated with MySQL configured.

## Practical Faculty Demonstration Checklist

1. Start MySQL and the Spring Boot app; show the home/login page and explain the single-origin application architecture.
2. Register a customer with valid details, then attempt invalid email, weak password, or invalid phone and show the field/browser rejection.
3. Sign in as customer; browse database-backed products and inspect dashboard values.
4. Purchase a policy, show quote calculation and pending policy, make a simulated payment, and show the payment ledger/receipt.
5. Print a policy receipt and choose Save as PDF.
6. Submit a claim with a document; show claim status, submission date, and timeline. Try a claim above coverage to show validation.
7. Sign out and sign in as admin; create/edit/deactivate a product or customer and show the admin dashboard.
8. Review the claim, approve with a settlement or reject with a reason, then show the customer-facing updated status.
9. Show failed-login/security events and audit history, investigate an event, and unlock a locked account if one was generated.
10. Explain that payment is simulated and clearly call out the Angular migration and Angular Router as remaining rubric gaps.

## Build and Test Verification

`mvn test` completed successfully on 2026-12-05: 9 tests passed, 0 failures, 0 errors, 0 skipped. MySQL 8 was available to the integration tests. This test suite does not automate every manual browser form and route in the demonstration checklist; those should be verified live as described in `docs/TESTING.md`.
