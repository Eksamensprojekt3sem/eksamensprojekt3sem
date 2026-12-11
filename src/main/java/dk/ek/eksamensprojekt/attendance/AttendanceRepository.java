package dk.ek.eksamensprojekt.attendance;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    boolean existsByEventIdAndMemberId(Long eventId, Long memberId);

    List<Attendance> findByEventId(Long eventId);
}
