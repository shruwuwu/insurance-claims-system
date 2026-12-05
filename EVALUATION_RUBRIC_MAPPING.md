# Evaluation Rubric Mapping

Statuses below reflect source inspection and commands run in this workspace. UI workflows have not been browser-tested.

## 1. Entity CRUD and persistence — 10 marks

**Implemented:** JPA mappings, repositories, and REST endpoints exist for the requested entities. Customer/product deactivation and policy/claim transitions preserve relationships. Payments and security/audit history are append-only by design.

**Files:** `src/main/java/com/bmsce/insurance/entity`, `repository`, `controller`, `service`; `database/schema.sql`.

**APIs:** `/api/customers`, `/api/products`, `/api/policies`, `/api/payments`, `/api/claims`, `/api/security/dashboard`, `/api/auth`.

**Demo:** Create a customer/product, purchase a policy, simulate payment, submit/review a claim, and inspect security history.

**Status:** Backend coverage exists and `mvn test` passed (9 tests). Per-entity CRUD was not fully exercised against MySQL. Angular does not yet expose every create/update/delete operation; mapping and gaps are listed in README.

## 2. Form validation — 5 marks

**Implemented:** DTO Bean Validation and server-side business rules for registration, profile, product, policy, payment, claim and claim review. Angular login/register, profile, and claim starter forms use Reactive Forms.

**Files:** `dto/*Dto.java`, `service/ClaimService.java`, `frontend/src/app/app.ts`.

**APIs:** `POST /api/auth/register`, `/api/products`, `/api/policies`, `/api/payments`, `/api/claims`; customer update and claim review routes.

**Demo:** Try invalid registration values and invalid claim values, then inspect the server response.

**Status:** Backend validation exists. Angular field-level messages are rudimentary; comprehensive validation, file upload validation UI, and API field-error mapping are incomplete. Invalid and valid form submissions were not browser-tested.

## 3. Angular to backend integration — 5 marks

**Implemented:** Angular HttpClient calls the session-backed REST API with credentials; seven named service classes are available. CORS allows the local Angular origin.

**Files:** `frontend/src/app/app.ts`, `frontend/src/environments/environment.ts`, `SecurityConfig.java`.

**APIs:** Service calls address auth, customers, products, policies, payments, claims, security and report endpoints.

**Demo:** Start backend and `ng serve`, sign in, and inspect real API data.

**Status:** Build verified; browser/API workflow not verified. Several pages are generic data views and some actions/forms are incomplete, so the criterion is only partially satisfied.

## 4. Routing — 5 marks

**Implemented:** The rubric routes are declared, including `:id` paths, auth/role guards, and a not-found page. Guards restore a session using `/api/auth/me`.

**Files:** `frontend/src/app/app.routes.ts`, `app.config.ts`, `app.ts`.

**Demo:** Refresh a protected route while signed in, then try customer access to an admin URL.

**Status:** Angular production build passed. Browser refresh and role-denial behavior were not manually tested.

## 5. Additional features — 5 marks

**Implemented in backend:** Simulated payments; report summaries; claim timeline data, document upload/download; security events, failed-login tracking, audit logs; policy status workflows.

**Files/APIs:** `ReportController`, `ClaimController`, `SecurityController`, `/api/reports/summary`, `/api/dashboard/customer`, `/api/claims`, `/api/security/dashboard`.

**Demo:** Show dashboard values, simulate a payment, inspect the claim timeline/security records.

**Status:** Backend endpoints exist and current test suite passes. Angular visualizations, printable receipts, claim timeline, file controls, and security investigation controls remain incomplete; no live UI demonstration was performed.

## Faculty demonstration sequence

1. Start MySQL and Spring Boot, then Angular.
2. Browse public products; register or sign in with a privately configured local account.
3. Show customer dashboard/profile, purchase a product, inspect policies, simulate payment, and submit a claim.
4. Sign in as admin; show report data and inspect customer/product/policy/claim/security screens.
5. Explain that payment and audit/security records are append-only and show the README CRUD table.

Do not claim an item as verified until its live UI/API workflow has been demonstrated.
