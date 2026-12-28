
package yenpot.service;

import yenpot.data.GoalMemberRepository;
import yenpot.data.GoalRepository;
import yenpot.model.Goal;
import yenpot.model.GoalMember;
import yenpot.strategy.EqualDistributionStrategy;
import yenpot.strategy.ProportionalDistributionStrategy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MonthlyContributionPlanServiceTest {

    private GoalRepository goalRepository;
    private GoalMemberRepository goalMemberRepository;
    private GoalProgressService goalProgressService;
    private MonthlyContributionPlanService planService;

    @BeforeEach
    void setUp() {
        goalRepository = mock(GoalRepository.class);
        goalMemberRepository = mock(GoalMemberRepository.class);
        goalProgressService = mock(GoalProgressService.class);

        planService = new MonthlyContributionPlanService(
                goalRepository,
                goalMemberRepository,
                goalProgressService
        );

        LocalDate deadline = YearMonth.now()
                .plusMonths(3)
                .atEndOfMonth();

        Goal goal = new Goal(
                1L,
                "Japan trip",
                100_000L,
                deadline,
                LocalDateTime.now()
        );

        when(goalRepository.findById(1L))
                .thenReturn(Optional.of(goal));

        when(goalMemberRepository.findByGoalId(1L))
                .thenReturn(List.of(
                        new GoalMember(
                                1L, 1L, BigDecimal.ONE
                        ),
                        new GoalMember(
                                1L, 2L, BigDecimal.ONE
                        )
                ));
    }

    @Test
    void shouldCalculateEqualMonthlyContributions() {
        when(goalProgressService.getRemainingAmount(1L))
                .thenReturn(10_000L);

        var plan = planService.calculatePlan(
                1L,
                new EqualDistributionStrategy()
        );

        assertEquals(4, plan.remainingMonths());
        assertEquals(4, plan.regularMonths());
        assertEquals(0, plan.monthsWithHigherContribution());

        assertEquals(2_500L, plan.regularMonthlyTotalCents());
        assertEquals(2_500L, plan.higherMonthlyTotalCents());

        assertEquals(
                1_250L,
                plan.regularMonthMemberShares().get(1L)
        );

        assertEquals(
                1_250L,
                plan.regularMonthMemberShares().get(2L)
        );
    }

    @Test
    void shouldCalculateProportionalMonthlyContributions() {
        when(goalProgressService.getRemainingAmount(1L))
                .thenReturn(10_000L);

        when(goalMemberRepository.findByGoalId(1L))
                .thenReturn(List.of(
                        new GoalMember(
                                1L, 1L, BigDecimal.ONE
                        ),
                        new GoalMember(
                                1L, 2L, BigDecimal.valueOf(2)
                        )
                ));

        var plan = planService.calculatePlan(
                1L,
                new ProportionalDistributionStrategy()
        );

        assertEquals(4, plan.remainingMonths());
        assertEquals(2_500L, plan.regularMonthlyTotalCents());

        assertEquals(
                833L,
                plan.regularMonthMemberShares().get(1L)
        );

        assertEquals(
                1_667L,
                plan.regularMonthMemberShares().get(2L)
        );
    }

    @Test
    void shouldDistributeRemainingCentsWithoutOvercollecting() {
        when(goalProgressService.getRemainingAmount(1L))
                .thenReturn(10_001L);

        var plan = planService.calculatePlan(
                1L,
                new EqualDistributionStrategy()
        );

        assertEquals(4, plan.remainingMonths());
        assertEquals(3, plan.regularMonths());
        assertEquals(1, plan.monthsWithHigherContribution());

        assertEquals(2_500L, plan.regularMonthlyTotalCents());
        assertEquals(2_501L, plan.higherMonthlyTotalCents());


                // Check how the extra cent is distributed between members.
        assertEquals(
                1_251L,
                plan.higherMonthMemberShares().get(1L)
        );

        assertEquals(
                1_250L,
                plan.higherMonthMemberShares().get(2L)
        );

        // Check that member shares add up to the monthly totals.
        assertEquals(
                plan.regularMonthlyTotalCents(),
                plan.regularMonthMemberShares().values()
                        .stream()
                        .mapToLong(Long::longValue)
                        .sum()
        );

        assertEquals(
                plan.higherMonthlyTotalCents(),
                plan.higherMonthMemberShares().values()
                        .stream()
                        .mapToLong(Long::longValue)
                        .sum()
        );
        long plannedTotal =
                plan.regularMonthlyTotalCents() * plan.regularMonths()
                + plan.higherMonthlyTotalCents()
                * plan.monthsWithHigherContribution();

        assertEquals(10_001L, plannedTotal);
    }

    @Test
    void shouldReturnEmptyPlanWhenGoalIsCompleted() {
        when(goalProgressService.getRemainingAmount(1L))
                .thenReturn(0L);

        var plan = planService.calculatePlan(
                1L,
                new EqualDistributionStrategy()
        );

        assertEquals(0, plan.remainingMonths());
        assertEquals(0L, plan.regularMonthlyTotalCents());
        assertTrue(plan.regularMonthMemberShares().isEmpty());
        assertTrue(plan.higherMonthMemberShares().isEmpty());

        verify(goalMemberRepository, never()).findByGoalId(1L);
    }

    @Test
    void shouldRejectGoalWithPastDeadline() {
        Goal expiredGoal = new Goal(
                1L,
                "Expired goal",
                100_000L,
                LocalDate.now().minusDays(1),
                LocalDateTime.now()
        );

        when(goalRepository.findById(1L))
                .thenReturn(Optional.of(expiredGoal));

        when(goalProgressService.getRemainingAmount(1L))
                .thenReturn(10_000L);

        assertThrows(
                IllegalArgumentException.class,
                () -> planService.calculatePlan(
                        1L,
                        new EqualDistributionStrategy()
                )
        );
    }

    @Test
    void shouldRejectMissingGoal() {
        when(goalRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> planService.calculatePlan(
                        99L,
                        new EqualDistributionStrategy()
                )
        );
    }

    @Test
    void shouldRejectNullStrategy() {
        assertThrows(
                IllegalArgumentException.class,
                () -> planService.calculatePlan(1L, null)
        );
    }

    @Test
    void shouldRejectGoalWithoutMembers() {
        when(goalProgressService.getRemainingAmount(1L))
                .thenReturn(10_000L);

        when(goalMemberRepository.findByGoalId(1L))
                .thenReturn(List.of());

        assertThrows(
                IllegalArgumentException.class,
                () -> planService.calculatePlan(
                        1L,
                        new EqualDistributionStrategy()
                )
        );
    }
}
