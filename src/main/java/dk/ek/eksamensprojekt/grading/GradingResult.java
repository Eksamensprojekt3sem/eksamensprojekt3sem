package dk.ek.eksamensprojekt.grading;

enum GradingResult {
    PASSED,
    PASSED_KALI,
    FAILED;

    boolean promotes() {
        return this == PASSED || this == PASSED_KALI;
    }
}
