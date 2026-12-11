# YenPot – Entity Relationship Diagram

This diagram represents the relational database structure of YenPot. It includes savings goals, members, contributions, spending records, shared bills, individual bill shares and reached milestones.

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
        VARCHAR email UK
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

    BILL {
        BIGINT id PK
        BIGINT goal_id FK
        BIGINT paid_by_member_id FK
        VARCHAR description
        BIGINT total_amount_cents
        VARCHAR split_method
        TIMESTAMP created_at
    }

    BILL_SHARE {
        BIGINT bill_id PK, FK
        BIGINT member_id PK, FK
        BIGINT goal_id FK
        BIGINT amount_cents
        BOOLEAN is_settled
        TIMESTAMP settled_at
    }

    GOAL_MILESTONE {
        BIGINT goal_id PK, FK
        SMALLINT percentage PK
        TIMESTAMP reached_at
    }

    GOAL ||--o{ GOAL_MEMBER : has
    MEMBER ||--o{ GOAL_MEMBER : joins

    GOAL_MEMBER ||--o{ CONTRIBUTION : makes

    GOAL ||--o{ SPENDING : contains

    GOAL ||--o{ BILL : contains
    GOAL_MEMBER ||--o{ BILL : pays

    BILL ||--o{ BILL_SHARE : has
    GOAL_MEMBER ||--o{ BILL_SHARE : receives

    GOAL ||--o{ GOAL_MILESTONE : reaches
```

## Relationships

- **GOAL – GOAL_MEMBER:** A goal can have multiple participating members.
- **MEMBER – GOAL_MEMBER:** A member can participate in multiple goals.
- **GOAL_MEMBER – CONTRIBUTION:** A participant can make multiple contributions to a goal.
- **GOAL – SPENDING:** A goal can have multiple spending records.
- **GOAL – BILL:** A goal can contain multiple shared bills.
- **GOAL_MEMBER – BILL:** A participant can pay multiple bills. Each bill has exactly one payer.
- **BILL – BILL_SHARE:** A bill can be divided into multiple individual shares.
- **GOAL_MEMBER – BILL_SHARE:** A participant can have multiple bill shares.
- **GOAL – GOAL_MILESTONE:** A goal can have multiple reached milestones.

## Keys and Constraints

### Composite Keys

- `GOAL_MEMBER` uses `(goal_id, member_id)` as its composite primary key.
- `BILL_SHARE` uses `(bill_id, member_id)` as its composite primary key.
- `GOAL_MILESTONE` uses `(goal_id, percentage)` as its composite primary key.

### Composite Foreign Keys

- `CONTRIBUTION.(goal_id, member_id)` references `GOAL_MEMBER.(goal_id, member_id)`. This ensures that only a member participating in a goal can contribute to it.
- `BILL.(goal_id, paid_by_member_id)` references `GOAL_MEMBER.(goal_id, member_id)`. This ensures that the person who pays a bill belongs to the corresponding goal.
- `BILL_SHARE.(bill_id, goal_id)` references `BILL.(id, goal_id)`. This ensures that each share belongs to the correct bill and goal.
- `BILL_SHARE.(goal_id, member_id)` references `GOAL_MEMBER.(goal_id, member_id)`. This ensures that only members of the corresponding goal can receive a bill share.

`BILL` also has a unique constraint on `(id, goal_id)` to support the composite foreign key from `BILL_SHARE`.

### Additional Constraints

- Goal target amounts must be greater than zero.
- Contribution, spending, bill and bill share amounts must be greater than zero.
- Member contribution weights must be greater than zero.
- `MEMBER.email` is unique and optional.
- `BILL.split_method` accepts `EQUAL`, `PROPORTIONAL` or `CUSTOM`.
- `GOAL_MILESTONE.percentage` accepts only 25, 50, 75 or 100.
- A bill share's settlement status must be consistent: a settled share has a `settled_at` timestamp, while an unsettled share does not.

## Design Notes

- `GOAL_MEMBER` resolves the many-to-many relationship between goals and members and stores each member's contribution weight for a specific goal.
- `BILL` stores the original shared bill and identifies the member who paid it.
- `BILL_SHARE` stores the amount assigned to each participant and whether that amount has been settled.
- Shared bill splitting is tracked separately from expenses paid directly out of the savings fund. Recording a bill does not automatically change the goal's available savings balance.
- Email addresses are stored in `MEMBER`. The application uses them to send milestone notifications; no separate notification table is required.
- Monthly contribution plans, total savings, remaining amounts and progress percentages are calculated by the application rather than stored as separate tables.
- Rules such as ensuring that all bill shares add up to the original bill total are validated by the application service layer.