# Fitora — Decisions and Open Questions

| Field | Value |
|---|---|
| Version | 0.7 |
| Updated | 22 December 2026 |
| Purpose | Authoritative register for approved decisions and unresolved questions |

A proposal in the PRD, architecture or data model does not become an approved decision until it is explicitly accepted. This register is the source of truth for decision status. Do not reuse IDs.

## 1. Approved decisions

| ID | Decision | Status / Notes |
|---|---|---|
| D-001 | Fitora is a management platform for gyms and fitness centres. | Confirmed. |
| D-002 | The platform supports multiple independent gyms. | Confirmed; multi-tenant model. |
| D-003 | Gyms manage their own data and members use a dedicated interface. | Confirmed. |
| D-004 | Base roles are Super Admin, Gym Admin, Instructor and Member. | Confirmed; MVP RBAC baseline is detailed in D-021. |
| D-005 | Members can consult the calendar and explicitly book a Lesson. | Confirmed. |
| D-006 | Every Lesson has a maximum capacity that must not be exceeded. | Confirmed; concurrency strategy must be designed and tested. |
| D-007 | A waiting list is available for places that become free. | Confirmed. |
| D-008 | Cancellation without credit consumption is allowed at least 24 hours before Lesson start, including exactly 24 hours. | Confirmed. |
| D-009 | Cancellation under 24 hours is allowed but consumes the reserved credit for credit-based subscriptions. | Confirmed; the place is still released. Effect on time-based plans remains Q-015. |
| D-010 | QR check-in is not required for MVP. | Confirmed; future enhancement. |
| D-011 | Each gym configures its own membership plan types. | Confirmed. |
| D-012 | Initial member-facing channel is the Gem Space Mini App. | Direction confirmed; provider requirements and publication process must be verified. |
| D-013 | Fitora is a temporary project codename. | Confirmed; commercial name TBD. |
| D-014 | Waiting list uses FIFO and an individual 30-minute offer in MVP. On decline/expiry, the system advances to the next eligible entry. | Confirmed. |
| D-015 | MVP supports time-based and credit-based subscriptions. | Confirmed. Time-based: no numerical lesson limit during validity. Credit-based: defined number of credits within a validity period. |
| D-016 | For credit-based subscriptions, a confirmed booking reserves a credit; attendance consumes it; timely cancellation releases it; late cancellation or no-show consumes it. | Confirmed. Waiting-list entry alone does not reserve a credit. |
| D-017 | Authorised Instructors and Gym Admins can manually record attendance and absence. | Confirmed; gym context and permissions must be checked. |
| D-018 | One identity may belong to multiple gyms through distinct GymMembership records. | Confirmed. Role and operational data are gym-contextual. |
| D-019 | Gym Admin manually creates a Member profile in MVP. | Confirmed; self-service invitation is deferred. |
| D-020 | Gem Space is the only MVP Identity Provider. | Confirmed. Fitora manages application roles, permissions and gym associations. |
| D-021 | MVP RBAC baseline is approved. | Super Admin: global tenant lifecycle, provisioning and first Gym Admin assignment; no ordinary access to gym operational data. Gym Admin: administers own gym. Instructor: consults assigned lessons and records authorised attendance. Member: manages own data, bookings and waiting-list participation and views own subscription. |
| D-022 | Only Gym Admin may create or edit Courses and Lessons in MVP. | Confirmed. Instructor may consult assigned lessons and record authorised attendance, but cannot create or edit Courses/Lessons. |
| D-023 | Gym Admin may manage bookings and waiting-list entries on behalf of members within business rules. | Confirmed. May consult all bookings/wait-list entries for own gym; create/cancel bookings; add/remove entries. Cannot reorder FIFO, skip the queue or alter credits to bypass rules. Each administrative action records operator, timestamp, action and reason. |
| D-024 | A cancelled Booking is retained; rebooking the same Member for the same Lesson creates a new Booking record. | Confirmed. A cancelled record is never reactivated. A partial unique index on active (`CONFIRMED`) bookings is the proposed database enforcement. |
| D-025 | WaitingListEntry is a separate entity from Booking; terminal entries are retained and a member may re-enter after a prior entry reaches a terminal state. | Confirmed. At most one active `WAITING`/`OFFERED` entry per Member/Lesson. Re-entry creates a new record. |
| D-026 | Member is an operational gym profile independent from Identity/GymMembership. | Confirmed. Gym Admin may create Member before identity linking. `gym_membership_id` is optional and may be linked later; the secure Gem Space linking procedure remains Q-008. |
| D-027 | Attendance corrections must be auditable and retain the prior/new status, operator, timestamp and reason. | Confirmed. Gym Admin of the gym and Instructor assigned to the Lesson may correct attendance subject to authorisation. |
| D-028 | MVP subscription constraints: at most one active MemberSubscription per Member per Gym; plans do not restrict access by Course/activity/time slot; Booking records the subscription used to authorise it. | Confirmed. Detailed lifecycle statuses and remaining plan fields remain partially open under Q-003. |
| D-029 | Local development PostgreSQL runs through Docker Compose using the official PostgreSQL 18.7 image, a Docker named volume, and a host binding restricted to `127.0.0.1:5432`. | Confirmed for local development only; not a production deployment decision. |
| D-030 | Flyway is the versioned source of truth for database schema changes; Hibernate uses `ddl-auto=validate` and must not automatically mutate the schema. | Confirmed. Domain migrations have not yet been added. |
| D-031 | PostgreSQL roles are separated by responsibility: `fitora_admin` for administration, `fitora_migrator` for schema migrations, and `fitora_app` for application data access. | Confirmed development baseline following least privilege; production grants and hardening require review before deployment. |

### 1.1 Implementation decisions confirmed on 22 December 2026

D-029–D-031 document the local development and persistence configuration already applied in the repository. They do not decide production hosting, network exposure, secret storage, backup policy, or final production database grants. Those concerns remain subject to deployment/security review.

## 2. Open questions

| ID | Question | Impact | Priority / Timing |
|---|---|---|---|
| Q-002 | Confirm with the customer whether online payments, invoices and receipts remain outside MVP. | Commercial scope and integrations. | Medium; customer scope validation. |
| Q-003 | Finalise minimum plan/subscription fields, status lifecycle and validity rules. | Data model and eligibility. Initial fields are proposed in DATA_MODEL.md. | High; before subscription implementation. |
| Q-008 | Define a secure procedure linking a Gym Admin-created Fitora Member profile to a Gem Space identity. | Identity mapping and end-to-end authentication. | Release blocker for authenticated member flow. |
| Q-009 | Decide whether MVP supports single Lessons only or recurring series. | Course/Lesson model and calendar. | High; before recurrence-dependent implementation. |
| Q-011 | Define the channel that makes a 30-minute waiting-list offer visible to the member in time. | Waiting-list end-to-end feasibility. | Release blocker for the complete waiting-list flow. |
| Q-012 | Verify official Gem Space authentication requirements, JWT claims, issuer/audience, signing algorithm, keys, SDK limits and Mini App publication process. | Authentication and release. | Release blocker for Gem Space integration. Never infer cryptographic parameters. |
| Q-014 | Define who provisions a Gym and how the first Gym Admin is created/assigned. | Tenant onboarding and global administration. | High; before onboarding flow. |
| Q-015 | Define the effect of late cancellation/no-show on time-based subscriptions. | Business rules for time-based plans. | High; before subscription logic. |
| Q-018 | Define minimum Member personal data and who may read/update each field. | Privacy, UX and Member schema. | High; before collecting personal data. |
| Q-019 | Define GymMembership activation/deactivation states and lifecycle. | Authentication, authorisation and access revocation. | High; before final membership schema and auth logic. |
| Q-021 | Confirm whether Gym Admin/Instructor use a separate web console, the same Mini App or another channel, and validate external authentication. | Frontend architecture and authentication. | High; before final frontend channel design. |

## 3. Closed or partially closed questions

| Question / Topic | Outcome | Reference |
|---|---|---|
| Q-016 — multiple active subscriptions | Closed for MVP: at most one active subscription per Member/Gym; Booking stores the subscription used. | D-028 |
| Q-017 — course/activity restrictions | Closed for MVP: no course/activity/time-slot-specific plan restrictions. | D-028 |
| Q-020 — attendance corrections | Closed: authorised Gym Admin and Instructor assigned to the Lesson may correct, with an audit record. | D-027 |
| Q-023 — Gym Admin booking/wait-list actions | Closed: permissions, FIFO restrictions and mandatory audit are defined. | D-023 |

## 4. Design proposals that are not independent product decisions

- The use of a one-time code to link a Gem Space identity to a Member profile is only a possible approach; it has not been adopted.
- A `CreditMovement` ledger is recommended to preserve credit history. The exact ledger/counter design must be verified before migrations.
- UUID primary keys and composite candidate keys are the initial PostgreSQL design proposal in `docs/database/DATA_MODEL.md`; review before first migration.
- PostgreSQL Row-Level Security is an option, not an adopted requirement. It does not replace backend authorisation.
- The exact status sets for GymMembership and MemberSubscription remain open.
- Duplicate Course names inside one gym have not been made unique by an approved product rule; the initial model does not enforce name uniqueness.

## 5. Decision maintenance procedure

When a question is resolved:
1. Add a new D-XXX row; never reuse an ID.
2. Update the PRD and Scope where product behaviour changes.
3. Move the question from open to closed/partially closed and reference the decision.
4. Update affected Architecture, ADR, ERD and Data Model documents.
5. Add implementation/test tasks to the project backlog if required.

## 6. Revision history

| Version | Date | Changes |
|---|---|---|
| 0.5 | 25 Nov 2026 | Baseline through D-023; Q-023 closed. |
| 0.6 | 17 Dec 2026 | Added D-024–D-028; closed Q-016, Q-017 and Q-020; retained unresolved questions explicitly. |
| 0.7 | 22 Dec 2026 | Added D-029–D-031 for local Docker/PostgreSQL development, Flyway/Hibernate schema governance and separated PostgreSQL roles. |
