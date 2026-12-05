# Java Concepts: Syllabus Mapping

This mapping uses the BMSCE lab week names and numbers from [`PROJECT_SPEC.md`](PROJECT_SPEC.md). A week is mapped only where the corresponding concept appears in the project source. “Not demonstrated” means there is no implementation of that lab topic in this project. See [JAVA_CONCEPTS_GUIDE.md](JAVA_CONCEPTS_GUIDE.md) for definitions, copied code examples, behaviour, and viva explanations. See [README.md](README.md) for the project overview and setup.

| BMSCE lab week | Java concept | Source file and class | How the project uses it |
|---|---|---|---|
| **Week 1: Structure of a Java Program** | Java program structure and entry point | `InsuranceClaimsApplication.java` — `InsuranceClaimsApplication` | Package/import declarations, the `main` method, and `SpringApplication.run` start the Spring Boot application. |
| **Week 2: Classes and Objects** | Classes and objects | `entity/Customer.java`, `entity/InsurancePolicy.java`, `entity/Claim.java`; `service/CustomerService.java` — `Customer`, `InsurancePolicy`, `Claim`, `CustomerService` | Entities model customers, policies, and claims; services create and operate on entity objects. |
| **Week 3: Methods and Constructors** | Constructors, `this`, `super`, and methods | `entity/Person.java` — `Person`; `entity/Customer.java` — `Customer`; `entity/Employee.java` — `Employee`; `service/CustomerService.java` | Explicit no-argument and parameterized constructors initialize objects. `Customer` uses `this` for fields and `super(...)` for inherited person values. `updateContactDetails` updates customer data; `activateCustomer` and `deactivateCustomer` demonstrate account status changes. |
| **Week 4: Method Overloading and Parameter Passing** | Method overloading and object parameters | `service/pricing/PremiumCalculator.java` — `calculatePremium` | Three overloads accept a category and values, an `InsuranceProduct`, or an `InsurancePolicy`; the object overloads read the supplied object to calculate a premium. |
| **Week 5: Returning Objects** | Returning a newly created object | `service/pricing/PremiumCalculator.java` — `generateQuotation`; `dto/PolicyQuotation.java` — `PolicyQuotation` | `generateQuotation` constructs and returns a `PolicyQuotation` containing product, coverage, duration, premium, and formula details. |
| **Week 6: Inheritance and Method Overriding** | Inheritance and overriding | `entity/Person.java`, `entity/Customer.java`, `entity/Employee.java` | `Customer` and `Employee` extend `Person` and override `displayDetails()` with type-specific summaries. |
| **Week 7: Dynamic Method Dispatch** | Runtime polymorphism | `service/pricing/PremiumCalculator.java` — `resolvePlan`, `calculatePremium`; `service/pricing/AbstractInsurancePlan.java`; `HealthInsurancePlan.java`, `LifeInsurancePlan.java`, `MotorInsurancePlan.java`, `TravelInsurancePlan.java` | A category plan is returned and referenced as `AbstractInsurancePlan`; Java invokes the concrete plan's overridden premium method. |
| **Week 8: Packages and Access Protection** | Packages and access modifiers | Packages under `com.bmsce.insurance`; e.g. `entity/Person.java`, `service/CustomerService.java` | Packages organize application layers; `private`, `protected`, and `public` members control access. This is present in the code structure, though not built as a separate lab demonstration. |
| **Week 9: Interfaces and Abstract Classes** | Interfaces and abstract classes | `service/PaymentService.java` — `PaymentService`; `service/PaymentServiceImpl.java` — `PaymentServiceImpl`; `service/pricing/AbstractInsurancePlan.java` | `PaymentServiceImpl` implements the payment contract; category plans extend the abstract pricing class. |
| **Week 10: Exception Handling** | `try`, `catch`, and `finally` | `service/PaymentServiceImpl.java` — `processPayment`; `exception/GlobalExceptionHandler.java` — `GlobalExceptionHandler`; `service/ClaimService.java` — document storage | Payment handling catches expected failures and always queues a completion summary in `finally`; the global handler returns structured API errors, including HTTP 405 and 404 for unsupported API operations. Claim document replacement catches file I/O failures and returns a clear server error. |
| **Week 11: Custom Exceptions** | Custom exceptions, `throw`, and `throws` | `exception/PaymentFailedException.java`, `exception/InvalidClaimException.java`, `exception/PolicyNotFoundException.java`; `service/PaymentServiceImpl.java`; `service/ClaimService.java` | Business exceptions represent failed payments, invalid claims, and missing policies. Methods throw them and declare them where shown. These exceptions extend `RuntimeException`. |
| **Week 12: Multithreading and Thread Control** | Multithreading | — | **Not demonstrated.** The notification queue has synchronized methods, but the project does not create or run threads as a multithreading lab example. |
| **Week 13: Generics and Auto-boxing** | Generics and wrapper classes | `util/KeyValue.java` — `KeyValue<T, U>`; `service/PolicyService.java`; `controller/ReportController.java` | Typed key-value entries hold policy premiums and category counts. A primitive `double` is assigned to `Double`; integer counts use `Integer` values. |
| **Week 14: Collections Framework** | Lists, sets, and deque | `service/PolicyService.java` — `getPolicies`, `getPolicyCollectionsSummary`; `service/ClaimService.java` — `toDto`; `service/NotificationQueueService.java` — notification queue | Uses `ArrayList`, `HashSet`, `TreeSet`, `LinkedList`, and `ArrayDeque` for policy results, unique/sorted numbers, timelines, and recent notifications. |

### Concepts not presented as separate project demonstrations

- The project does not use `LinkedHashSet` or `TreeMap`; it uses other collection types listed above.
- There is no checked custom exception example: the project-specific exceptions extend `RuntimeException`.
- The payment `finally` block records a completion notification; it is not used to demonstrate closing file or database resources.
- Week 8's package organization and access modifiers are present in the source, but were not developed as a separate laboratory demonstration. Week 12 is not demonstrated; the queue's synchronized methods protect shared access but do not provide a thread creation or coordination example.

## Related project documents

- [Project overview and setup](README.md)
- [Beginner Java concepts guide](JAVA_CONCEPTS_GUIDE.md)
- [Viva questions](docs/VIVA.md)
