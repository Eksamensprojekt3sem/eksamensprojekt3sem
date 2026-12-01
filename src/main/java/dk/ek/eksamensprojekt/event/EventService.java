package dk.ek.eksamensprojekt.event;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class EventService {

    private final EventRepository eventRepository;

    EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Transactional
    EventResponse create(CreateEventRequest request) {
        Event event = Event.create(request.type(), request.teamId(), request.title(),
                request.startsAt(), request.endsAt(), request.registrationMode());
        Event saved = eventRepository.save(event);
        return EventResponse.from(saved);
    }
}
