package dk.ek.eksamensprojekt.member;

import java.time.LocalDate;

record MemberResponse(Long id, String firstName, String lastName, BeltGrade beltGrade, int age) {

    static MemberResponse from(Member member) {
        return new MemberResponse(member.getId(),
                member.getFirstName(),
                member.getLastName(),
                member.getBeltGrade(),
                member.ageOn(LocalDate.now()));
    }
}