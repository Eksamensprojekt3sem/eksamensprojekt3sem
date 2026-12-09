package dk.ek.eksamensprojekt.fee;

import dk.ek.eksamensprojekt.common.InvalidInputException;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
class FeeSchedule {

    private static final List<FeeBand> BANDS = List.of(
            new FeeBand(6, 7, 110),
            new FeeBand(8, 17, 185),
            new FeeBand(18, Integer.MAX_VALUE, 235)
    );

    Integer monthlyFeeForAge(int age) {
        if (age < 0) {
            throw new InvalidInputException("Alder kan ikke være negativ.");
        }

        for (FeeBand band : BANDS) {
            if (band.includes(age)) {
                return band.monthlyAmount();
            }
        }
        return null;
    }
}