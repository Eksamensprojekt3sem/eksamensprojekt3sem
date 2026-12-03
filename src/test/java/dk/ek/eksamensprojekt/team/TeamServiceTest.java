package dk.ek.eksamensprojekt.team;

import dk.ek.eksamensprojekt.common.ConflictException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TeamServiceTest {

    @Mock
    TeamRepository teamRepository;

    @InjectMocks
    TeamService teamService;

    @Test
    void create_saveAndReturnsTeam() {
        when(teamRepository.existsByNameIgnoreCase("Børnehold")).thenReturn(false);
        when(teamRepository.save(any(Team.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TeamResponse result = teamService.create(new CreateTeamRequest("Børnehold", "Hold for børn"));

        assertThat(result.name()).isEqualTo("Børnehold");
        assertThat(result.description()).isEqualTo("Hold for børn");
    }

    @Test
    void create_trimsName() {
        when(teamRepository.existsByNameIgnoreCase("Børnehold")).thenReturn(false);
        when(teamRepository.save(any(Team.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TeamResponse result = teamService.create(new CreateTeamRequest(" Børnehold ", null));

        assertThat(result.name()).isEqualTo("Børnehold");
    }

    @Test
    void create_duplicateName_throwsConflictException() {
        when(teamRepository.existsByNameIgnoreCase("Børnehold")).thenReturn(true);

        assertThatThrownBy(() -> teamService.create(new CreateTeamRequest("Børnehold", null)))
        .isInstanceOf(ConflictException.class);

        verify(teamRepository, never()).save(any());
    }

    @Test
    void getAll_sortsByNameIgnoreCase() {
        when(teamRepository.findAll()).thenReturn(List.of(
                Team.create("bravo", null),
                Team.create("Alpha", null),
                Team.create("Charlie", null)
        ));

        List<TeamResponse> result = teamService.getAll();

        assertThat(result).extracting(TeamResponse::name)
                .containsExactly("Alpha", "bravo", "Charlie");
    }

    @Test
    void getAll_noTeams_returnsEmptyList() {
        when(teamRepository.findAll()).thenReturn(List.of());

        assertThat(teamService.getAll()).isEmpty();
    }
}
