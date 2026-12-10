package dk.ek.eksamensprojekt.fee;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FeeServiceTest {

    private final FeeService feeService = new FeeService(new FeeSchedule());

    @Test
    void getMonthlyFee_returnsAmountFromSchedule() {
        assertThat(feeService.getMonthlyFee(10)).isEqualTo(185);
    }

    @Test
    void getMonthlyFee_returnsNullUnder6() {
        assertThat(feeService.getMonthlyFee(4)).isNull();
    }
}