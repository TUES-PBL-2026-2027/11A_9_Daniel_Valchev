
package yenpot.service;

import yenpot.data.GoalMemberRepository;
import yenpot.data.GoalRepository;
import yenpot.data.MemberRepository;
import yenpot.model.Goal;
import yenpot.model.GoalMember;

import java.time.LocalDate;
import java.math.BigDecimal;

public class GoalService {

    private final GoalRepository goalRepository;
    private final MemberRepository memberRepository;
    private final GoalMemberRepository goalMemberRepository;

    public GoalService(
            GoalRepository goalRepository,
            MemberRepository memberRepository,
            GoalMemberRepository goalMemberRepository) {

        this.goalRepository = goalRepository;
        this.memberRepository = memberRepository;
        this.goalMemberRepository = goalMemberRepository;
    }

    public long createGoal(
            String name,
            long targetAmountCents,
            LocalDate deadline) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Goal name cannot be empty"
            );
        }

        if (targetAmountCents <= 0) {
            throw new IllegalArgumentException(
                    "Target amount must be greater than zero"
            );
        }

        if (deadline == null || deadline.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Deadline cannot be in the past"
            );
        }

        Goal goal = new Goal(
                name.trim(),
                targetAmountCents,
                deadline
        );

        return goalRepository.save(goal);
    }

    public void addMember(
            long goalId,
            long memberId,
            BigDecimal weight) {

        if (goalRepository.findById(goalId).isEmpty()) {
            throw new IllegalArgumentException("Goal not found");
        }

        if (memberRepository.findById(memberId).isEmpty()) {
            throw new IllegalArgumentException("Member not found");
        }

        if (weight == null ||
                weight.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Weight must be greater than zero"
            );
        }

        if (goalMemberRepository.exists(goalId, memberId)) {
            throw new IllegalArgumentException(
                    "Member already belongs to this goal"
            );
        }

        GoalMember goalMember = new GoalMember(
                goalId,
                memberId,
                weight
        );

        goalMemberRepository.save(goalMember);
    }

    public Goal getGoal(long goalId) {
        return goalRepository.findById(goalId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Goal not found")
                );
    }
}
