
package yenpot.model;

import java.time.LocalDateTime;

public class BillShare {

    private long billId;
    private long goalId;
    private long memberId;
    private long amountCents;
    private boolean settled;
    private LocalDateTime settledAt;

    // Constructor for a new bill share
    public BillShare(long billId, long goalId, long memberId,
                     long amountCents) {
        this.billId = billId;
        this.goalId = goalId;
        this.memberId = memberId;
        this.amountCents = amountCents;
        this.settled = false;
    }

    // Constructor for a bill share loaded from the db
    public BillShare(long billId, long goalId, long memberId,
                     long amountCents, boolean settled,
                     LocalDateTime settledAt) {
        this.billId = billId;
        this.goalId = goalId;
        this.memberId = memberId;
        this.amountCents = amountCents;
        this.settled = settled;
        this.settledAt = settledAt;
    }

    public long getBillId() {
        return billId;
    }

    public long getGoalId() {
        return goalId;
    }

    public long getMemberId() {
        return memberId;
    }

    public long getAmountCents() {
        return amountCents;
    }

    public boolean isSettled() {
        return settled;
    }

    public LocalDateTime getSettledAt() {
        return settledAt;
    }

    public void markAsSettled(LocalDateTime settledAt) {
        this.settled = true;
        this.settledAt = settledAt;
    }
}
