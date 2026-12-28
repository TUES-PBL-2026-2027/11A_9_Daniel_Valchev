
package yenpot.service;

import yenpot.data.MemberRepository;
import yenpot.model.Member;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MemberServiceTest {

    private MemberRepository memberRepository;
    private MemberService memberService;

    @BeforeEach
    void setUp() {
        memberRepository = mock(MemberRepository.class);
        memberService = new MemberService(memberRepository);
    }

    @Test
    void shouldCreateMember() {
        when(memberRepository.save(any(Member.class)))
                .thenReturn(1L);

        long memberId = memberService.createMember(
                "Ivan",
                "ivan@example.com"
        );

        assertEquals(1L, memberId);
        verify(memberRepository).save(any(Member.class));
    }

    @Test
    void shouldTrimMemberName() {
        when(memberRepository.save(any(Member.class)))
                .thenReturn(1L);

        memberService.createMember(
                " Ivan ",
                "ivan@example.com"
        );

        verify(memberRepository).save(argThat(member ->
                member.getName().equals("Ivan")
        ));
    }

    @Test
    void shouldRejectEmptyName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> memberService.createMember(
                        " ",
                        "ivan@example.com"
                )
        );

        verify(memberRepository, never())
                .save(any(Member.class));
    }

    @Test
    void shouldRejectInvalidEmail() {
        assertThrows(
                IllegalArgumentException.class,
                () -> memberService.createMember(
                        "Ivan",
                        "invalid-email"
                )
        );

        verify(memberRepository, never())
                .save(any(Member.class));
    }

    @Test
    void shouldAllowMissingEmail() {
        when(memberRepository.save(any(Member.class)))
                .thenReturn(1L);

        long memberId = memberService.createMember(
                "Ivan",
                null
        );

        assertEquals(1L, memberId);
        verify(memberRepository).save(argThat(member ->
                member.getEmail() == null
        ));
    }

    @Test
    void shouldFindMemberById() {
        Member member = new Member(
                1L,
                "Ivan",
                "ivan@example.com"
        );

        when(memberRepository.findById(1L))
                .thenReturn(Optional.of(member));

        Member result = memberService.getMember(1L);

        assertEquals("Ivan", result.getName());
    }

    @Test
    void shouldRejectMissingMember() {
        when(memberRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> memberService.getMember(99L)
        );
    }

    @Test
    void shouldFindMemberByEmail() {
        Member member = new Member(
                1L,
                "Ivan",
                "ivan@example.com"
        );

        when(memberRepository.findByEmail("ivan@example.com"))
                .thenReturn(Optional.of(member));

        Member result =
                memberService.getMemberByEmail("ivan@example.com");

        assertEquals(1L, result.getId());
    }
}
