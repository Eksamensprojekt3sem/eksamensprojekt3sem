package dk.ek.eksamensprojekt.attendance;

import java.time.LocalDateTime;

record CheckInEventResponse(Long id, String title, LocalDateTime startsAt, LocalDateTime endsAt, boolean open) {
}
