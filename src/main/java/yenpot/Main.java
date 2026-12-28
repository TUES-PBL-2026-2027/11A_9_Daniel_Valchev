
package yenpot;

import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import yenpot.data.DatabaseConfig;
import yenpot.data.DatabaseMigration;

import yenpot.data.GoalRepository;
import yenpot.data.MemberRepository;
import yenpot.data.GoalMemberRepository;
import yenpot.data.ContributionRepository;
import yenpot.data.SpendingRepository;
import yenpot.data.BillRepository;
import yenpot.data.BillShareRepository;
import yenpot.data.GoalMilestoneRepository;

import yenpot.observer.ConsoleMilestoneObserver;
import yenpot.observer.MilestoneObserver;

import yenpot.service.MemberService;
import yenpot.service.GoalService;
import yenpot.service.ContributionService;
import yenpot.service.SpendingService;
import yenpot.service.GoalProgressService;
import yenpot.service.BillService;
import yenpot.service.MonthlyContributionPlanService;
import yenpot.service.MilestoneNotificationService;

import yenpot.ui.ConsoleUI;

import java.util.List;

public class Main {

    public static void main(String[] args) {

        System.out.println("Starting YenPot...");

        // Database setup
        DatabaseConfig databaseConfig = new DatabaseConfig();

        DatabaseMigration.migrate(databaseConfig);

        // Repositories
        GoalRepository goalRepository =
                new GoalRepository(databaseConfig.getJdbcTemplate());

        MemberRepository memberRepository =
                new MemberRepository(databaseConfig.getJdbcTemplate());

        GoalMemberRepository goalMemberRepository =
                new GoalMemberRepository(databaseConfig.getJdbcTemplate());

        ContributionRepository contributionRepository =
                new ContributionRepository(databaseConfig.getJdbcTemplate());

        SpendingRepository spendingRepository =
                new SpendingRepository(databaseConfig.getJdbcTemplate());

        BillRepository billRepository =
                new BillRepository(databaseConfig.getJdbcTemplate());

        BillShareRepository billShareRepository =
                new BillShareRepository(databaseConfig.getJdbcTemplate());

        GoalMilestoneRepository milestoneRepository =
                new GoalMilestoneRepository(databaseConfig.getJdbcTemplate());

        // Observer
        List<MilestoneObserver> observers = List.of(
                new ConsoleMilestoneObserver()
        );

        MilestoneNotificationService notificationService =
                new MilestoneNotificationService(
                        milestoneRepository,
                        observers
                );

        // Services
        MemberService memberService =
                new MemberService(memberRepository);

        GoalService goalService =
                new GoalService(
                        goalRepository,
                        memberRepository,
                        goalMemberRepository
                );

        GoalProgressService goalProgressService =
                new GoalProgressService(
                        goalRepository,
                        contributionRepository,
                        spendingRepository,
                        notificationService
                );
        MonthlyContributionPlanService monthlyContributionPlanService =
        new MonthlyContributionPlanService(
                goalRepository,
                goalMemberRepository,
                goalProgressService
        );
        ContributionService contributionService =
                new ContributionService(
                        contributionRepository,
                        goalMemberRepository,
                        goalProgressService
                );

        SpendingService spendingService =
                new SpendingService(
                        goalRepository,
                        contributionRepository,
                        spendingRepository,
                        goalProgressService
                );

        DataSourceTransactionManager transactionManager =
                new DataSourceTransactionManager(
                        databaseConfig.getDataSource()
                );

        BillService billService =
                new BillService(
                        billRepository,
                        billShareRepository,
                        goalMemberRepository,
                        transactionManager
                );

        // Start console interface
        ConsoleUI consoleUI = new ConsoleUI(
        memberService,
        goalService,
        contributionService,
        spendingService,
        goalProgressService,
        billService,
        monthlyContributionPlanService
    );

        consoleUI.start();
    }
}
