package dk.ek.eksamensprojekt.member;

import java.time.LocalDate;

public record NewMember(String firstName, String lastName, LocalDate birthDate,
                        String address, String postalCode, String city, String cpr) {
}
