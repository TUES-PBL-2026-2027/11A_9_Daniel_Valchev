# YenPot 💰

**A Java application for managing shared savings goals.**

YenPot helps groups of people save money together for a common goal, such as a trip, a purchase or a shared experience. Members can track their contributions, calculate monthly savings plans, monitor progress and record expenses from the shared fund.

The application combines object-oriented programming, relational database management and containerization in a single project, with a focus on clean architecture and reliable financial calculations.

> School project for РС, ООП, БД and ВОТ
>
> **Status:** Stage 1 – idea and planning. Implementation in progress.

---

## Why

Saving money together can quickly become difficult to organize:

- It is hard to keep track of how much each member has contributed.
- Members may not know how much they need to save each month.
- The group needs a clear overview of its progress towards the target.
- Shared expenses must be tracked without spending more money than the group has collected.

YenPot brings these activities together in one place, making shared savings easier to organize and manage.

## Features

| **Feature** | **Priority** |
| ----------------------------------------------- | ----------- |
| Create a savings goal with a target amount and deadline | Must-have |
| Add members and assign contribution weights | Must-have |
| Record contributions with amounts and dates | Must-have |
| Calculate monthly contribution plans | Must-have |
| Choose equal or proportional contribution distribution | Must-have |
| View total savings, remaining amount and progress | Must-have |
| Track each member's individual contributions | Must-have |
| Record expenses from the shared fund | Must-have |
| Prevent spending beyond the available balance | Must-have |
| Milestone notifications at 25%, 50%, 75% and 100% | Important |
| Persistent storage of goals and transactions | Must-have |

## How it works

1. **Create a goal.** The user creates a savings goal by entering its name, target amount, deadline and group members. Each member can also receive a contribution weight.

2. **Plan contributions.** YenPot calculates how much each member should contribute every month. The group can choose between equal distribution and proportional distribution based on member weights.

   Example: a group wants to save €1,200 over 6 months.

   | Member | Distribution | Monthly contribution |
   | ------ | ------------ | -------------------- |
   | Alex | 1 share | €66.67 |
   | Sam | 1 share | €66.67 |
   | Chris | 1 share | €66.66 |

   The final cent is distributed deterministically so the total always matches the target.

3. **Record contributions.** Whenever a member adds money to the shared fund, YenPot records the member, amount and date.

4. **Track progress.** The application calculates the collected amount, remaining balance and completion percentage. It also displays how much each member has contributed.

5. **Record spending.** Group expenses, such as booking tickets or accommodation, are recorded as transactions. An expense cannot exceed the available balance.

6. **Milestone notifications.** When the group reaches 25%, 50%, 75% or 100% of its target, YenPot generates a notification. Each milestone is announced only once, even if a single contribution crosses multiple thresholds.

## Architecture

YenPot uses a layered architecture that separates the console interface, business logic and data access.

```mermaid
flowchart TD
    UI[Console UI]
    SERVICES[Service Layer]
    MODEL[Domain Model]
    REPO[Repository Interfaces]
    JDBC[Spring JDBC]
    DB[(PostgreSQL)]
    STRATEGY[Contribution Split Strategy]
    OBSERVER[Milestone Publisher]
    LISTENERS[Milestone Listeners]

    UI --> SERVICES
    SERVICES --> MODEL
    SERVICES --> REPO
    REPO --> JDBC
    JDBC --> DB
    SERVICES --> STRATEGY
    SERVICES --> OBSERVER
    OBSERVER --> LISTENERS
```

The console interface handles user input and output, while the service layer contains the application rules. Services communicate with the database through repository interfaces, keeping business logic independent of the SQL implementation.

PostgreSQL stores the persistent data, while Flyway manages database creation and schema changes through versioned SQL migrations.

## Design patterns

**Strategy Pattern – Contribution Distribution**

Different contribution distribution methods are implemented through a common `ContributionSplitStrategy` interface.

- `EqualSplitStrategy` divides the amount equally between members.
- `ProportionalSplitStrategy` distributes the amount according to member weights.

This allows new distribution methods to be introduced without changing the main planning service.

**Observer Pattern – Milestone Notifications**

The milestone system uses a publisher and listeners to notify the application when a savings goal reaches a specific percentage.

- `ConsoleMilestoneListener` displays notifications in the console.
- `FileLogMilestoneListener` records milestone events in a log file.

The contribution service does not need to know how or where notifications are displayed.

## Data model

The main domain entities are:

| **Entity** | **Purpose** |
| -------------------- | ------------------------------------------------ |
| `Goal` | Represents a shared savings goal |
| `Member` | Represents a participant in a goal |
| `Contribution` | Records money added by a member |
| `Spending` | Records expenses from the shared fund |
| `MemberShare` | Represents a member's contribution weight |
| `Money` | Represents monetary values using integer cents |

The relational database will contain the corresponding tables and relationships, with primary keys, foreign keys and constraints to maintain data integrity.

## Tech stack

| **Part** | **Technology** |
| -------------------- | ------------------------------------------------ |
| Backend | Java 21 |
| Build system | Maven Wrapper |
| Database | PostgreSQL |
| Database access | Spring JDBC |
| Database migrations | Flyway |
| Virtualization | Docker |
| Environment orchestration | Docker Compose |
| Testing | JUnit 5, Mockito |
| Version control | Git, GitHub |

## Repository layout

```text
YenPot/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── yenpot/
│   │   │       ├── ui/
│   │   │       ├── service/
│   │   │       ├── model/
│   │   │       ├── data/
│   │   │       ├── strategy/
│   │   │       └── observer/
│   │   │
│   │   └── resources/
│   │       └── db/
│   │           └── migration/
│   │
│   └── test/
│       └── java/
│           └── yenpot/
│
├── infra/
│   └── docker-compose.yml
│
├── docs/
│
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## Getting started

> Not available yet. These are the planned commands and will be updated as the application is implemented.

**Requirements:** JDK 21, Docker and Docker Compose.

```bash
# Start the PostgreSQL database
docker compose -f infra/docker-compose.yml up -d

# Compile the application
./mvnw compile

# Run the application
./mvnw exec:java

# Run the demo mode
./mvnw exec:java -Dexec.args="--demo"

# Run tests
./mvnw test
```

On Windows, use `mvnw.cmd` instead of `./mvnw`.

## Roadmap

- [ ] 1. **Idea and planning** – requirements, architecture and project structure
- [ ] 2. Domain model – goals, members, contributions, spending and money calculations
- [ ] 3. Database – PostgreSQL setup, schema and Flyway migrations
- [ ] 4. Data access – repository interfaces and Spring JDBC implementations
- [ ] 5. Business logic – goal management, contributions, monthly plans and progress
- [ ] 6. Design patterns – Strategy for contribution distribution and Observer for milestones
- [ ] 7. Console interface – connect the application features through a menu
- [ ] 8. Testing and final integration – validation, edge cases and Docker Compose environment

## Subjects covered

| **Subject** | **What the project covers** |
| -------------------------------- | ----------------------------------------------------------------------------- |
| **РС** (Software Development) | Project planning, layered architecture, Maven, Git, GitHub, project structure, testing and documentation |
| **ООП** (Object-Oriented Programming) | Java 21, classes, objects, encapsulation, abstraction, inheritance, polymorphism, interfaces, Strategy and Observer patterns, SOLID principles |
| **БД** (Databases) | PostgreSQL, relational database design, SQL, primary and foreign keys, relationships, Spring JDBC and Flyway migrations |
| **ВОТ** (Virtualization and Cloud Technologies) | Docker, Docker Compose, containerized PostgreSQL and an isolated development environment |
