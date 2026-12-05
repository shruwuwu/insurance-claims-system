# Evaluation Rubric Mapping

Verification status means the strongest evidence currently available. Angular has not been checked in a live browser; all five criteria still need a manual browser demonstration before being described as browser-verified.

## Criterion 1: Entities and CRUD operations — 10 marks

- **Features:** Ten JPA entities and schema relationships; customer accounts can be deactivated/reactivated; products are deleted only if no policy history depends on them and otherwise deactivated; policies and claims use status transitions; claim documents can be replaced and deactivated while retaining their records; payments, security events, login attempts and audit logs preserve their history.
- **Source files:** `src/main/java/com/bmsce/insurance/entity/`, `repository/`, `service/`, `controller/`, `database/schema.sql`, `frontend/src/app/admin-pages.ts`, `frontend/src/app/customer-pages.ts`.
- **Endpoints:** `/api/auth/**`, `/api/customers/**`, `/api/products/**`, `/api/policies/**`, `/api/payments/**`, `/api/claims/**` including document upload/replace/deactivate/download, `/api/security/dashboard`.
- **Demonstrate:** Admin creates/edits/deactivates/reactivates a customer; creates/edits/deactivates a product; customer purchases and pays for a policy and submits a claim; admin reviews it; show payment and security/audit history remains visible.
- **Automated evidence:** `CustomerManagementTest` covers customer create/edit/deactivate/reactivate. `EndToEndFlowTest` covers product create/read/update/delete-or-deactivate, customer/profile/account operations, policy purchase/read/status transitions, payment append-only behavior, claim document upload/read/replace/deactivate, claim transitions, security/audit behavior and role boundaries.
- **Verification status:** **automated test**. The Angular controls are implemented, but visual workflows still need a manual browser check.

## Criterion 2: Form-level validation — 5 marks

- **Features:** Reactive Forms show field-level messages. Backend request DTOs use Bean Validation for auth, customer, product, policy, payment and claim inputs. Service rules check policy coverage, quote/purchase constraints, claim dates/amounts and settlement limits. Document upload checks file type and the 5 MB limit.
- **Source files:** `frontend/src/app/app.ts`, `customer-pages.ts`, `admin-pages.ts`; `src/main/java/com/bmsce/insurance/dto/`, `service/ClaimService.java`, `exception/GlobalExceptionHandler.java`.
- **Endpoints:** `/api/auth/register`, `/api/auth/login`, `/api/customers/**`, `/api/products`, `/api/policies/quote`, `/api/policies`, `/api/payments`, `/api/claims`, `/api/claims/{id}/approve`, `/api/claims/{id}/reject`, `/api/claims/{id}/documents`.
- **Demonstrate:** Submit invalid required/email/password/phone/numeric/date/coverage/rejection/file values, then show the adjacent client message and server response; submit valid values afterward.
- **Automated evidence:** `EndToEndFlowTest` and `ClaimRequestValidationTest` exercise invalid and valid request paths, including future/out-of-period incidents, excess claim and settlement amounts, mandatory rejection reason, disallowed and oversized files.
- **Verification status:** **automated test**. The field-level rendering and interaction need a manual browser check.

## Criterion 3: Angular to backend integration — 5 marks

- **Features:** Angular HttpClient services load and mutate API data; cookie credentials support session authentication; loading, error and empty states are rendered; dashboards use backend records; product list and customer/admin workflows call the REST API.
- **Source files:** `frontend/src/app/app.ts` (HttpClient service classes), `customer-pages.ts`, `admin-pages.ts`, `frontend/src/environments/environment.ts`, `src/main/java/com/bmsce/insurance/security/SecurityConfig.java`.
- **Endpoints:** `/api/auth/**`, `/api/customers/**`, `/api/products/**`, `/api/policies/**`, `/api/payments/**`, `/api/claims/**`, `/api/reports/summary`, `/api/dashboard/customer`, `/api/security/**`.
- **Demonstrate:** Run both servers, sign in, browse products, perform customer and admin operations, and show API responses in the UI. Use the browser Network tab to show the calls and session cookie.
- **Automated evidence:** Angular component tests use `HttpTestingController`; MockMvc tests exercise backend persistence and permissions. The builds check compilation and template wiring.
- **Verification status:** **needs manual browser check**. The HTTP integration is covered in automated tests, but no live browser session was run.

## Criterion 4: Routing — 5 marks

- **Features:** Public, customer and admin routes; `:id` detail routes; authentication and role guards; session restore with `/api/auth/me`; not-found page; shared shell and router outlet.
- **Source files:** `frontend/src/app/app.routes.ts`, `auth.guards.ts`, `app.config.ts`, `app.ts`.
- **Endpoints:** `/api/auth/me` is used to restore the signed-in session; backend authorization protects the corresponding `/api/**` calls.
- **Demonstrate:** Open a protected deep link while signed out; sign in and refresh a detail route; try an admin route as a customer; open an invalid path.
- **Automated evidence:** `app.routes.spec.ts` and app page tests cover route guards and component behavior; build validates route/component imports.
- **Verification status:** **needs manual browser check**. Direct refresh and navigation in a real browser have not been run in this verification.

## Criterion 5: Additional features — 5 marks

- **Features:** API-backed dashboards; simulated payment and receipts; printable policy receipt; claim status timeline, documents and settlement/rejection details; security dashboard with event investigation and account unlock; audit trail.
- **Source files:** `ReportController.java`, `SecurityController.java`, `ClaimController.java`, `SecurityAuditService.java`, `frontend/src/app/customer-pages.ts`, `frontend/src/app/admin-pages.ts`.
- **Endpoints:** `/api/reports/summary`, `/api/dashboard/customer`, `/api/payments/{id}/receipt`, `/api/claims/{id}`, `/api/claims/{id}/documents/{docId}` (GET/PUT/DELETE), `/api/security/dashboard`, `/api/security/events/{eventId}/investigate`, `/api/security/users/{userId}/unlock`.
- **Demonstrate:** Show customer and admin statistics, simulate a failed and successful payment, print/save a policy receipt, review a claim timeline and attachment, investigate a security event, then show the audit trail.
- **Automated evidence:** MockMvc workflow and Angular component tests cover the underlying API paths and rendering of representative states. Maven and Angular builds compile the full app.
- **Verification status:** **needs manual browser check**. Print behavior and the complete live workflows have not been run in a browser.

## Timed faculty demonstration (about 10 minutes)

1. **0:00–1:00 — Start:** Start MySQL, run `mvn spring-boot:run`, then run `npm start` from `frontend`; open `http://localhost:4200`.
2. **1:00–2:00 — Public catalog:** Show products and category filter; select a product to begin purchase.
3. **2:00–4:00 — Customer workflow:** Sign in as a sample customer; show dashboard/profile, purchase quote, policy list/detail and printable receipt.
4. **4:00–5:30 — Payment:** Simulate a payment, show success/failure message, history and receipt.
5. **5:30–7:00 — Claim:** Submit a valid claim and document; show claim details, status timeline and attachment.
6. **7:00–9:00 — Administrator workflow:** Sign in as admin; show dashboard, customer/product status controls, policy review and claim approve/reject/settle screens.
7. **9:00–10:00 — Records/security:** Show payment totals, security events/login attempts/audit logs; explain append-only records and status-based deactivation.

## Known limitations

- No live browser verification is claimed in this document. Faculty demo behavior should be checked manually before evaluation.
- Payments are simulated and do not connect to a real gateway.
- Printable policy/payment receipts use the browser print dialog; there is no server-generated PDF.
- Payment records and security/audit history are intentionally append-only. Deactivated claim documents remain stored for historical integrity.
- The Angular initial bundle is 635.02 kB. Its warning budget is 700 kB; routes are not currently lazy-loaded.
- The local CORS/CSRF configuration is for localhost development and requires hardening before public deployment.
- Maven test initialization recreates `insurance_test` from schema/sample SQL; it must remain separate from `insurance_db`.
