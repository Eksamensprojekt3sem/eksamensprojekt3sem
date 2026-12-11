package dk.ek.eksamensprojekt.attendance;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class AttendanceRepositoryTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 11, 10, 0);

    @Autowired
    private AttendanceRepository repository;

    @Test
    void existsByEventIdAndMemberId_whenAttendanceExists_returnsTrue() {
        repository.save(Attendance.create(1L, 10L, NOW));

        assertTrue(repository.existsByEventIdAndMemberId(1L, 10L));
    }

    @Test
    void existsByEventIdAndMemberId_whenNoAttendance_returnsFalse() {
        assertFalse(repository.existsByEventIdAndMemberId(1L, 10L));
    }

    @Test
    void existsByEventIdAndMemberId_whenOtherMemberCheckedIn_returnsFalse() {
        repository.save(Attendance.create(1L, 10L, NOW));

        assertFalse(repository.existsByEventIdAndMemberId(1L, 20L));
    }

    @Test
    void existsByEventIdAndMemberId_whenOtherEventForSameMember_returnsFalse() {
        repository.save(Attendance.create(2L, 10L, NOW));

        assertFalse(repository.existsByEventIdAndMemberId(1L, 10L));
    }

    @Test
    void findByEventId_returnsOnlyAttendancesForThatEvent() {
        repository.save(Attendance.create(1L, 10L, NOW));
        repository.save(Attendance.create(1L, 20L, NOW));
        repository.save(Attendance.create(2L, 10L, NOW));

        List<Attendance> result = repository.findByEventId(1L);

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(a -> a.getEventId().equals(1L)));
    }

    @Test
    void findByEventId_whenNoAttendances_returnsEmptyList() {
        List<Attendance> result = repository.findByEventId(1L);

        assertTrue(result.isEmpty());
    }

    @Test
    void save_sameEventAndMemberTwice_throwsDataIntegrityViolationException() {
        repository.saveAndFlush(Attendance.create(1L, 10L, NOW));

        assertThrows(DataIntegrityViolationException.class,
                () -> repository.saveAndFlush(Attendance.create(1L, 10L, NOW)));
    }

    @Test
    void save_sameMemberOnDifferentEvents_isAllowed() {
        repository.saveAndFlush(Attendance.create(1L, 10L, NOW));
        repository.saveAndFlush(Attendance.create(2L, 10L, NOW));

        assertEquals(2, repository.count());
    }
}
