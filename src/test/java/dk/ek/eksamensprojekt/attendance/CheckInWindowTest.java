package dk.ek.eksamensprojekt.attendance;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class CheckInWindowTest {

    private static final LocalDateTime START = LocalDateTime.of(2026, 12, 10, 18, 0);
    private static final LocalDateTime END = LocalDateTime.of(2026, 12, 10, 19, 30);


    @Test
    void isOpen_31MinutesBeforeStart_returnsFalse() {
        assertThat(CheckInWindow.isOpen(START, END, START.minusMinutes(31))).isFalse();
    }

    @Test
    void isOpen_30MinutesBeforeStart_returnsTrue() {
        assertThat(CheckInWindow.isOpen(START, END, START.minusMinutes(30))).isTrue();
    }

    @Test
    void isOpen_atStart_returnsTrue() {
        assertThat(CheckInWindow.isOpen(START, END, START)).isTrue();
    }

    @Test
    void isOpen_atEnd_returnsTrue() {
        assertThat(CheckInWindow.isOpen(START, END, END)).isTrue();
    }

    @Test
    void isOpen_30MinutesAfterEnd_returnsTrue() {
        assertThat(CheckInWindow.isOpen(START, END, END.plusMinutes(30))).isTrue();
    }

    @Test
    void isOpen_31MinutesAfterEnd_returnsFalse() {
        assertThat(CheckInWindow.isOpen(START, END, END.plusMinutes(31))).isFalse();
    }

    @Test
    void isOpen_noEndTime_30MinutesAfterStart_returnsTrue() {
        assertThat(CheckInWindow.isOpen(START, null, START.plusMinutes(30))).isTrue();
    }

    @Test
    void isOpen_noEndTime_31MinutesAfterStart_returnsFalse() {
        assertThat(CheckInWindow.isOpen(START, null, START.plusMinutes(31))).isFalse();
    }

}
