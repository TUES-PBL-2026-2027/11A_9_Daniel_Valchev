
package yenpot.model;

import java.time.LocalDateTime;

public class Contribution {

    private long id;
    private long goalId;
    private long memberId;
    private long amountCents;
    private LocalDateTime contributionDate;

    // Constructor for a new contribution
    public Contribution(long goalId, long memberId, long amountCents) {
        this.goalId = goalId;
        this.memberId = memberId;
        this.amountCents = amountCents;
    }

    // Constructor for a contribution loaded from the db
    public Contribution(long id, long goalId, long memberId,
                        long amountCents, LocalDateTime contributionDate) {
        this.id = id;
        this.goalId = goalId;
        this.memberId = memberId;
        this.amountCents = amountCents;
        this.contributionDate = contributionDate;
    }

    public long getId() {
        return id;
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

    public LocalDateTime getContributionDate() {
        return contributionDate;
    }
}
