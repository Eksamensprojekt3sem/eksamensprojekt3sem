package dk.ek.eksamensprojekt.team;

import dk.ek.eksamensprojekt.member.BeltGrade;
import dk.ek.eksamensprojekt.member.MemberInfo;

record TeamMemberResponse(Long id, String firstName, String lastName, int age, BeltGrade beltGrade) {
    static TeamMemberResponse from(MemberInfo member) {
        return new TeamMemberResponse(member.id(),
                member.firstName(), member.lastName(),
                member.age(), member.beltGrade());
    }
}
