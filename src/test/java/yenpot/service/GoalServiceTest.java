
package yenpot.service;

import yenpot.data.GoalMemberRepository;
import yenpot.data.GoalRepository;
import yenpot.data.MemberRepository;
import yenpot.model.Goal;
import yenpot.model.Member;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GoalServiceTest {

    private GoalRepository goalRepository;
    private MemberRepository memberRepository;
    private GoalMemberRepository goalMemberRepository;
    private GoalService goalService;

    @BeforeEach
    void setUp() {
        goalRepository = mock(GoalRepository.class);
        memberRepository = mock(MemberRepository.class);
        goalMemberRepository = mock(GoalMemberRepository.class);

        goalService = new GoalService(
                goalRepository,
                memberRepository,
                goalMemberRepository
        );
    }

    @Test
    void shouldCreateGoal() {
        when(goalRepository.save(any(Goal.class)))
                .thenReturn(1L);

        long id = goalService.createGoal(
                "Japan trip",
                100_000L,
                LocalDate.now().plusMonths(6)
        );

        assertEquals(1L, id);
        verify(goalRepository).save(any(Goal.class));
    }

    @Test
    void shouldRejectEmptyGoalName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> goalService.createGoal(
                        " ",
                        100_000L,
                        LocalDate.now().plusMonths(6)
                )
        );
    }

    @Test
    void shouldRejectNonPositiveTarget() {
        assertThrows(
                IllegalArgumentException.class,
                () -> goalService.createGoal(
                        "Japan trip",
                        0,
                        LocalDate.now().plusMonths(6)
                )
        );
    }

    @Test
    void shouldRejectPastDeadline() {
        assertThrows(
                IllegalArgumentException.class,
                () -> goalService.createGoal(
                        "Japan trip",
                        100_000L,
                        LocalDate.now().minusDays(1)
                )
        );
    }

    @Test
    void shouldRejectMissingDeadline() {
        assertThrows(
                IllegalArgumentException.class,
                () -> goalService.createGoal(
                        "Japan trip",
                        100_000L,
                        null
                )
        );
    }

    @Test
    void shouldAddMemberToGoal() {
        when(goalRepository.findById(1L))
                .thenReturn(Optional.of(mock(Goal.class)));

        when(memberRepository.findById(2L))
                .thenReturn(Optional.of(
                        new Member(2L, "Ivan", "ivan@example.com")
                ));

        when(goalMemberRepository.exists(1L, 2L))
                .thenReturn(false);

        goalService.addMember(
                1L,
                2L,
                BigDecimal.ONE
        );

        verify(goalMemberRepository).save(any());
    }

    @Test
    void shouldRejectMissingGoalWhenAddingMember() {
        when(goalRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> goalService.addMember(
                        1L, 2L, BigDecimal.ONE
                )
        );
    }

    @Test
    void shouldRejectMissingMemberWhenAddingMember() {
        when(goalRepository.findById(1L))
                .thenReturn(Optional.of(mock(Goal.class)));

        when(memberRepository.findById(2L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> goalService.addMember(
                        1L, 2L, BigDecimal.ONE
                )
        );
    }

    @Test
    void shouldRejectDuplicateMember() {
        when(goalRepository.findById(1L))
                .thenReturn(Optional.of(mock(Goal.class)));

        when(memberRepository.findById(2L))
                .thenReturn(Optional.of(
                        new Member(2L, "Ivan", "ivan@example.com")
                ));

        when(goalMemberRepository.exists(1L, 2L))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> goalService.addMember(
                        1L, 2L, BigDecimal.ONE
                )
        );
    }

    @Test
    void shouldRejectNonPositiveWeight() {
        when(goalRepository.findById(1L))
                .thenReturn(Optional.of(mock(Goal.class)));

        when(memberRepository.findById(2L))
                .thenReturn(Optional.of(
                        new Member(2L, "Ivan", "ivan@example.com")
                ));

        assertThrows(
                IllegalArgumentException.class,
                () -> goalService.addMember(
                        1L, 2L, BigDecimal.ZERO
                )
        );
    }

    @Test
    void shouldGetExistingGoal() {
        Goal goal = mock(Goal.class);

        when(goalRepository.findById(1L))
                .thenReturn(Optional.of(goal));

        assertSame(goal, goalService.getGoal(1L));
    }

    @Test
    void shouldRejectGettingMissingGoal() {
        when(goalRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> goalService.getGoal(99L)
        );
    }
}
