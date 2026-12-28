
package yenpot.service;

import yenpot.data.MemberRepository;
import yenpot.model.Member;

public class MemberService {

    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    public long createMember(String name, String email) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Member name cannot be empty"
            );
        }

        if (email != null && !email.isBlank()
                && !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException(
                    "Invalid email address"
            );
        }

        Member member = new Member(
                name.trim(),
                email == null || email.isBlank() ? null : email.trim()
        );

        return memberRepository.save(member);
    }

    public Member getMember(long memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Member not found")
                );
    }

    public Member getMemberByEmail(String email) {
        return memberRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Member not found")
                );
    }
}
