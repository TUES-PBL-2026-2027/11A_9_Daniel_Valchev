# YenPot – Database Design

## 1. Overview

YenPot uses a relational PostgreSQL database to manage shared savings goals and group financial activity.

The database stores:
- Savings goals and their target amounts and deadlines.
- Members participating in each goal.
- Contributions made by members.
- Expenses paid from the shared savings fund.
- Shared bills and the individual amounts owed by each member.
- Milestones reached by each savings goal.

The database contains eight tables. Monthly contribution plans, total savings, remaining amounts and progress percentages are calculated by the application and do not require separate database tables.

All monetary values are stored as integer cents (`BIGINT`) to avoid floating-point precision problems.

## 2. Database Tables

### 2.1 GOAL

Stores information about each shared savings goal.

| Column | Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key |
| name | VARCHAR(100) | NOT NULL |
| target_amount_cents | BIGINT | NOT NULL, CHECK > 0 |
| deadline | DATE | NOT NULL |
| created_at | TIMESTAMP | NOT NULL |

### 2.2 MEMBER

Stores information about people participating in savings goals.

| Column | Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key |
| name | VARCHAR(100) | NOT NULL |
| email | VARCHAR(255) | UNIQUE, NULL allowed |

The email address is optional and is used by the application to send milestone notifications.

A member can participate in multiple savings goals.

### 2.3 GOAL_MEMBER

Connects members with savings goals. This table resolves the many-to-many relationship between GOAL and MEMBER.

| Column | Type | Constraints |
|---|---|---|
| goal_id | BIGINT | Primary Key, Foreign Key |
| member_id | BIGINT | Primary Key, Foreign Key |
| weight | NUMERIC(8,3) | NOT NULL, DEFAULT 1.000, CHECK > 0 |

The combination of `goal_id` and `member_id` forms the composite primary key.

The `weight` column stores the member's contribution weight for the associated goal. It is used when calculating proportional contribution distribution.

This table represents the `MemberShare` concept from the application domain model.

### 2.4 CONTRIBUTION

Stores individual contributions made by members.

| Column | Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key |
| goal_id | BIGINT | NOT NULL |
| member_id | BIGINT | NOT NULL |
| amount_cents | BIGINT | NOT NULL, CHECK > 0 |
| contribution_date | TIMESTAMP | NOT NULL |

The combination of `goal_id` and `member_id` references the composite primary key of `GOAL_MEMBER`.

This ensures that a contribution can only be recorded for a member participating in the corresponding goal.

### 2.5 SPENDING

Stores expenses paid directly from the shared savings fund.

| Column | Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key |
| goal_id | BIGINT | Foreign Key |
| description | VARCHAR(255) | NOT NULL |
| amount_cents | BIGINT | NOT NULL, CHECK > 0 |
| spending_date | TIMESTAMP | NOT NULL |

Each spending record belongs to one savings goal and reduces its available balance.

### 2.6 BILL

Stores shared bills paid by one member on behalf of the group.

| Column | Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key |
| goal_id | BIGINT | NOT NULL |
| paid_by_member_id | BIGINT | NOT NULL |
| description | VARCHAR(255) | NOT NULL |
| total_amount_cents | BIGINT | NOT NULL, CHECK > 0 |
| split_method | VARCHAR(20) | NOT NULL, CHECK |
| created_at | TIMESTAMP | NOT NULL |

The `split_method` column accepts the following values:
- `EQUAL` – divides the bill equally between participants.
- `PROPORTIONAL` – divides the bill according to member contribution weights.
- `CUSTOM` – uses manually entered amounts for each participant.

The combination of `goal_id` and `paid_by_member_id` references `GOAL_MEMBER`, ensuring that the person who paid the bill belongs to the associated goal.

A unique constraint on `(id, goal_id)` allows bill shares to reference both the bill and its goal.

### 2.7 BILL_SHARE

Stores the individual share assigned to each member for a shared bill.

| Column | Type | Constraints |
|---|---|---|
| bill_id | BIGINT | Primary Key, Foreign Key |
| member_id | BIGINT | Primary Key, Foreign Key |
| goal_id | BIGINT | NOT NULL |
| amount_cents | BIGINT | NOT NULL, CHECK > 0 |
| is_settled | BOOLEAN | NOT NULL, DEFAULT FALSE |
| settled_at | TIMESTAMP | NULL |

The combination of `bill_id` and `member_id` forms the composite primary key.

The table contains two composite foreign keys:

- `(bill_id, goal_id)` references `BILL(id, goal_id)`.
- `(goal_id, member_id)` references `GOAL_MEMBER(goal_id, member_id)`.

These relationships ensure that each bill share belongs to the correct bill and that the assigned member participates in the corresponding goal.

The `is_settled` and `settled_at` columns track whether a member has paid their share.

A consistency constraint requires `settled_at` to be present when `is_settled` is TRUE and NULL when it is FALSE.

### 2.8 GOAL_MILESTONE

Stores milestones reached by each savings goal.

| Column | Type | Constraints |
|---|---|---|
| goal_id | BIGINT | Primary Key, Foreign Key |
| percentage | SMALLINT | Primary Key, CHECK |
| reached_at | TIMESTAMP | NOT NULL |

The allowed milestone percentages are 25, 50, 75 and 100.

The composite primary key `(goal_id, percentage)` ensures that each milestone is recorded only once per goal.

## 3. Relationships and Keys

The database contains the following relationships:

| Relationship | Cardinality | Description |
|---|---|---|
| GOAL – GOAL_MEMBER | 1:N | A goal can have multiple participating members. |
| MEMBER – GOAL_MEMBER | 1:N | A member can participate in multiple goals. |
| GOAL_MEMBER – CONTRIBUTION | 1:N | A participant can make multiple contributions to a goal. |
| GOAL – SPENDING | 1:N | A goal can have multiple expenses. |
| GOAL – BILL | 1:N | A goal can contain multiple shared bills. |
| GOAL_MEMBER – BILL | 1:N | A participant can pay multiple bills. Each bill has one payer. |
| BILL – BILL_SHARE | 1:N | A bill can be divided into multiple individual shares. |
| GOAL_MEMBER – BILL_SHARE | 1:N | A participant can have multiple bill shares. |
| GOAL – GOAL_MILESTONE | 1:N | A goal can have multiple reached milestones. |

### Primary Keys

- `GOAL.id`
- `MEMBER.id`
- `GOAL_MEMBER.(goal_id, member_id)`
- `CONTRIBUTION.id`
- `SPENDING.id`
- `BILL.id`
- `BILL_SHARE.(bill_id, member_id)`
- `GOAL_MILESTONE.(goal_id, percentage)`

### Foreign Keys

- `GOAL_MEMBER.goal_id` references `GOAL.id`.
- `GOAL_MEMBER.member_id` references `MEMBER.id`.
- `CONTRIBUTION.(goal_id, member_id)` references `GOAL_MEMBER.(goal_id, member_id)`.
- `SPENDING.goal_id` references `GOAL.id`.
- `BILL.(goal_id, paid_by_member_id)` references `GOAL_MEMBER.(goal_id, member_id)`.
- `BILL_SHARE.(bill_id, goal_id)` references `BILL.(id, goal_id)`.
- `BILL_SHARE.(goal_id, member_id)` references `GOAL_MEMBER.(goal_id, member_id)`.
- `GOAL_MILESTONE.goal_id` references `GOAL.id`.

## 4. Data Integrity Constraints

The following constraints maintain database consistency:

1. A savings goal must have a positive target amount.
2. Contributions, expenses, bills and individual bill shares must have positive amounts.
3. A member's contribution weight must be greater than zero.
4. A contribution can only be recorded for a member who belongs to the corresponding goal.
5. A bill payer and all members assigned a bill share must belong to the associated goal.
6. A bill splitting method must be `EQUAL`, `PROPORTIONAL` or `CUSTOM`.
7. A milestone percentage must be one of the supported values: 25, 50, 75 or 100.
8. A milestone can only be recorded once for each goal.
9. A member's email address must be unique when provided.
10. A bill share's settlement timestamp must match its settlement status.

Some business rules require application-level validation rather than simple database constraints:

- Expenses must not exceed the available savings balance.
- The sum of all individual bill shares must equal the original bill amount.
- The application must calculate and distribute rounding differences so that allocated amounts always add up to the original total.

These validations are handled by the application service layer, with database transactions used where necessary to keep related updates consistent.

## 5. Calculated Values and Application Logic

Some values are calculated by the application instead of being stored in separate tables.

### Available Savings Balance

`Available balance = Total contributions - Total spending`

Shared bills and their individual shares are tracked separately and do not automatically change the savings balance.

### Remaining Amount

`Remaining amount = Target amount - Available balance`

### Progress

`Progress (%) = Available balance / Target amount × 100`

### Monthly Contribution Plan

The monthly contribution plan is calculated using the goal's target amount, deadline, participating members and their contribution weights.

The application supports:
- Equal distribution – members contribute equal amounts.
- Proportional distribution – amounts are calculated according to member weights.

### Bill Splitting

When a member records a shared bill, the application calculates each participant's share using the selected distribution method.

The resulting amounts are stored in `BILL_SHARE`. The application can then track which members have settled their shares and which payments are still outstanding.

All monetary calculations use integer cents to avoid floating-point precision problems.

## 6. Milestone Notifications

When a savings goal reaches 25%, 50%, 75% or 100% of its target, the application records the reached milestone in `GOAL_MILESTONE`.

The milestone system uses the Observer Pattern:

- `ConsoleMilestoneListener` displays notifications in the console.
- `FileLogMilestoneListener` records milestone events in a log file.
- `EmailMilestoneListener` sends email notifications to members who have a registered email address.

Each milestone is recorded only once per goal. The application uses the email addresses stored in `MEMBER` to determine the recipients of email notifications.