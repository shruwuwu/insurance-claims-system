# Security implementation

- Spring Security authenticates users and separates `ADMIN` and `CUSTOMER` authorities.
- Passwords are stored using BCrypt hashes. Login attempt records support temporary lockout; security events track failed and successful authentication plus denied access.
- The security dashboard reads recorded metrics from the database. Admins can investigate events and unlock accounts.
- Customer-owned policy, payment, claim, and document access is checked in services/controllers.
- DTO validation protects inputs; JPA repositories use parameterized queries rather than hand-built SQL.
- Claim uploads are validated by the claim service. Upload limits and allowed formats are enforced there; this is a student project control, not a full malware scanning service.
- Payments are simulated. No card or bank data is sent to a payment provider.

Use only on a trusted local network for the class demonstration. Configure secrets in ignored local properties and replace sample passwords before any shared deployment.
