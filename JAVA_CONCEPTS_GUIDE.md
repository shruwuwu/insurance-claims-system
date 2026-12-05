# Java Concepts Guide

This guide describes concepts that are present in the project's Java source. Examples are copied from the named classes. For a short source index, see [JAVA_SYLLABUS_MAPPING.md](JAVA_SYLLABUS_MAPPING.md); for short spoken answers, see [docs/VIVA.md](docs/VIVA.md); the project overview and demo account instructions are in [README.md](README.md).

The Angular client in `frontend/` is separate TypeScript code and does not alter these Java examples. The Spring backend remains the source of API validation, session authentication, role checks, and database persistence. The implementation and verification status of Angular features is recorded in `EVALUATION_RUBRIC_MAPPING.md`; those screens still need a manual browser check.

### Java program structure — Week 1: Structure of a Java Program

The entry point is `src/main/java/com/bmsce/insurance/InsuranceClaimsApplication.java`, class `InsuranceClaimsApplication`. It has a package declaration, imports, an annotated class, and a `main` method that starts Spring Boot:

```java
public static void main(String[] args) {
    SpringApplication.run(InsuranceClaimsApplication.class, args);
}
```

When this method runs, Spring Boot configures and starts the application. This is the project's Java program entry point; Maven handles compilation before execution.

## 1. Classes and objects — Week 2: Classes and Objects

- **Definition:** A class describes data and actions. An object is one value created from that description.
- **Why we use it:** It lets the application represent real things such as customers, policies, and payments.
- **Where it is used:** `src/main/java/com/bmsce/insurance/entity/Customer.java`, class `Customer`; objects are created in `CustomerService.createCustomerByAdmin`.
- **How it works:** The service creates a `Customer` object from the request and the saved user. The object is then saved through `CustomerRepository`.
- **Code example:**

  ```java
  Customer customer = new Customer(
          user,
          req.getFullName().trim(),
          req.getPhone().trim(),
          req.getAddress().trim(),
          req.getDateOfBirth(),
          req.getIdProofNumber()
  );
  ```

- **Expected behaviour:** A customer object is created with those customer and account details, then persisted.
- **Viva explanation:** “`Customer` is the class, and a particular customer record loaded or created by the application is an object of that class.”

### Class vs object

`Customer` is the class definition. A `Customer` created by `new Customer(...)` is one object with its own field values. The application stores many customer objects using the same class definition.

## 2. Constructors, `this`, and `super` — Week 3: Methods and Constructors

- **Definition:** A constructor initializes a new object. `this` means the current object; `super` refers to the parent class.
- **Why we use it:** Constructors give objects their starting values. `super` lets a child initialize inherited data, while `this` distinguishes a field from a same-named parameter.
- **Where it is used:** `entity/Customer.java`, constructors; parent constructors are in `entity/Person.java`.
- **How it works:** `Customer` declares a no-argument constructor for framework use and a parameterized constructor for application data. It delegates the shared person fields to `Person` and assigns its own fields.
- **Code example:**

  ```java
  public Customer() {
      super();
  }

  public Customer(User user, String fullName, String phone, String address,
                  LocalDate dateOfBirth, String idProofNumber) {
      super(fullName, phone, address);
      this.user = user;
      this.dateOfBirth = dateOfBirth;
      this.idProofNumber = idProofNumber;
      this.createdAt = LocalDateTime.now();
  }
  ```

- **Expected behaviour:** The no-argument constructor creates a customer without caller-supplied values (the `createdAt` field initializer still runs); the parameterized constructor fills its details and inherited person fields.
- **Viva explanation:** “A constructor runs when an object is created. `this.user` refers to the field, and `super(...)` initializes the parent part of the customer.”

### Constructor vs method; no-argument vs parameterized constructor

A constructor has the class name and no return type; it initializes a new object. A method has a name and return type and can be called after construction. `Customer()` is the explicitly declared no-argument constructor. The second `Customer(...)` accepts values. Neither should be called an implicitly generated default constructor because both are written in source.

### `this` vs `super`

`this.user = user` selects the current object's `user` field. `super(fullName, phone, address)` calls the parent constructor in `Person`. These uses are both present in the `Customer` parameterized constructor.

## 3. Methods and method overloading — Weeks 3 and 4: Methods and Constructors; Method Overloading and Parameter Passing

- **Definition:** A method is a named operation. Overloading means multiple methods in one class share a name but have different parameter lists.
- **Why we use it:** The calculator can work naturally with a category, product, or policy input.
- **Where it is used:** `service/pricing/PremiumCalculator.java`, three `calculatePremium` methods.
- **How it works:** Java selects the matching method from the argument types at compile time. Each overload reaches the category-specific premium calculation.
- **Code example:**

  ```java
  public BigDecimal calculatePremium(InsuranceProduct product, int durationMonths) {
      if (product == null) {
          throw new IllegalArgumentException("Product cannot be null.");
      }
      return calculatePremium(product.getCategory(), product.getCoverageAmount(), durationMonths);
  }
  ```

- **Expected behaviour:** Given an `InsuranceProduct` and duration, it uses the product's category and coverage to calculate a premium.
- **Viva explanation:** “Overloading uses the same method name with different parameters. The compiler chooses the version that matches the supplied arguments.”

### Method overloading vs method overriding

Overloading is resolved from different parameter lists, as with `PremiumCalculator.calculatePremium`. Overriding replaces inherited behavior with a same-signature method, as `Customer.displayDetails()` does for `Person.displayDetails()`.

### Returning objects — Week 5: Returning Objects

`PremiumCalculator.generateQuotation` builds and returns a new `PolicyQuotation`, which is used as the quote response:

```java
return new PolicyQuotation(
        product.getProductId(),
        product.getProductName(),
        product.getCategory(),
        coverage,
        months,
        premium,
        plan.getFormulaDescription()
);
```

The caller receives the quotation object with the product, coverage, duration, calculated premium, and formula description.

## 4. Inheritance and method overriding — Week 6: Inheritance and Method Overriding

- **Definition:** Inheritance lets a child class reuse fields and methods from a parent. Overriding lets the child provide a version of an inherited method.
- **Why we use it:** Customers and employees share name, phone, address, and a general details method, but can format their descriptions differently.
- **Where it is used:** `entity/Person.java`, `entity/Customer.java`, and `entity/Employee.java`.
- **How it works:** `Customer` extends `Person` and overrides `displayDetails`; `Employee` does the same.
- **Code example:**

  ```java
  @Override
  public String displayDetails() {
      return "Customer #" + customerId + " - " + fullName
              + " | Phone: " + phone + " | Address: " + address;
  }
  ```

- **Expected behaviour:** Calling `displayDetails()` on a customer returns the customer-specific summary.
- **Viva explanation:** “`Customer` inherits common person details and overrides `displayDetails` to return customer-specific information.”

### Inheritance vs polymorphism

Inheritance describes the parent-child relationship (`Customer extends Person`). Polymorphism describes using a parent type while the actual object supplies a child implementation; it is demonstrated by the pricing plans in the next section.

## 5. Runtime polymorphism and dynamic method dispatch — Week 7: Dynamic Method Dispatch

- **Definition:** Runtime polymorphism means Java chooses an overridden method based on the object's actual class while the program runs.
- **Why we use it:** Each insurance category can calculate premiums according to its own plan implementation.
- **Where it is used:** `service/pricing/PremiumCalculator.java`, `resolvePlan` and `calculatePremium`; plan classes extend `AbstractInsurancePlan`.
- **How it works:** `resolvePlan` constructs a health, life, motor, or travel plan and returns it as `AbstractInsurancePlan`. Calling `plan.calculatePremium(...)` dispatches to the concrete plan's override.
- **Code example:**

  ```java
  AbstractInsurancePlan plan = resolvePlan(category);
  return plan.calculatePremium(coverageAmount, durationMonths);
  ```

- **Expected behaviour:** The formula for the selected category is used, while the calculator calls through the shared parent type.
- **Viva explanation:** “The reference type is `AbstractInsurancePlan`, but the runtime object is a particular plan. Java calls that plan's overridden method.”

Compile-time polymorphism in this guide refers to method overloading, where the compiler selects a signature. Runtime polymorphism refers to overriding, where the actual object type selects the implementation.

## 6. Interfaces and abstract classes — Week 9: Interfaces and Abstract Classes

- **Definition:** An interface declares operations a class agrees to provide. An abstract class can also provide shared fields or implemented methods while leaving some behavior to subclasses.
- **Why we use it:** `PaymentService` defines payment operations separately from their implementation. `AbstractInsurancePlan` shares common pricing logic among category plans.
- **Where it is used:** `service/PaymentService.java`, `service/PaymentServiceImpl.java`, and `service/pricing/AbstractInsurancePlan.java`.
- **How it works:** `PaymentServiceImpl` implements the payment interface. Category plan classes extend `AbstractInsurancePlan` and override its abstract category methods and premium calculation.
- **Code examples:** `PaymentService` declares this real payment operation:

  ```java
  PaymentDto.PaymentResponse processPayment(String username, PaymentDto.PaymentRequest request, boolean isAdmin);
  ```

  `AbstractInsurancePlan` declares `getCategory` as abstract, and `HealthInsurancePlan` overrides it:

  ```java
  public abstract ProductCategory getCategory();
  ```

  ```java
  @Override
  public ProductCategory getCategory() {
      return ProductCategory.HEALTH;
  }
  ```

- **Expected behaviour:** The payment interface requires an implementation to provide payment operations. Each insurance plan supplies its own category; the health plan returns `HEALTH`.
- **Viva explanation:** “An interface describes operations a class must implement. An abstract class can hold shared code and state for related subclasses.”

## 7. Exception handling and custom exceptions — Weeks 10 and 11: Exception Handling; Custom Exceptions

- **Definition:** Exceptions represent problems during execution. `try`, `catch`, and `finally` handle or clean up around them. A custom exception is a project-defined exception type.
- **Why we use it:** Payment failures, invalid claims, and missing policies need clear business errors; completion notification should happen even when payment processing fails.
- **Where it is used:** `service/PaymentServiceImpl.java`, `exception/PaymentFailedException.java`, and `exception/GlobalExceptionHandler.java`.
- **How it works:** The payment method throws `PaymentFailedException`; it rethrows the expected failure from `catch`, while `finally` always records that the attempt finished. The global handler turns known exceptions into JSON responses.
- **Code example:**

  ```java
  } catch (PaymentFailedException ex) {
      throw ex;
  } catch (IllegalArgumentException ex) {
      statusOutcome = "INVALID_INPUT";
      throw ex;
  } finally {
      notificationQueueService.pushNotification("Payment attempt finished with status: " + statusOutcome);
  }
  ```

- **Expected behaviour:** A failed simulated payment returns an error response and still records a completion notification.
- **Viva explanation:** “The `catch` blocks handle known failures, and `finally` runs whether the payment succeeds or throws. The project defines exceptions such as `PaymentFailedException` for business errors.”

### `throw` vs `throws`

`throw` raises an exception at a particular point, as in `throw new PaymentFailedException(...)`. `throws` appears in a method declaration to say an exception may leave that method, as in `processPayment(...) throws PaymentFailedException`. This custom exception extends `RuntimeException`, so Java does not require callers to catch it.

## 8. Collections Framework — Week 14: Collections Framework

- **Definition:** Collections store groups of values. Different collection classes suit different access and ordering needs.
- **Why we use it:** The app stores policy result lists, unique and sorted policy numbers, claim timelines, and recent notifications.
- **Where it is used:** `service/PolicyService.java`, `service/ClaimService.java`, and `service/NotificationQueueService.java`.
- **How it works:** `ArrayList` stores policy results, `HashSet` removes duplicates, `TreeSet` keeps policy numbers sorted, `LinkedList` builds a claim timeline, and `ArrayDeque` holds notifications.
- **Code example:**

  ```java
  Set<String> uniqueActiveNumbers = new HashSet<>();
  Set<String> sortedPolicyNumbers = new TreeSet<>();
  List<KeyValue<String, Double>> premiumPairs = new ArrayList<>();
  ```

- **Expected behaviour:** The summary contains unique active numbers, sorted policy numbers, and a list of policy-premium pairs.
- **Viva explanation:** “Collections hold multiple values. In this project lists preserve result order, sets provide unique or sorted values, and a deque stores recent notifications.”

### `ArrayList` vs `LinkedList`

The project uses `ArrayList` for policy results and `LinkedList` for a claim status timeline. Both implement `List`. `ClaimService.toDto` gets audit rows ordered newest first with `findByEntityTypeAndEntityIdOrderByCreatedAtDesc(...)`. It iterates in that order and calls `timeline.addFirst(...)` for each row, reversing the iteration order so the returned timeline runs oldest to newest. If there are no audit rows, it adds one entry for the current status. This describes the actual order; the code does not make a project-specific claim that either list is always faster.

## 9. Generics, wrapper classes, and autoboxing — Week 13: Generics and Auto-boxing

- **Definition:** Generics let a class or collection work with stated types. Wrapper classes such as `Integer` and `Double` represent primitive numbers as objects. Autoboxing converts a primitive value to its wrapper automatically; unboxing does the reverse.
- **Why we use it:** Typed key-value pairs can represent policy premiums and category counts while keeping the value type clear.
- **Where it is used:** `util/KeyValue.java`, `service/PolicyService.java`, and `controller/ReportController.java`.
- **How it works:** `KeyValue<T, U>` has generic key and value types. The policy summary assigns a primitive `double` to a `Double` variable, which uses autoboxing; category count arithmetic also unboxes and boxes `Integer` values.
- **Code example:**

  ```java
  Double premiumBoxed = p.premiumAmount().doubleValue();
  premiumPairs.add(new KeyValue<>(p.policyNumber(), premiumBoxed));
  ```

- **Expected behaviour:** Each pair keeps a policy number as `String` and its premium as `Double`.
- **Viva explanation:** “Generics make the key and value types explicit. `Double` is a wrapper for `double`, and Java boxes the primitive when assigning it to the wrapper variable.”

## 10. Packages and access modifiers — Week 8: Packages and Access Protection

- **Definition:** Packages group related classes. Access modifiers control which code can use a class member.
- **Why we use it:** The project separates entities, services, controllers, repositories, and other code; visibility keeps internal fields from being directly changed by unrelated classes.
- **Where it is used:** Packages under `com.bmsce.insurance`; examples include `entity/Person.java` and `service/CustomerService.java`.
- **How it works:** `CustomerService` keeps repository dependencies `private`; `Person` exposes inherited fields to subclasses with `protected`; public methods form callable operations.
- **Code example:**

  ```java
  protected String fullName;
  ```

  ```java
  private final CustomerRepository customerRepository;
  ```

- **Expected behaviour:** `Person` subclasses can access inherited fields, while classes outside `CustomerService` cannot directly access its private repository field.
- **Viva explanation:** “Packages organize related classes. `private` limits access to the declaring class, `protected` allows subclasses and package access, and `public` allows access wherever the class is available.”

## CONCEPTS THAT COULD BE ADDED

### Backend form validation in request DTOs

The REST API validates request objects before service methods run. For example, `AuthDto.RegisterRequest` uses `@NotBlank`, `@Email`, `@Size`, and `@Pattern` for username, email, password, and phone; `ClaimDto.SubmitClaimRequest` uses `@NotNull`, `@PastOrPresent`, `@NotBlank`, `@DecimalMin`, and `@Positive`. Controllers mark request bodies with `@Valid`, and `GlobalExceptionHandler` converts invalid field values into a clear 400 response. Service checks still enforce rules that depend on database records, such as claim ownership and available policy coverage.

`CustomerService.deactivateCustomer` and `activateCustomer` change the linked user's `enabled` status instead of removing the customer and user rows. `CustomerController` exposes these transitions through `DELETE /api/customers/{id}` and `PUT /api/customers/{id}/activate`. The MockMvc test `CustomerManagementTest.adminCanCreateEditAndDeactivateCustomer` verifies both transitions and the linked user state. `GlobalExceptionHandler.handleMethodNotSupported` returns HTTP 405 when a known route receives the wrong method; `handleResourceNotFound` returns HTTP 404 for an API path without a route. Both avoid returning a generic internal server error for unsupported CRUD requests.

`ClaimService.replaceDocument` validates a replacement attachment and updates its stored filename, content type, size and upload date while keeping the document ID. `deactivateDocument` marks a document inactive instead of deleting its database row or stored evidence. The admin-only `PUT` and `DELETE /api/claims/{id}/documents/{docId}` endpoints expose those operations, and `EndToEndFlowTest` verifies replacement, deactivation, access control and that inactive documents no longer appear in claim details.

The requested concepts above are present in source, so no additional syllabus concept is needed to describe the current implementation. These topics are not shown as separate project demonstrations:

- Week 12, multithreading and thread control: not demonstrated. `NotificationQueueService` uses synchronized methods to protect the shared queue, but the project has no explicit thread creation or coordination example.
- `LinkedHashSet` or `TreeMap`: the code uses `HashSet`, `TreeSet`, lists, and maps, but no `LinkedHashSet` or `TreeMap`.
- A `finally` block for file or database resource closing: payment uses `finally` for a notification, while file streams use Java's managed APIs rather than an explicit `finally` example.
- A checked custom exception: the custom business exceptions in this project extend `RuntimeException`.
