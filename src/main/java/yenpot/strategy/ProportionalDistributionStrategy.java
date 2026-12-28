package yenpot.strategy;

import yenpot.model.GoalMember;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ProportionalDistributionStrategy
        implements DistributionStrategy {

    @Override
    public Map<Long, Long> distribute(
            long totalAmountCents,
            List<GoalMember> members) {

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

        if (totalAmountCents < members.size()) {
            throw new IllegalArgumentException(
                    "Amount is too small to give every member a positive share"
            );
        }

        BigDecimal totalWeight = members.stream()
                .map(GoalMember::getWeight)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalWeight.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Total weight must be greater than zero"
            );
        }

        Map<Long, Long> shares = new LinkedHashMap<>();
        List<MemberRemainder> remainders = new ArrayList<>();

        long distributedAmount = 0;

        for (GoalMember member : members) {

            BigDecimal exactShare = BigDecimal.valueOf(totalAmountCents)
                    .multiply(member.getWeight())
                    .divide(totalWeight, 20, RoundingMode.DOWN);

            long wholeCents = exactShare
                    .setScale(0, RoundingMode.DOWN)
                    .longValueExact();

            BigDecimal remainder = exactShare.subtract(
                    BigDecimal.valueOf(wholeCents)
            );

            shares.put(member.getMemberId(), wholeCents);

            remainders.add(new MemberRemainder(
                    member.getMemberId(), remainder
            ));

            distributedAmount = Math.addExact(
                    distributedAmount, wholeCents
            );
        }

        long remainingCents = totalAmountCents - distributedAmount;

        remainders.sort(
                Comparator.comparing(
                        MemberRemainder::remainder
                ).reversed().thenComparingLong(
                        MemberRemainder::memberId
                )
        );

        for (int i = 0; i < remainingCents; i++) {
            long memberId = remainders.get(i).memberId();

            shares.put(
                    memberId,
                    Math.addExact(shares.get(memberId), 1)
            );
        }

        return shares;
    }

    private record MemberRemainder(
            long memberId,
            BigDecimal remainder
    ) {
    }
}