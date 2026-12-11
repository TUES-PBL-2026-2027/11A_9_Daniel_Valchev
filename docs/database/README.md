# YenPot – Database Design

## 1. Overview

YenPot uses a relational PostgreSQL database to manage shared savings goals and their financial activity.

The database stores:
- Savings goals and their target amounts and deadlines.
- Members participating in each goal.
- Contributions made by members.
- Expenses paid from the shared fund.
- Milestones reached by each goal.

The database contains six tables. Monthly contribution plans, total savings, remaining amounts and progress percentages are calculated by the application and do not need separate database tables.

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
| goal_id | BIGINT | Foreign Key |
| member_id | BIGINT | Foreign Key |
| amount_cents | BIGINT | NOT NULL, CHECK > 0 |
| contribution_date | TIMESTAMP | NOT NULL |

Each contribution belongs to a member participating in the associated goal.

The combination of `goal_id` and `member_id` references the composite primary key of `GOAL_MEMBER`.

### 2.5 SPENDING

Stores expenses paid from the shared savings fund.

| Column | Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key |
| goal_id | BIGINT | Foreign Key |
| description | VARCHAR(255) | NOT NULL |
| amount_cents | BIGINT | NOT NULL, CHECK > 0 |
| spending_date | TIMESTAMP | NOT NULL |

Each spending record belongs to one savings goal and reduces its available balance.

### 2.6 GOAL_MILESTONE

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
| GOAL – GOAL_MILESTONE | 1:N | A goal can have multiple reached milestones. |

The many-to-many relationship between GOAL and MEMBER is implemented through GOAL_MEMBER.

### Primary Keys

- `GOAL.id`
- `MEMBER.id`
- `GOAL_MEMBER.(goal_id, member_id)`
- `CONTRIBUTION.id`
- `SPENDING.id`
- `GOAL_MILESTONE.(goal_id, percentage)`

### Foreign Keys

- `GOAL_MEMBER.goal_id` references `GOAL.id`.
- `GOAL_MEMBER.member_id` references `MEMBER.id`.
- `CONTRIBUTION.(goal_id, member_id)` references `GOAL_MEMBER.(goal_id, member_id)`.
- `SPENDING.goal_id` references `GOAL.id`.
- `GOAL_MILESTONE.goal_id` references `GOAL.id`.

## 4. Data Integrity Constraints

The following constraints maintain database consistency:

1. A savings goal must have a positive target amount.
2. A contribution must have a positive amount.
3. An expense must have a positive amount.
4. A member's contribution weight must be greater than zero.
5. A contribution can only be recorded for a member who belongs to the corresponding goal.
6. A milestone percentage must be one of the supported values: 25, 50, 75 or 100.
7. A milestone can only be recorded once for each goal.

The database uses primary keys, foreign keys and CHECK constraints to enforce these rules.

The application service layer is responsible for additional business rules, such as preventing expenses from exceeding the available savings balance.

## 5. Calculated Values and Application Logic

Some values are calculated by the application instead of being stored in separate tables.

### Available Balance

`Available balance = Total contributions - Total spending`

### Remaining Amount

`Remaining amount = Target amount - Available balance`

The application can prevent the displayed remaining amount from becoming negative.

### Progress

`Progress (%) = Available balance / Target amount × 100`

### Monthly Contribution Plan

The monthly contribution plan is calculated using the goal's target amount, deadline, participating members and their contribution weights.

The application supports:
- Equal distribution – members contribute equal amounts.
- Proportional distribution – amounts are calculated according to member weights.

Monetary calculations use integer cents so that the final distributed amounts add up exactly to the required total.

## 6. Milestone Notifications

When a savings goal reaches 25%, 50%, 75% or 100% of its target, the application records the reached milestone in `GOAL_MILESTONE`.

The milestone system uses the Observer Pattern:
- `ConsoleMilestoneListener` displays notifications in the console.
- `FileLogMilestoneListener` records milestone events in a log file.

Each milestone is recorded only once, even if a single contribution crosses multiple thresholds.