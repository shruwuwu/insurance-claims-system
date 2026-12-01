# Database notes

The application uses MySQL database `insurance_db` and the SQL scripts under `database/`. Financial values use decimal columns. JPA entities and relationships are in `src/main/java/com/bmsce/insurance/entity/`; `schema.sql` is the schema reference and `sample-data.sql` is optional demo content.

```mermaid
erDiagram
  USERS ||--o| CUSTOMERS : has
  CUSTOMERS ||--o{ POLICIES : owns
  INSURANCE_PRODUCTS ||--o{ POLICIES : selected_for
  POLICIES ||--o{ PAYMENTS : receives
  POLICIES ||--o{ CLAIMS : supports
  CLAIMS ||--o{ CLAIM_DOCUMENTS : includes
  USERS ||--o{ SECURITY_EVENTS : creates
  USERS ||--o{ LOGIN_ATTEMPTS : attempts
  USERS ||--o{ AUDIT_LOGS : performs
```

`users` holds login identities and roles; `customers` holds customer profile data. Products are referenced by policies; payments and claims refer to policies; uploaded document metadata refers to claims. Security events, login attempts and audit logs record authentication and administrative actions. Foreign keys and unique constraints are declared in the SQL schema.

Run `database/schema.sql` before optional `database/sample-data.sql`. Keep `application-local.properties` outside version control.
