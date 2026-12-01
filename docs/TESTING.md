# Testing notes

Run `mvn test` from the project root. The current suite contains eight tests across `ContextAndDatabaseIntegrationTest`, `EndToEndFlowTest`, `JavaConceptsTest`, and `SecurityModuleTest`. The Spring integration tests connect to the configured MySQL database, so the local database and application properties must be available.

The automated suite covers application/database context, a MockMvc workflow, Java concept examples, security behavior, and admin customer management. The end-to-end workflow registers and logs in a customer, creates a product as admin, quotes and purchases a policy, pays, submits and approves a claim, submits and rejects a second claim with a reason, checks anonymous and customer-forbidden access, and uploads both allowed PDF and rejected executable types. `SecurityModuleTest` verifies failed-login lockout and admin/customer access. The customer management test verifies create, edit, and deactivate.

Latest local run: `mvn test` completed with **9 tests, 0 failures, 0 errors**. The integration tests connect to the configured MySQL database. This does not replace a full browser visual pass.

## Screenshot placeholders

Save evidence under `docs/screenshots/`: login, admin dashboard, customer dashboard, product form, policy quote, payment history, claim submission, claim detail, and security dashboard.
