
package yenpot.model;

public class GoalMember {

    private long goalId;
    private long memberId;
    private double weight;

    public GoalMember(long goalId, long memberId, double weight) {
        if (weight <= 0) {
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

    public double getWeight() {
        return weight;
    }
}
