package dk.ek.eksamensprojekt.attendance;

import dk.ek.eksamensprojekt.common.ConflictException;
import dk.ek.eksamensprojekt.common.InvalidInputException;
import dk.ek.eksamensprojekt.common.NotFoundException;
import dk.ek.eksamensprojekt.event.EventApi;
import dk.ek.eksamensprojekt.event.EventInfo;
import dk.ek.eksamensprojekt.member.MemberApi;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import dk.ek.eksamensprojekt.event.EventType;
import dk.ek.eksamensprojekt.member.BeltGrade;
import dk.ek.eksamensprojekt.member.MemberInfo;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.Mockito.verifyNoInteractions;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceTest {

    private static final Long EVENT_ID = 1L;
    private static final Long MEMBER_ID = 5L;
    private static final LocalDateTime START = LocalDateTime.of(2026, 12, 10, 18, 0);
    private static final LocalDateTime END = LocalDateTime.of(2026, 12, 10, 19, 30);

    @Mock
    AttendanceRepository repository;

    @Mock
    EventApi eventApi;

    @Mock
    MemberApi memberApi;

    @InjectMocks
    AttendanceService service;

    private EventInfo event() {
        return new EventInfo(EVENT_ID, EventType.TRAINING, null, "Træning", START, END);
    }

    private EventInfo training(Long id, LocalDateTime startsAt, LocalDateTime endsAt) {
        return new EventInfo(id, EventType.TRAINING, null, "Træning", startsAt, endsAt);
    }

    private MemberInfo memberInfo(Long id, String firstName, String lastName, BeltGrade beltGrade) {
        return new MemberInfo(id, firstName, lastName, beltGrade, 20);
    }

    @Test
    void checkIn_validRequest_savesAttendance() {
        when(eventApi.getEvent(EVENT_ID)).thenReturn(event());
        when(eventApi.getParticipantMemberIds(EVENT_ID)).thenReturn(List.of(MEMBER_ID));
        when(repository.existsByEventIdAndMemberId(EVENT_ID, MEMBER_ID)).thenReturn(false);


        service.checkIn(EVENT_ID, MEMBER_ID, START);


        ArgumentCaptor<Attendance> captor = ArgumentCaptor.forClass(Attendance.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getEventId()).isEqualTo(EVENT_ID);
        assertThat(captor.getValue().getMemberId()).isEqualTo(MEMBER_ID);
        assertThat(captor.getValue().getCheckedInAt()).isEqualTo(START);
    }

    @Test
    void checkIn_beforeWindowOpens_throwsInvalidInputException() {
        when(eventApi.getEvent(EVENT_ID)).thenReturn(event());


        assertThatThrownBy(() -> service.checkIn(EVENT_ID, MEMBER_ID, START.minusMinutes(31)))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Check-in er ikke åben.");


        verify(repository, never()).save(any());
    }

    @Test
    void checkIn_afterWindowCloses_throwsInvalidInputException() {
        when(eventApi.getEvent(EVENT_ID)).thenReturn(event());


        assertThatThrownBy(() -> service.checkIn(EVENT_ID, MEMBER_ID, END.plusMinutes(31)))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Check-in er ikke åben.");


        verify(repository, never()).save(any());
    }

    @Test
    void checkIn_memberNotRegistered_throwsInvalidInputException() {
        when(eventApi.getEvent(EVENT_ID)).thenReturn(event());
        when(eventApi.getParticipantMemberIds(EVENT_ID)).thenReturn(List.of(6L));

        assertThatThrownBy(() -> service.checkIn(EVENT_ID, MEMBER_ID, START))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Du er ikke tilmeldt dette event.");

        verify(repository, never()).save(any());
    }

    @Test
    void checkIn_alreadyCheckedIn_throwsConflictException() {
        when(eventApi.getEvent(EVENT_ID)).thenReturn(event());
        when(eventApi.getParticipantMemberIds(EVENT_ID)).thenReturn(List.of(MEMBER_ID));
        when(repository.existsByEventIdAndMemberId(EVENT_ID, MEMBER_ID)).thenReturn(true);


        assertThatThrownBy(() -> service.checkIn(EVENT_ID, MEMBER_ID, START))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Du er allerede tjekket ind.");


        verify(repository, never()).save(any());
    }

    @Test
    void checkIn_unknownEvent_throwsNotFoundException() {
        when(eventApi.getEvent(EVENT_ID)).thenThrow(new NotFoundException("Eventet findes ikke."));

        assertThatThrownBy(() -> service.checkIn(EVENT_ID, MEMBER_ID, START))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Eventet findes ikke.");

        verify(repository, never()).save(any());
    }

    @Test
    void getTodaysEvents_noEventsToday_returnsEmptyList() {
        when(eventApi.getEventsOn(LocalDate.of(2026, 12, 10))).thenReturn(List.of());

        List<CheckInEventResponse> result = service.getTodaysEvents(START);

        assertThat(result).isEmpty();
    }

    @Test
    void getTodaysEvents_twoTrainings_marksWhichAreOpen() {
        EventInfo morning = training(2L, LocalDateTime.of(2026, 12, 10, 10, 0), LocalDateTime.of(2026, 12, 10, 11, 0));
        EventInfo evening = training(1L, START, END);
        when(eventApi.getEventsOn(LocalDate.of(2026, 12, 10))).thenReturn(List.of(morning, evening));

        List<CheckInEventResponse> result = service.getTodaysEvents(START);

        assertThat(result).extracting(CheckInEventResponse::id, CheckInEventResponse::open)
                .containsExactly(tuple(2L, false), tuple(1L, true));
    }

    @Test
    void getTodaysEvents_nonTrainingEvent_isNotIncluded() {
        EventInfo gathering = new EventInfo(3L, EventType.GATHERING, null, "Julefrokost", START, END);
        when(eventApi.getEventsOn(LocalDate.of(2026, 12, 10))).thenReturn(List.of(training(1L, START, END), gathering));

        List<CheckInEventResponse> result = service.getTodaysEvents(START);

        assertThat(result).extracting(CheckInEventResponse::id).containsExactly(1L);
    }

    @Test
    void getMembersToCheckIn_noParticipants_returnsEmptyList() {
        when(eventApi.getEvent(EVENT_ID)).thenReturn(event());
        when(eventApi.getParticipantMemberIds(EVENT_ID)).thenReturn(List.of());

        List<CheckInMemberResponse> result = service.getMembersToCheckIn(EVENT_ID, START);

        assertThat(result).isEmpty();
    }

    @Test
    void getMembersToCheckIn_someCheckedIn_marksThemAndSortsByName() {
        when(eventApi.getEvent(EVENT_ID)).thenReturn(event());
        when(eventApi.getParticipantMemberIds(EVENT_ID)).thenReturn(List.of(5L, 6L));
        when(repository.findByEventId(EVENT_ID)).thenReturn(List.of(Attendance.create(EVENT_ID, 6L, START)));
        when(memberApi.getMembers(List.of(5L, 6L))).thenReturn(List.of(
                memberInfo(6L, "Peter", "Jensen", BeltGrade.KYU_5),
                memberInfo(5L, "Anna", "Jensen", BeltGrade.KYU_10)));

        List<CheckInMemberResponse> result = service.getMembersToCheckIn(EVENT_ID, START);

        assertThat(result).extracting(CheckInMemberResponse::displayName, CheckInMemberResponse::beltGrade, CheckInMemberResponse::checkedIn)
                .containsExactly(
                        tuple("Anna J.", BeltGrade.KYU_10, false),
                        tuple("Peter J.", BeltGrade.KYU_5, true));
    }

    @Test
    void getMembersToCheckIn_windowClosed_throwsInvalidInputException() {
        when(eventApi.getEvent(EVENT_ID)).thenReturn(event());

        assertThatThrownBy(() -> service.getMembersToCheckIn(EVENT_ID, START.minusMinutes(31)))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Check-in er ikke åben.");

        verifyNoInteractions(repository, memberApi);
    }
}