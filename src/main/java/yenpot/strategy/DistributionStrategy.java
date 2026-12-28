package yenpot.strategy;

import yenpot.model.GoalMember;

import java.util.List;
import java.util.Map;

public interface DistributionStrategy {

    Map<Long, Long> distribute(
            long totalAmountCents,
            List<GoalMember> members
    );

    default Map<Long, Long> distribute(
            long totalAmountCents,
            List<GoalMember> members,
            Map<Long, Long> customShares) {

        throw new UnsupportedOperationException(
                "Custom distribution is not supported by this strategy"
        );
    }
}