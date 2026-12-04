package dk.ek.eksamensprojekt.event;

import dk.ek.eksamensprojekt.common.InvalidInputException;
import dk.ek.eksamensprojekt.team.TeamApi;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    EventRepository repository;

    @Mock
    TeamApi teamApi;

    @InjectMocks
    EventService eventService;

    @Test
    void getByMonthInDecemberStopsOneSecondBeforeJanuary() {
        // Tester at december giver perioden 1. december kl. 00:00 til 31. december kl. 23:59:59,
        // så et event den 1. januar kl. 00:00 ikke kommer med i december

        // Act
        eventService.getByMonth(2026, 12, null, null);

        // Assert
        verify(repository).findByStartsAtBetweenOrderByStartsAt(
                LocalDateTime.of(2026, 12, 1, 0, 0, 0),
                LocalDateTime.of(2026, 12, 31, 23, 59, 59));
    }

    @Test
    void create_withoutTeam_savesAndDoesNotCheckTeam() {
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        EventResponse result = eventService.create(request(null));

        assertThat(result.teamId()).isNull();
        verify(teamApi, never()).exists(anyLong());
    }

    @Test
    void create_knownTeam_saves() {
        when(teamApi.exists(1L)).thenReturn(true);
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        EventResponse result = eventService.create(request(1L));

        assertThat(result.teamId()).isEqualTo(1L);
    }

    @Test
    void create_unknownTeam_throwsAndDoesNotSave() {
        when(teamApi.exists(99L)).thenReturn(false);

        assertThatThrownBy(() -> eventService.create(request(99L)))
                .isInstanceOf(InvalidInputException.class);

        verify(repository, never()).save(any());
    }

    private CreateEventRequest request(Long teamId) {
        return new CreateEventRequest(EventType.TRAINING, teamId, "Træning",
                LocalDateTime.of(2026, 12, 10, 18, 0), null, RegistrationMode.PRE_REGISTERED);
    }
}