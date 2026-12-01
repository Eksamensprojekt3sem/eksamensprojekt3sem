package dk.ek.eksamensprojekt.event;

import java.time.LocalDateTime;

record EventResponse(
        Long id,
        EventType type,
        Long teamId,
        String title,
        LocalDateTime startsAt,
        LocalDateTime endsAt,
        RegistrationMode registrationMode
) {

    static EventResponse from(Event event) {
        return new EventResponse(event.getId(), event.getType(), event.getTeamId(),
                event.getTitle(), event.getStartsAt(), event.getEndsAt(), event.getRegistrationMode());
    }
}
