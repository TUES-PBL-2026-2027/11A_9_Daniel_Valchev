
package yenpot.model;

import java.time.LocalDateTime;

public class Bill {

    private long id;
    private long goalId;
    private long paidByMemberId;
    private String description;
    private long totalAmountCents;
    private String splitMethod;
    private LocalDateTime createdAt;

    // Constructor for a new bill
    public Bill(long goalId, long paidByMemberId,
                String description, long totalAmountCents,
                String splitMethod) {
        this.goalId = goalId;
        this.paidByMemberId = paidByMemberId;
        this.description = description;
        this.totalAmountCents = totalAmountCents;
        this.splitMethod = splitMethod;
    }

    // Constructor for a bill loaded from the db
    public Bill(long id, long goalId, long paidByMemberId,
                String description, long totalAmountCents,
                String splitMethod, LocalDateTime createdAt) {
        this.id = id;
        this.goalId = goalId;
        this.paidByMemberId = paidByMemberId;
        this.description = description;
        this.totalAmountCents = totalAmountCents;
        this.splitMethod = splitMethod;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public long getGoalId() {
        return goalId;
    }

    public long getPaidByMemberId() {
        return paidByMemberId;
    }

    public String getDescription() {
        return description;
    }

    public long getTotalAmountCents() {
        return totalAmountCents;
    }

    public String getSplitMethod() {
        return splitMethod;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
