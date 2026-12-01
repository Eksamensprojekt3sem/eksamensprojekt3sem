package dk.ek.eksamensprojekt.event;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

interface EventRepository extends JpaRepository<Event, Long> {

    boolean existsByTitleAndStartsAt(String title, LocalDateTime startsAt);
}
