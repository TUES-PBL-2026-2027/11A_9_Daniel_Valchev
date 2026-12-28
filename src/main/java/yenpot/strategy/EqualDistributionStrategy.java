package yenpot.strategy;

import yenpot.model.GoalMember;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class EqualDistributionStrategy implements DistributionStrategy {

    @Override
    public Map<Long, Long> distribute(
            long totalAmountCents,
            List<GoalMember> members) {

        if (totalAmountCents <=0) {
            throw new IllegalArgumentException(
                    "Total amount must be greater than zero"
            );
        }

        if (members ==null || members.isEmpty()) {
            throw new IllegalArgumentException(
                    "There must be at least one member"
            );
        }

        if (totalAmountCents<members.size()) {
            throw new IllegalArgumentException(
                    "Amount is too small to give every member a positive share"
            );
        }

        List<GoalMember> sortedMembers = members.stream()
                .sorted(Comparator.comparingLong(GoalMember::getMemberId))
                .toList();

        Map<Long, Long> shares = new LinkedHashMap<>();

        long baseShare = totalAmountCents / sortedMembers.size();
        long remainder = totalAmountCents % sortedMembers.size();

        for (int i=0; i<sortedMembers.size(); i++) {

            long memberId=sortedMembers.get(i).getMemberId();

            long share =baseShare;

            if (i<remainder) {
                share++;
            }

            shares.put(memberId, share);
        }

        return shares;
    }
}