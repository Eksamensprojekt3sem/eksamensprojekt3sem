package dk.ek.eksamensprojekt.event;

import dk.ek.eksamensprojekt.common.InvalidInputException;
import dk.ek.eksamensprojekt.common.NotFoundException;
import dk.ek.eksamensprojekt.team.TeamApi;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
class EventService implements EventApi {

    private final EventRepository repository;
    private final EventRegistrationService eventRegistrationService;
    private final TeamApi teamApi;

    EventService(EventRepository repository, EventRegistrationService eventRegistrationService, TeamApi teamApi) {
        this.repository = repository;
        this.eventRegistrationService = eventRegistrationService;
        this.teamApi = teamApi;
    }

    @Transactional
    EventResponse create(CreateEventRequest request) {
        if (request.teamId() != null && !teamApi.exists(request.teamId())) {
            throw new InvalidInputException("Holdet findes ikke.");
        }

        Event event = Event.create(request.type(), request.teamId(), request.title(),
                request.startsAt(), request.endsAt(), request.registrationMode(),
                request.description(), request.registrationDeadline());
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

    @Transactional(readOnly = true)
    EventDetailResponse getById(Long id) {
        Event event = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Eventet findes ikke."));

        String teamName = null;
        if (event.getTeamId() != null) {
            teamName = teamApi.getTeam(event.getTeamId()).name();
        }

        return EventDetailResponse.from(event, teamName);
    }

    @Override
    @Transactional(readOnly = true)
    public EventInfo getEvent(Long id) {
        return EventInfo.from(repository.findById(id).orElseThrow(() -> new NotFoundException("Eventet findes ikke.")));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventInfo> getEventsOn(LocalDate date) {
        return repository.findByStartsAtBetweenOrderByStartsAt(date.atStartOfDay(), date.atTime(23, 59, 59)).stream()
                .map(EventInfo::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> getParticipantMemberIds(Long eventId) {
        return eventRegistrationService.getParticipantMemberIds(eventId);
    }
}