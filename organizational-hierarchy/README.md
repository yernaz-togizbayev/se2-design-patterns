# PDP 3 - Organizational Hierarchy System

A Java implementation of an organizational hierarchy: departments, sub-departments and
employees, built with the Composite, Flyweight factory, Strategy, Adapter and Facade patterns.

All tasks of the PDP 3 description (1-9) were tackled.

## Build and run

Requires Java 21 and Maven.

```bash
mvn compile exec:java   # runs the demo in app.Main
mvn test                # runs all JUnit 5 tests
```

The project can be imported into Eclipse as an existing Maven project (or via the committed
`.project` / `.classpath` files).

UML sources and rendered images are in `UML/`:

- `organizational_hierarchy_system.puml` (`.svg`, `.png`): class diagram (task 8)
- `organization_service_components.puml` (`.svg`, `.png`): component diagram (task 9)

## Task 1 - Departments and employees

- Every `Employee` has a unique ID (assigned automatically), a name, a position and a salary.
  Invalid values (empty name or position, negative/NaN/infinite salary) are rejected.
- A `Department` can only be created with a manager, and the manager can never be set to `null`.
  The manager is automatically a member and cannot be removed while managing the department.
- Employees can be added to, removed from and reassigned between departments
  (`Organization.reassignEmployee` / `OrganizationFacade.reassignEmployee`). Reassigning checks
  everything first, so either the whole move happens or nothing changes.
- `getManager()` and `getMembers()` return a department's manager and its direct members.

## Task 2 - Composite

`OrganizationComponent` is the component interface, `Employee` is the leaf and `Department` is
the composite. A department holds a list of `OrganizationComponent`s, so it can contain employees
and sub-departments at any depth. `describe(depth)` / `displayInfo()` work the same for both, and
search walks the tree recursively. Cycles (a department inside itself) and duplicate department
names are rejected.

## Task 3 - Employees in several departments

**Pattern: Flyweight (factory with an instance pool).** `EmployeeFactory` is the only way to create
employees (the constructor is package-private) and keeps exactly one instance per employee ID.
Departments only store references to these instances, so an employee in several departments is
one object: a salary change is visible in all of them. Searches over the organization return each
employee only once.

The fit with the classic Flyweight is deliberately loose. Every employee has its own state, so
`createEmployee` always creates a new object and there is no intrinsic state to share between
different employees. What is shared is each employee instance: the factory's pool is the single
source of employee objects, and all departments hold references to those pooled instances instead
of copies.

## Task 4 - Search

**Pattern: Strategy.** `SearchStrategy` extends Java's pre-defined `Predicate<Employee>`, with the
concrete strategies `SearchByName` (contains, case-insensitive), `SearchById`,
`SearchByPosition` (contains, case-insensitive) and `SearchBySalaryRange` (inclusive bounds).
Because they are predicates, strategies can be combined with `and`, `or` and `negate`, or written
as lambdas. A search on the organization (or the Facade) covers every hired employee, including
those not yet assigned to a department. A search on a single `Department` walks only that subtree.

## Task 5 - Adapter

`EmployeeAdapter` is an object adapter: it implements the given `ExternalEmployee` interface
(target) and wraps an `Employee` (adaptee). `getEmployeeData()` returns a JSON object with `id`,
`name`, `position` and `salary`, built with Gson.

## Task 6 - Facade

`OrganizationFacade` is the single entry point for clients. It only uses employee IDs and department
names, and hides the composite tree, the factory, the search strategies and the JSON adapter. It
also offers `exportEmployeesAsJson()` for all employees.

## Task 7 - Tests

JUnit 5 tests in `src/test/java/unittest` cover each subtask, including edge cases and exceptions:
missing managers, duplicate members, removing a manager, cycles, failed reassignments leaving the
state unchanged, shared employees, invalid search input, combined strategies, JSON content and
escaping, and the facade.

## Task 8 - Class diagram

See `UML/organizational_hierarchy_system.svg`. Classes carry the pattern roles as stereotypes
(`<<Component>>`, `<<Leaf>>`, `<<Composite>>`, `<<FlyweightFactory>>`, `<<Strategy>>`,
`<<ConcreteStrategy>>`, `<<Target>>`, `<<Adapter>>`, `<<Adaptee>>`, `<<Facade>>`).

## Task 9 - Organization Service architecture

See `UML/organization_service_components.svg`.

The spec only names the components and their responsibilities. The concrete technologies and
mechanisms below (OAuth2/OIDC, SCIM 2.0, transactional outbox, dead-letter queue, relational
database) are my own design assumptions.

Major design decisions:

- **REST API for clients:** the HR Admin Portal and the Reporting Tool use one versioned JSON REST API, so both clients share the same business rules.
- **SCIM for the directory:** the Corporate Directory pushes users and groups through a separate SCIM 2.0 endpoint, so identity sync uses an industry standard instead of a custom format.
- **SSO with OAuth2/OIDC:** users log in at the corporate SSO and the service only validates bearer tokens, so it never stores passwords.
- **Facade inside the service:** REST controllers and the SCIM handler both call `OrganizationFacade`, so the domain model (Composite, Strategy, Adapter) can change without breaking the APIs.
- **Event bus for changes:** every change (employee hired, salary changed, reassigned, ...) is published as an event, so other systems react without the Organization Service knowing them.
- **Transactional outbox:** events are written to an outbox table in the same database transaction as the change, so no change is lost and no event is sent for a rolled-back change.
- **Separate Payroll Integration Service:** payroll is decoupled through the event bus, so a payroll outage does not block HR work.
- **Idempotent consumer with retries:** the payroll integration de-duplicates events by ID and retries with a dead-letter queue, so at-least-once delivery is safe.
- **Adapter for JSON exports:** the Organization API serves employee JSON exports through the `ExternalEmployee` adapter, so the internal model stays independent of the external JSON contract.
- **Relational employee database:** employees, departments and memberships are stored in a relational database with foreign keys, so referential integrity (for example every department has a manager) is enforced in the database too.
- **Read-only reporting:** the Reporting Tool only uses read endpoints, so it cannot change organizational data.
