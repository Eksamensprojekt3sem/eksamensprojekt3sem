package dk.ek.eksamensprojekt.event;

import dk.ek.eksamensprojekt.common.InvalidInputException;
import dk.ek.eksamensprojekt.common.NotFoundException;
import dk.ek.eksamensprojekt.team.TeamApi;
import dk.ek.eksamensprojekt.team.TeamInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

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

    @Test
    void getEvent_existingId_returnsEventInfo() {
        when(repository.findById(1L)).thenReturn(Optional.of(
                Event.create(EventType.TRAINING, null, "TestTræning",
                        LocalDateTime.of(2026, 12, 9, 18, 0),
                        LocalDateTime.of(2026, 12, 9, 19, 0),
                        RegistrationMode.SELF_SIGNUP, null, null)));


        EventInfo result = eventService.getEvent(1L);


        assertThat(result.type()).isEqualTo(EventType.TRAINING);
        assertThat(result.teamId()).isNull();
        assertThat(result.title()).isEqualTo("TestTræning");
        assertThat(result.startsAt()).isEqualTo(LocalDateTime.of(2026, 12, 9, 18, 0));
        assertThat(result.endsAt()).isEqualTo(LocalDateTime.of(2026, 12, 9, 19, 0));
    }

    @Test
    void getEvent_missingId_throwsNotFound() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> eventService.getEvent(999L))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Eventet findes ikke.");
    }

    @Test
    void getEventsOn_twoEventsSameDay_returnsBoth() {
        LocalDate date = LocalDate.of(2026, 12, 9);
        Event morning = Event.create(EventType.TRAINING, null, "Morgentræning",
                LocalDateTime.of(2026, 12, 9, 9, 0),
                LocalDateTime.of(2026, 12, 9, 10, 0),
                RegistrationMode.SELF_SIGNUP, null, null);
        Event evening = Event.create(EventType.TRAINING, null, "Aftentræning",
                LocalDateTime.of(2026, 12, 9, 18, 0),
                LocalDateTime.of(2026, 12, 9, 19, 0),
                RegistrationMode.SELF_SIGNUP, null, null);

        when(repository.findByStartsAtBetweenOrderByStartsAt(
                date.atStartOfDay(), date.atTime(23, 59, 59)))
                .thenReturn(List.of(morning, evening));


        List<EventInfo> result = eventService.getEventsOn(date);


        assertThat(result).hasSize(2);
        assertThat(result).extracting(EventInfo::title)
                .containsExactly("Morgentræning", "Aftentræning");
    }

    @Test
    void getEventsOn_anyDate_queriesWholeDay() {
        LocalDate date = LocalDate.of(2026, 12, 9);
        ArgumentCaptor<LocalDateTime> from = ArgumentCaptor.forClass(LocalDateTime.class);
        ArgumentCaptor<LocalDateTime> to = ArgumentCaptor.forClass(LocalDateTime.class);

        eventService.getEventsOn(date);

        verify(repository).findByStartsAtBetweenOrderByStartsAt(from.capture(), to.capture());
        assertThat(from.getValue()).isEqualTo(date.atStartOfDay());
        assertThat(to.getValue()).isEqualTo(date.atTime(23, 59, 59));
    }

    @Test
    void getEventsOn_noEvents_returnsEmptyList() {
        LocalDate date = LocalDate.of(2026, 12, 9);

        when(repository.findByStartsAtBetweenOrderByStartsAt(
                date.atStartOfDay(), date.atTime(23, 59, 59)))
                .thenReturn(List.of());

        List<EventInfo> result = eventService.getEventsOn(date);

        assertThat(result).isEmpty();
    }

    @Test
    void getEvent_nullEndsAtAndTeamId_returnsNullFields() {
        Event event = Event.create(EventType.TRAINING, null, "TestTræning",
                LocalDateTime.of(2026, 12, 9, 18, 0),
                null,
                RegistrationMode.SELF_SIGNUP, null, null);

        when(repository.findById(1L)).thenReturn(Optional.of(event));

        EventInfo result = eventService.getEvent(1L);

        assertThat(result.teamId()).isNull();
        assertThat(result.endsAt()).isNull();
        assertThat(result.title()).isEqualTo("TestTræning");
    }

    @Test
    void getById_withoutTeam_teamNameisNull() {
        Event event = Event.create(EventType.TRAINING, null, "TestTræning",
                LocalDateTime.of(2026, 12, 9, 18, 0),
                null,
                RegistrationMode.SELF_SIGNUP, null, null);

        when(repository.findById(1L)).thenReturn(Optional.of(event));

        EventDetailResponse result = eventService.getById(1L);

        assertThat(result.teamName()).isNull();
        verify(teamApi, never()).getTeam(anyLong());
    }

    @Test
    void getById_withTeam_returnsTeamName() {
        Event event = Event.create(EventType.TRAINING, 2L, "TestTræning",
                LocalDateTime.of(2026, 12, 9, 18, 0),
                null,
                RegistrationMode.SELF_SIGNUP, null, null);

        when(repository.findById(1L)).thenReturn(Optional.of(event));

        when(teamApi.getTeam(2L)).thenReturn(new TeamInfo(2L, "Begynderhold"));

        EventDetailResponse result = eventService.getById(1L);

        assertThat(result.teamName()).isEqualTo("Begynderhold");
    }

    @Test
    void getById_missingId_throwsNotFound() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> eventService.getById(999L))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Eventet findes ikke.");
    }

    @Test
    void create_passesDescriptionAndDeadline() {
        // EventResponse viser ikke beskrivelse og frist, så vi tjekker i stedet
        // det Event, der bliver sendt til repository.save(...)
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        CreateEventRequest request = new CreateEventRequest(EventType.TRAINING, null, "Træning",
                LocalDateTime.of(2026, 12, 10, 18, 0), null,
                RegistrationMode.SELF_SIGNUP, "Husk vandflaske", LocalDateTime.of(2026, 12, 9, 12, 0));
        // Griber det Event, som save bliver kaldt med
        ArgumentCaptor<Event> saved = ArgumentCaptor.forClass(Event.class);

        eventService.create(request);

        verify(repository).save(saved.capture());
        assertThat(saved.getValue().getDescription()).isEqualTo("Husk vandflaske");
        assertThat(saved.getValue().getRegistrationDeadline()).isEqualTo(LocalDateTime.of(2026, 12, 9, 12, 0));
    }

    private CreateEventRequest request(Long teamId) {
        return new CreateEventRequest(EventType.TRAINING, teamId, "Træning",
                LocalDateTime.of(2026, 12, 10, 18, 0), null, RegistrationMode.PRE_REGISTERED, null, null);
    }
}