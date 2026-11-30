package dk.ek.eksamensprojekt.account;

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

        @NotNull
        @Past
        LocalDate birthDate,

        @NotBlank
        @Pattern(regexp = "\\d{10}")
        String cpr,

        @NotBlank
        @Size(max = 255)
        String address,

        @NotBlank
        @Pattern(regexp = "\\d{4}")
        String postalCode,

        @NotBlank
        @Size(max = 255)
        String city,

        @NotBlank
        @Email
        @Size(max = 255)
        String email,

        @NotBlank
        @Size(min = 8, max = 72)
        String password,

        @NotNull
        Role role) {

}
