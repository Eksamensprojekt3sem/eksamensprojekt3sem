package dk.ek.eksamensprojekt.attendance;

import dk.ek.eksamensprojekt.common.InvalidInputException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AttendanceTest {

    private static final Long EVENT_ID = 1L;
    private static final Long MEMBER_ID = 10L;
    private static final LocalDateTime CHECKED_IN_AT = LocalDateTime.of(2026, 10, 10, 18, 10);

    @Test
    void create_withValues_createsAttendance() {
        Attendance attendance = Attendance.create(EVENT_ID, MEMBER_ID, CHECKED_IN_AT);

        assertThat(attendance).isNotNull();
        assertThat(attendance.getEventId()).isEqualTo(EVENT_ID);
        assertThat(attendance.getMemberId()).isEqualTo(MEMBER_ID);
        assertThat(attendance.getCheckedInAt()).isEqualTo(CHECKED_IN_AT);
    }

    @Test
    void create_withNullEventId_throwsInvalidInputException() {
        assertThatThrownBy(() -> Attendance.create(null, MEMBER_ID, CHECKED_IN_AT))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Vælg et event.");
    }

    @Test
    void create_withNullMemberId_throwsInvalidInputException() {
        assertThatThrownBy(() -> Attendance.create(EVENT_ID, null, CHECKED_IN_AT))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Vælg et medlem.");
    }

    @Test
    void create_withNullCheckedInAt_throwsInvalidInputException() {
        assertThatThrownBy(() -> Attendance.create(EVENT_ID, MEMBER_ID, null))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Tidspunktet for indtjekning mangler.");
    }
}
