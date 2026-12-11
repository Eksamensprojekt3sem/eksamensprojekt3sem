package dk.ek.eksamensprojekt.member;

import java.time.LocalDate;

record MemberResponse(Long id, String firstName, String lastName, BeltGrade beltGrade, int age, Integer monthlyFee) {

    static MemberResponse from(Member member, Integer monthlyFee) {
        return new MemberResponse(member.getId(),
                member.getFirstName(),
                member.getLastName(),
                member.getBeltGrade(),
                member.ageOn(LocalDate.now()),
                monthlyFee);
    }
}