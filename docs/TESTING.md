# Testing notes

Run `mvn test` from the project root. The current suite contains eight tests across `ContextAndDatabaseIntegrationTest`, `EndToEndFlowTest`, `JavaConceptsTest`, and `SecurityModuleTest`. The Spring integration tests connect to the configured MySQL database, so the local database and application properties must be available.

The automated suite covers application/database context, a backend workflow, Java concept examples, and security behavior. It does not replace a complete manual browser pass through all frontend pages. Manual checks for the report: register, login as both roles, create/edit a product, quote and buy a policy, simulate payment, submit and review a claim, attempt unauthorized access, trigger lockout, and upload an allowed and disallowed file.

## Screenshot placeholders

Save evidence under `docs/screenshots/`: login, admin dashboard, customer dashboard, product form, policy quote, payment history, claim submission, claim detail, and security dashboard.
