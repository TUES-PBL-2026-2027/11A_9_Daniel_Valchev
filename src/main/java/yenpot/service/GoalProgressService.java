package yenpot.service;

import yenpot.data.ContributionRepository;
import yenpot.data.GoalRepository;
import yenpot.data.SpendingRepository;
import yenpot.model.Goal;

public class GoalProgressService {

    private final GoalRepository goalRepository;
    private final ContributionRepository contributionRepository;
    private final SpendingRepository spendingRepository;
    private final MilestoneNotificationService notificationService;

    public GoalProgressService(
            GoalRepository goalRepository,
            ContributionRepository contributionRepository,
            SpendingRepository spendingRepository,
            MilestoneNotificationService notificationService) {

        this.goalRepository = goalRepository;
        this.contributionRepository = contributionRepository;
        this.spendingRepository = spendingRepository;
        this.notificationService = notificationService;
    }

    public long getBalance(long goalId) {

        long contributions =
                contributionRepository.getTotalByGoalId(goalId);

        long spending =
                spendingRepository.getTotalByGoalId(goalId);

        return Math.subtractExact(contributions, spending);
    }

    public double getProgressPercentage(long goalId) {

        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Goal not found"
                ));

        long balance = getBalance(goalId);

        return (double) balance / goal.getTargetAmountCents() * 100.0;
    }

    public long getRemainingAmount(long goalId) {

        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Goal not found"
                ));

        long balance = getBalance(goalId);

        return Math.max(
                0,
                Math.subtractExact(goal.getTargetAmountCents(), balance)
        );
    }

    public void refreshMilestones(long goalId) {

        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Goal not found"
                ));

        long balance = getBalance(goalId);

        notificationService.checkMilestones(
                goalId,
                balance,
                goal.getTargetAmountCents()
        );
    }
}