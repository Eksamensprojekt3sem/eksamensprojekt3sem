package dk.ek.eksamensprojekt.attendance;

import dk.ek.eksamensprojekt.member.BeltGrade;
import dk.ek.eksamensprojekt.member.MemberInfo;

record CheckInMemberResponse(Long memberId, String displayName, BeltGrade beltGrade, boolean checkedIn) {

    static CheckInMemberResponse from(MemberInfo member, boolean checkedIn) {
        return new CheckInMemberResponse(member.id(),
                member.firstName() + " " + member.lastName().charAt(0) + ".",
                member.beltGrade(),
                checkedIn);
    }
}
