package dk.ek.eksamensprojekt.attendance;

import dk.ek.eksamensprojekt.common.ConflictException;
import dk.ek.eksamensprojekt.common.InvalidInputException;
import dk.ek.eksamensprojekt.common.NotFoundException;
import dk.ek.eksamensprojekt.event.EventApi;
import dk.ek.eksamensprojekt.event.EventInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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

    @InjectMocks
    AttendanceService service;

    private EventInfo event() {
        // type er null, fordi EventType ikke kan ses fra attendance-pakken
        return new EventInfo(EVENT_ID, null, null, "Træning", START, END);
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
}