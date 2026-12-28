
package yenpot.service;

import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import yenpot.data.BillRepository;
import yenpot.data.BillShareRepository;
import yenpot.data.GoalMemberRepository;
import yenpot.model.Bill;
import yenpot.model.BillShare;
import yenpot.model.GoalMember;
import yenpot.strategy.CustomDistributionStrategy;
import yenpot.strategy.DistributionStrategy;
import yenpot.strategy.EqualDistributionStrategy;
import yenpot.strategy.ProportionalDistributionStrategy;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public class BillService {

    private final BillRepository billRepository;
    private final BillShareRepository billShareRepository;
    private final GoalMemberRepository goalMemberRepository;
    private final TransactionTemplate transactionTemplate;

    public BillService(
            BillRepository billRepository,
            BillShareRepository billShareRepository,
            GoalMemberRepository goalMemberRepository,
            PlatformTransactionManager transactionManager) {

        this.billRepository = billRepository;
        this.billShareRepository = billShareRepository;
        this.goalMemberRepository = goalMemberRepository;
        this.transactionTemplate =
                new TransactionTemplate(transactionManager);
    }

    public long createBill(
            long goalId,
            long paidByMemberId,
            String description,
            long totalAmountCents,
            String splitMethod,
            Map<Long, Long> customShares) {

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(
                    "Bill description cannot be empty"
            );
        }

        if (totalAmountCents <= 0) {
            throw new IllegalArgumentException(
                    "Bill amount must be greater than zero"
            );
        }

        List<GoalMember> members =
                goalMemberRepository.findByGoalId(goalId);

        if (members.isEmpty()) {
            throw new IllegalArgumentException(
                    "Goal has no members"
            );
        }

        boolean payerIsMember = members.stream()
                .anyMatch(member ->
                        member.getMemberId() == paidByMemberId
                );

        if (!payerIsMember) {
            throw new IllegalArgumentException(
                    "The person who paid must belong to the goal"
            );
        }

        String normalizedMethod = splitMethod == null
                ? ""
                : splitMethod.trim().toUpperCase(Locale.ROOT);

        DistributionStrategy strategy = switch (normalizedMethod) {
            case "EQUAL" -> new EqualDistributionStrategy();
            case "PROPORTIONAL" ->
                    new ProportionalDistributionStrategy();
            case "CUSTOM" -> new CustomDistributionStrategy();
            default -> throw new IllegalArgumentException(
                    "Unknown split method: " + splitMethod
            );
        };

        Map<Long, Long> shares;

        if (normalizedMethod.equals("CUSTOM")) {
            shares = strategy.distribute(
                    totalAmountCents,
                    members,
                    customShares
            );
        } else {
            shares = strategy.distribute(
                    totalAmountCents,
                    members
            );
        }

        validateShares(totalAmountCents, members, shares);

        return transactionTemplate.execute(status -> {

            Bill bill = new Bill(
                    goalId,
                    paidByMemberId,
                    description.trim(),
                    totalAmountCents,
                    normalizedMethod
            );

            long billId = billRepository.save(bill);

            for (Map.Entry<Long, Long> entry : shares.entrySet()) {
                BillShare share = new BillShare(
                        billId,
                        goalId,
                        entry.getKey(),
                        entry.getValue()
                );

                billShareRepository.save(share);
            }

            return billId;
        });
    }

    private void validateShares(
            long totalAmountCents,
            List<GoalMember> members,
            Map<Long, Long> shares) {

        if (shares == null || shares.isEmpty()) {
            throw new IllegalArgumentException(
                    "Bill shares cannot be empty"
            );
        }

        long distributedTotal = 0;

        for (Map.Entry<Long, Long> entry : shares.entrySet()) {
            Long memberId = entry.getKey();
            Long amount = entry.getValue();

            if (memberId == null || amount == null || amount <= 0) {
                throw new IllegalArgumentException(
                        "Every bill share must have a member and a positive amount"
                );
            }

            boolean isMember = members.stream()
                    .anyMatch(member ->
                            member.getMemberId() == memberId
                    );

            if (!isMember) {
                throw new IllegalArgumentException(
                        "Bill share belongs to a member outside the goal"
                );
            }

            distributedTotal = Math.addExact(
                    distributedTotal,
                    amount
            );
        }

        if (distributedTotal != totalAmountCents) {
            throw new IllegalArgumentException(
                    "Distributed shares must equal the total bill amount"
            );
        }
    }

    public List<BillShare> getBillShares(long billId) {
        return billShareRepository.findByBillId(billId);
    }

    public List<BillShare> getUnsettledShares(long memberId) {
        return billShareRepository.findUnsettledByMemberId(memberId);
    }

    public boolean settleShare(long billId, long memberId) {
        return billShareRepository.markAsSettled(billId, memberId);
    }
}
