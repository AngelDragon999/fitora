# Fitora — Initial PostgreSQL Data Model

| Field | Value |
|---|---|
| Version | 0.2 — Logical model aligned to D-024–D-031 |
| Date | 22 December 2026 |
| Status | Revised logical baseline; still requires physical-design review before writing domain migrations |
| Database | PostgreSQL |
| Tenancy | Shared Database / Shared Schema |

This document translates the conceptual domain model into a proposed relational model aligned with approved decisions D-024–D-028. It is not a deployed domain schema. The local PostgreSQL service, Flyway integration and Hibernate validation baseline exist, but no domain migration has been applied. Before the first domain migration, resolve the items explicitly marked **OPEN** or **PROPOSAL** and review the SQL constraints in PostgreSQL.

## 0. Current persistence implementation baseline

- Local development database: PostgreSQL 18.7 in Docker Compose (`compose.yaml` at repository root), with a named volume and host port bound to `127.0.0.1:5432` (D-029).
- Database: `fitora`; application schema: `fitora`.
- Development roles: `fitora_admin` (administration), `fitora_migrator` (Flyway/schema migrations), `fitora_app` (application access). Do not use the administrative role from the application. This is a development baseline; production privileges and secret management require a separate security review (D-031).
- Spring Boot configures a PostgreSQL DataSource for `fitora_app`; Flyway uses separate `fitora_migrator` credentials; Hibernate is configured with `ddl-auto=validate` (D-030).
- The backend starts successfully against PostgreSQL 18.7. The Flyway schema-history table is present in the local schema and, at the last verification, contained no migration rows. No domain tables/entities have been delivered yet.

## 1. Common conventions

- `gym_id` is mandatory on gym-owned operational tables.
- The initial technical proposal uses UUID primary keys. Confirm the UUID generation strategy (application-generated vs database-generated) and database defaults during physical design; this is not yet approved.
- Use `TIMESTAMPTZ` for instants such as creation, cancellation, lesson start/end and audit timestamps.
- Store timestamps consistently (normally UTC) and convert to the gym/member display timezone at the application boundary. Gym timezone configuration itself remains to be designed if scheduling requires local civil-time rules.
- Use explicit constraints and indexes; do not rely on frontend validation.
- `id` remains the simple surrogate PK. Add candidate keys such as `(id, gym_id)` where required for composite FKs.
- Names and personal fields are not made unique unless a domain rule requires it.

## 2. Global identity and gym association

### 2.1 `gym`

| Column | Proposed type | Nullability | Notes |
|---|---|---|---|
| `id` | UUID | NOT NULL | PK. |
| `name` | VARCHAR(150) | NOT NULL | Display name. |
| `created_at` | TIMESTAMPTZ | NOT NULL | Creation instant. |
| `updated_at` | TIMESTAMPTZ | NOT NULL | Last update instant. |

Gym lifecycle fields/status and provisioning workflow must be completed with Q-014 before the operational onboarding flow.

### 2.2 `identity`

| Column | Proposed type | Nullability | Notes |
|---|---|---|---|
| `id` | UUID | NOT NULL | PK. |
| `created_at` | TIMESTAMPTZ | NOT NULL | Creation instant. |

Identity is global. Do not put `gym_id` or gym-specific role on Identity. External provider identifiers/claims are not specified here; Q-008 and Q-012 must be resolved before implementing the Gem Space mapping.

### 2.3 `gym_membership`

| Column | Proposed type | Nullability | Notes |
|---|---|---|---|
| `id` | UUID | NOT NULL | PK. |
| `gym_id` | UUID | NOT NULL | FK to Gym. |
| `identity_id` | UUID | NOT NULL | FK to Identity. |
| `role` | VARCHAR(30) | NOT NULL | `GYM_ADMIN`, `INSTRUCTOR` or `MEMBER` for MVP. Super Admin is global, not a gym membership role. |
| `created_at` | TIMESTAMPTZ | NOT NULL | Creation instant. |
| `status` | TBD | OPEN | Activation/deactivation lifecycle is Q-019; do not invent final states. |

Constraints:
- `PRIMARY KEY (id)`.
- `UNIQUE (identity_id, gym_id)` — one membership for one identity in one gym in MVP.
- `UNIQUE (id, gym_id)` — candidate key referenced by tenant-scoped composite FKs.
- `FOREIGN KEY (gym_id) REFERENCES gym(id)`.
- `FOREIGN KEY (identity_id) REFERENCES identity(id)`.
- `CHECK (role IN ('GYM_ADMIN', 'INSTRUCTOR', 'MEMBER'))` (or a DB enum if the team explicitly chooses one).

One role per identity per gym is the MVP rule. Multiple roles for the same identity in the same gym are deferred.

## 3. Member profile

### 3.1 `member`

| Column | Proposed type | Nullability | Notes |
|---|---|---|---|
| `id` | UUID | NOT NULL | PK. |
| `gym_id` | UUID | NOT NULL | Gym that owns the operational profile. |
| `gym_membership_id` | UUID | NULL | Optional link to a GymMembership with role MEMBER. |
| `created_at` | TIMESTAMPTZ | NOT NULL | Creation instant. |
| `updated_at` | TIMESTAMPTZ | NOT NULL | Last update instant. |
| Personal fields | TBD | TBD | Define minimum personal data and field ownership under Q-018. |

Constraints:
- `UNIQUE (id, gym_id)`.
- `UNIQUE (gym_membership_id)`; PostgreSQL permits multiple NULLs by default, so unlinked profiles are allowed.
- Composite FK `(gym_membership_id, gym_id) REFERENCES gym_membership(id, gym_id)`.
- Application validation must ensure the linked membership has role `MEMBER`; a simple FK does not check the role.

The Gym Admin can create Member before an Identity/GymMembership link exists. The profile does not depend on Gem Space at creation time. The later secure linking process is Q-008.

## 4. Courses and lessons

### 4.1 `course`

| Column | Proposed type | Nullability | Notes |
|---|---|---|---|
| `id` | UUID | NOT NULL | PK. |
| `gym_id` | UUID | NOT NULL | Owning Gym. |
| `name` | VARCHAR(150) | NOT NULL | Activity type name. |
| `description` | TEXT | NULL | Optional description. |
| `created_at` | TIMESTAMPTZ | NOT NULL | Creation instant. |
| `updated_at` | TIMESTAMPTZ | NOT NULL | Last update instant. |

Constraints: `UNIQUE (id, gym_id)`; FK `gym_id` to Gym. No unique constraint on `(gym_id, name)` is adopted because duplicate-name behaviour within one gym has not been approved.

### 4.2 `lesson`

| Column | Proposed type | Nullability | Notes |
|---|---|---|---|
| `id` | UUID | NOT NULL | PK. |
| `gym_id` | UUID | NOT NULL | Owning Gym. |
| `course_id` | UUID | NOT NULL | Course in the same Gym. |
| `instructor_membership_id` | UUID | NOT NULL | Assigned Instructor GymMembership. |
| `starts_at` | TIMESTAMPTZ | NOT NULL | Start instant. |
| `ends_at` | TIMESTAMPTZ | NOT NULL | End instant. |
| `capacity` | INTEGER | NOT NULL | Maximum places. |
| `created_at` | TIMESTAMPTZ | NOT NULL | Creation instant. |
| `updated_at` | TIMESTAMPTZ | NOT NULL | Last update instant. |

Constraints:
- `UNIQUE (id, gym_id)`.
- `CHECK (ends_at > starts_at)`.
- `CHECK (capacity > 0)`.
- `FOREIGN KEY (course_id, gym_id) REFERENCES course(id, gym_id)`.
- `FOREIGN KEY (instructor_membership_id, gym_id) REFERENCES gym_membership(id, gym_id)`.

The composite FK confirms the Instructor membership belongs to the same Gym; application authorisation must additionally verify `role = 'INSTRUCTOR'`. Exactly one instructor per Lesson is the current MVP model. Recurring lesson series remain Q-009.

## 5. Membership plans and subscriptions

### 5.1 `membership_plan`

| Column | Proposed type | Nullability | Notes |
|---|---|---|---|
| `id` | UUID | NOT NULL | PK. |
| `gym_id` | UUID | NOT NULL | Owning Gym. |
| `name` | VARCHAR(150) | NOT NULL | Plan name. |
| `type` | VARCHAR(30) | NOT NULL | `TIME_BASED` or `CREDIT_BASED`. |
| `validity_days` | INTEGER | NOT NULL | Proposed plan validity. |
| `credits_included` | INTEGER | NULL | Required for credit-based plans; not applicable to time-based plans. |
| `created_at` | TIMESTAMPTZ | NOT NULL | Creation instant. |
| `updated_at` | TIMESTAMPTZ | NOT NULL | Last update instant. |

Constraints: `UNIQUE (id, gym_id)` for tenant-scoped composite references; FK `gym_id` to Gym. Proposed checks: valid `type`; `validity_days > 0`; credit-based plan has `credits_included > 0`; time-based plan has `credits_included IS NULL`. Confirm exact plan fields, status/lifecycle and validity semantics under Q-003. D-028 confirms that MVP plans do not restrict eligibility by Course/activity or time slot.

### 5.2 `member_subscription`

| Column | Proposed type | Nullability | Notes |
|---|---|---|---|
| `id` | UUID | NOT NULL | PK. |
| `gym_id` | UUID | NOT NULL | Owning Gym. |
| `member_id` | UUID | NOT NULL | Member receiving the subscription. |
| `membership_plan_id` | UUID | NOT NULL | Assigned plan. |
| `status` | VARCHAR(20) | NOT NULL | Must include `ACTIVE`; full lifecycle remains Q-003. |
| `starts_at` | TIMESTAMPTZ | NOT NULL | Validity start. |
| `expires_at` | TIMESTAMPTZ | NOT NULL | Validity end. |
| `credits_granted` | INTEGER | NULL | Snapshot of assigned credits for credit-based plans. |
| `created_at` | TIMESTAMPTZ | NOT NULL | Creation instant. |

Constraints:
- `UNIQUE (id, gym_id)` for tenant-scoped references.
- `UNIQUE (id, gym_id, member_id)` for composite references from Booking.
- FK `(member_id, gym_id) REFERENCES member(id, gym_id)`.
- FK `(membership_plan_id, gym_id) REFERENCES membership_plan(id, gym_id)`; the referenced candidate key is `UNIQUE (id, gym_id)` on MembershipPlan.
- `CHECK (expires_at > starts_at)`.
- Partial unique index on `(gym_id, member_id) WHERE status = 'ACTIVE'` to enforce at most one active subscription per Member/Gym.

The ACTIVE status must be kept consistent with the validity dates. A timestamp passing `expires_at` does not automatically change a stored status; the application must reject an expired subscription based on dates and update lifecycle status through a defined process. Final statuses and boundary semantics remain Q-003.

MVP eligibility (D-028): a plan does not restrict lessons by Course/activity/time slot. At most one MemberSubscription may be active for a Member/Gym. The subscription used to authorise a Booking must be recorded on that Booking.

## 6. Booking

### 6.1 `booking`

| Column | Proposed type | Nullability | Notes |
|---|---|---|---|
| `id` | UUID | NOT NULL | PK. |
| `gym_id` | UUID | NOT NULL | Tenant. |
| `member_id` | UUID | NOT NULL | Member making the booking. |
| `lesson_id` | UUID | NOT NULL | Reserved Lesson. |
| `member_subscription_id` | UUID | NOT NULL | Subscription used to authorise this booking. |
| `status` | VARCHAR(20) | NOT NULL | `CONFIRMED` or `CANCELLED`. |
| `created_at` | TIMESTAMPTZ | NOT NULL | Booking creation instant. |
| `cancelled_at` | TIMESTAMPTZ | NULL | Cancellation instant. |

Constraints:
- `UNIQUE (id, gym_id)` and `UNIQUE (id, gym_id, member_id)` as needed for composite references.
- FK `(member_id, gym_id) REFERENCES member(id, gym_id)`.
- FK `(lesson_id, gym_id) REFERENCES lesson(id, gym_id)`.
- FK `(member_subscription_id, gym_id, member_id) REFERENCES member_subscription(id, gym_id, member_id)`.
- CHECK: `CONFIRMED` iff `cancelled_at IS NULL`; `CANCELLED` iff `cancelled_at IS NOT NULL`.
- Partial unique index on `(gym_id, member_id, lesson_id) WHERE status = 'CONFIRMED'`.

A cancelled Booking is retained and is never reactivated. Rebooking creates a new Booking row (D-024). The partial unique index prevents two simultaneous confirmed bookings for the same Member/Lesson while allowing historical cancelled rows.

The subscription FK ties the booking to the same Member and Gym. Credit reservation/consumption must occur in the same transaction as the Booking state change.

## 7. Waiting list

### 7.1 `waiting_list_entry`

| Column | Proposed type | Nullability | Notes |
|---|---|---|---|
| `id` | UUID | NOT NULL | PK. |
| `gym_id` | UUID | NOT NULL | Tenant. |
| `member_id` | UUID | NOT NULL | Waiting Member. |
| `lesson_id` | UUID | NOT NULL | Target Lesson. |
| `status` | VARCHAR(20) | NOT NULL | `WAITING`, `OFFERED`, `PROMOTED`, `DECLINED`, `EXPIRED`, `REMOVED`. |
| `created_at` | TIMESTAMPTZ | NOT NULL | FIFO entry time. |
| `offered_at` | TIMESTAMPTZ | NULL | Offer creation time. |
| `offer_expires_at` | TIMESTAMPTZ | NULL | Offer expiry; MVP is 30 minutes after offer. |
| `responded_at` | TIMESTAMPTZ | NULL | Member response time, if any. |

Constraints:
- FK `(member_id, gym_id) REFERENCES member(id, gym_id)`.
- FK `(lesson_id, gym_id) REFERENCES lesson(id, gym_id)`.
- Partial unique index on `(gym_id, member_id, lesson_id) WHERE status IN ('WAITING','OFFERED')`.
- Validate that `offer_expires_at > offered_at` for offered rows; use application logic or a CHECK allowing NULLs.

FIFO order is derived from `created_at ASC, id ASC`; do not store a mutable queue position. Terminal entries (`PROMOTED`, `DECLINED`, `EXPIRED`, `REMOVED`) are retained. A new entry may be created after a prior one becomes terminal (D-025). At most one active entry (`WAITING` or `OFFERED`) may exist for a Member/Lesson.

An `OFFERED` row temporarily reserves a Lesson place for 30 minutes but does not reserve a credit. On acceptance, the system rechecks eligibility and capacity and creates a Booking while reserving the credit. On decline/expiry, the temporary reservation is released and the next eligible row is considered.

Capacity invariant: `confirmed bookings + active offers <= lesson.capacity`. This is an aggregate invariant enforced transactionally, not with a row-level CHECK. All operations that affect the same Lesson must use a consistent concurrency strategy.

## 8. Attendance and correction history

### 8.1 `attendance`

| Column | Proposed type | Nullability | Notes |
|---|---|---|---|
| `id` | UUID | NOT NULL | PK. |
| `gym_id` | UUID | NOT NULL | Tenant. |
| `booking_id` | UUID | NOT NULL | Booking whose attendance is recorded. |
| `status` | VARCHAR(20) | NOT NULL | `PRESENT` or `ABSENT`. |
| `recorded_by_membership_id` | UUID | NOT NULL | GymMembership of operator. |
| `recorded_at` | TIMESTAMPTZ | NOT NULL | Recording instant. |

Constraints: `UNIQUE (booking_id, gym_id)` and `UNIQUE (id, gym_id)`; FK `(booking_id, gym_id) REFERENCES booking(id, gym_id)`; FK `(recorded_by_membership_id, gym_id) REFERENCES gym_membership(id, gym_id)`; CHECK status in `PRESENT`,`ABSENT`.

No Attendance row means attendance has not yet been recorded. There is no `NOT_RECORDED` status. A cancellation is represented by `Booking.status = 'CANCELLED'` and does not create an Attendance row; `ABSENT` is used when the retained booking results in a no-show. Member cannot record or correct attendance. Gym Admin may do so for own gym; Instructor only for assigned Lessons. Attendance corrections follow D-027 and are preserved in `attendance_correction`.

### 8.2 `attendance_correction`

| Column | Proposed type | Nullability | Notes |
|---|---|---|---|
| `id` | UUID | NOT NULL | PK. |
| `gym_id` | UUID | NOT NULL | Tenant. |
| `attendance_id` | UUID | NOT NULL | Attendance being corrected. |
| `previous_status` | VARCHAR(20) | NOT NULL | Status before correction. |
| `new_status` | VARCHAR(20) | NOT NULL | New status. |
| `changed_by_membership_id` | UUID | NOT NULL | Operator. |
| `changed_at` | TIMESTAMPTZ | NOT NULL | Correction instant. |
| `reason` | TEXT | NOT NULL | Required explanation. |

Use composite FKs to Attendance and GymMembership with `gym_id`. Add `UNIQUE (id, gym_id)` to Attendance as a composite-FK target. Each correction is inserted while the current Attendance is updated in the same transaction. Add a check that `previous_status <> new_status`. The correction row is append-only from the application's perspective.

## 9. Credit history and administrative audit

### 9.1 `credit_movement` — technical proposal

A ledger is recommended so that grants, reservations, releases and consumption can be reconstructed rather than relying only on an unexplained mutable counter. Suggested columns:

- `id`, `gym_id`, `member_subscription_id`, nullable `booking_id`;
- `movement_type` (`GRANT`, `RESERVE`, `RELEASE`, `CONSUME`);
- positive `quantity`;
- `created_at` and optional operator reference.

Composite FKs must ensure the subscription and any Booking belong to the same Gym. The precise accounting model (immutable ledger only vs ledger plus cached counters) is a technical proposal to validate before migration. A waiting-list entry by itself creates no credit movement/reservation.

### 9.2 `audit_event` — persistence proposal

D-023 requires administrative booking/waiting-list actions to record operator, timestamp, action and reason. An `audit_event` table is a proposed shared audit persistence model with fields such as `id`, `gym_id`, `actor_membership_id`, `event_type`, `entity_type`, `entity_id`, `reason`, `occurred_at` and optional structured metadata (`JSONB`). Because `entity_id` may refer to different tables, it is a polymorphic reference and cannot be protected by one ordinary FK; module-level audit contracts and retention/access rules must be defined.

AttendanceCorrection remains a dedicated domain history table, even if a general audit_event table also records the event.

## 10. Index and integrity summary

| Table | Constraint / index | Purpose |
|---|---|---|
| `gym_membership` | `UNIQUE(identity_id, gym_id)` | One membership per identity/gym. |
| `gym_membership` | `UNIQUE(id, gym_id)` | Composite FK target for tenant-scoped children. |
| `member` | `UNIQUE(id, gym_id)` | Composite FK target. |
| `member` | `UNIQUE(gym_membership_id)` | A membership links to at most one Member; NULL is allowed. |
| `course` | `UNIQUE(id, gym_id)` | Composite FK target. |
| `lesson` | `UNIQUE(id, gym_id)` | Composite FK target. |
| `booking` | Partial unique `(gym_id, member_id, lesson_id) WHERE status='CONFIRMED'` | Prevent duplicate active booking. |
| `waiting_list_entry` | Partial unique `(gym_id, member_id, lesson_id) WHERE status IN ('WAITING','OFFERED')` | Prevent duplicate active wait entry. |
| `attendance` | `UNIQUE(booking_id, gym_id)` | At most one current Attendance per Booking. |
| `member_subscription` | Partial unique `(gym_id, member_id) WHERE status='ACTIVE'` | At most one active subscription per Member/Gym. |

Add supporting non-unique indexes for foreign keys and common query paths after query patterns are known. PostgreSQL does not automatically create indexes on the referencing side of every FK.

## 11. Items to resolve before/while implementing migrations

1. Confirm UUID generation strategy and final physical names/types.
2. Resolve GymMembership lifecycle/status (Q-019).
3. Resolve minimum Member personal fields (Q-018).
4. Resolve MemberSubscription statuses, plan fields and validity boundaries (Q-003).
5. Decide how to store/verify the global Super Admin role and first Gym Admin provisioning (Q-014).
6. Decide ledger/counter implementation for CreditMovement; it is a design recommendation, not yet a separately approved product decision.
7. Confirm audit_event retention, access and metadata requirements.
8. Resolve exact Course duplicate-name behaviour if the UI/product needs a uniqueness rule.
9. Resolve recurring Lesson support (Q-009) before adding series-related tables.
10. Validate all constraints and concurrency logic with PostgreSQL integration tests.

## 12. Implementation notes

- Use Flyway migrations as the executable database schema source of truth; Flyway is configured in the backend, but no domain migration has been applied yet (D-030).
- Avoid relying on Hibernate `ddl-auto=update`; the current application configuration uses `ddl-auto=validate` so Hibernate validates mapped objects without owning schema evolution (D-030).
- Use transactions and a consistent Lesson-row locking strategy for capacity-changing booking/waiting-list operations.
- Keep role validation and resource authorisation in the backend; composite FKs only enforce relational tenant coherence.
- Never treat UUIDs or opaque identifiers as authorisation controls.


## 13. Revision history

| Version | Date | Changes |
|---|---|---|
| 0.1 | 17 Dec 2026 | Initial logical model. |
| 0.2 | 22 Dec 2026 | Aligned rebooking, waiting-list lifecycle, Member/Identity separation, AttendanceCorrection and subscription constraints with D-024–D-028; recorded local persistence baseline D-029–D-031; clarified unresolved physical-design items. |
