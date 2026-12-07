package dk.ek.eksamensprojekt.team;

import jakarta.validation.constraints.NotNull;

record AddTeamMemberRequest(
        @NotNull
        Long memberId
) {
}
