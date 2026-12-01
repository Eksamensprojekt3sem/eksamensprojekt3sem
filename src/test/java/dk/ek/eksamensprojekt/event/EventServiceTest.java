package dk.ek.eksamensprojekt.event;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    EventRepository repository;

    @InjectMocks
    EventService eventService;

    @Test
    void getByMonthInDecemberStopsOneSecondBeforeJanuary() {
        // Tester at december giver perioden 1. december kl. 00:00 til 31. december kl. 23:59:59,
        // så et event den 1. januar kl. 00:00 ikke kommer med i december

        // Act
        eventService.getByMonth(2026, 12, null, null);

        // Assert
        verify(repository).findByStartsAtBetweenOrderByStartsAt(
                LocalDateTime.of(2026, 12, 1, 0, 0, 0),
                LocalDateTime.of(2026, 12, 31, 23, 59, 59));
    }
}