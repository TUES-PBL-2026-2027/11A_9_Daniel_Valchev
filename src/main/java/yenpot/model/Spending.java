
package yenpot.model;

import java.time.LocalDateTime;

public class Spending {

    private long id;
    private long goalId;
    private String description;
    private long amountCents;
    private LocalDateTime spendingDate;

    // Constructor for a new spending
    public Spending(long goalId, String description, long amountCents) {
        this.goalId = goalId;
        this.description = description;
        this.amountCents = amountCents;
    }

    // Constructor for a spending loaded from the db
    public Spending(long id, long goalId, String description,
                    long amountCents, LocalDateTime spendingDate) {
        this.id = id;
        this.goalId = goalId;
        this.description = description;
        this.amountCents = amountCents;
        this.spendingDate = spendingDate;
    }

    public long getId() {
        return id;
    }

    public long getGoalId() {
        return goalId;
    }

    public String getDescription() {
        return description;
    }

    public long getAmountCents() {
        return amountCents;
    }

    public LocalDateTime getSpendingDate() {
        return spendingDate;
    }
}
