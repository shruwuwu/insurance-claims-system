# PROJECT: INSURANCE POLICY AND CLAIMS MANAGEMENT SYSTEM
## BMSCE – CSE (DATA SCIENCE) – SEMESTER III
### Object Oriented Programming with Java – 26CD3AEOOJ

Act as a practical Java Full Stack Developer and student project mentor.

Develop a complete, functional Insurance Policy and Claims Management System using Java, Spring Boot, MySQL, HTML, CSS, JavaScript and Bootstrap.

The application should look and function like a well-developed college student project. It should be professional, clean, useful and properly implemented, but should not be unnecessarily complicated or resemble a large enterprise banking or insurance platform.

The code must be understandable to a Semester III Java student and easy to explain during a practical examination and viva.

The main objective is to demonstrate practical Java programming, object-oriented programming, database connectivity, full-stack development and basic cybersecurity through one integrated project.

# 1. TECHNOLOGY STACK

Frontend:
- HTML5
- CSS3
- JavaScript
- Bootstrap 5

Backend:
- Java 21
- Spring Boot 3
- Spring MVC
- Spring Data JPA
- Hibernate
- Spring Security (basic configuration)

Database:
- MySQL 8

Other tools:
- Maven
- Postman
- MySQL Workbench
- IntelliJ IDEA or VS Code

Use a simple monolithic architecture.

Do not use microservices, Kubernetes, complex cloud infrastructure or unnecessary design patterns.

# 2. USER ROLES

Implement two primary roles:

ADMIN:
- Login.
- View dashboard.
- Add and manage customers.
- Add and manage insurance products.
- View all policies.
- Approve or reject policies.
- View all claims.
- Approve or reject claims.
- View payments.
- View security logs.
- View basic reports.

CUSTOMER:
- Register and login.
- View insurance products.
- Purchase policies.
- View active policies.
- Make simulated premium payments.
- Submit claims.
- Upload supporting documents.
- Track claims.
- View payment history.
- Manage profile.

Keep role management straightforward.

# 3. INSURANCE PRODUCT MANAGEMENT

Include four insurance categories:

1. Health Insurance.
2. Life Insurance.
3. Motor Insurance.
4. Travel Insurance.

Each product should have:
- Product ID.
- Product name.
- Category.
- Description.
- Coverage amount.
- Base premium.
- Duration.
- Status.

Allow administrators to add, update, delete or deactivate products.

Allow customers to browse and view products.

# 4. POLICY MANAGEMENT

Implement:

- Purchase a policy.
- Generate a unique policy number.
- Calculate premium.
- View policy details.
- View active and expired policies.
- Renew policies.
- Cancel policies.
- Track policy duration.

Policy fields:
- Policy ID.
- Policy number.
- Customer ID.
- Product ID.
- Coverage amount.
- Premium amount.
- Start date.
- End date.
- Policy status.

Use simple policy statuses:
- PENDING
- ACTIVE
- EXPIRED
- CANCELLED
- REJECTED

# 5. PREMIUM AND PAYMENT MANAGEMENT

Implement a simple premium calculation formula based on:
- Insurance category.
- Coverage amount.
- Policy duration.

Use understandable formulas and explain them in the documentation.

Implement simulated payment processing.

Features:
- Pay premium.
- Successful or failed payment simulation.
- Payment ID.
- Transaction date.
- Amount.
- Payment status.
- Payment history.
- Generate simple payment receipts.

Do not integrate a complicated real payment gateway.

# 6. CLAIMS MANAGEMENT

Implement the complete basic claim workflow.

Customers can:
- Select an active policy.
- Submit a claim.
- Enter incident date.
- Enter incident description.
- Enter requested claim amount.
- Upload supporting documents.
- Track claim status.

Administrators can:
- View claims.
- Review claim details.
- Approve claims.
- Reject claims.
- Enter rejection reasons.
- Update claim status.
- Record settlement amount.

Claim statuses:
- SUBMITTED
- UNDER_REVIEW
- APPROVED
- REJECTED
- SETTLED

Business rules:
- Only active eligible policies can be used.
- Incident dates must fall within the coverage period.
- Claim amount cannot exceed applicable coverage.
- Rejection reasons must be recorded.
- Customers must only view their own claims.

# 7. BASIC CYBERSECURITY MODULE

Include practical and understandable cybersecurity features without making this a separate complex security product.

Implement:

1. Password hashing using BCrypt.
2. Basic login authentication.
3. Role-based access control.
4. Login attempt tracking.
5. Detection of repeated failed logins.
6. Temporary account lockout or rate limiting.
7. Unauthorized access logging.
8. Basic API protection.
9. Input validation.
10. SQL injection protection through JPA and parameterized queries.
11. Secure file upload validation.
12. Customer data access restrictions.
13. Audit logs for policy and claim modifications.

Create a simple Security Dashboard for administrators.

Display:
- Total failed login attempts.
- Successful logins.
- Suspicious activities.
- Unauthorized access attempts.
- Recent security events.

Store security events in a MySQL table.

Every security statistic must be calculated from actual recorded events. Do not use fabricated dashboard numbers.

Create simple event severity levels:
- LOW
- MEDIUM
- HIGH

Allow administrators to view security logs and investigate suspicious events.

Do not claim that the application can detect every possible cyberattack.

# 8. DATABASE DESIGN

Create a simple, properly related MySQL database.

Use these tables:

1. users
2. customers
3. insurance_products
4. policies
5. payments
6. claims
7. claim_documents
8. security_events
9. login_attempts
10. audit_logs

Implement:
- Primary keys.
- Foreign keys.
- Appropriate relationships.
- NOT NULL constraints.
- UNIQUE constraints.
- Appropriate indexes.
- created_at timestamps.

Use DECIMAL for financial values.

Create:
- schema.sql
- sample-data.sql

Generate a simple ER diagram.

Avoid unnecessary tables and overcomplicated database relationships.

# 9. JAVA CONCEPTS – MANDATORY SYLLABUS INTEGRATION

Demonstrate at least 12 of the 14 prescribed BMSCE Java laboratory topics through the actual project.

The following 12 topics are mandatory:

WEEK 1: STRUCTURE OF A JAVA PROGRAM
- Main Java application.
- Java program structure.
- Packages and imports.
- Main method.
- Explain compilation and execution.

WEEK 2: CLASSES AND OBJECT CREATION
- Customer class.
- InsurancePolicy class.
- Claim class.
- Create and use objects.

WEEK 3: METHODS AND CONSTRUCTORS
- Constructors for Customer and Policy.
- Parameterized constructors.
- this keyword.
- Methods for displaying and updating details.

WEEK 4: METHOD OVERLOADING AND PARAMETER PASSING
- Overload calculatePremium() for different input types.
- Demonstrate passing objects as parameters.
- Explain Java pass-by-value.

WEEK 5: RETURNING OBJECTS
- Create a method that returns a PolicyQuotation object.
- Demonstrate returning newly created objects.

WEEK 6: INHERITANCE AND METHOD OVERRIDING
- Create Person as a base class.
- Extend it into Customer and Employee.
- Override displayDetails().

WEEK 7: DYNAMIC METHOD DISPATCH
- Create an abstract or superclass-based insurance premium calculator.
- Implement HealthInsurance, MotorInsurance and LifeInsurance variations.
- Use superclass references to demonstrate runtime polymorphism.

WEEK 9: INTERFACES AND ABSTRACT CLASSES
- Create PaymentService interface.
- Implement it using a PaymentImplementation class.
- Use abstract classes for common insurance product functionality.

WEEK 10: EXCEPTION HANDLING
- Use try-catch.
- Multiple catch blocks.
- finally.
- Handle invalid claims and failed payments.

WEEK 11: CUSTOM EXCEPTIONS
Create:
- PolicyNotFoundException.
- InvalidClaimException.
- PaymentFailedException.

Use throw and throws.

WEEK 13: GENERICS AND AUTO-BOXING
- Create a generic KeyValue<T,U> class.
- Use it for policy-related key-value data.
- Demonstrate Integer and Double wrapper types.

WEEK 14: COLLECTIONS FRAMEWORK
- ArrayList for policy lists.
- LinkedList for claim history where appropriate.
- HashSet for unique IDs.
- TreeSet for sorted identifiers.
- ArrayDeque for a simple notification queue.

IMPORTANT:
Do not force complicated implementations just to include Java concepts.

Each concept must have a clear, visible implementation and be easy to explain during a viva.

Create a Java syllabus mapping document containing:
- Topic.
- Source file.
- Where it is used in the application.
- Explanation.
- Example output.

The two topics not required in the main application are:
- Week 8: Packages and Access Protection as a separate laboratory demonstration.
- Week 12: Multithreading and Thread Control as a separate laboratory demonstration.

However, organize the application using appropriate Java packages.

# 10. FRONTEND DESIGN

Create a clean, modern, student-project-quality interface.

Use:
- White background.
- Navy-blue primary colour.
- Bootstrap components.
- Simple cards.
- Tables.
- Forms.
- Sidebar navigation.
- Responsive design.

Required pages:

1. Login.
2. Customer registration.
3. Admin dashboard.
4. Customer dashboard.
5. Insurance product listing.
6. Add/edit insurance product.
7. Purchase policy.
8. Policy details.
9. Payment page.
10. Payment history.
11. Submit claim.
12. Claims management.
13. Claim details.
14. Security dashboard.
15. User profile.

Use JavaScript and Axios or Fetch API to communicate with Spring Boot REST APIs.

Every button, form, and major feature must work.

Avoid excessive animations, unnecessary visual effects, and complicated dashboard layouts.

# 11. BACKEND STRUCTURE

Use a simple layered architecture:

controller/
service/
repository/
entity/
dto/
exception/
config/

Implement:
- CustomerController.
- ProductController.
- PolicyController.
- PaymentController.
- ClaimController.
- SecurityController.
- AuthController.

Use services for business logic and repositories for database operations.

Implement proper validation and global exception handling.

Use DTOs where they make the code clearer and safer.

# 12. PROJECT TESTING

Test:

- Customer registration.
- Login.
- Product creation.
- Policy purchase.
- Premium calculation.
- Payment processing.
- Claim submission.
- Claim approval.
- Claim rejection.
- Unauthorized access.
- Failed login detection.
- File upload validation.

Ensure the backend compiles and all APIs function correctly.

# 13. SAMPLE DATA

Provide:
- One administrator.
- Five customers.
- Four insurance products.
- Multiple policies.
- Multiple claims.
- Sample payment records.
- Sample security events.

Provide local demonstration credentials for the administrator and customers.

# 14. PROJECT DOCUMENTATION

Generate:

1. README.md.
2. Project overview.
3. Technology stack.
4. System architecture.
5. Database ER diagram.
6. Database schema.
7. API documentation.
8. Java concepts mapping.
9. Java viva questions and answers.
10. Security implementation explanation.
11. Installation instructions.
12. Testing documentation.

Include screenshots or screenshot placeholders for the final project report.

# 15. EXECUTION

Backend:
mvn spring-boot:run

Frontend:
Run using a local development server.

Database:
Create the MySQL database and execute schema.sql and sample-data.sql.

Provide complete environment configuration instructions.

# 16. STRICT REQUIREMENTS

- Keep the project suitable for a Semester III student.
- Do not overengineer.
- Do not use microservices.
- Do not use unnecessary advanced Java concepts.
- Do not create unnecessary modules.
- Do not generate complicated infrastructure.
- Do not use dummy data instead of actual database operations.
- Do not leave buttons non-functional.
- Do not skip backend integration.
- Do not omit the 12 mandatory Java concepts.
- Do not make the code unnecessarily lengthy.
- Prefer readable methods and meaningful variable names.
- Keep business logic simple and understandable.
- Make sure all important features work end to end.
- Ensure that the application looks like a genuine student-developed project rather than a generic AI-generated enterprise template.

# 17. DEVELOPMENT ORDER

Develop in this order:

Phase 1: Project setup and database design.

Phase 2: Java entity classes and the 12 Java concept implementations.

Phase 3: Spring Boot backend and REST APIs.

Phase 4: MySQL integration.

Phase 5: Authentication and basic cybersecurity.

Phase 6: Customer and insurance product management.

Phase 7: Policy and premium management.

Phase 8: Payment and claims management.

Phase 9: Frontend development and integration.

Phase 10: Testing, bug fixing and documentation.

At each stage, provide the files created, their purpose, and how to execute and test them.

Start by designing the database schema, project structure, and Java concept mapping. Then build the working application phase by phase.

FINAL OBJECTIVE:

Create a functional Java Full Stack Insurance Policy and Claims Management System that demonstrates 12 prescribed Java laboratory concepts, uses a real MySQL database, provides a professional frontend, and includes practical cybersecurity features.

The project must be simple enough for a Semester III student to understand every major class, method, database operation, and workflow and confidently explain the implementation during a practical examination and viva. ya ye use kar antiv gravit mein daldo