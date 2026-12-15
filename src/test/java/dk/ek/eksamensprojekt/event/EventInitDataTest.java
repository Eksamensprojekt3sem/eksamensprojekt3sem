package dk.ek.eksamensprojekt.event;

import dk.ek.eksamensprojekt.team.TeamApi;
import dk.ek.eksamensprojekt.team.TeamInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class EventInitDataTest {

    private EventRepository eventRepository;
    private TeamApi teamApi;
    private EventInitData initData;

    @BeforeEach
    void setUp() {
        eventRepository = mock(EventRepository.class);
        teamApi = mock(TeamApi.class);

        TeamInfo beginnerTeam = mock(TeamInfo.class);
        when(beginnerTeam.id()).thenReturn(1L);
        when(beginnerTeam.name()).thenReturn("Begynderhold");

        TeamInfo advancedTeam = mock(TeamInfo.class);
        when(advancedTeam.id()).thenReturn(2L);
        when(advancedTeam.name()).thenReturn("Øvede");

        when(teamApi.getAllTeams())
                .thenReturn(List.of(beginnerTeam, advancedTeam));

        initData = new EventInitData(eventRepository, teamApi);
    }

    @Test
    void run_createsCheckInTrainingToday() {
        // Arrange
        LocalDate today = LocalDate.now();

        // Act
        initData.run();

        // Assert
        ArgumentCaptor<Event> captor =
                ArgumentCaptor.forClass(Event.class);

        verify(eventRepository, atLeastOnce())
                .save(captor.capture());

        assertThat(captor.getAllValues())
                .filteredOn(event ->
                        event.getTitle().equals("Check-in træning"))
                .singleElement()
                .satisfies(event -> {
                    assertThat(event.getType())
                            .isEqualTo(EventType.TRAINING);

                    assertThat(event.getTeamId())
                            .isEqualTo(2L);

                    assertThat(event.getStartsAt())
                            .isEqualTo(today.atTime(17, 0));

                    assertThat(event.getEndsAt())
                            .isEqualTo(today.atTime(18, 30));

                    assertThat(event.getRegistrationMode())
                            .isEqualTo(RegistrationMode.PRE_REGISTERED);
                });
    }

    @Test
    void runWithExistingCheckInTraining_skipsDuplicate() {
        // Arrange
        LocalDate today = LocalDate.now();

        when(eventRepository.existsByTitleAndStartsAt(
                "Check-in træning", today.atTime(17, 0)))
                .thenReturn(true);

        // Act
        initData.run();

        // Assert
        verify(eventRepository, never()).save(
                argThat(event ->
                        event.getTitle().equals("Check-in træning")));
    }
}
