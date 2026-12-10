package dk.ek.eksamensprojekt.member;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

record CreateChildRequest(

        @NotBlank
        @Size(max = Member.NAME_MAX_LENGTH)
        String firstName,

        @NotBlank
        @Size(max = Member.NAME_MAX_LENGTH)
        String lastName,

        @NotNull
        @Past
        LocalDate birthDate,

        @NotBlank
        @Size(max = 255)
        String address,

        @NotBlank
        @Pattern(regexp = "\\d{4}")
        String postalCode,

        @NotBlank
        @Size(max = 255)
        String city,

        @Pattern(regexp = "(\\d{6}-?\\d{4})?")
        String cpr

) {
}
