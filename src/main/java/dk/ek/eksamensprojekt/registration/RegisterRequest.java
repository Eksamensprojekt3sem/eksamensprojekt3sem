package dk.ek.eksamensprojekt.registration;

import dk.ek.eksamensprojekt.account.Role;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

record RegisterRequest(

        @NotBlank
        @Size(max = 255)
        String firstName,

        @NotBlank
        @Size(max = 255)
        String lastName,

        @NotBlank
        @Email
        @Size(max = 255)
        String email,

        @NotBlank
        @Size(min = 8, max = 72)
        String password,

        @NotNull
        Role role,

        @Valid
        MemberDetails member) {

    record MemberDetails(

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

            // Valgfri: tom eller 10 cifre, med eller uden bindestreg
            @Pattern(regexp = "(\\d{6}-?\\d{4})?")
            String cpr) {
    }
}
