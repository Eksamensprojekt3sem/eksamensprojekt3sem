package dk.ek.eksamensprojekt.fee;

import org.springframework.stereotype.Service;

@Service
class FeeService implements FeeApi {

    private final FeeSchedule feeSchedule;

    FeeService(FeeSchedule feeSchedule) {
        this.feeSchedule = feeSchedule;
    }

    @Override
    public Integer getMonthlyFee(int age) {
        return feeSchedule.monthlyFeeForAge(age);
    }
}
