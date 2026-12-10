package dk.ek.eksamensprojekt.attendance;

import java.time.LocalDateTime;

class CheckInWindow {
    static final int MINUTES_BEFORE_START = 30;
    static final int MINUTES_AFTER_END = 30;

    static boolean isOpen(LocalDateTime startsAt, LocalDateTime endsAt, LocalDateTime now) {
        LocalDateTime end = (endsAt != null) ? endsAt : startsAt;
        LocalDateTime opens = startsAt.minusMinutes(MINUTES_BEFORE_START);
        LocalDateTime closes = end.plusMinutes(MINUTES_AFTER_END);

        return !now.isBefore(opens) && !now.isAfter(closes);
    }
}
