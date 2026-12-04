# Insurance Policy and Claims Management System

A Spring Boot and MySQL application for managing insurance products, customer policies, simulated premium payments, and claims. Spring Boot serves the static HTML, CSS, and JavaScript pages as well as the REST API.

## Requirements and local setup

- Java 21
- Maven 3.10+
- MySQL 8

1. Create the `insurance_db` database and the `insurance_app` MySQL user, then grant the user access to the database.
2. Copy `src/main/resources/application.properties.example` to the git-ignored `src/main/resources/application-local.properties` and set the local database password there. Never commit that local file.
3. Run `database/schema.sql`. To load the local sample users and records, also run `database/sample-data.sql`.
4. Start the application with `mvn spring-boot:run` and open <http://localhost:8080/>.

Run automated tests with `mvn test`. Bootstrap CSS and JavaScript are loaded from jsDelivr, so the browser needs an internet connection for those assets.

## Local demo accounts

These sample credentials are created by `database/sample-data.sql` and verified by `SecurityModuleTest`.

| Role | Username | Demo password |
|---|---|---|
| Administrator | `admin` | `Admin@123` |
| Customer | `arjun` | `Customer@123` |

Use them only with the local sample database. Customer registration is also available from the login page.

## Workflows

- **Administrator:** dashboard, customer list/add/edit/deactivate, product management, policy list, claim review, payment ledger, and security dashboard.
- **Customer:** dashboard, product browsing, policy purchase and renewal, simulated premium payment, claim submission and tracking, supporting document upload, payment history, and profile editing.
- A new policy starts as `PENDING`; a successful simulated premium payment activates it. Claims can be reviewed, approved with a settlement amount, rejected with a reason, and settled.
- Uploads accept PDF, JPG, JPEG, and PNG files up to 5 MB. The backend validates and stores uploaded files under the ignored `uploads/` directory.
- The administrator profile is read-only because the backend has no administrator profile update endpoint.

## JAVA CONCEPTS IMPLEMENTED IN THIS PROJECT

The examples below are copied from the current source. The [Java Concepts Guide](JAVA_CONCEPTS_GUIDE.md) explains each idea in beginner-friendly language and includes comparisons for the viva. The [syllabus mapping](JAVA_SYLLABUS_MAPPING.md) is a concise source index.

| Concept | Where and how it is used | Actual source example |
|---|---|---|
| Classes and objects | `Customer` models customer data; `CustomerService` constructs customer objects for admin creation, and `AuthService` does so for registration. | `Customer customer = new Customer(`<br>`        user,`<br>`        req.getFullName().trim(),`<br>`        req.getPhone().trim(),`<br>`        req.getAddress().trim(),`<br>`        req.getDateOfBirth(),`<br>`        req.getIdProofNumber()`<br>`        );` — `service/CustomerService.java`, `createCustomerByAdmin` |
| Constructors and `this` | `Customer` has an explicit no-argument constructor and a parameterized constructor. The latter calls `super(...)` and assigns fields using `this`. | `this.user = user;` — `entity/Customer.java`, parameterized constructor |
| Methods | `updateContactDetails` changes a customer's contact fields; services call it during profile updates. | `customer.updateContactDetails(req.getFullName().trim(), req.getPhone().trim(), req.getAddress().trim());` — `service/CustomerService.java`, `updateMyProfile` |
| Method overloading | `PremiumCalculator.calculatePremium` accepts a category and values, an `InsuranceProduct`, or an `InsurancePolicy`. | `public BigDecimal calculatePremium(InsuranceProduct product, int durationMonths)` — `service/pricing/PremiumCalculator.java` |
| Inheritance | `Customer` and `Employee` extend the shared abstract `Person` class. | `public class Customer extends Person` — `entity/Customer.java` |
| Method overriding | `Customer` supplies its own `displayDetails` implementation. | `@Override`<br>`public String displayDetails() {` — `entity/Customer.java` |
| Runtime polymorphism | `resolvePlan` returns different subclasses through an `AbstractInsurancePlan` reference; the matching plan's premium method runs. | `AbstractInsurancePlan plan = resolvePlan(category); return plan.calculatePremium(coverageAmount, durationMonths);` — `service/pricing/PremiumCalculator.java`, `calculatePremium` |
| Interfaces | `PaymentServiceImpl` implements the `PaymentService` contract used for payment operations. | `public class PaymentServiceImpl implements PaymentService` — `service/PaymentServiceImpl.java` |
| Abstract classes | `AbstractInsurancePlan` contains common premium logic and is extended by the four insurance plan classes. | `public abstract class AbstractInsurancePlan` — `service/pricing/AbstractInsurancePlan.java` |
| Exception handling | Payment processing handles expected failures and always queues a completion summary in `finally`. | `} finally { notificationQueueService.pushNotification("Payment attempt finished with status: " + statusOutcome); }` — `service/PaymentServiceImpl.java`, `processPayment` |
| Custom exceptions, `throw`, and `throws` | `PaymentFailedException` signals simulated declines; `processPayment` declares it and throws it on failure. | `throw new PaymentFailedException("Simulated payment failed for policy " + policy.getPolicyNumber() + ". Please retry.");` — `service/PaymentServiceImpl.java`, `processPayment` |
| Collections | `PolicyService` uses `ArrayList`, `HashSet`, and `TreeSet`; `ClaimService` uses `LinkedList`; `NotificationQueueService` uses `ArrayDeque`. | `Set<String> sortedPolicyNumbers = new TreeSet<>();` — `service/PolicyService.java`, `getPolicyCollectionsSummary` |
| Generics | `KeyValue<T, U>` stores a pair with declared types; reports use `KeyValue<String, Integer>`. | `public class KeyValue<T, U>` — `util/KeyValue.java` |
| Wrapper classes and autoboxing | The policy summary converts a primitive `double` to `Double` when assigning it to a wrapper variable. | `Double premiumBoxed = p.premiumAmount().doubleValue();` — `service/PolicyService.java`, `getPolicyCollectionsSummary` |
| Packages and access modifiers | Classes are grouped into packages such as `entity`, `service`, and `controller`; classes expose public methods while keeping internal fields private or protected. | `private final CustomerRepository customerRepository;` — `service/CustomerService.java`; `protected String fullName;` — `entity/Person.java` |

## Project documents

- [Java Concepts Guide](JAVA_CONCEPTS_GUIDE.md)
- [Java syllabus mapping](JAVA_SYLLABUS_MAPPING.md)
- [Viva questions](docs/VIVA.md)
- [API endpoints](docs/API.md)
- [Database schema notes](docs/DATABASE.md)
- [Security design](docs/SECURITY.md)
- [Testing notes](docs/TESTING.md)
