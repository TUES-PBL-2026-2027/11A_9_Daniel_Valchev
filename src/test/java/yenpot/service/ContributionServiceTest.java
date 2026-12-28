
package yenpot.service;

import yenpot.data.ContributionRepository;
import yenpot.data.GoalMemberRepository;
import yenpot.model.Contribution;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ContributionServiceTest {

    private ContributionRepository contributionRepository;
    private GoalMemberRepository goalMemberRepository;
    private GoalProgressService goalProgressService;
    private ContributionService contributionService;

    @BeforeEach
    void setUp() {
        contributionRepository = mock(ContributionRepository.class);
        goalMemberRepository = mock(GoalMemberRepository.class);
        goalProgressService = mock(GoalProgressService.class);

        contributionService = new ContributionService(
                contributionRepository,
                goalMemberRepository,
                goalProgressService
        );
    }

    @Test
    void shouldAddContribution() {
        when(goalMemberRepository.exists(1L, 2L))
                .thenReturn(true);

        when(contributionRepository.save(any(Contribution.class)))
                .thenReturn(10L);

        long id = contributionService.addContribution(
                1L, 2L, 5_000L
        );

        assertEquals(10L, id);

        verify(contributionRepository).save(any(Contribution.class));
        verify(goalProgressService).refreshMilestones(1L);
    }

    @Test
    void shouldRejectZeroContribution() {
        assertThrows(
                IllegalArgumentException.class,
                () -> contributionService.addContribution(
                        1L, 2L, 0
                )
        );

        verify(contributionRepository, never())
                .save(any(Contribution.class));
    }

    @Test
    void shouldRejectNegativeContribution() {
        assertThrows(
                IllegalArgumentException.class,
                () -> contributionService.addContribution(
                        1L, 2L, -100
                )
        );
    }

    @Test
    void shouldRejectMemberOutsideGoal() {
        when(goalMemberRepository.exists(1L, 2L))
                .thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> contributionService.addContribution(
                        1L, 2L, 5_000L
                )
        );

        verify(contributionRepository, never())
                .save(any(Contribution.class));
    }

    @Test
    void shouldGetContributionsByGoal() {
        List<Contribution> contributions = List.of(
                mock(Contribution.class),
                mock(Contribution.class)
        );

        when(contributionRepository.findByGoalId(1L))
                .thenReturn(contributions);

        assertEquals(
                2,
                contributionService.getContributionsByGoal(1L).size()
        );
    }

    @Test
    void shouldGetContributionsByMember() {
        List<Contribution> contributions = List.of(
                mock(Contribution.class)
        );

        when(contributionRepository.findByMemberId(2L))
                .thenReturn(contributions);

        assertEquals(
                1,
                contributionService.getContributionsByMember(2L).size()
        );
    }

    @Test
    void shouldGetTotalContributions() {
        when(contributionRepository.getTotalByGoalId(1L))
                .thenReturn(15_000L);

        assertEquals(
                15_000L,
                contributionService.getTotalContributions(1L)
        );
    }
}
