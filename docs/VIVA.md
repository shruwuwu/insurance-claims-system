# Java viva questions and short answers

For project-backed Java concept definitions and code examples, see [JAVA_CONCEPTS_GUIDE.md](../JAVA_CONCEPTS_GUIDE.md) and the [syllabus mapping](../JAVA_SYLLABUS_MAPPING.md). Project setup and workflows are in [README.md](../README.md).

1. **What does Spring Boot do here?** It starts the application and configures the embedded web server and Spring components.
2. **What is a JPA entity?** A Java class mapped to a database table, such as `InsurancePolicy`.
3. **Why use a repository?** It gives the service database operations without writing repetitive SQL.
4. **What is a DTO?** A request or response object that controls data crossing the API boundary.
5. **How is a password stored?** As a BCrypt hash, not as the original password.
6. **What is role-based access?** Access rules use the authenticated user's role, such as `ADMIN`.
7. **What does `@Valid` do?** It asks Bean Validation to check request fields before service logic runs.
8. **What is an interface?** A type that declares behavior implemented by a concrete class; `PaymentService` is an example.
9. **What is overriding?** A child class supplies its own implementation of an inherited method.
10. **What is method overloading?** Multiple methods share a name but accept different parameter lists.
11. **What does a foreign key provide?** It links records and helps preserve valid relationships between tables.
12. **Why simulate payment?** It demonstrates payment workflow without handling real financial credentials.
