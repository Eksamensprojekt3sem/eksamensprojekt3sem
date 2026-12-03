package dk.ek.eksamensprojekt.team;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Optional;

@DataJpaTest
class TeamMembershipRepositoryTest {

    @Autowired
    private TeamMembershipRepository repository;

    @Test
    void findByTeamId_returnsOnlyThatTeamsMemberships() {
        repository.save(TeamMembership.create(1L, 10L, TeamRole.INSTRUCTOR));
        repository.save(TeamMembership.create(1L, 11L, TeamRole.STUDENT));
        repository.save(TeamMembership.create(2L, 12L, TeamRole.STUDENT));

        List<TeamMembership> result = repository.findByTeamId(1L);

        assertThat(result).extracting(TeamMembership::getMemberId)
                .containsExactlyInAnyOrder(10L, 11L);
    }

    @Test
    void findByTeamIdAndMemberId_returnsTheMembership() {
        TeamMembership saved = repository.save(TeamMembership.create(1L, 10L, TeamRole.INSTRUCTOR));

        TeamMembership retrieved = repository.findByTeamIdAndMemberId(1L, 10L)
                .orElseThrow();

        assertThat(retrieved.getId()).isEqualTo(saved.getId());
        assertThat(retrieved.getRole()).isEqualTo(TeamRole.INSTRUCTOR);
    }

    @Test
    void findByTeamIdAndMemberId_returnsEmptyWhenNotOnTeam() {
        repository.save(TeamMembership.create(1L, 10L, TeamRole.INSTRUCTOR));

        Optional<TeamMembership> result = repository.findByTeamIdAndMemberId(2L, 30L);

        assertThat(result).isEmpty();
    }

    @Test
    void existsByTeamIdAndMemberId_returnsTrueWhenMemberIsOnTeam() {
        repository.save(TeamMembership.create(1L, 10L, TeamRole.INSTRUCTOR));

        boolean result = repository.existsByTeamIdAndMemberId(1L, 10L);

        assertThat(result).isTrue();
    }

    @Test
    void existsByTeamIdAndMemberId_returnsFalseWhenMemberIsNotOnTeam() {
        repository.save(TeamMembership.create(1L, 10L, TeamRole.INSTRUCTOR));

        boolean result = repository.existsByTeamIdAndMemberId(1L, 30L);

        assertThat(result).isFalse();
    }

    @Test
    void findDistinctMemberIds_returnsMemberOnTwoTeamsOnlyOnce() {
        repository.save(TeamMembership.create(1L, 10L, TeamRole.INSTRUCTOR));
        repository.save(TeamMembership.create(2L, 10L, TeamRole.STUDENT));
        repository.save(TeamMembership.create(3L, 12L, TeamRole.STUDENT));

        List<Long> result = repository.findDistinctMemberIds();

        assertThat(result).containsExactlyInAnyOrder(10L, 12L);
    }

    @Test
    void save_sameTeamAndMemberTwice_throwsDataIntegrityViolation() {
        repository.save(TeamMembership.create(1L, 10L, TeamRole.INSTRUCTOR));

        assertThatThrownBy(() -> repository.saveAndFlush(TeamMembership.create(1L, 10L, TeamRole.INSTRUCTOR)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void save_sameMemberOnDifferentTeamsOrSameTeamWithDifferentMembers_isAllowed() {
        repository.saveAndFlush(TeamMembership.create(1L, 10L, TeamRole.INSTRUCTOR));
        repository.saveAndFlush(TeamMembership.create(1L, 11L, TeamRole.STUDENT));
        repository.saveAndFlush(TeamMembership.create(2L, 10L, TeamRole.STUDENT));

        assertThat(repository.findAll()).hasSize(3);
    }
}
