package yenpot.observer;

import yenpot.model.GoalMilestone;

public interface MilestoneObserver {

    void onMilestoneReached(GoalMilestone milestone);
}