# 🧩 SE2 Design Patterns – Software Engineering 2 Projects

Three Java projects from the **Software Engineering 2 (SE2)** course at the University of Vienna. They
start with clean code and object-oriented design principles and move on to the classic design patterns:
Observer, Strategy, Factory Method, Composite, Flyweight, Adapter and Facade. Each project is a
standalone Maven build with its own JUnit 5 test suite and UML diagrams.

---

## 📚 Course Context

**Course**: Software Engineering 2, University of Vienna  
**Format**: three individual programming tasks (PDP 1–3)

**Main Focus**:
- Clean code: naming, validation, custom exceptions and logging
- Design principles: abstraction, modularity, information hiding, low coupling, separation of concerns
- Gang-of-Four design patterns applied to small but complete systems
- UML class and component diagrams with PlantUML
- Unit testing with JUnit 5

---

## 🗂 Projects

- ✅ **[task-manager](task-manager/)** *(PDP 1)*:
  - Console task manager for creating, updating, searching and completing tasks with due dates
  - Validation lives in its own class, rejects bad input with custom exceptions and logs every rejection
  - Three-stage class diagram design (user → projects → teams) that explains each design principle

- 🚦 **[traffic-monitoring](traffic-monitoring/)** *(PDP 2)*:
  - Traffic light simulation, redesigned from a hard-wired prototype
  - **Observer** for device events, **Strategy** for plug-in simulations (single light, four-way intersection)
  - A **Factory Method** variant for creating devices

- 🏢 **[organizational-hierarchy](organizational-hierarchy/)** *(PDP 3)*:
  - Departments, sub-departments and employees at any depth
  - **Composite** hierarchy, **Flyweight** employee factory, **Strategy** search
  - **Adapter** that exports employees as JSON through an external interface, **Facade** in front of the service
  - Component diagram for the organization service

Each project has its own README with the task-by-task design decisions.

---

## 🛠 Tech Stack

- Java 21
- Maven
- JUnit 5
- Gson (JSON export in `organizational-hierarchy`)
- PlantUML

---

## 📦 Getting Started

### 1️⃣ Requirements

You need Java 21 and Maven. Maven downloads all other dependencies.

### 2️⃣ Run a project

Each folder builds on its own:

```bash
cd organizational-hierarchy     # or task-manager / traffic-monitoring
mvn test                        # run the JUnit 5 tests
mvn compile exec:java           # run the demo
```

### 3️⃣ Open in Eclipse

Use **File → Import → Existing Maven Projects** and select the repository root. All three projects
are found at once. The committed `.project` / `.classpath` files also work with
*Existing Projects into Workspace*.

---

## 📁 Structure

```
se2-design-patterns/
├── task-manager/               PDP 1 – clean code & design principles
│   ├── src/main/java/task1/
│   ├── src/test/java/task1/tests/
│   └── uml/
├── traffic-monitoring/         PDP 2 – Observer, Strategy, Factory Method
│   ├── src/
│   └── uml/
└── organizational-hierarchy/   PDP 3 – Composite, Flyweight, Strategy, Adapter, Facade
    ├── src/
    └── UML/
```

---

## 📄 License

This project is released under the [MIT License](LICENSE). The repository contains coursework and is
shared for educational purposes.
