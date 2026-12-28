package yenpot.service;
import java.math.BigDecimal;
import yenpot.data.GoalMilestoneRepository;
import yenpot.model.GoalMilestone;
import yenpot.observer.MilestoneObserver;

import java.util.List;

public class MilestoneNotificationService {

    private static final List<Integer> MILESTONES =
            List.of(25, 50, 75, 100);

    private final GoalMilestoneRepository milestoneRepository;
    private final List<MilestoneObserver> observers;

    public MilestoneNotificationService(
            GoalMilestoneRepository milestoneRepository,
            List<MilestoneObserver> observers) {

        this.milestoneRepository = milestoneRepository;
        this.observers = observers;
    }

    public void checkMilestones(long goalId, long balanceCents,
                                long targetAmountCents) {

        if (targetAmountCents <= 0) {
            throw new IllegalArgumentException(
                    "Target amount must be greater than zero"
            );
        }

        if (balanceCents < 0) {
            throw new IllegalArgumentException(
                    "Balance cannot be negative"
            );
        }

        for (int percentage : MILESTONES) {

            boolean thresholdReached =
        BigDecimal.valueOf(balanceCents)
                .multiply(BigDecimal.valueOf(100))
                .compareTo(
                        BigDecimal.valueOf(targetAmountCents)
                                .multiply(BigDecimal.valueOf(percentage))
                ) >= 0;

if (thresholdReached
        && !milestoneRepository.exists(goalId, percentage)) {

                GoalMilestone milestone =
                        new GoalMilestone(goalId, percentage);

                milestoneRepository.save(milestone);

                for (MilestoneObserver observer : observers) {
                    observer.onMilestoneReached(milestone);
                }
            }
        }
    }
}