package dk.ek.eksamensprojekt.event;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

interface EventRepository extends JpaRepository<Event, Long> {

    // Findes der allerede et event med denne titel og dette starttidspunkt?
    boolean existsByTitleAndStartsAt(String title, LocalDateTime startsAt);

    // Find events hvor startsAt er mellem from og to (begge inklusive), sorteret efter startsAt
    List<Event> findByStartsAtBetweenOrderByStartsAt(LocalDateTime from, LocalDateTime to);

    // Find events hvor type er lig med type og startsAt er mellem from og to, sorteret efter startsAt
    List<Event> findByTypeAndStartsAtBetweenOrderByStartsAt(EventType type, LocalDateTime from, LocalDateTime to);

    // Find events hvor teamId er lig med teamId og startsAt er mellem from og to, sorteret efter startsAt
    List<Event> findByTeamIdAndStartsAtBetweenOrderByStartsAt(Long teamId, LocalDateTime from, LocalDateTime to);

    // Find events hvor type er lig med type, teamId er lig med teamId og startsAt er mellem from og to, sorteret efter startsAt
    List<Event> findByTypeAndTeamIdAndStartsAtBetweenOrderByStartsAt(EventType type, Long teamId, LocalDateTime from, LocalDateTime to);

}
