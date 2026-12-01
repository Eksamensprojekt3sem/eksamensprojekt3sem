package dk.ek.eksamensprojekt.event;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;

@Component
@Order(3)
class EventInitData implements CommandLineRunner {

    private static final int MONTHS_BACK = 3;
    private static final int MONTHS_AHEAD = 2;

    private final EventRepository eventRepository;

    EventInitData(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        YearMonth thisMonth = YearMonth.now();

        for (int offset = -MONTHS_BACK; offset <= MONTHS_AHEAD; offset++) {
            seedMonth(thisMonth.plusMonths(offset), offset);
        }
    }

    private void seedMonth(YearMonth month, int offset) {
        seed(EventType.TRAINING, null, "Begyndertræning", month, 5, 19, 30, 90, RegistrationMode.PRE_REGISTERED);
        seed(EventType.TRAINING, null, "Træning for øvede", month, 12, 18, 0, 90, RegistrationMode.PRE_REGISTERED);
        seed(EventType.TRAINING, null, "Konkurrencetræning", month, 12, 20, 0, 90, RegistrationMode.PRE_REGISTERED);
        seed(EventType.TRAINING, null, "Fælles træning for hele klubben", month, 26, 11, 0, 120, RegistrationMode.PRE_REGISTERED);

        switch (offset) {
            case -3 -> seed(EventType.TOURNAMENT, null, "Efterårsturnering", month, 14, 9, 0, 420, RegistrationMode.SELF_SIGNUP);
            case -2 -> seed(EventType.GRADING, null, "Bæltegraduering for begyndere", month, 21, 10, 0, 180, RegistrationMode.INSTRUCTOR_SELECTED);
            case -1 -> seed(EventType.GATHERING, null, "Klubaften med pizza", month, 10, 18, 0, null, RegistrationMode.SELF_SIGNUP);
            case 0 -> {
                seed(EventType.GRADING, null, "Bæltegraduering for øvede", month, 19, 10, 0, 180, RegistrationMode.INSTRUCTOR_SELECTED);
                seed(EventType.GATHERING, null, "Julefrokost", month, 19, 18, 0, null, RegistrationMode.SELF_SIGNUP);
            }
            case 1 -> seed(EventType.TOURNAMENT, null, "Vinterturnering", month, 9, 9, 0, 420, RegistrationMode.SELF_SIGNUP);
            case 2 -> seed(EventType.GRADING, null, "Graduering for konkurrenceholdet", month, 20, 10, 0, 180, RegistrationMode.INSTRUCTOR_SELECTED);
            default -> {
            }
        }
    }

    private void seed(EventType type, Long teamId, String title, YearMonth month, int day,
                      int hour, int minute, Integer durationMinutes, RegistrationMode registrationMode) {

        LocalDateTime startsAt = month.atDay(day).atTime(hour, minute);
        LocalDateTime endsAt = durationMinutes == null ? null : startsAt.plusMinutes(durationMinutes);

        if (eventRepository.existsByTitleAndStartsAt(title, startsAt)) {
            return;
        }

        eventRepository.save(Event.create(type, teamId, title, startsAt, endsAt, registrationMode));
    }
}
