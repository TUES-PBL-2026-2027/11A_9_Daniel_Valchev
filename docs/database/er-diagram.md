# YenPot – Entity Relationship Diagram

The diagram represents the relational database structure of YenPot. It includes savings goals, members, contributions, spending records and reached milestones.

```mermaid
erDiagram
    GOAL {
        BIGINT id PK
        VARCHAR name
        BIGINT target_amount_cents
        DATE deadline
        TIMESTAMP created_at
    }

    MEMBER {
        BIGINT id PK
        VARCHAR name
    }

    GOAL_MEMBER {
        BIGINT goal_id PK, FK
        BIGINT member_id PK, FK
        NUMERIC weight
    }

    CONTRIBUTION {
        BIGINT id PK
        BIGINT goal_id FK
        BIGINT member_id FK
        BIGINT amount_cents
        TIMESTAMP contribution_date
    }

    SPENDING {
        BIGINT id PK
        BIGINT goal_id FK
        VARCHAR description
        BIGINT amount_cents
        TIMESTAMP spending_date
    }

    GOAL_MILESTONE {
        BIGINT goal_id PK, FK
        SMALLINT percentage PK
        TIMESTAMP reached_at
    }

    GOAL ||--|{ GOAL_MEMBER : has
    MEMBER ||--o{ GOAL_MEMBER : joins

    GOAL_MEMBER ||--o{ CONTRIBUTION : makes

    GOAL ||--o{ SPENDING : contains

    GOAL ||--o{ GOAL_MILESTONE : reaches
```

## Relationships

- **GOAL – GOAL_MEMBER:** A goal has one or more members.
- **MEMBER – GOAL_MEMBER:** A member can participate in multiple goals.
- **GOAL_MEMBER – CONTRIBUTION:** A participant can make multiple contributions to a goal.
- **GOAL – SPENDING:** A goal can have multiple spending records.
- **GOAL – GOAL_MILESTONE:** A goal can reach multiple milestones.

`GOAL_MEMBER` resolves the many-to-many relationship between `GOAL` and `MEMBER`. It also stores the contribution weight assigned to each member for a specific goal.

`CONTRIBUTION` references the composite key of `GOAL_MEMBER`, ensuring that a contribution can only be made by a member who belongs to the corresponding goal.

`GOAL_MILESTONE` uses a composite primary key consisting of `goal_id` and `percentage`, so each milestone can be recorded only once per goal.