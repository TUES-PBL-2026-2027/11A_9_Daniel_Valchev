package yenpot.strategy;

import yenpot.model.GoalMember;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CustomDistributionStrategy
        implements DistributionStrategy {

    @Override
    public Map<Long, Long> distribute(
            long totalAmountCents,
            List<GoalMember> members) {

        throw new IllegalArgumentException(
                "Custom shares must be provided"
        );
    }

    @Override
    public Map<Long, Long> distribute(
            long totalAmountCents,
            List<GoalMember> members,
            Map<Long, Long> customShares) {

        if (totalAmountCents <= 0) {
            throw new IllegalArgumentException(
                    "Total amount must be greater than zero"
            );
        }

        if (members == null || members.isEmpty()) {
            throw new IllegalArgumentException(
                    "There must be at least one member"
            );
        }

        if (customShares == null
                || customShares.size() != members.size()) {
            throw new IllegalArgumentException(
                    "Every member must have exactly one custom share"
            );
        }

        Map<Long, Long> result = new LinkedHashMap<>();
        long totalShares = 0;

        for (GoalMember member : members) {

            long memberId = member.getMemberId();

            if (!customShares.containsKey(memberId)) {
                throw new IllegalArgumentException(
                        "Missing custom share for member " + memberId
                );
            }

            Long share = customShares.get(memberId);

            if (share == null || share <= 0) {
                throw new IllegalArgumentException(
                        "Every share must be greater than zero"
                );
            }

            totalShares = Math.addExact(totalShares, share);
            result.put(memberId, share);
        }

        if (totalShares != totalAmountCents) {
            throw new IllegalArgumentException(
                    "Custom shares must equal the total amount"
            );
        }

        return result;
    }
}