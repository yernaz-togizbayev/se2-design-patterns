# Task Manager (PDP 1)

A console task manager in Java 21, built with Maven.

- `src/main/java/task1`: the application. `Main` is the entry point. It also contains the `manager` package and the `task` package (model, exceptions, validation).
- `src/test/java/task1/tests`: JUnit 5 tests.
- `uml/`: Task 2 class diagrams (stages 1 to 3). For details, see [uml/README.md](uml/README.md).

## Build and run

```
mvn test                    # run the unit tests
mvn compile exec:java       # run the demo (task1.Main)
```
