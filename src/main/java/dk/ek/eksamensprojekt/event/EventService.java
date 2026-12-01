package dk.ek.eksamensprojekt.event;

import dk.ek.eksamensprojekt.common.InvalidInputException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
class EventService {

    private final EventRepository repository;

    EventService(EventRepository repository) {
        this.repository = repository;
    }

    @Transactional
    EventResponse create(CreateEventRequest request) {
        Event event = Event.create(request.type(), request.teamId(), request.title(),
                request.startsAt(), request.endsAt(), request.registrationMode());
        Event saved = repository.save(event);
        return EventResponse.from(saved);
    }

    @Transactional(readOnly = true)
    List<EventResponse> getByMonth(int year, int month, EventType type, Long teamId) {
        if (month < 1 || month > 12) {
            throw new InvalidInputException("Måneden skal være mellem 1 og 12.");
        }

        LocalDateTime from = LocalDateTime.of(year, month, 1, 0, 0);
        LocalDateTime to = from.plusMonths(1).minusSeconds(1);

        List<Event> events;

        if (type == null && teamId == null) {
            events = repository
                    .findByStartsAtBetweenOrderByStartsAt(from, to);
        } else if (teamId == null) {
            events = repository
                    .findByTypeAndStartsAtBetweenOrderByStartsAt(type, from, to);
        } else if (type == null) {
            events = repository
                    .findByTeamIdAndStartsAtBetweenOrderByStartsAt(teamId, from, to);
        } else {
            events = repository
                    .findByTypeAndTeamIdAndStartsAtBetweenOrderByStartsAt(type, teamId, from, to);
        }

        return events.stream()
                .map(EventResponse::from)
                .toList();
    }
}