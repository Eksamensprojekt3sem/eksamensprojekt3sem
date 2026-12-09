package dk.ek.eksamensprojekt.member;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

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
        LocalDate birthday,

        @NotBlank
        @Size(max = 255)
        String city,

        @NotBlank
        @Size(max = 255)

) {
}
