package dk.ek.eksamensprojekt.event;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class EventRegistrationRepositoryTest {

    @Autowired
    private EventRegistrationRepository repository;

    @Test
    void findByEventId_returnsOnlyRegistrationsForThatEvent() {
        repository.save(EventRegistration.create(1L, 10L));
        repository.save(EventRegistration.create(1L, 20L));
        repository.save(EventRegistration.create(2L, 10L));

        List<EventRegistration> result = repository.findByEventId(1L);

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(e -> e.getEventId().equals(1L)));
    }

    @Test
    void findByEventId_whenNoRegistrations_returnsEmptyList() {
        repository.save(EventRegistration.create(2L, 10L));

        List<EventRegistration> result = repository.findByEventId(1L);

        assertTrue(result.isEmpty());
    }

    @Test
    void findByEventIdAndMemberId_whenRegistrationExists_returnsRegistration() {
        repository.save(EventRegistration.create(1L, 10L));

        Optional<EventRegistration> result = repository.findByEventIdAndMemberId(1L, 10L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getEventId());
        assertEquals(10L, result.get().getMemberId());
    }

    @Test
    void findByEventIdAndMemberId_whenNoRegistration_returnsEmpty() {
        Optional<EventRegistration> result = repository.findByEventIdAndMemberId(1L, 10L);

        assertTrue(result.isEmpty());
    }

    @Test
    void findByEventIdAndMemberId_whenOtherMemberRegistered_returnsEmpty() {
        repository.save(EventRegistration.create(1L, 10L));

        Optional<EventRegistration> result = repository.findByEventIdAndMemberId(1L, 20L);

        assertTrue(result.isEmpty());
    }

    @Test
    void findByEventIdAndMemberId_whenOtherEventForSameMember_returnsEmpty() {
        repository.save(EventRegistration.create(1L, 10L));

        Optional<EventRegistration> result = repository.findByEventIdAndMemberId(2L, 10L);

        assertTrue(result.isEmpty());
    }

    @Test
    void findByEventIdAndMemberIdIn_returnsOnlyRegistrationsForGivenMembers() {
        repository.save(EventRegistration.create(1L, 10L));
        repository.save(EventRegistration.create(1L, 20L));
        repository.save(EventRegistration.create(1L, 30L));

        List<EventRegistration> result =
                repository.findByEventIdAndMemberIdIn(1L, List.of(10L, 20L));

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(e -> e.getEventId().equals(1L)));
        assertTrue(result.stream().noneMatch(e -> e.getMemberId().equals(30L)));
    }

    @Test
    void findByEventIdAndMemberIdIn_ignoresOtherEvents() {
        repository.save(EventRegistration.create(1L, 10L));
        repository.save(EventRegistration.create(2L, 10L));

        List<EventRegistration> result =
                repository.findByEventIdAndMemberIdIn(1L, List.of(10L));

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getEventId());
    }

    @Test
    void findByEventIdAndMemberIdIn_whenNoMatches_returnsEmptyList() {
        repository.save(EventRegistration.create(1L, 10L));

        List<EventRegistration> result =
                repository.findByEventIdAndMemberIdIn(1L, List.of(20L, 30L));

        assertTrue(result.isEmpty());
    }

    @Test
    void save_sameEventAndMemberTwice_throwsDataIntegrityViolationException() {
        repository.saveAndFlush(EventRegistration.create(1L, 10L));

        assertThrows(DataIntegrityViolationException.class,
                () -> repository.saveAndFlush(EventRegistration.create(1L, 10L)));
    }

    @Test
    void save_sameMemberOnDifferentEvents_isAllowed() {
        repository.saveAndFlush(EventRegistration.create(1L, 10L));
        repository.saveAndFlush(EventRegistration.create(2L, 10L));

        assertEquals(2, repository.count());
    }
}