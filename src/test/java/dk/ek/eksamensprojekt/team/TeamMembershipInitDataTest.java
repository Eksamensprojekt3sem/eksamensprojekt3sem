package dk.ek.eksamensprojekt.team;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class TeamMembershipInitDataTest {

    @Autowired
    private TeamMembershipInitData teamMembershipInitData;

    @Autowired
    private TeamMembershipRepository teamMembershipRepository;

    @Test
    void doesNotCreateDuplicatesWhenRunTwice() {
        long countBefore = teamMembershipRepository.count();

        teamMembershipInitData.run();
        teamMembershipInitData.run();

        assertThat(teamMembershipRepository.count()).isEqualTo(countBefore);
    }
}