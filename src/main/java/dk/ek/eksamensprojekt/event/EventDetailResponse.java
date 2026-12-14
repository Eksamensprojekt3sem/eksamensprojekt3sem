package dk.ek.eksamensprojekt.event;

import java.time.LocalDateTime;

record EventDetailResponse(
        Long id,
        EventType type,
        Long teamId,
        String teamName,
        String title,
        String description,
        LocalDateTime startsAt,
        LocalDateTime endsAt,
        LocalDateTime registrationDeadline,
        RegistrationMode registrationMode
) {

    static EventDetailResponse from(Event event, String teamName) {
        return new EventDetailResponse(event.getId(), event.getType(), event.getTeamId(),
                teamName, event.getTitle(), event.getDescription(), event.getStartsAt(), event.getEndsAt(),
                event.getRegistrationDeadline(), event.getRegistrationMode());
    }

}
