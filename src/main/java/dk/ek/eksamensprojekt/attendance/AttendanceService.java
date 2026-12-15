package dk.ek.eksamensprojekt.attendance;

import dk.ek.eksamensprojekt.common.ConflictException;
import dk.ek.eksamensprojekt.common.InvalidInputException;
import dk.ek.eksamensprojekt.event.EventApi;
import dk.ek.eksamensprojekt.event.EventInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
class AttendanceService {

    private final AttendanceRepository repository;
    private final EventApi eventApi;

    AttendanceService(AttendanceRepository repository, EventApi eventApi) {
        this.repository = repository;
        this.eventApi = eventApi;
    }

    @Transactional
    void checkIn(Long eventId, Long memberId, LocalDateTime now) {
        EventInfo event = eventApi.getEvent(eventId);

        if (!CheckInWindow.isOpen(event.startsAt(), event.endsAt(), now)) {
            throw new InvalidInputException("Check-in er ikke åben.");
        }

        if (!eventApi.getParticipantMemberIds(eventId).contains(memberId)) {
            throw new InvalidInputException("Du er ikke tilmeldt dette event.");
        }

        if (repository.existsByEventIdAndMemberId(eventId, memberId)) {
            throw new ConflictException("Du er allerede tjekket ind.");
        }

        repository.save(Attendance.create(eventId, memberId, now));
    }

}
