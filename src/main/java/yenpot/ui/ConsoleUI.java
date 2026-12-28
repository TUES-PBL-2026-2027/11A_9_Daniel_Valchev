
package yenpot.ui;

import yenpot.service.MemberService;
import yenpot.service.GoalService;
import yenpot.service.ContributionService;
import yenpot.service.SpendingService;
import yenpot.service.GoalProgressService;
import yenpot.service.BillService;
import yenpot.service.MonthlyContributionPlanService;

import yenpot.strategy.EqualDistributionStrategy;
import yenpot.strategy.ProportionalDistributionStrategy;
import yenpot.strategy.DistributionStrategy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class ConsoleUI {

    private final Scanner scanner = new Scanner(System.in);

    private final MemberService memberService;
    private final GoalService goalService;
    private final ContributionService contributionService;
    private final SpendingService spendingService;
    private final GoalProgressService goalProgressService;
    private final BillService billService;
    private final MonthlyContributionPlanService monthlyContributionPlanService;

    public ConsoleUI(
            MemberService memberService,
            GoalService goalService,
            ContributionService contributionService,
            SpendingService spendingService,
            GoalProgressService goalProgressService,
            BillService billService,
            MonthlyContributionPlanService monthlyContributionPlanService) {

        this.memberService = memberService;
        this.goalService = goalService;
        this.contributionService = contributionService;
        this.spendingService = spendingService;
        this.goalProgressService = goalProgressService;
        this.billService = billService;
        this.monthlyContributionPlanService = monthlyContributionPlanService;
    }

    public void start() {

        System.out.println("\n========================");
        System.out.println("       WELCOME TO YENPOT");
        System.out.println("========================");

        boolean running = true;

        while (running) {

            printMenu();

            int choice = readInt("Choose an option: ");

            try {
                switch (choice) {

                    case 1 -> createMember();
                    case 2 -> createGoal();
                    case 3 -> addMemberToGoal();
                    case 4 -> addContribution();
                    case 5 -> addSpending();
                    case 6 -> showGoalProgress();
                    case 7 -> createBill();
                    case 8 -> settleBillShare();
                    case 9 -> showMonthlyContributionPlan();

                    case 0 -> {
                        running = false;
                        System.out.println("Goodbye!");
                    }

                    default -> System.out.println(
                            "Invalid option. Try again."
                    );
                }

            } catch (Exception e) {
                System.out.println("\nOperation failed: " + e.getMessage());
            }
        }
    }

    private void printMenu() {

        System.out.println("\n----------- MENU -----------");
        System.out.println("1. Create member");
        System.out.println("2. Create savings goal");
        System.out.println("3. Add member to goal");
        System.out.println("4. Add contribution");
        System.out.println("5. Add spending");
        System.out.println("6. Show goal progress");
        System.out.println("7. Create shared bill");
        System.out.println("8. Settle a bill share");
        System.out.println("9. Show monthly contribution plan");
        System.out.println("0. Exit");
        System.out.println("----------------------------");
    }

    private void createMember() {

        System.out.println("\n--- CREATE MEMBER ---");

        String name = readText("Name: ");
        String email = readText("Email: ");

        long memberId = memberService.createMember(name, email);

        System.out.println(
                "Member created successfully. ID: " + memberId
        );
    }

    private void createGoal() {

        System.out.println("\n--- CREATE SAVINGS GOAL ---");

        String name = readText("Goal name: ");
        long targetAmount = readMoney("Target amount: ");

        LocalDate deadline = LocalDate.parse(
                readText("Deadline (YYYY-MM-DD): ")
        );

        long goalId = goalService.createGoal(
                name,
                targetAmount,
                deadline
        );

        System.out.println(
                "Goal created successfully. ID: " + goalId
        );
    }

    private void addMemberToGoal() {

        System.out.println("\n--- ADD MEMBER TO GOAL ---");

        long goalId = readLong("Goal ID: ");
        long memberId = readLong("Member ID: ");

        BigDecimal weight = readPositiveDecimal(
                "Contribution weight (e.g. 1.0): "
        );

        goalService.addMember(goalId, memberId, weight);

        System.out.println("Member added to goal successfully.");
    }

    private void addContribution() {

        System.out.println("\n--- ADD CONTRIBUTION ---");

        long goalId = readLong("Goal ID: ");
        long memberId = readLong("Member ID: ");
        long amount = readMoney("Contribution amount: ");

        long contributionId = contributionService.addContribution(
                goalId,
                memberId,
                amount
        );

        System.out.println(
                "Contribution added. ID: " + contributionId
        );
    }

    private void addSpending() {

        System.out.println("\n--- ADD SPENDING ---");

        long goalId = readLong("Goal ID: ");
        String description = readText("Description: ");
        long amount = readMoney("Spending amount: ");

        long spendingId = spendingService.addSpending(
                goalId,
                description,
                amount
        );

        System.out.println(
                "Spending added. ID: " + spendingId
        );
    }

    private void showGoalProgress() {

        System.out.println("\n--- GOAL PROGRESS ---");

        long goalId = readLong("Goal ID: ");

        long balance = goalProgressService.getBalance(goalId);

        double percentage =
                goalProgressService.getProgressPercentage(goalId);

        long remaining =
                goalProgressService.getRemainingAmount(goalId);

        System.out.println("\nCurrent balance: " + formatMoney(balance));
        System.out.printf("Progress: %.2f%%%n", percentage);
        System.out.println("Remaining: " + formatMoney(remaining));
    }

    private void showMonthlyContributionPlan() {

        System.out.println("\n--- MONTHLY CONTRIBUTION PLAN ---");

        long goalId = readLong("Goal ID: ");

        System.out.println("\nDistribution methods:");
        System.out.println("1. Equal");
        System.out.println("2. Proportional");

        int choice = readInt("Choose distribution method: ");

        DistributionStrategy strategy;

        if (choice == 1) {
            strategy = new EqualDistributionStrategy();
        } else if (choice == 2) {
            strategy = new ProportionalDistributionStrategy();
        } else {
            System.out.println("Invalid distribution method.");
            return;
        }

        MonthlyContributionPlanService.MonthlyPlan plan =
                monthlyContributionPlanService.calculatePlan(
                        goalId,
                        strategy
                );

        if (plan.remainingMonths() == 0) {
            System.out.println("This goal has already been completed.");
            return;
        }

        System.out.println("\nRemaining months: " + plan.remainingMonths());
        System.out.println("Regular months: " + plan.regularMonths());
        System.out.println(
                "Months with higher contribution: "
                        + plan.monthsWithHigherContribution()
        );

        System.out.println("\nRegular monthly total: "
                + formatMoney(plan.regularMonthlyTotalCents()));

        printMemberShares(plan.regularMonthMemberShares());

        if (plan.monthsWithHigherContribution() > 0) {

            System.out.println("\nHigher monthly total: "
                    + formatMoney(plan.higherMonthlyTotalCents()));

            printMemberShares(plan.higherMonthMemberShares());
        }
    }

    private void printMemberShares(Map<Long, Long> shares) {

        for (Map.Entry<Long, Long> entry : shares.entrySet()) {

            String memberName = memberService
                    .getMember(entry.getKey())
                    .getName();

            System.out.println(
                    memberName + ": " + formatMoney(entry.getValue())
            );
        }
    }

    private void createBill() {

        System.out.println("\n--- CREATE SHARED BILL ---");

        long goalId = readLong("Goal ID: ");
        long payerId = readLong("Member who paid (ID): ");

        String description = readText("Bill description: ");
        long totalAmount = readMoney("Total bill amount: ");

        System.out.println("\nSplit methods:");
        System.out.println("EQUAL");
        System.out.println("PROPORTIONAL");
        System.out.println("CUSTOM");

        String method = readText("Split method: ")
                .toUpperCase();

        Map<Long, Long> customShares = null;

        if (method.equals("CUSTOM")) {

            customShares = new HashMap<>();

            int numberOfMembers = readInt(
                    "Number of members receiving a share: "
            );

            for (int i = 0; i < numberOfMembers; i++) {

                System.out.println("\nMember " + (i + 1));

                long memberId = readLong("Member ID: ");
                long amount = readMoney("Share amount: ");

                customShares.put(memberId, amount);
            }
        }

        long billId = billService.createBill(
                goalId,
                payerId,
                description,
                totalAmount,
                method,
                customShares
        );

        System.out.println(
                "Bill created successfully. ID: " + billId
        );
    }

    private void settleBillShare() {

        System.out.println("\n--- SETTLE BILL SHARE ---");

        long billId = readLong("Bill ID: ");
        long memberId = readLong("Member ID: ");

        boolean settled = billService.settleShare(
                billId,
                memberId
        );

        if (settled) {
            System.out.println("Bill share marked as settled.");
        } else {
            System.out.println(
                    "No unsettled share was found for this member and bill."
            );
        }
    }

    private String readText(String message) {

        System.out.print(message);
        return scanner.nextLine().trim();
    }

    private int readInt(String message) {

        while (true) {
            try {
                return Integer.parseInt(readText(message));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private long readLong(String message) {

        while (true) {
            try {
                return Long.parseLong(readText(message));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private long readMoney(String message) {

        while (true) {
            try {
                BigDecimal amount = new BigDecimal(readText(message));

                return amount
                        .multiply(BigDecimal.valueOf(100))
                        .setScale(0, RoundingMode.UNNECESSARY)
                        .longValueExact();

            } catch (NumberFormatException
                     | ArithmeticException e) {

                System.out.println(
                        "Enter a valid amount with up to two decimal places."
                );
            }
        }
    }

    private BigDecimal readPositiveDecimal(String message) {

        while (true) {
            try {
                BigDecimal value = new BigDecimal(readText(message));

                if (value.compareTo(BigDecimal.ZERO) > 0) {
                    return value;
                }

            } catch (NumberFormatException e) {
                // Show the validation message below.
            }

            System.out.println("Enter a number greater than zero.");
        }
    }

    private String formatMoney(long amountCents) {

        return String.format(
                "%.2f",
                amountCents / 100.0
        );
    }
}
