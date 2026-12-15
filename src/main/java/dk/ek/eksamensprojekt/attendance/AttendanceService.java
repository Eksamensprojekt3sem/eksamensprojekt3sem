package dk.ek.eksamensprojekt.attendance;

import dk.ek.eksamensprojekt.common.ConflictException;
import dk.ek.eksamensprojekt.common.InvalidInputException;
import dk.ek.eksamensprojekt.event.EventApi;
import dk.ek.eksamensprojekt.event.EventInfo;
import dk.ek.eksamensprojekt.event.EventType;
import dk.ek.eksamensprojekt.member.MemberApi;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
class AttendanceService {

    private final AttendanceRepository repository;
    private final EventApi eventApi;
    private final MemberApi memberApi;

    AttendanceService(AttendanceRepository repository, EventApi eventApi, MemberApi memberApi) {
        this.repository = repository;
        this.eventApi = eventApi;
        this.memberApi = memberApi;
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

    @Transactional(readOnly = true)
    List<CheckInEventResponse> getTodaysEvents(LocalDateTime now) {
        return eventApi.getEventsOn(now.toLocalDate()).stream()
                .filter(e -> e.type() == EventType.TRAINING)
                .map(e -> new CheckInEventResponse(e.id(), e.title(), e.startsAt(), e.endsAt(),
                        CheckInWindow.isOpen(e.startsAt(), e.endsAt(), now)))
                .toList();
    }

    @Transactional(readOnly = true)
    List<CheckInMemberResponse> getMembersToCheckIn(Long eventId, LocalDateTime now) {
        EventInfo event = eventApi.getEvent(eventId);

        if (!CheckInWindow.isOpen(event.startsAt(), event.endsAt(), now)) {
            throw new InvalidInputException("Check-in er ikke åben.");
        }

        List<Long> checkedInIds = repository.findByEventId(eventId).stream()
                .map(Attendance::getMemberId)
                .toList();

        return memberApi.getMembers(eventApi.getParticipantMemberIds(eventId)).stream()
                .map(m -> CheckInMemberResponse.from(m, checkedInIds.contains(m.id())))
                .sorted(Comparator.comparing(CheckInMemberResponse::displayName))
                .toList();
    }
}
