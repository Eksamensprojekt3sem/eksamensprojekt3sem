package dk.ek.eksamensprojekt.event;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@Order(3)
class EventInitData implements CommandLineRunner {

    private final EventRepository eventRepository;

    EventInitData(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {

        long count = eventRepository.count();

        if (count > 0) {
            return;
        }

        testData(EventType.TRAINING, null, "Begyndere", LocalDateTime.of(2026, 12, 15, 19, 30),
                LocalDateTime.of(2026, 12, 15, 21, 0), RegistrationMode.PRE_REGISTERED);
        testData(EventType.GRADING, null, "Bæltegraduering for begyndere",
                LocalDateTime.of(2026, 12, 19, 10, 0),
                LocalDateTime.of(2026, 12, 19, 13, 0), RegistrationMode.INSTRUCTOR_SELECTED);
        testData(EventType.TOURNAMENT, null, "Juleturnering",
                LocalDateTime.of(2027, 1, 9, 9, 0),
                LocalDateTime.of(2027, 1, 9, 16, 0), RegistrationMode.SELF_SIGNUP);
        testData(EventType.GATHERING, null, "Nytårskomsammen",
                LocalDateTime.of(2027, 1, 15, 18, 0),
                null, RegistrationMode.SELF_SIGNUP);
    }

    private void testData(EventType type, Long teamId,
                          String title, LocalDateTime startsAt,
                          LocalDateTime endsAt, RegistrationMode registrationMode) {

        Event event = Event.create(type, teamId, title, startsAt,
                endsAt, registrationMode);
        eventRepository.save(event);
    }
}
