# Task 2: Task Management Application Design

The three class diagrams are in `stage1.puml`, `stage2.puml` and `stage3.puml`, with rendered versions in `ClassDiagrams/`.

## Stage overview

Stage 1 has `Task`, `TaskManager`, a single `User` and `Category`. A task can belong to any number of categories and a category can be attached to any number of tasks (`Task "0..*" -- "0..*" Category`).

Stage 2 adds `Project`. A task belongs to at most one project (`Task "0..*" -- "0..1" Project`), so the single user can keep tasks without a project next to tasks inside projects. `listTasksWithoutProject()` on the manager makes this case explicit.

Stage 3 introduces the abstract class `TaskContainer`, which owns tasks and projects. `User` and `Team` both extend it, so a user and a team each have their own tasks and projects. Users and teams are in a many-to-many relation (`members`). `TaskManager` now owns users, teams and categories and works on a given container.

## How the design supports the design principles from the lecture

### Abstraction

Each class keeps only the features that matter for its role. `Task` has a name, description, due date and status plus the operations to change them, and nothing about who owns it or which project it is in. In Stage 3 `TaskContainer` is the abstraction of "something that owns tasks and projects". `TaskManager` and the rest of the system only need that abstraction, not whether the owner is a user or a team.

### Hierarchy

The design uses all three kinds of hierarchy from the lecture. The sub/superclass hierarchy is `TaskContainer` with `User` and `Team` below it. The part-of hierarchy runs from `TaskManager` to its users, teams and categories, and from each container to its tasks and projects. The three stages themselves are a refinement hierarchy: each stage adds detail to the previous one without replacing it.

### Modularity

The system is decomposed into small modules with one purpose each: `Task`, `Category`, `Project`, `TaskContainer` with its two subclasses, and `TaskManager`. Following Parnas, the decomposition hides the decisions that are likely to change. How a task is validated is hidden in `TaskValidator` in the implementation, how tasks are stored is hidden behind the `Map` inside `TaskManager` and `TaskContainer`, and whether an owner is a person or a team is hidden behind `TaskContainer`. Changing any of these affects one module only.

### Information hiding and encapsulation

All attributes are private. The only way to change a task is through its operations (`updateName`, `updateDueDate`, `setStatus`, `markCompleted`), and each of these validates its input in the implementation. `Task.create` is a static factory, so a task can only come into existence in a valid state, and the constructor itself never throws. The interface of each class reveals as little as possible about its inner workings: callers see `addTask` and `searchByName`, not the map behind them. In Stage 3 the attributes of `TaskContainer` are protected because `User` and `Team` need them, but they stay hidden from everyone else.

### High cohesion and low coupling

Each class keeps attributes and operations that belong together: member handling sits on `Team` and nowhere else, project listing sits on `TaskContainer`. Coupling is low because `Task` does not know about `Project`, `Category`, `User` or `Team`; the relations go the other way or through the manager, so a change in how teams work does not touch the task class. Communication happens only through the well defined public operations shown in the diagrams, and module internals stay hidden, which are the four desired properties of a modular structure from the lecture.

### Separation of concerns

Different aspects of the problem are treated by different classes. `Task` holds the data of one task and keeps it consistent. `TaskManager` coordinates: it creates, finds, updates and lists tasks but does not know how a name is validated. In the implementation the validation rules live in their own class `TaskValidator`, and the two custom exceptions are their own types. Ownership (`TaskContainer`), grouping (`Project`) and tagging (`Category`) are separate concerns with separate classes, so each can evolve on its own.

## Stable core across the stages

`Task`, `TaskStatus` and `Category` are identical in all three diagrams. The new requirements in Stage 2 and Stage 3 were met by adding classes and relations rather than by changing existing ones. Instead of copying the task and project handling from `User` into a new `Team` class, I moved it into `TaskContainer` once and let both classes inherit it. A future container type (for example a department) would be a new subclass and would not require changes in `Task`, `Project` or `TaskContainer`. I see this as the main evidence that the design is maintainable: the parts that are implemented and tested in Task 1 did not have to change.

## Naming and operation design

I followed Java naming conventions in the diagrams as well as in the code: classes are nouns in UpperCamelCase, operations are verbs in lowerCamelCase, accessors follow the `getX` convention. Operation names say what they do (`addUserToTeam`, `listTasksByProject`, `searchDueBefore`), and each operation does one thing and does it completely, without hidden side effects. For example `updateTask` validates all new values first and only then applies them, so a failed update never leaves a task half changed.

## Defensive design

Multiplicities are stated on every association so the constraints are visible, for example exactly one user in Stage 1 and Stage 2, at most one project per task, and any number of members per team. Composition (`*--`) is used where the part cannot exist without the whole (tasks inside a container), a plain association where both sides live independently (tasks and categories). The implementation follows the "garbage in, error message out" approach from the lecture: invalid input is rejected before it can enter the system, with a custom exception whose message states what was wrong and where, and every rejection is logged for later diagnosis.
