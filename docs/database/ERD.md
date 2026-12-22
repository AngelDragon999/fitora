# Fitora — Initial Entity Relationship Diagram

| Field | Value |
|---|---|
| Version | 0.2 — Aligned to approved decisions D-024–D-028 |
| Date | 22 December 2026 |
| Status | Revised logical design baseline; physical schema still requires review before migrations |
| Scope | MVP relational model |

## 1. ERD

```mermaid
erDiagram
    GYM ||--o{ GYM_MEMBERSHIP : has
    IDENTITY ||--o{ GYM_MEMBERSHIP : participates
    GYM ||--o{ MEMBER : manages
    GYM_MEMBERSHIP o|--o| MEMBER : optional_identity_link

    GYM ||--o{ COURSE : owns
    GYM ||--o{ LESSON : owns
    COURSE ||--o{ LESSON : schedules
    GYM_MEMBERSHIP ||--o{ LESSON : instructor_for

    MEMBER ||--o{ BOOKING : makes
    LESSON ||--o{ BOOKING : receives
    MEMBER_SUBSCRIPTION ||--o{ BOOKING : authorises

    MEMBER ||--o{ WAITING_LIST_ENTRY : joins
    LESSON ||--o{ WAITING_LIST_ENTRY : queues_for

    BOOKING ||--o| ATTENDANCE : has_outcome
    ATTENDANCE ||--o{ ATTENDANCE_CORRECTION : correction_history
    GYM_MEMBERSHIP ||--o{ ATTENDANCE : records
    GYM_MEMBERSHIP ||--o{ ATTENDANCE_CORRECTION : corrects

    GYM ||--o{ MEMBERSHIP_PLAN : defines
    MEMBER ||--o{ MEMBER_SUBSCRIPTION : owns
    MEMBERSHIP_PLAN ||--o{ MEMBER_SUBSCRIPTION : assigned_as
    MEMBER_SUBSCRIPTION ||--o{ CREDIT_MOVEMENT : ledger_entries
    BOOKING o|--o{ CREDIT_MOVEMENT : related_to

    GYM ||--o{ AUDIT_EVENT : records
    GYM_MEMBERSHIP ||--o{ AUDIT_EVENT : actor
```

## 2. Cardinality notes

- A Gym has many GymMembership records; an Identity may have memberships in multiple gyms.
- A Member belongs to one Gym. Its link to a GymMembership is optional and one-to-one when present.
- A Course belongs to one Gym and may have many Lessons. A Lesson belongs to one Course.
- A Lesson is assigned one Instructor GymMembership in the MVP; an Instructor may teach many Lessons.
- Member and Lesson have a many-to-many booking relationship resolved by Booking.
- Member and Lesson have a many-to-many waiting relationship resolved by WaitingListEntry.
- Booking may have zero or one Attendance record. Attendance corrections form a one-to-many history.
- A Gym defines many MembershipPlans; a Member may have historical subscriptions. At most one is active per Member/Gym in MVP (D-028).
- Booking records which MemberSubscription authorised it (D-028).
- Rebooking after cancellation creates a new Booking; the cancelled record remains in history (D-024).
- WaitingListEntry is independent of Booking; terminal entries are retained and re-entry creates a new entry (D-025).
- Member is an operational gym profile independent from Identity/GymMembership; the membership link is optional (D-026).
- Attendance corrections are stored separately with audit attributes (D-027).
- CreditMovement is shown as a proposed ledger structure; see the open technical point in `DATA_MODEL.md`.

## 3. Tenant boundary

All gym-owned operational entities include `gym_id`. Composite foreign keys are used for tenant-scoped relationships so a row belonging to Gym A cannot reference a parent row belonging to Gym B.

`Identity` is global and does not carry `gym_id`. `GymMembership` provides the gym-specific association and role. A Member profile is operational gym data and can exist before an identity is linked.

## 4. Important invariants not represented by simple ERD lines

- One active Booking (`CONFIRMED`) per Member/Lesson; cancelled Booking rows are retained and never reactivated.
- One active WaitingListEntry (`WAITING` or `OFFERED`) per Member/Lesson; terminal entries are retained and re-entry creates a new row.
- At most one active MemberSubscription per Member/Gym in MVP.
- Confirmed bookings plus active waiting-list offers must not exceed Lesson capacity.
- Waiting-list offers reserve a place for 30 minutes but do not reserve credits until accepted.
- Credit transitions and Booking status changes must be atomic.
- Attendance status is not a Booking status and does not by itself define credit consumption.

Capacity is an aggregate/concurrency invariant and must be enforced through coordinated transactions and locking; it cannot be guaranteed by a simple row-level CHECK constraint.

## 5. Scope notes

The model excludes recurring Lesson series until Q-009 is resolved. It does not define the Gem Space identity-linking procedure (Q-008), GymMembership status lifecycle (Q-019), complete Member personal-data fields (Q-018) or final MemberSubscription statuses/validity rules (Q-003). CreditMovement and AuditEvent remain technical persistence proposals, not approved final table designs; see `DATA_MODEL.md`.


## 6. Revision history

| Version | Date | Changes |
|---|---|---|
| 0.1 | 17 Dec 2026 | Initial logical ERD. |
| 0.2 | 22 Dec 2026 | Aligned booking re-entry, waiting-list lifecycle, Member/Identity separation, attendance corrections and subscription constraints with D-024–D-028. |
