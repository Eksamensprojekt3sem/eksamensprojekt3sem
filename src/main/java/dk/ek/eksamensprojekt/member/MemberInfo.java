package dk.ek.eksamensprojekt.member;

import java.time.LocalDate;

public record MemberInfo(Long id, String firstName, String lastName, BeltGrade beltGrade, int age) {
    static MemberInfo from(Member member) {
        return new MemberInfo(member.getId(),
                member.getFirstName(), member.getLastName(),
                member.getBeltGrade(), member.ageOn(LocalDate.now()));
    }
}
