package dk.ek.eksamensprojekt.event;

import java.time.LocalDateTime;

public record EventInfo(Long id,
                        EventType type,
                        Long teamId,
                        String title,
                        LocalDateTime startsAt,
                        LocalDateTime endsAt) {

    static EventInfo from(Event event) {
        return new EventInfo(event.getId(), event.getType(),
                event.getTeamId(), event.getTitle(), event.getStartsAt(), event.getEndsAt());
    }
}
