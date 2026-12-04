package dk.ek.eksamensprojekt.team;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class TeamInitDataTest {

    @Autowired
    private TeamInitData teamInitData;

    @Autowired
    private TeamRepository teamRepository;

    @Test
    void createSampleTeams() {
        assertThat(teamRepository.count()).isEqualTo(4);
    }

    @Test
    void doesNotCreateDuplicatesWhenRunTwice() {
        long countBefore = teamRepository.count();

        teamInitData.run();
        teamInitData.run();

        assertThat(teamRepository.count()).isEqualTo(countBefore);

    }
}
