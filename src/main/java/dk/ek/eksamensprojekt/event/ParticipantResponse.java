package dk.ek.eksamensprojekt.event;

import dk.ek.eksamensprojekt.member.MemberInfo;

record ParticipantResponse(String displayName) {
    static ParticipantResponse from(MemberInfo member) {
        return new ParticipantResponse(member.firstName() + " " + member.lastName().charAt(0) + ".");
    }
}

