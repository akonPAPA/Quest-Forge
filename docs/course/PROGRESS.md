# Quest Forge Course Progress

This file records only proven progress. Do not mark a checkbox complete because code merely exists.

## Evidence rules

For every completed stage record:

- branch;
- exact commit SHA;
- commands executed;
- test count/result;
- runtime request and response where required;
- known limitations;
- reviewer findings or unresolved blockers.

Allowed statuses:

```text
PROVEN
IMPLEMENTED_NOT_PROVEN
ACTIVE
BLOCKED
NOT_STARTED
```

## Current repository coordinate

| Field | Value |
|---|---|
| Repository | `akonPAPA/Quest-Forge` |
| Default branch | `main` |
| Current verified main SHA when this ledger was created | `7b25796d2ef7dbfb1e89f916baeea9a6847761f4` |
| Java toolchain | 21 |
| Build | Gradle wrapper |
| Current course stage | QF-01 |

## Stage ledger

| Stage | Status | Proof summary |
|---|---|---|
| QF-00 Repository foundation | `PROVEN` | Local application starts and `/actuator/health` reports `UP`; foundation merged through PR #1 |
| QF-01 Quest lifecycle | `ACTIVE` | `Quest` and `QuestStatus` merged through PR #2; lifecycle methods remain TODO |
| QF-02 Participation | `NOT_STARTED` | — |
| QF-03 Submission/moderation/reward | `NOT_STARTED` | — |
| QF-04 Application layer | `NOT_STARTED` | — |
| QF-05 REST contract | `NOT_STARTED` | — |
| QF-06 PostgreSQL/Flyway/JDBC | `NOT_STARTED` | — |
| QF-07 Transactions/concurrency | `NOT_STARTED` | — |
| QF-08 JPA/Hibernate | `NOT_STARTED` | — |
| QF-09 Security/authorization | `NOT_STARTED` | — |
| QF-10 Idempotency/outbox | `NOT_STARTED` | — |
| QF-11 Redis | `NOT_STARTED` | — |
| QF-12 RabbitMQ | `NOT_STARTED` | — |
| QF-13 MinIO/files | `NOT_STARTED` | — |
| QF-14 Notifications/SSE | `NOT_STARTED` | — |
| QF-15 Observability/performance | `NOT_STARTED` | — |
| QF-16 Horizontal scaling | `NOT_STARTED` | — |
| QF-17 Security hardening/privacy | `NOT_STARTED` | — |
| QF-18 Backup/restore/upgrade | `NOT_STARTED` | — |
| QF-19 Final acceptance | `NOT_STARTED` | — |

---

# Active checklist — QF-01 Quest aggregate lifecycle

## QF-01.1 Creation validation

- [ ] Check `title` for null before calling methods on it.
- [ ] Normalize title once.
- [ ] Validate normalized title is not blank.
- [ ] Validate normalized title length is at most 120.
- [ ] Validate description policy and document normalization decision.
- [ ] Validate participant limit range `[1, 10_000]`.
- [ ] Validate `deadlineAt` and `now` are non-null.
- [ ] Reject deadline equal to `now`.
- [ ] Use precise invariant-oriented failures.
- [ ] Add creation boundary tests.

## QF-01.2 Lifecycle

- [ ] Implement `publish(Instant now)`.
- [ ] Implement `activate(Instant now)`.
- [ ] Implement `reserveParticipantSlot(Instant now)`.
- [ ] Implement `complete()`.
- [ ] Implement `expire(Instant now)`.
- [ ] Implement `cancel()`.
- [ ] Implement `hasAvailableCapacity()`.
- [ ] Define terminal-state helper if useful.
- [ ] Guarantee failed command leaves state unchanged.

## QF-01.3 Exceptions

- [ ] Define intentional domain exception hierarchy.
- [ ] Avoid leaking HTTP or Spring types into domain.
- [ ] Test exception type and relevant message/code.

## QF-01.4 Tests

- [ ] Valid creation.
- [ ] Null/blank/oversized title.
- [ ] Null/blank/oversized description.
- [ ] Invalid participant limits.
- [ ] Null/equal/past deadline boundaries.
- [ ] Legal lifecycle transitions.
- [ ] Every illegal transition.
- [ ] Capacity first/last/overflow boundary.
- [ ] Deadline before/equal/after boundary.
- [ ] Cancellation policy.
- [ ] Terminal-state protection.
- [ ] State unchanged after failure.

## QF-01 proof commands

Run from Windows PowerShell in the repository root:

```powershell
cd C:\questforge-cores\Quest-Forge

git rev-parse --show-toplevel
git branch --show-current
git status --short

.\gradlew.bat clean test

git diff --check
git status --short
git rev-parse HEAD
```

Expected:

- Gradle reports `BUILD SUCCESSFUL`;
- all tests pass;
- `git diff --check` prints nothing;
- no generated or secret files are staged;
- exact HEAD is recorded below.

## QF-01 evidence record

Fill after completion:

```text
Status:
Branch:
Commit SHA:
Commands:
Tests:
Runtime proof:
Known limitations:
Review findings:
```

---

# Mid-test results

## Mid-test A — Java Core through domain code

```text
Status: NOT_STARTED
Score:
Failed concepts:
Repair tasks:
Evidence SHA:
```

## Mid-test B — SQL and transactions

```text
Status: NOT_STARTED
Score:
Failed concepts:
Repair tasks:
Evidence SHA:
```

---

# Final acceptance evidence

```text
Status: NOT_STARTED
Final main SHA:
Full test result:
Concurrency evidence:
Security evidence:
Idempotency/outbox evidence:
Redis rebuild evidence:
RabbitMQ recovery evidence:
File authorization evidence:
Load-test report:
Backup/restore evidence:
Horizontal scaling evidence:
Open blockers:
```