# Quest Forge TODO Course

## 1. Purpose

This document is the canonical implementation order for finishing the Quest Forge backend while learning production Java backend engineering.

It is not a catalogue of unrelated technologies. Every stage exists because the next product capability requires it.

```text
Domain correctness
-> API contract
-> durable persistence
-> transaction safety
-> ORM understanding
-> authorization
-> idempotency and events
-> caching
-> messaging
-> files and live delivery
-> observability and scale
-> production evidence
```

## 2. Course operating model

Each stage contains five mandatory layers:

1. **Theory** — concepts needed for the next project change.
2. **Implementation TODOs** — code written by the student.
3. **Tests** — proof of behavior and failure handling.
4. **Runtime proof** — commands and observable results.
5. **Defense** — explain design, trade-offs, and failure modes in Russian and English.

A stage is closed only when every completion gate is satisfied.

### Status vocabulary

| Status | Meaning |
|---|---|
| `PROVEN` | Implementation, tests, and required runtime evidence exist |
| `IMPLEMENTED_NOT_PROVEN` | Code exists but required proof is incomplete |
| `ACTIVE` | Current learning and implementation stage |
| `BLOCKED` | Cannot continue because a named dependency or failure is unresolved |
| `NOT_STARTED` | No accepted implementation yet |

### Java Core policy

Java Core is treated as previously studied. It is not repeated as a beginner course.

Core knowledge is revalidated only when the project uses it:

- encapsulation through aggregates;
- exceptions through domain failures;
- collections through query models and leaderboards;
- generics through ports/adapters and reusable test fixtures;
- concurrency through contention tests;
- streams only where they improve clarity;
- JVM/runtime knowledge through debugging and performance analysis.

If a Core mistake appears in project code, the failed concept becomes a targeted repair lesson.

---

# Phase A — Pure domain and application model

No database, JPA, Redis, RabbitMQ, or Spring annotations inside the domain.

## QF-00 — Repository and Spring Boot foundation

**Status:** `PROVEN`

### Existing result

- Gradle wrapper exists.
- Java 21 toolchain is configured.
- Spring Boot application starts.
- Actuator health endpoint reports `UP` locally.

### Gate

```powershell
.\gradlew.bat clean test
.\gradlew.bat bootRun
Invoke-RestMethod http://localhost:8080/actuator/health
```

Do not repeat this lesson unless foundation verification fails.

---

## QF-01 — Quest aggregate lifecycle

**Status:** `ACTIVE`

### Product capability

Create a valid quest and move it only through legal lifecycle transitions.

```text
DRAFT -> PUBLISHED -> ACTIVE -> COMPLETED
                         |       
                         +-> EXPIRED
DRAFT/PUBLISHED/ACTIVE -> CANCELLED
```

The exact transition policy must be encoded and tested. Illegal transitions must fail without mutating the aggregate.

### Theory before coding

Study and explain:

- aggregate and aggregate root;
- invariant;
- state machine;
- command versus query method;
- fail-fast validation;
- immutable identity and mutable controlled state;
- why `Instant now` is passed instead of calling `Instant.now()` inside domain logic;
- why domain code must not depend on Spring.

### TODO QF-01.1 — Repair creation validation

Current code calls `title.trim()` before proving that `title` is non-null.

Implement these rules:

- `id` must not be null;
- `title` must not be null or blank;
- title is normalized once before storage;
- normalized title length must not exceed 120;
- description must not be null or blank;
- decide whether description is stored normalized and document the decision;
- participant limit must be from 1 to 10,000 inclusive;
- `deadlineAt` and `now` must not be null;
- deadline must be strictly after `now`, not equal to it;
- error messages must describe the violated invariant.

Do not solve this with nested unreadable `if` blocks. Extract private validation/normalization helpers when they improve clarity.

### TODO QF-01.2 — Implement lifecycle commands

Implement:

- `publish(Instant now)`;
- `activate(Instant now)`;
- `reserveParticipantSlot(Instant now)`;
- `complete()`;
- `expire(Instant now)`;
- `cancel()`;
- `hasAvailableCapacity()`.

Required policy:

- publish only from `DRAFT`;
- publish fails when deadline is no longer in the future;
- activate only from `PUBLISHED`;
- activate fails at or after deadline;
- reserve a slot only for `ACTIVE` quest;
- reserve fails at or after deadline;
- reserve fails when capacity is full;
- successful reserve increments exactly once;
- complete only from `ACTIVE`;
- expire only when deadline has been reached and quest is not already terminal;
- cancel only from non-terminal states;
- terminal states are `COMPLETED`, `EXPIRED`, and `CANCELLED`;
- failed commands leave every field unchanged.

### TODO QF-01.3 — Domain exception model

Replace generic failure handling with intentional domain exceptions.

Minimum design:

```text
QuestValidationException
IllegalQuestStateTransitionException
QuestCapacityExceededException
QuestDeadlineReachedException
```

You may choose a different hierarchy, but you must defend it.

Do not create one exception class per trivial line if it produces noise without semantic value.

### TODO QF-01.4 — Unit tests

Create focused tests under:

```text
src/test/java/io/github/akonpapa/questforge/quest/domain/
```

Minimum test groups:

1. valid creation;
2. every invalid creation input;
3. title normalization;
4. legal state transitions;
5. every illegal transition;
6. deadline boundary: before, exactly equal, after;
7. capacity boundary: first slot, last slot, one beyond limit;
8. state unchanged after a failed operation;
9. cancellation from each allowed state;
10. terminal-state protection.

Use deterministic `Instant` values. Do not sleep in tests.

### Runtime/JVM defense

Be able to explain:

- where the `Quest` reference and object live conceptually;
- why `final` fields protect reassignment but not the entire object from mutation;
- how a method call changes state through the current object reference;
- what stack unwinding occurs when a domain exception is thrown;
- why passing `Instant now` makes tests deterministic.

### Interview defense

Russian:

1. Чем aggregate отличается от обычного Java-класса с getters/setters?
2. Почему illegal transition должен проверяться внутри aggregate?
3. Почему `Instant.now()` внутри доменного метода ухудшает тестируемость?
4. Что должно произойти с состоянием объекта, если операция завершается исключением?

English:

1. What invariants belong inside the Quest aggregate?
2. Why is an explicit clock value better than reading system time inside domain logic?
3. How do you guarantee that a failed command does not partially mutate the aggregate?
4. What is the difference between object immutability and controlled mutability?

### Completion gate

```powershell
.\gradlew.bat clean test
```

Required evidence:

- all tests pass;
- no `TODO` remains in `Quest` lifecycle methods;
- no Spring annotations exist in the quest domain package;
- code review finds no null dereference before validation;
- `PROGRESS.md` records exact commit SHA and test result.

---

## QF-02 — Participation aggregate

**Status:** `NOT_STARTED`

### Product capability

A user can join a quest once and move participation through a controlled lifecycle.

```text
JOINED -> IN_PROGRESS -> SUBMITTED -> APPROVED
                                \-> REJECTED
```

### Theory before coding

- entity identity;
- aggregate boundary;
- cross-aggregate references by ID;
- value objects;
- duplicate business action versus duplicate database row;
- why domain correctness and concurrency correctness are separate problems.

### TODO QF-02.1 — Model IDs and statuses

Create intentional types or clearly bounded UUID usage for:

- `QuestId`;
- `UserId`;
- `ParticipationId`;
- `ParticipationStatus`.

Decide whether IDs should be records. Explain validation and equality behavior.

### TODO QF-02.2 — Implement Participation

Required fields:

- participation ID;
- quest ID;
- user ID;
- status;
- joined timestamp;
- optional submitted timestamp;
- optional moderation result reference later.

Required commands:

- start;
- submit;
- approve;
- reject.

Required invariants:

- one legal direction through the state machine;
- no submission before work starts;
- no repeated approval/rejection;
- timestamps are monotonic;
- terminal state cannot be mutated.

### TODO QF-02.3 — Repository port

Define a domain/application-facing repository interface without implementation details.

It must express required operations, not mirror every database verb.

### TODO QF-02.4 — Tests

Test all legal transitions, illegal transitions, time boundaries, identity equality, and unchanged state after failure.

### Completion gate

- pure Java domain tests pass;
- no Spring/JPA dependency in domain;
- repository interface contains no SQL/JPA types;
- lifecycle can be explained as a state machine.

---

## QF-03 — Submission, moderation, and reward domain

**Status:** `NOT_STARTED`

### Product capability

A participant submits proof, an authorized moderator decides, and XP is granted at most once.

### TODO QF-03.1 — Submission

Model:

- submission identity;
- participation identity;
- proof description;
- future file references by ID, not binary data;
- submitted timestamp;
- status.

Rules:

- only eligible participation can submit;
- one active submission policy must be explicit;
- empty proof is rejected;
- resubmission policy must be documented.

### TODO QF-03.2 — Moderation decision

Model approve/reject decisions with:

- moderator ID;
- reason;
- decision timestamp;
- immutable decision result.

### TODO QF-03.3 — XP ledger model

Do not store reward only as `user.totalXp += 100`.

Create a ledger concept with an idempotency invariant:

```text
one participation + one reward type -> at most one XP grant
```

### TODO QF-03.4 — Domain services only where necessary

Use a domain service only when behavior genuinely spans multiple aggregates and does not naturally belong to one aggregate.

### TODO QF-03.5 — Tests

Prove:

- rejected submission receives no XP;
- approved submission receives exactly one grant;
- repeated approval cannot grant XP twice;
- invalid moderator decision does not mutate submission or reward state.

### Mid-test A — Java Core through domain code

Without notes, explain and implement a small isolated task covering:

- records and equality;
- exception hierarchy;
- immutable collection exposure;
- generics in a repository/test fixture;
- `Optional` usage boundaries;
- time complexity of duplicate detection;
- unit testing edge cases.

A failed concept triggers a focused repair lesson, not a restart of Java Core.

### Phase A gate

Before starting HTTP:

- Quest, Participation, Submission, Moderation, and Reward models exist;
- every lifecycle has tests;
- domain package has zero framework dependencies;
- business rules are visible in methods, not spread through controllers;
- all tests pass from a clean build.

---

# Phase B — HTTP API and application use cases

## QF-04 — Application layer and in-memory adapters

**Status:** `NOT_STARTED`

### Product capability

Execute use cases without exposing domain internals to HTTP.

### Theory before coding

- application service/use case;
- port and adapter;
- dependency inversion;
- transaction boundary concept;
- DTO versus domain object;
- command result;
- in-memory repository limits.

### TODO QF-04.1 — Package structure

Use module-oriented packages:

```text
quest/
  api/
  application/
  domain/
  infrastructure/
```

Repeat for participation, submission, moderation, and reward only as needed.

### TODO QF-04.2 — Use cases

Implement application use cases such as:

- create quest;
- publish quest;
- activate quest;
- join quest;
- submit proof;
- moderate submission.

Controllers must call use cases. They must not orchestrate repository operations directly.

### TODO QF-04.3 — In-memory adapters

Implement thread-safe enough development adapters with clearly documented limitations.

Do not pretend an in-memory `ConcurrentHashMap` solves database transactions or multi-instance consistency.

### TODO QF-04.4 — Application tests

Test use cases using fake/in-memory ports without starting Spring where possible.

### Gate

- application behavior works without HTTP;
- domain remains framework-free;
- no controller contains business state-machine logic.

---

## QF-05 — REST API contract

**Status:** `NOT_STARTED`

### Product capability

Expose stable versioned endpoints.

Suggested first contract:

```text
POST   /api/v1/quests
POST   /api/v1/quests/{questId}/publish
POST   /api/v1/quests/{questId}/activate
GET    /api/v1/quests/{questId}
GET    /api/v1/quests
POST   /api/v1/quests/{questId}/participations
POST   /api/v1/participations/{participationId}/submissions
POST   /api/v1/submissions/{submissionId}/approval
POST   /api/v1/submissions/{submissionId}/rejection
```

### TODO QF-05.1 — DTOs and validation

- request/response DTOs are separate from domain objects;
- Jakarta validation handles shape-level validation;
- domain validation remains authoritative for business invariants;
- timestamps use ISO-8601;
- internal fields are not leaked.

### TODO QF-05.2 — Error contract

Create one stable error response containing at least:

- error code;
- human-readable message;
- request/correlation ID;
- timestamp;
- field violations where applicable.

Map domain failures to intentional HTTP statuses.

### TODO QF-05.3 — Pagination contract

Start with bounded page size. Document the later transition to keyset pagination.

### TODO QF-05.4 — Web tests

Use MVC tests for:

- valid request;
- malformed JSON;
- validation failure;
- domain conflict;
- not found;
- unsupported transition;
- response field allowlist.

### Gate

- every endpoint has positive and negative tests;
- controller contains mapping and delegation only;
- response never serializes domain entities directly;
- API version is explicit.

---

# Phase C — PostgreSQL, JDBC, and transactional correctness

## QF-06 — PostgreSQL schema and Flyway

**Status:** `NOT_STARTED`

### Product capability

Committed data survives application restarts.

### Theory before coding

- relational model;
- primary/foreign/unique/check constraints;
- migration immutability;
- index selectivity;
- connection pool;
- ACID;
- source of truth.

### TODO QF-06.1 — Local PostgreSQL

Create Docker Compose for PostgreSQL with:

- explicit supported image version;
- named volume;
- health check;
- credentials supplied through local environment, not committed secrets;
- no production claim from local Compose.

### TODO QF-06.2 — Flyway migrations

Create migrations for:

- quests;
- participations;
- submissions;
- moderation decisions;
- XP ledger;
- audit-ready timestamps.

Mandatory constraints include:

```text
UNIQUE (quest_id, user_id)
UNIQUE (participation_id, reward_type)
```

Add check constraints for bounded statuses/counts where appropriate.

### TODO QF-06.3 — JDBC adapters first

Implement selected repositories with Spring JDBC or plain JDBC-style access before JPA.

Purpose:

- see SQL explicitly;
- understand row mapping;
- understand parameter binding;
- understand affected-row counts;
- understand transaction boundaries.

No string-concatenated SQL with user input.

### TODO QF-06.4 — Testcontainers

Integration tests must start a real PostgreSQL container and apply Flyway migrations.

Do not use H2 as proof of PostgreSQL semantics.

### TODO QF-06.5 — Restart proof

1. create data through API;
2. stop backend;
3. start backend;
4. retrieve the same data;
5. record evidence.

### Gate

- clean database migrates from zero;
- duplicate participation is blocked by PostgreSQL;
- tests use real PostgreSQL;
- restart does not lose committed data;
- no schema auto-generation is used as migration strategy.

---

## QF-07 — Transactions, contention, and deadlocks

**Status:** `NOT_STARTED`

### Product capability

Concurrent users cannot exceed quest capacity, create duplicate participation, or receive duplicate rewards.

### Theory before coding

- lost update;
- write skew;
- optimistic versus pessimistic locking;
- atomic conditional update;
- isolation levels;
- deadlock;
- lock ordering;
- retry boundaries;
- why Java-level `if` is insufficient across transactions.

### TODO QF-07.1 — Atomic quest join

Implement one transaction:

```text
conditional capacity reservation
-> participation insert
-> audit/outbox-ready record later
-> commit
```

Preferred SQL idea:

```sql
UPDATE quests
SET current_participants = current_participants + 1
WHERE id = ?
  AND status = 'ACTIVE'
  AND deadline_at > CURRENT_TIMESTAMP
  AND current_participants < max_participants;
```

Interpret `updatedRows == 1` versus `0` correctly.

### TODO QF-07.2 — Concurrent integration test

Start many concurrent join attempts against a small remaining capacity.

Prove:

- capacity is never exceeded;
- one user cannot join twice;
- success count equals available slots;
- no committed partial state remains.

### TODO QF-07.3 — Reward idempotency under concurrency

Race multiple approvals/reward attempts and prove one ledger row.

### TODO QF-07.4 — Deadlock laboratory

Create a controlled test/lab that locks resources in opposite order, observe the database failure, then fix it through consistent lock ordering and bounded retry at the correct layer.

Do not retry every exception blindly.

### Mid-test B — SQL and transactions

Explain:

- why a unique constraint is still required when Java checks duplicates;
- what transaction isolation does and does not guarantee;
- why a retry must be idempotent;
- why a DB connection pool remains bounded with virtual threads;
- how to investigate a deadlock from logs and PostgreSQL evidence.

### Gate

- concurrency tests pass repeatedly;
- zero capacity violations;
- zero duplicate reward grants;
- retry policy is bounded and specific;
- transaction boundary is in application/service layer, not controller.

---

# Phase D — Hibernate/JPA with generated-SQL awareness

## QF-08 — JPA/Hibernate adapter

**Status:** `NOT_STARTED`

### Product capability

Use ORM where it improves development speed without losing SQL understanding.

### Theory before coding

- persistence context;
- entity states;
- dirty checking;
- flush versus commit;
- first-level cache;
- optimistic versioning;
- lazy/eager loading;
- N+1;
- owning side of relationships;
- entity versus aggregate mismatch.

### TODO QF-08.1 — Map selected aggregates

Introduce JPA entities in infrastructure, not by contaminating the pure domain model unless a deliberate compromise is documented.

### TODO QF-08.2 — Preserve critical SQL paths

The high-contention join operation may remain explicit JDBC/SQL if that is clearer and safer.

ORM adoption is not a requirement to rewrite every query.

### TODO QF-08.3 — N+1 proof

Create a query that initially demonstrates N+1, capture SQL/query count, then fix it with an appropriate fetch strategy or projection.

### TODO QF-08.4 — Optimistic locking lab

Use versioning on an appropriate entity and test conflicting updates.

### TODO QF-08.5 — Comparison report

Document where Quest Forge uses:

- JPA repository;
- explicit query/projection;
- JDBC atomic mutation;
- and why.

### Gate

- generated SQL is reviewed in tests/dev logs;
- N+1 regression test exists for a critical read;
- no accidental cascade deletes;
- critical contention invariant remains proven.

---

# Phase E — Identity, security, authorization, and audit

## QF-09 — Spring Security and object authorization

**Status:** `NOT_STARTED`

### Product capability

Users can authenticate, but only authorized principals can mutate protected resources.

### Theory before coding

- authentication versus authorization;
- password hashing;
- session/JWT trade-offs;
- CSRF and CORS;
- least privilege;
- object-level authorization;
- broken access control;
- security filter chain;
- denial before mutation.

### TODO QF-09.1 — Identity model

Implement registration/login according to the selected auth model.

Never store plaintext passwords or log credentials/tokens.

### TODO QF-09.2 — Guild roles

Minimum roles:

- member;
- quest creator/owner;
- moderator;
- administrator only if product need is explicit.

### TODO QF-09.3 — Object-level checks

Prove that a user cannot:

- mutate another user's participation;
- moderate without guild authority;
- access protected submission proof;
- cancel another creator's quest without authority.

### TODO QF-09.4 — Security tests

For every protected mutation:

- unauthenticated denial;
- authenticated-but-unauthorized denial;
- authorized success;
- denial occurs before repository mutation.

### TODO QF-09.5 — Audit events

Record security-significant actions without storing secrets or excessive personal data.

### Gate

- authorization is enforced server-side;
- negative authorization tests exist;
- secrets are absent from repository and logs;
- access denial leaves business state unchanged.

---

# Phase F — Idempotency, outbox, Redis, and messaging

## QF-10 — HTTP idempotency and transactional outbox

**Status:** `NOT_STARTED`

### Product capability

Retries do not duplicate critical mutations, and committed business changes cannot lose their domain events.

### TODO QF-10.1 — Idempotency contract

Require `Idempotency-Key` for selected mutation endpoints.

Store:

- principal;
- operation type;
- key hash;
- request fingerprint;
- result reference/status;
- expiry.

Same key + same intent returns previous result.

Same key + different intent returns conflict.

Do not log raw idempotency keys.

### TODO QF-10.2 — Outbox table

Insert the business mutation and outbox event in the same PostgreSQL transaction.

### TODO QF-10.3 — Publisher state machine

Model pending, published, failed/retryable states with bounded recovery.

### TODO QF-10.4 — Crash-window tests

Prove behavior when failure occurs:

- before commit;
- after commit but before publish;
- after broker publish but before local acknowledgement.

### Gate

- repeated request does not duplicate mutation;
- committed mutation always leaves durable event intent;
- event publisher can resume after restart.

---

## QF-11 — Redis cache, leaderboard, and shared rate limit

**Status:** `NOT_STARTED`

### Product capability

Accelerate hot reads and maintain fast rankings without moving business truth out of PostgreSQL.

### Theory before coding

- cache-aside;
- TTL and invalidation;
- cache stampede;
- stale data;
- Redis sorted set;
- distributed/shared rate limiting;
- failure mode when Redis is unavailable.

### TODO QF-11.1 — Quest read cache

Implement cache-aside with:

- versioned keys;
- bounded TTL;
- invalidation/update policy;
- negative caching where safe;
- payload size limits.

### TODO QF-11.2 — Leaderboard projection

Use Redis sorted sets for ranking, while XP ledger/totals remain authoritative in PostgreSQL.

### TODO QF-11.3 — Rebuild command

Rebuild leaderboard from PostgreSQL after Redis data loss.

### TODO QF-11.4 — Rate limiter

Implement shared per-principal/per-endpoint limits for sensitive endpoints.

### TODO QF-11.5 — Outage tests

Define fail-open versus fail-closed behavior per capability.

The application must not silently lose XP when Redis is down.

### Gate

- cache hit/miss behavior tested;
- stale/invalidation behavior documented;
- leaderboard rebuild proven;
- Redis outage does not corrupt PostgreSQL truth.

---

## QF-12 — RabbitMQ delivery and idempotent consumers

**Status:** `NOT_STARTED`

### Product capability

Process rewards, notifications, audit projections, and leaderboard updates asynchronously.

### Theory before coding

- at-most-once, at-least-once, effectively-once business effect;
- publisher confirms;
- consumer acknowledgements;
- prefetch/backpressure;
- retry and dead-letter queue;
- poison message;
- inbox/deduplication.

### TODO QF-12.1 — Outbox publisher

Publish durable outbox events with confirms.

### TODO QF-12.2 — Consumers

Create bounded consumers for:

- leaderboard update;
- notification request;
- optional audit projection.

### TODO QF-12.3 — Inbox/deduplication

Enforce:

```text
UNIQUE (consumer_name, event_id)
```

Business side effects must remain idempotent.

### TODO QF-12.4 — Retry/DLQ

Separate transient failures from permanent poison messages.

### TODO QF-12.5 — Failure injection

Prove behavior for:

- consumer crash before ack;
- duplicate delivery;
- broker temporarily unavailable;
- poison payload;
- slow consumer/backlog growth.

### Gate

- duplicate event produces one business effect;
- failed messages are observable;
- queue consumption is bounded;
- restart resumes safely.

---

# Phase G — Files, live delivery, observability, and scale

## QF-13 — Submission files with MinIO

**Status:** `NOT_STARTED`

### Product capability

Participants upload proof without streaming large binaries through every application instance.

### TODO QF-13.1 — Upload authorization

Backend validates user, participation ownership, size quota, MIME policy, and upload intent.

### TODO QF-13.2 — Presigned upload

Client uploads directly to MinIO through a short-lived presigned URL.

### TODO QF-13.3 — Confirmation and metadata

Store object key, owner, expected/actual size, content type, checksum, and scan state.

### TODO QF-13.4 — Security tests

- forbidden owner access;
- expired URL;
- oversized object;
- MIME/magic-byte mismatch policy;
- orphan cleanup;
- unauthorized download.

### Gate

- JVM is not the large-file proxy path;
- object access is authorized;
- metadata and binary lifecycle are recoverable.

---

## QF-14 — Notifications and bounded live activity

**Status:** `NOT_STARTED`

### Product capability

Deliver asynchronous notifications and optional guild activity updates.

### TODO QF-14.1 — Notification model

Track requested, sent, failed, retryable, and permanently failed delivery states.

### TODO QF-14.2 — User preferences

Respect channel, quiet hours, and anti-spam policies.

### TODO QF-14.3 — SSE

Introduce Server-Sent Events only for a bounded product need.

Define:

- connection limit;
- heartbeat;
- reconnect cursor/event ID;
- authorization;
- slow-client policy;
- multi-instance delivery strategy.

### Gate

- notifications survive retries without duplication;
- user preferences are enforced;
- SSE connections are bounded and observable.

---

## QF-15 — Observability and performance engineering

**Status:** `NOT_STARTED`

### Product capability

Diagnose correctness and performance failures using evidence rather than guesses.

### Theory before coding

- structured logging;
- correlation/request ID;
- RED metrics;
- percentiles;
- tracing;
- JVM heap and GC;
- connection pool saturation;
- query plans;
- load-test methodology;
- coordinated omission awareness.

### TODO QF-15.1 — Metrics

Expose metrics for:

- request rate/latency/errors;
- active requests;
- DB pool active/pending;
- SQL latency;
- Redis hit ratio/errors;
- outbox backlog;
- RabbitMQ queue depth/consumer lag;
- idempotency conflicts;
- capacity conflicts;
- JVM memory and GC.

### TODO QF-15.2 — Logs and traces

Propagate correlation IDs through HTTP, transactions, outbox events, and consumers without leaking secrets.

### TODO QF-15.3 — Query analysis

Use `EXPLAIN (ANALYZE, BUFFERS)` for critical read paths. Add indexes based on measured plans.

### TODO QF-15.4 — Load tests

Create repeatable k6 or Gatling scenarios:

- quest feed reads;
- concurrent join hotspot;
- submission writes;
- moderation/reward;
- mixed traffic.

Record test hardware, dataset, concurrency, duration, and thresholds.

### TODO QF-15.5 — Profiling lab

Use JFR/JDK tools to diagnose at least one induced CPU, allocation, thread, or lock issue.

### Gate

- bottlenecks are supported by metrics/profiles/query plans;
- no unsupported RPS claim;
- performance changes include before/after evidence;
- correctness invariants remain green under load.

---

## QF-16 — Horizontal scaling and failure injection

**Status:** `NOT_STARTED`

### Product capability

Run multiple stateless application instances behind a load balancer.

### TODO QF-16.1 — Three-instance topology

Run:

- load balancer;
- three Spring Boot instances;
- shared PostgreSQL;
- shared Redis;
- shared RabbitMQ;
- shared MinIO.

### TODO QF-16.2 — Remove local shared state

No business/session/idempotency/rate-limit state may depend on one instance's local memory.

### TODO QF-16.3 — Graceful shutdown

Stop one instance during traffic and prove committed operations are not lost.

### TODO QF-16.4 — Failure injection

Test:

- one app instance terminated;
- Redis unavailable;
- RabbitMQ unavailable;
- PostgreSQL restart/fail-fast behavior;
- consumer restart;
- network timeout to an external dependency.

### Gate

- requests continue through remaining instances where expected;
- no cross-instance duplicate mutation;
- no capacity oversell;
- recovery behavior is documented and measured.

---

# Phase H — Production completion

## QF-17 — Security hardening and privacy review

**Status:** `NOT_STARTED`

### TODO

- dependency vulnerability scanning;
- secret scanning;
- secure headers and TLS boundary;
- request/body/upload limits;
- log redaction;
- data retention and deletion rules;
- backup encryption/access policy;
- threat model for identity, guild authority, uploads, idempotency, queues, and admin operations;
- abuse cases and rate limits;
- least-privileged database/broker/object-storage credentials.

### Gate

Critical threats have mitigations and tests or explicitly recorded residual risk.

---

## QF-18 — Backup, restore, upgrade, and rollback

**Status:** `NOT_STARTED`

### TODO

- automated PostgreSQL backup;
- destructive restore into a disposable environment;
- measured RPO/RTO;
- Redis rebuild proof;
- MinIO object/metadata reconciliation;
- Flyway upgrade rehearsal;
- failed-upgrade rollback/recovery procedure;
- clean-host install;
- reboot survival;
- incident runbook.

### Gate

A backup is not accepted until restore is proven.

---

## QF-19 — Final product and engineering exam

**Status:** `NOT_STARTED`

### Functional acceptance

Demonstrate end-to-end:

```text
register/login
-> create guild
-> create/publish/activate quest
-> concurrent users join without oversell
-> participant uploads/submits proof
-> authorized moderator approves
-> XP granted once
-> leaderboard updated asynchronously
-> notification delivered
-> audit trail available
```

### Engineering acceptance

Prove:

- clean build and full tests;
- PostgreSQL migration from empty state;
- concurrency gates;
- object authorization gates;
- idempotency and duplicate-event gates;
- Redis rebuild;
- queue recovery;
- file authorization;
- load-test report;
- backup/restore;
- three-instance failure test;
- no committed secrets.

### Final oral defense

Explain in Russian and English:

1. request flow from HTTP to PostgreSQL and back;
2. aggregate boundaries and invariants;
3. why atomic SQL is used for capacity;
4. where JPA is useful and where explicit SQL is retained;
5. why PostgreSQL is source of truth;
6. how idempotency differs from deduplication;
7. how outbox closes the DB/broker crash window;
8. why RabbitMQ delivery can repeat;
9. how Redis loss is recovered;
10. how object-level authorization is proven;
11. where backpressure exists;
12. how a production incident is diagnosed.

### Final status

The project may be called backend MVP complete only after QF-19 gates are proven.

---

# 3. Immediate execution order

Do not start all TODOs at once.

Current sequence:

```text
NOW
QF-01.1 validation repair
-> QF-01.2 lifecycle methods
-> QF-01.3 domain exceptions
-> QF-01.4 unit tests
-> QF-01 gate

NEXT
QF-02 participation aggregate
-> QF-03 submission/moderation/reward
-> Mid-test A

THEN
QF-04 application layer
-> QF-05 REST contract
-> QF-06 PostgreSQL/Flyway/JDBC
-> QF-07 concurrency
-> Mid-test B
```

Only after those stages should JPA, Security, Redis, RabbitMQ, MinIO, and scale work begin.

# 4. Per-lesson interaction format

For every active TODO, the teaching flow is:

1. exact instructions for files, directories, commands, and expected output;
2. theory required for that TODO;
3. one small isolated example, not the complete project solution;
4. the student's implementation assignment;
5. code review;
6. failure explanation and targeted repair task;
7. tests and runtime proof;
8. interview questions;
9. status update in `PROGRESS.md`.

The student writes the project implementation unless a complete example is explicitly requested.