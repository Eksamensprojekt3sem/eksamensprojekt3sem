package dk.ek.eksamensprojekt.fee;

public interface FeeApi {
    /**
     * Finder det månedlige kontingent for en given alder.
     *
     * @param age medlemmets alder i hele år
     * @return beløbet i hele kroner, eller {@code null} hvis der ikke er en sats for alderen (under 6 år)
     * @throws dk.ek.eksamensprojekt.common.InvalidInputException hvis alderen er negativ
     */
    Integer getMonthlyFee(int age);
}
