# Java Concepts: Syllabus Mapping

This is a concise index of Java concepts verified against the current source code. It maps concepts to real classes and their role in the application; it does not claim coverage of particular course weeks. See [JAVA_CONCEPTS_GUIDE.md](JAVA_CONCEPTS_GUIDE.md) for definitions, copied code examples, behaviour, and viva explanations. See [README.md](README.md) for the project overview and setup.

| Java concept | Source file and class | How the project uses it |
|---|---|---|
| Classes and objects | `entity/Customer.java`, `entity/InsurancePolicy.java`, `service/CustomerService.java` — `Customer`, `InsurancePolicy`, `CustomerService` | Entities model customer and policy data; services create and operate on entity objects. |
| Constructors, `this`, and `super` | `entity/Person.java` — `Person`; `entity/Customer.java` — `Customer`; `entity/Employee.java` — `Employee` | Explicit no-argument and parameterized constructors initialize entity and staff objects. `Customer` uses `this` for fields and `super(...)` for inherited person values. |
| Methods | `entity/Customer.java` — `updateContactDetails`; `service/CustomerService.java` — `updateMyProfile` | Customer methods update contact data and are called by the profile workflow. |
| Method overloading | `service/pricing/PremiumCalculator.java` — `calculatePremium` | Three overloads accept a category plus values, an `InsuranceProduct`, or an `InsurancePolicy`. |
| Inheritance | `entity/Person.java`, `entity/Customer.java`, `entity/Employee.java` | `Customer` and `Employee` extend the shared `Person` base class. |
| Method overriding | `entity/Customer.java` — `displayDetails`; `entity/Employee.java` — `displayDetails` | Each subclass returns a type-specific summary using the inherited method signature. |
| Runtime polymorphism / dynamic dispatch | `service/pricing/PremiumCalculator.java` — `resolvePlan`, `calculatePremium`; `service/pricing/HealthInsurancePlan.java`, `LifeInsurancePlan.java`, `MotorInsurancePlan.java`, `TravelInsurancePlan.java` | A category plan is returned and referenced as `AbstractInsurancePlan`; Java invokes the concrete plan's overridden premium method. |
| Interfaces | `service/PaymentService.java` — `PaymentService`; `service/PaymentServiceImpl.java` — `PaymentServiceImpl` | The payment interface defines operations implemented by the service class. Spring injects the service for payment workflows. |
| Abstract classes | `service/pricing/AbstractInsurancePlan.java` — `AbstractInsurancePlan` | Shared premium logic is extended by category-specific plan classes. |
| Exception handling | `service/PaymentServiceImpl.java` — `processPayment`; `exception/GlobalExceptionHandler.java` — `GlobalExceptionHandler` | `try`, `catch`, and `finally` handle payment outcomes; the global handler returns structured API errors. |
| Custom exceptions, `throw`, and `throws` | `exception/PaymentFailedException.java`, `exception/InvalidClaimException.java`, `exception/PolicyNotFoundException.java`; `service/PaymentServiceImpl.java`; `service/ClaimService.java` | Business-specific exceptions represent failed payments, invalid claims, and missing policies. Methods throw them and declare them where shown in source. These exceptions extend `RuntimeException`. |
| Collections Framework | `service/PolicyService.java` — `getPolicies`, `getPolicyCollectionsSummary`; `service/ClaimService.java` — `toDto`; `service/NotificationQueueService.java` — notification queue | Uses `ArrayList`, `HashSet`, `TreeSet`, `LinkedList`, and `ArrayDeque` for policy results, unique/sorted numbers, timelines, and recent notifications. |
| Generics | `util/KeyValue.java` — `KeyValue<T, U>`; `service/PolicyService.java`; `controller/ReportController.java` | Typed key-value entries hold policy premiums and category counts. |
| Wrapper classes and autoboxing | `service/PolicyService.java` — `getPolicyCollectionsSummary`; `controller/ReportController.java` — `getAdminReports` | The policy summary assigns a primitive `double` to `Double`; report counters use `Integer` values in generic collections. |
| Packages and access modifiers | `com.bmsce.insurance.entity`, `.service`, `.controller`, `.repository`; e.g. `entity/Person.java`, `service/CustomerService.java` | Packages group the application layers; `private`, `protected`, and `public` members control access. |

### Concepts not presented as separate project demonstrations

- The project does not use `LinkedHashSet` or `TreeMap`; it uses other collection types listed above.
- There is no checked custom exception example: the project-specific exceptions extend `RuntimeException`.
- The payment `finally` block records a completion notification; it is not used to demonstrate closing file or database resources.

## Related project documents

- [Project overview and setup](README.md)
- [Beginner Java concepts guide](JAVA_CONCEPTS_GUIDE.md)
- [Viva questions](docs/VIVA.md)
