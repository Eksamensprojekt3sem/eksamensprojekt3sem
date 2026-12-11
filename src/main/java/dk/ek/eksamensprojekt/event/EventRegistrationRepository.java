package dk.ek.eksamensprojekt.event;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

interface EventRegistrationRepository extends JpaRepository<EventRegistration, Long> {
    List<EventRegistration> findByEventId(Long eventId);

    Optional<EventRegistration> findByEventIdAndMemberId(Long eventId, Long memberId);

    List<EventRegistration> findByEventIdAndMemberIdIn(Long eventId, Collection<Long> memberIds);
}
