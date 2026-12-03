package dk.ek.eksamensprojekt.team;

import dk.ek.eksamensprojekt.common.InvalidInputException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TeamMembershipTest {


    @Test
    void create_withValidValues_setsAllFields() {
        TeamMembership teamMembership = TeamMembership.create(1L, 5L, TeamRole.INSTRUCTOR);

        assertThat(teamMembership.getTeamId()).isEqualTo(1L);
        assertThat(teamMembership.getMemberId()).isEqualTo(5L);
        assertThat(teamMembership.getRole()).isEqualTo(TeamRole.INSTRUCTOR);

    }

    @Test
    void create_withoutTeamId_throwsInvalidInput() {
        assertThatThrownBy(() -> TeamMembership.create(null, 5L, TeamRole.INSTRUCTOR))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Vælg et hold.");
    }

    @Test
    void create_withoutMemberId_throwsInvalidInput() {
        assertThatThrownBy(() -> TeamMembership.create(1L, null, TeamRole.INSTRUCTOR))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Vælg et medlem.");
    }

    @Test
    void create_withoutRole_throwsInvalidInput() {
        assertThatThrownBy(() -> TeamMembership.create(1L, 5L, null))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Vælg en rolle.");
    }
}
