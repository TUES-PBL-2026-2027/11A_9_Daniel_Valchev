
package yenpot.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Goal {

    private long id;
    private String name;
    private long targetAmountCents;
    private LocalDate deadline;
    private LocalDateTime createdAt;

    // Constructor for a new goal
    public Goal(String name, long targetAmountCents, LocalDate deadline) {
        this.name = name;
        this.targetAmountCents = targetAmountCents;
        this.deadline = deadline;
    }

    // Constructor for a goal loaded from the db
    public Goal(long id, String name, long targetAmountCents,
                LocalDate deadline, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.targetAmountCents = targetAmountCents;
        this.deadline = deadline;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public long getTargetAmountCents() {
        return targetAmountCents;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
