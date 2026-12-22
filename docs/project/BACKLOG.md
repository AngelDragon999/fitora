# Fitora — MVP Development Backlog

| Field | Value |
|---|---|
| Version | 0.2 — Progress and scope alignment |
| Date | 22 December 2026 |
| Board | Fitora - Development |
| Status | Incremental refinement; live status is maintained in the project board |

## 1. Work-item hierarchy and naming

The current board exposes the types `Bug`, `Task` and `Feature`; it has no native `Epic` type. Therefore, a high-level Epic is represented as a `Task` with the title prefix `[EPIC]` and label `level:epic`. Child issues are connected through the parent/sub-issue relationship. Execution dependencies are represented separately using `Blocked by` relationships.

Suggested naming:
- Epic: `[EPIC] FTR-01 — Backend Foundation`
- Technical task: `[BACKEND] FTR-01-01 — Backend Project Configuration`
- Bug: `[BUG] ...`
- Feature: `[FEATURE] ...`

Suggested labels: `area:backend`, `area:database`, `area:frontend`, `area:security`, `area:testing`, `level:epic`, `priority:alta` (use labels available in the board; do not create duplicates if an equivalent field exists).

## 2. Board workflow

| Status | Meaning | Entry criteria |
|---|---|---|
| Backlog | Identified work, not yet ready. | Scope or implementation details still need refinement. |
| Todo | Ready to be worked on. | Objective, scope, acceptance criteria, dependencies and required checklist are clear. |
| In Progress | Work is actively being implemented. | Owner has started work. |
| In Review | Implementation is complete and awaits review/test. | Acceptance criteria appear satisfied; evidence is attached. |
| Done | Verified and accepted. | Tests/review pass and required docs/code are committed. |

A parent Epic can remain in Backlog while child tasks are refined. The board's issue status is the source of truth for live progress; this file is the planning baseline.

## 3. Definition of Ready

A task may move to `Todo` when:
- the outcome and scope are understandable;
- acceptance criteria are testable;
- dependencies are identified;
- open product questions that block the task are resolved or explicitly excluded;
- no unnecessary implementation detail is being guessed.

## 4. Definition of Done

A task may move to `Done` when:
- the stated acceptance criteria are met;
- relevant automated/manual verification is completed and recorded;
- code/documentation changes are committed;
- no known critical regression remains;
- the parent Epic and dependent tasks are updated as necessary.

## 5. Epic roadmap

| Epic ID | Epic | Main outcome | Initial priority |
|---|---|---|---|
| FTR-01 | Backend Foundation | Reproducible backend, local environment, PostgreSQL and migration/persistence foundation. | High |
| FTR-02 | Tenant & Identity | Gym, Identity, GymMembership, tenant context and MVP RBAC. | High |
| FTR-03 | Member Management | Create/manage gym-scoped Member profiles and optional identity linking workflow when Q-008 is resolved. | High |
| FTR-04 | Course & Lesson | Course catalogue, lesson scheduling, instructor assignment and calendar API. | High |
| FTR-05 | Subscription & Credits | Plans, subscriptions, eligibility and credit lifecycle. | High |
| FTR-06 | Booking | Booking/cancellation, capacity and concurrency guarantees. | High |
| FTR-07 | Waiting List | FIFO queue, 30-minute offers, acceptance/decline/expiry and notification channel. | High; Q-011 blocks end-to-end release. |
| FTR-08 | Attendance | PRESENT/ABSENT, correction history and authorisation. | High |
| FTR-09 | Frontend & Gem Space | Member Mini App and validated Gem Space authentication/Bridge integration. | High; Q-008/Q-012 dependencies. |
| FTR-10 | Testing & Release | Cross-tenant, concurrency, end-to-end tests, deployment and release checks. | High |

These are planning Epics, not proof that the work is already represented by board issues. Create detailed child issues incrementally as each Epic approaches implementation.

## 6. FTR-01 — Backend Foundation

**Parent issue:** `fitora #6` — `[EPIC] FTR-01 — Backend Foundation`  
**Purpose:** establish a stable, reproducible backend and local database-development foundation.  
**Expected result:** Spring Boot can be built and run locally, PostgreSQL is available, schema changes are versioned, persistence is configured and integration tests verify the setup.

### 6.1 Initial child tasks already created in the board

| Work ID | Board issue | Title | Parent | Dependency | Current planning status |
|---|---:|---|---|---|---|
| FTR-01-01 | #7 | Backend Project Configuration | #6 | None | Created; refine and verify baseline. |
| FTR-01-02 | #8 | Development Environment Setup | #6 | None | Created; Docker/tooling prerequisites. |
| FTR-01-03 | #9 | PostgreSQL Infrastructure Setup | #6 | Blocked by #8 | Created; PostgreSQL service and persistence. |

**Relationship rule:** #7, #8 and #9 are all direct sub-issues of #6. #9 is execution-dependent on #8 (`Blocked by #8`); it should not be nested as a child of #8. Parent/sub-issue expresses hierarchy, while Blocked by expresses sequencing.

### 6.2 Candidate follow-on tasks — create when ready

| Work ID | Follow-on task | Outcome | Current evidence/status | Depends on |
|---|---|---|---|---|
| FTR-01-04 | Spring Boot — PostgreSQL Integration | Backend DataSource connects to local PostgreSQL using environment-based configuration. | Implemented locally and committed; app startup against PostgreSQL verified. Board issue reference should be created/confirmed. | FTR-01-01, FTR-01-03 |
| FTR-01-05 | Flyway Integration | Flyway runs versioned SQL migrations from the application/build environment. | Dependencies and separate migrator connection configured; Flyway reaches PostgreSQL. No domain migrations applied yet. Board issue reference should be created/confirmed. | FTR-01-03, FTR-01-04 |
| FTR-01-06 | Spring Data JPA Configuration | JPA/Hibernate validates the migrated schema rather than mutating it. | Dependencies and `ddl-auto=validate` configured; EntityManagerFactory initialized. Domain entities/mappings not yet implemented. Board issue reference should be created/confirmed. | FTR-01-04, FTR-01-05 |
| FTR-01-07 | Database Integration Tests | Automated tests verify connectivity, migrations, constraints and persistence. | Not started. | FTR-01-05, FTR-01-06 |
| FTR-01-08 | Backend Environment Documentation | Local setup, environment variables, startup, test and reset procedures are documented. | Partially documented in repository; final runbook and verification checklist pending. | FTR-01-02, FTR-01-03, FTR-01-07 |

FTR-01-04 through FTR-01-06 describe work already started or configured in the repository, but the supplied board screenshot does not show corresponding follow-on issues. Create or map the real board issues and assign their actual issue references; do not invent issue numbers or overload FTR-01-01, whose agreed scope excludes PostgreSQL, Flyway and JPA.

### 6.3 Current FTR-01 task summaries

#### FTR-01-01 — Backend Project Configuration

Objective: review and consolidate the existing Spring Boot project as a stable baseline.

Acceptance criteria:
- Java 21 is configured and used by the Maven build.
- Spring Boot baseline is the project-owner-reported 4.1.3; verify the actual checked-out `pom.xml` before changes.
- Maven Wrapper is present and usable.
- Project metadata and dependencies are consistent.
- Existing tests pass and `mvnw clean verify` succeeds.
- No credentials/secrets are committed.

Out of scope: PostgreSQL, Docker Compose, Flyway, JPA and domain tables.

#### FTR-01-02 — Development Environment Setup

Objective: verify the local tooling needed to run containerised dependencies.

Acceptance criteria:
- Docker Desktop/Engine is operational on the development machine.
- Docker Compose commands work from the project terminal.
- A basic test container can be started and stopped.
- `.env` and `.env.example` conventions are established.
- Local secret files are excluded by `.gitignore`.
- Prerequisites and basic commands are documented.

Out of scope: PostgreSQL service details and Spring datasource integration.

#### FTR-01-03 — PostgreSQL Infrastructure Setup

Objective: run a persistent local PostgreSQL instance for Fitora.

Acceptance criteria:
- PostgreSQL container starts and becomes healthy.
- Fitora database and dedicated database roles are provisioned: administrative `fitora_admin`, migration `fitora_migrator`, and runtime `fitora_app`.
- Credentials come from local environment configuration and are not committed.
- Persistent volume retains data across container restarts.
- Health check reports readiness.
- Connectivity is verified using `psql` and DBeaver; the Spring Boot DataSource can reach PostgreSQL.

Dependency: FTR-01-02. Exact PostgreSQL image/version is selected and recorded during implementation; it is not fixed by this backlog document.

## 7. Work sequencing principles

- Complete database model documentation before writing migrations, but do not keep expanding the ERD once its MVP invariants are captured.
- Build the backend foundation first, then deliver vertical slices through the domain modules.
- Prioritise Tenant & Identity and Member before booking flows because later features depend on tenant context and Member ownership.
- Course/Lesson must exist before Booking; Subscription eligibility must be in place before final Booking/Waiting List behaviour.
- Capacity, waiting-list offers and credits must be implemented with transaction/concurrency tests, not only happy-path tests.
- Gem Space integration and waiting-list notification have external dependencies; investigate them early while implementing independent backend slices.

## 8. Current project-board snapshot (22 Dec 2026)

Based on the latest board screenshot supplied by the project owner:
- `fitora #6` — `[EPIC] FTR-01 — Backend Foundation`: In Progress.
- `fitora #7` — `FTR-01-01 — Backend Project Configuration`: Todo.
- `fitora #8` — `FTR-01-02 — Development Environment Setup`: Done.
- `fitora #9` — `FTR-01-03 — PostgreSQL Infrastructure Setup`: Done.
- `fitora #3` — `[DB] Design initial PostgreSQL data model`: In Progress.

The screenshot also showed four earlier completed work items (#1, #2, #4 and #5). The board is the source of truth for live statuses; this snapshot is historical as of 22 December 2026. Follow-on tasks FTR-01-04 through FTR-01-08 are planning identifiers only until corresponding board issues are created or mapped.

## 9. Revision history

| Version | Date | Changes |
|---|---|---|
| 0.1 | 17 Dec 2026 | Initial Epic roadmap and FTR-01 breakdown; board issue references #6–#9 recorded. |
| 0.2 | 22 Dec 2026 | Updated board snapshot; recorded completed local Docker/PostgreSQL setup and Spring Boot JDBC/Flyway/JPA configuration; clarified follow-on issue mapping without inventing board IDs. |
