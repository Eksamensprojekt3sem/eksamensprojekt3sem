package dk.ek.eksamensprojekt.fee;

import dk.ek.eksamensprojekt.common.InvalidInputException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FeeScheduleTest {

    private final FeeSchedule feeSchedule = new  FeeSchedule();

    @Test
    void under6_hasNoFee() {
        assertThat(feeSchedule.monthlyFeeForAge(5)).isNull();
    }

    @Test
    void age6to7_pays110() {
        assertThat(feeSchedule.monthlyFeeForAge(6)).isEqualTo(110);
        assertThat(feeSchedule.monthlyFeeForAge(7)).isEqualTo(110);
    }

    @Test
    void age8to17_pays185() {
        assertThat(feeSchedule.monthlyFeeForAge(8)).isEqualTo(185);
        assertThat(feeSchedule.monthlyFeeForAge(17)).isEqualTo(185);
    }

    @Test
    void age18andUp_pays235() {
        assertThat(feeSchedule.monthlyFeeForAge(18)).isEqualTo(235);
        assertThat(feeSchedule.monthlyFeeForAge(99)).isEqualTo(235);
    }

    @Test
    void negativeAge_throws() {
        assertThatThrownBy(() -> feeSchedule.monthlyFeeForAge(-1))
                .isInstanceOf(InvalidInputException.class);
    }
}
