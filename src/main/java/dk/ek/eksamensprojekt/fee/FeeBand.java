package dk.ek.eksamensprojekt.fee;

record FeeBand(int minAge, int maxAge, int monthlyAmount) {

    boolean includes(int age) {
        return age >= minAge && age <= maxAge;
    }
}
