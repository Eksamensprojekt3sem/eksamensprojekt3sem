package dk.ek.eksamensprojekt.event;

import java.util.List;

record MyRegistrationsResponse(boolean open, List<MemberRegistration> members) {
    record MemberRegistration(Long memberId, String firstName, String lastName, boolean registered){}
}


