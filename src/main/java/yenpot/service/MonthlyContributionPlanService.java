
package yenpot.service;

import yenpot.data.GoalMemberRepository;
import yenpot.data.GoalRepository;
import yenpot.model.Goal;
import yenpot.model.GoalMember;
import yenpot.strategy.DistributionStrategy;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MonthlyContributionPlanService {

    private final GoalRepository goalRepository;
    private final GoalMemberRepository goalMemberRepository;
    private final GoalProgressService goalProgressService;

    public MonthlyContributionPlanService(
            GoalRepository goalRepository,
            GoalMemberRepository goalMemberRepository,
            GoalProgressService goalProgressService) {

        this.goalRepository = goalRepository;
        this.goalMemberRepository = goalMemberRepository;
        this.goalProgressService = goalProgressService;
    }

    public MonthlyPlan calculatePlan(
            long goalId,
            DistributionStrategy strategy) {

        if (strategy == null) {
            throw new IllegalArgumentException(
                    "Distribution strategy cannot be null"
            );
        }

        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Goal not found"
                ));

        LocalDate currentDate = LocalDate.now();

        if (goal.getDeadline().isBefore(currentDate)) {
            throw new IllegalArgumentException(
                    "Goal deadline has already passed"
            );
        }

        YearMonth currentMonth = YearMonth.from(currentDate);
        YearMonth deadlineMonth = YearMonth.from(goal.getDeadline());

        long remainingAmount =
                goalProgressService.getRemainingAmount(goalId);

        if (remainingAmount == 0) {
            return new MonthlyPlan(
                    0, 0, 0, 0, 0, Map.of(), Map.of()
            );
        }

        int remainingMonths = Math.toIntExact(
                ChronoUnit.MONTHS.between(
                        currentMonth, deadlineMonth
                ) + 1
        );

        long regularMonthlyTotal =
                remainingAmount / remainingMonths;

        int monthsWithExtraCent = Math.toIntExact(
                remainingAmount % remainingMonths
        );

        long higherMonthlyTotal =
                regularMonthlyTotal
                        + (monthsWithExtraCent > 0 ? 1 : 0);

        List<GoalMember> members =
                goalMemberRepository.findByGoalId(goalId);

        if (members.isEmpty()) {
            throw new IllegalArgumentException(
                    "The goal has no members"
            );
        }

        Map<Long, Long> regularMonthShares = Map.of();
        Map<Long, Long> higherMonthShares = Map.of();

        if (regularMonthlyTotal > 0) {
            regularMonthShares =
                    strategy.distribute(regularMonthlyTotal, members);
        }

        if (monthsWithExtraCent > 0) {
            higherMonthShares =
                    strategy.distribute(higherMonthlyTotal, members);
        } else {
            higherMonthlyTotal = regularMonthlyTotal;
        }

        return new MonthlyPlan(
                remainingMonths,
                remainingMonths - monthsWithExtraCent,
                monthsWithExtraCent,
                regularMonthlyTotal,
                higherMonthlyTotal,
                regularMonthShares,
                higherMonthShares
        );
    }

    public record MonthlyPlan(
            int remainingMonths,
            int regularMonths,
            int monthsWithHigherContribution,
            long regularMonthlyTotalCents,
            long higherMonthlyTotalCents,
            Map<Long, Long> regularMonthMemberShares,
            Map<Long, Long> higherMonthMemberShares) {

        public MonthlyPlan {
            regularMonthMemberShares =
                    Collections.unmodifiableMap(
                            new LinkedHashMap<>(regularMonthMemberShares)
                    );

            higherMonthMemberShares =
                    Collections.unmodifiableMap(
                            new LinkedHashMap<>(higherMonthMemberShares)
                    );
        }
    }
}
