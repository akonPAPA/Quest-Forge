# Quest Forge

Quest Forge is a production-oriented Java backend learning project.

The project is developed as a **scale-ready modular monolith**. Each implementation step is also a lesson, a practical assignment, and a proof gate.

## Current verified coordinate

| Area | Status | Evidence |
|---|---|---|
| Gradle/Spring Boot foundation | `PROVEN` | Application starts; `/actuator/health` reports `UP` locally |
| Java toolchain | `PROVEN` | Java 21 configured in `build.gradle` |
| Quest status model | `IMPLEMENTED_NOT_PROVEN` | `QuestStatus` exists; accepted as part of the active Quest lifecycle gate |
| Quest aggregate skeleton | `ACTIVE` | Factory and state fields exist; lifecycle methods remain TODO |
| Persistence, security, messaging, production operations | `NOT_STARTED` | Introduced later by the course flow |

The active task is **QF-01: complete and prove the Quest domain lifecycle**.

## Course entrypoint

- [Quest Forge TODO Course](docs/course/QUEST_FORGE_TODO_COURSE.md)
- [Progress and proof ledger](docs/course/PROGRESS.md)

## Learning rule

Java Core is not repeated from zero. It is validated through implementation:

1. write the required code yourself;
2. explain the domain invariant and runtime flow;
3. write unit/integration/concurrency tests;
4. run the exact verification commands;
5. record evidence in `docs/course/PROGRESS.md`;
6. continue only after the current gate is proven.

## Standard Windows PowerShell workflow

Run commands from the repository root:

```powershell
cd C:\questforge-cores\Quest-Forge

# Verify repository identity and worktree
git rev-parse --show-toplevel
git branch --show-current
git status --short

# Run all tests
.\gradlew.bat clean test

# Start the backend
.\gradlew.bat bootRun
```

In a second PowerShell window:

```powershell
Invoke-RestMethod http://localhost:8080/actuator/health
```

Expected health result:

```text
status : UP
```

## Development rules

- Do not commit secrets, local environment files, generated build output, or IDE metadata.
- Do not add a framework or infrastructure component before its course stage.
- Domain code must not depend on Spring, HTTP, PostgreSQL, Redis, or RabbitMQ.
- Business invariants must be enforced in domain/application code and, where relevant, again by database constraints.
- Every mutation feature requires failure tests, not only happy-path tests.
- A task is not complete because the code compiles. Completion requires tests and runtime evidence defined by its gate.

## Target architecture

```text
HTTP/API
  -> application use cases
    -> domain model
      <- infrastructure adapters

PostgreSQL = business source of truth
Redis      = temporary/shared acceleration
RabbitMQ   = asynchronous delivery
MinIO      = uploaded binary objects
```

The project remains a modular monolith until production evidence justifies extracting a service.