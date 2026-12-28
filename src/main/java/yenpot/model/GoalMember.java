package yenpot.model;

import java.math.BigDecimal;

public class GoalMember {

    private long goalId;
    private long memberId;
    private BigDecimal weight;

    public GoalMember(long goalId, long memberId, BigDecimal weight) {
        if (weight == null || weight.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Weight must be greater than zero"
            );
        }

        this.goalId = goalId;
        this.memberId = memberId;
        this.weight = weight;
    }

    public long getGoalId() {
        return goalId;
    }

    public long getMemberId() {
        return memberId;
    }

    public BigDecimal getWeight() {
        return weight;
    }
}