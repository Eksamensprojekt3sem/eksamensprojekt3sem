package dk.ek.eksamensprojekt.team;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class TeamRepositoryTest {

    @Autowired
    private TeamRepository teamRepository;

    @Test
    void existsByNameIgnoreCase_isTrueForSameNameWithOtherCase() {
        teamRepository.saveAndFlush(Team.create("Børnehold", null));

        assertThat(teamRepository.existsByNameIgnoreCase("BØRNEHOLD")).isTrue();
        assertThat(teamRepository.existsByNameIgnoreCase("børnehold")).isTrue();
    }

    @Test
    void existsByNameIgnoreCase_isFalseForOtherName() {
        teamRepository.saveAndFlush(Team.create("Børnehold", null));

        assertThat(teamRepository.existsByNameIgnoreCase("Voksenhold")).isFalse();
    }
}
