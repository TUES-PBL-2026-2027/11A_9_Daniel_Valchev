package yenpot.strategy;

import org.junit.jupiter.api.Test;
import yenpot.model.GoalMember;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DistributionStrategyTest {

    private final List<GoalMember> members = List.of(
            new GoalMember(1, 1, new BigDecimal("1.000")),
            new GoalMember(1, 2, new BigDecimal("1.000")),
            new GoalMember(1, 3, new BigDecimal("1.000"))
    );

    @Test
    void equalDistributionShouldSplitAmountEvenly() {

        EqualDistributionStrategy strategy =
                new EqualDistributionStrategy();

        Map<Long, Long> result =
                strategy.distribute(1000, members);

        assertEquals(334L, result.get(1L));
        assertEquals(333L, result.get(2L));
        assertEquals(333L, result.get(3L));

        assertEquals(1000L,
                result.values().stream().mapToLong(Long::longValue).sum());
    }

    @Test
    void proportionalDistributionShouldUseMemberWeights() {

        List<GoalMember> weightedMembers = List.of(
                new GoalMember(1, 1, new BigDecimal("1.000")),
                new GoalMember(1, 2, new BigDecimal("2.000")),
                new GoalMember(1, 3, new BigDecimal("1.000"))
        );

        ProportionalDistributionStrategy strategy =
                new ProportionalDistributionStrategy();

        Map<Long, Long> result =
                strategy.distribute(1000, weightedMembers);

        assertEquals(250L, result.get(1L));
        assertEquals(500L, result.get(2L));
        assertEquals(250L, result.get(3L));

        assertEquals(1000L,
                result.values().stream().mapToLong(Long::longValue).sum());
    }

    @Test
    void customDistributionShouldUseProvidedShares() {

        CustomDistributionStrategy strategy =
                new CustomDistributionStrategy();

        Map<Long, Long> customShares = Map.of(
                1L, 200L,
                2L, 300L,
                3L, 500L
        );

        Map<Long, Long> result =
                strategy.distribute(1000, members, customShares);

        assertEquals(customShares, result);
    }

    @Test
    void customDistributionShouldRejectIncorrectTotal() {

        CustomDistributionStrategy strategy =
                new CustomDistributionStrategy();

        Map<Long, Long> customShares = Map.of(
                1L, 200L,
                2L, 300L,
                3L, 400L
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> strategy.distribute(1000, members, customShares)
        );
    }

    @Test
    void equalDistributionShouldRejectEmptyMemberList() {

        EqualDistributionStrategy strategy =
                new EqualDistributionStrategy();

        assertThrows(
                IllegalArgumentException.class,
                () -> strategy.distribute(1000, List.of())
        );
    }
}