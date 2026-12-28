
package yenpot.service;

import yenpot.data.ContributionRepository;
import yenpot.data.GoalMemberRepository;
import yenpot.model.Contribution;

import java.util.List;

public class ContributionService {

    private final ContributionRepository contributionRepository;
    private final GoalMemberRepository goalMemberRepository;
    private final GoalProgressService goalProgressService;

    public ContributionService(
            ContributionRepository contributionRepository,
            GoalMemberRepository goalMemberRepository,
            GoalProgressService goalProgressService) {

        this.contributionRepository = contributionRepository;
        this.goalMemberRepository = goalMemberRepository;
        this.goalProgressService = goalProgressService;
    }

    public long addContribution(
            long goalId,
            long memberId,
            long amountCents) {

        if (amountCents <= 0) {
            throw new IllegalArgumentException(
                    "Contribution amount must be greater than zero"
            );
        }

        if (!goalMemberRepository.exists(goalId, memberId)) {
            throw new IllegalArgumentException(
                    "Member does not belong to this goal"
            );
        }

        Contribution contribution = new Contribution(
                goalId,
                memberId,
                amountCents
        );

        long contributionId = contributionRepository.save(contribution);

        goalProgressService.refreshMilestones(goalId);

        return contributionId;
    }

    public List<Contribution> getContributionsByGoal(long goalId) {
        return contributionRepository.findByGoalId(goalId);
    }

    public List<Contribution> getContributionsByMember(long memberId) {
        return contributionRepository.findByMemberId(memberId);
    }

    public long getTotalContributions(long goalId) {
        return contributionRepository.getTotalByGoalId(goalId);
    }
}
