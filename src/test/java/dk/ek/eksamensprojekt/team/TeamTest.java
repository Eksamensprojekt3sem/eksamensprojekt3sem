package dk.ek.eksamensprojekt.team;

import dk.ek.eksamensprojekt.common.InvalidInputException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TeamTest {

    private static final String NAME = "Børnehold";
    private static final String DESCRIPTION = "Hold for børn";

    @Test
    void createWithValidValues_keepsValues() {
        Team team = Team.create(NAME, DESCRIPTION);

        assertThat(team.getId()).isNull();
        assertThat(team.getName()).isEqualTo(NAME);
        assertThat(team.getDescription()).isEqualTo(DESCRIPTION);
    }

    @Test
    void createTrimsNameAndDescription() {
        Team team = Team.create(" " + NAME + " ", " " + DESCRIPTION + " ");

        assertThat(team.getName()).isEqualTo(NAME);
        assertThat(team.getDescription()).isEqualTo(DESCRIPTION);
    }

    @Test
    void blankName_throwsInvalidInputException() {
        assertThatThrownBy(() -> Team.create("  ", DESCRIPTION))
                .isInstanceOf(InvalidInputException.class);
    }

    @Test
    void nameTooLong_throwsInvalidInputException() {
        String tooLongName = "x".repeat(Team.NAME_MAX_LENGTH + 1);

        assertThatThrownBy(() -> Team.create(tooLongName, DESCRIPTION))
                .isInstanceOf(InvalidInputException.class);
    }

    @Test
    void descriptionTooLong_throwsInvalidInputException() {
        String tooLongDescription = "x".repeat(Team.DESCRIPTION_MAX_LENGTH + 1);

        assertThatThrownBy(() -> Team.create(NAME, tooLongDescription))
        .isInstanceOf(InvalidInputException.class);
    }

    @Test
    void blankDescription_isSavedAsNull() {
        Team team = Team.create(NAME, "  ");

        assertThat(team.getDescription()).isNull();
    }
}
