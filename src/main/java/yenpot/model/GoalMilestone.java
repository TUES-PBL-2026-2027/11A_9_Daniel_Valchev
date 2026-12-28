
package yenpot.model;

import java.time.LocalDateTime;

public class GoalMilestone {

    private long goalId;
    private int percentage;
    private LocalDateTime reachedAt;

    // Constructor for a newly reached milestone
    public GoalMilestone(long goalId, int percentage) {
        this.goalId = goalId;
        this.percentage = percentage;
        this.reachedAt = LocalDateTime.now();
    }

    // Constructor for a milestone loaded from the db
    public GoalMilestone(long goalId, int percentage,
                         LocalDateTime reachedAt) {
        this.goalId = goalId;
        this.percentage = percentage;
        this.reachedAt = reachedAt;
    }

    public long getGoalId() {
        return goalId;
    }

    public int getPercentage() {
        return percentage;
    }

    public LocalDateTime getReachedAt() {
        return reachedAt;
    }
}
