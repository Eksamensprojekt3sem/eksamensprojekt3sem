package dk.ek.eksamensprojekt.team;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record CreateTeamRequest(

        @NotBlank
        @Size(max = Team.NAME_MAX_LENGTH)
        String name,

        @Size(max = Team.DESCRIPTION_MAX_LENGTH)
        String description
) {
}