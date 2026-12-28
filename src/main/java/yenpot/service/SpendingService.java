package yenpot.service;

import yenpot.data.GoalRepository;
import yenpot.data.ContributionRepository;
import yenpot.data.SpendingRepository;
import yenpot.model.Spending;

public class SpendingService {

    private final GoalRepository goalRepository;
    private final ContributionRepository contributionRepository;
    private final SpendingRepository spendingRepository;
    private final GoalProgressService goalProgressService;

    public SpendingService(
            GoalRepository goalRepository,
            ContributionRepository contributionRepository,
            SpendingRepository spendingRepository,
            GoalProgressService goalProgressService) {

        this.goalRepository = goalRepository;
        this.contributionRepository = contributionRepository;
        this.spendingRepository = spendingRepository;
        this.goalProgressService = goalProgressService;
    }

    public long addSpending(
            long goalId,
            String description,
            long amountCents) {

        if (goalRepository.findById(goalId).isEmpty()) {
            throw new IllegalArgumentException("Goal not found");
        }

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(
                    "Spending description cannot be empty"
            );
        }

        if (amountCents <= 0) {
            throw new IllegalArgumentException(
                    "Spending must be greater than zero"
            );
        }

        long availableBalance = getAvailableBalance(goalId);

        if (amountCents > availableBalance) {
            throw new IllegalArgumentException(
                    "Not enough money in the goal balance"
            );
        }

        Spending spending = new Spending(
                goalId,
                description.trim(),
                amountCents
        );

        long spendingId = spendingRepository.save(spending);

        goalProgressService.refreshMilestones(goalId);

        return spendingId;
    }

    public long getAvailableBalance(long goalId) {

        long contributions =
                contributionRepository.getTotalByGoalId(goalId);

        long spending =
                spendingRepository.getTotalByGoalId(goalId);

        return Math.subtractExact(contributions, spending);
    }
}