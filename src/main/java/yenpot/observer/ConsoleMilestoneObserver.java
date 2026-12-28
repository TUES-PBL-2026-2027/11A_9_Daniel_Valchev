package yenpot.observer;

import yenpot.model.GoalMilestone;

public class ConsoleMilestoneObserver implements MilestoneObserver {

    @Override
    public void onMilestoneReached(GoalMilestone milestone) {

        System.out.println(
                "Congratulations! Goal " + milestone.getGoalId()
                + " has reached "
                + milestone.getPercentage() + "%!"
        );
    }
}