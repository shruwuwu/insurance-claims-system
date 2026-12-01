# REST API reference

All protected routes use the Spring Security session established by `/api/auth/login`. JSON request bodies use `Content-Type: application/json`; upload uses multipart field `file`. Role and ownership checks are enforced on the server.

| Method | Path | Use |
|---|---|---|
| POST | `/api/auth/register` | Register customer |
| POST | `/api/auth/login` | Start session |
| POST | `/api/auth/logout` | End session |
| GET | `/api/auth/me` | Current session user |
| GET, POST | `/api/customers` | List customers (admin), create customer (admin) |
| PUT, DELETE | `/api/customers/{id}` | Update or deactivate customer (admin only; deactivation disables login) |
| GET, PUT | `/api/customers/me` | Read/update own profile |
| GET | `/api/customers/{id}` | Read customer (role/ownership checked) |
| GET, POST | `/api/products` | List products, create product (admin) |
| GET, PUT, DELETE | `/api/products/{id}` | Read/update/delete or deactivate product |
| PUT | `/api/products/{id}/status?status=ACTIVE` | Change product status (admin) |
| POST | `/api/policies/quote` | Calculate a quote |
| GET, POST | `/api/policies` | List visible policies, purchase policy |
| GET | `/api/policies/{id}` | Policy details |
| PUT | `/api/policies/{id}/renew`, `/cancel`, `/approve`, `/reject` | Policy lifecycle actions |
| GET | `/api/policies/summary` | Policy counts and summary |
| GET, POST | `/api/payments` | List visible payments, simulate payment |
| GET | `/api/payments/{id}/receipt` | Payment receipt details |
| GET, POST | `/api/claims` | List visible claims, submit claim |
| GET | `/api/claims/{id}` | Claim details |
| PUT | `/api/claims/{id}/review`, `/approve`, `/reject`, `/settle` | Admin claim workflow |
| POST | `/api/claims/{id}/documents` | Upload claim document |
| GET | `/api/claims/{id}/documents/{docId}` | Download authorized document |
| GET | `/api/security/dashboard` | Security metrics and recent logs (admin) |
| PUT | `/api/security/events/{eventId}/investigate` | Mark event investigated (admin) |
| PUT | `/api/security/users/{userId}/unlock` | Unlock account (admin) |
| GET | `/api/reports/summary` | Admin business summary |
| GET | `/api/dashboard/customer` | Current customer summary |

For exact payload field names and validation messages, see the request/response records in `src/main/java/com/bmsce/insurance/dto/`.
