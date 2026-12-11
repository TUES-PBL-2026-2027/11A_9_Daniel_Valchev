# YenPot 💰

**A Java application for managing shared savings goals.**

YenPot helps groups of people save money together for a common goal, such as a trip, a purchase or a shared experience. Members can track their contributions, calculate monthly savings plans, monitor progress, record expenses from the shared fund and split shared bills between group members.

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
- When one member pays for something on behalf of the group, it can be difficult to calculate and track how much everyone else owes.

YenPot brings these activities together in one place, making shared savings and group expenses easier to organize and manage.

## Features

| **Feature** | **Priority** |
|---|---|
| Create a savings goal with a target amount and deadline | Must-have |
| Add members and assign contribution weights | Must-have |
| Record contributions with amounts and dates | Must-have |
| Calculate monthly contribution plans | Must-have |
| Choose equal or proportional contribution distribution | Must-have |
| View total savings, remaining amount and progress | Must-have |
| Track each member's individual contributions | Must-have |
| Record expenses from the shared fund | Must-have |
| Prevent spending beyond the available balance | Must-have |
| Split a shared bill between group members | Must-have |
| Calculate each member's share using equal, proportional or custom distribution | Must-have |
| Track which members have settled their bill shares | Must-have |
| Milestone notifications at 25%, 50%, 75% and 100% | Important |
| Send email notifications when milestones are reached | Important |
| Persistent storage of goals and transactions | Must-have |
| Database documentation with UML-like diagrams | Must-have |

## How it works

1. **Create a goal.** The user creates a savings goal by entering its name, target amount, deadline and group members. Each member can also receive a contribution weight.

2. **Plan contributions.** YenPot calculates how much each member should contribute every month. The group can choose between equal distribution and proportional distribution based on member weights.

   Example: a group wants to save €1,200 over 6 months.

   | **Member** | **Distribution** | **Monthly contribution** |
   |---|---|---:|
   | Alex | 1 share | €66.67 |
   | Sam | 1 share | €66.67 |
   | Chris | 1 share | €66.66 |

   The final cent is distributed deterministically so the total always matches the target.

3. **Record contributions.** Whenever a member adds money to the shared fund, YenPot records the member, amount and date.

4. **Track progress.** The application calculates the collected amount, remaining balance and completion percentage. It also displays how much each member has contributed.

5. **Record spending.** Group expenses paid from the shared savings fund, such as booking tickets or accommodation, are recorded as transactions. An expense cannot exceed the available balance.

6. **Split a bill.** When a member pays for something that should be shared by the group, the bill can be recorded with its total amount, description and the member who paid it. YenPot calculates how much each participating member owes. The bill can be split equally, proportionally according to member weights, or by manually entered amounts. Each member's share is stored separately, allowing the group to track who has settled their part and who still owes money.

   For example, if Alex pays a €90 bill for three members using an equal split, each member is assigned a €30 share. Alex is recorded as the payer, while the other members can settle their respective shares.

   Bill splitting is tracked separately from spending paid directly out of the shared savings fund. Recording a shared bill does not automatically change the savings balance.

7. **Milestone notifications.** When the group reaches 25%, 50%, 75% or 100% of its target, YenPot generates a notification. Each milestone is announced only once, even if a single contribution crosses multiple thresholds. Notifications can be displayed in the console, recorded in a log file and sent by email to members who have an email address registered.

## Architecture

YenPot uses a layered architecture that separates the console interface, business logic and data access.

[File display](https://viewscreen.githubusercontent.com/markdown/mermaid?docs_host=https%3A%2F%2Fdocs.github.com\&color_mode=dark#32f28afd-8562-4153-827f-19bdbe2ffe87)

The console interface handles user input and output, while the service layer contains the application rules. Services communicate with the database through repository interfaces, keeping business logic independent of the SQL implementation.

PostgreSQL stores the persistent data, while Flyway manages database creation and schema changes through versioned SQL migrations.

## Design patterns

**Strategy Pattern – Contribution Distribution and Bill Splitting**

Different distribution methods are implemented through strategy interfaces.

For savings contributions, the `ContributionSplitStrategy` interface has the following implementations:

- `EqualSplitStrategy` divides the required amount equally between members.
- `ProportionalSplitStrategy` distributes the amount according to member weights.

The same approach can be used for splitting shared bills, with equal, proportional and custom distribution strategies.

This allows new distribution methods to be introduced without changing the main planning or bill management services.

**Observer Pattern – Milestone Notifications**

The milestone system uses a publisher and listeners to notify the application when a savings goal reaches a specific percentage.

- `ConsoleMilestoneListener` displays notifications in the console.
- `FileLogMilestoneListener` records milestone events in a log file.
- `EmailMilestoneListener` sends an email notification to members who have a registered email address.

The contribution service does not need to know how or where notifications are delivered. It announces the milestone event, and the registered listeners handle the notifications.

## Data model

The main domain entities are:

| **Entity** | **Purpose** |
|---|---|
| `Goal` | Represents a shared savings goal |
| `Member` | Represents a participant in a goal and stores contact information |
| `Contribution` | Records money added by a member |
| `Spending` | Records expenses paid from the shared fund |
| `MemberShare` | Represents a member's contribution weight for a goal |
| `Bill` | Represents a shared bill paid by one member |
| `BillShare` | Stores the amount owed by each member for a bill and its settlement status |
| `GoalMilestone` | Records milestones reached by a savings goal |
| `Money` | Represents monetary values using integer cents |

The relational database will contain the corresponding tables and relationships, with primary keys, foreign keys and constraints to maintain data integrity.

Database documentation includes an E/R diagram and a description of the relational schema, showing the tables, their attributes, keys and relationships.

## Tech stack

| **Part** | **Technology** |
|---|---|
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
│   └── database/
│       ├── README.md
│       └── er-diagram.md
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
- [ ] 2. **Domain model** – goals, members, contributions, spending, bills, bill shares and money calculations
- [ ] 3. **Database** – PostgreSQL setup, relational schema, E/R and UML-like diagrams, and Flyway migrations
- [ ] 4. **Data access** – repository interfaces and Spring JDBC implementations
- [ ] 5. **Business logic** – goal management, contributions, monthly plans, progress, spending and bill splitting
- [ ] 6. **Design patterns** – Strategy for contribution distribution and bill splitting, Observer for milestone notifications
- [ ] 7. **Notifications** – console, file log and email milestone notifications
- [ ] 8. **Console interface** – connect the application features through a menu
- [ ] 9. **Testing and final integration** – validation, edge cases and Docker Compose environment

## Subjects covered

| **Subject** | **What the project covers** |
|---|---|
| **РС** (Software Development) | Project planning, layered architecture, Maven, Git, GitHub, project structure, testing and documentation |
| **ООП** (Object-Oriented Programming) | Java 21, classes, objects, encapsulation, abstraction, inheritance, polymorphism, interfaces, Strategy and Observer patterns, SOLID principles |
| **БД** (Databases) | PostgreSQL, relational database design, E/R and UML-like diagrams, SQL, primary and foreign keys, relationships, constraints, Spring JDBC and Flyway migrations |
| **ВОТ** (Virtualization and Cloud Technologies) | Docker, Docker Compose, containerized PostgreSQL and an isolated development environment |