package dk.ek.eksamensprojekt.grading;

import dk.ek.eksamensprojekt.member.BeltGrade;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

record CreateGradingRequest(

        @NotNull
        BeltGrade grade,

        @NotNull
        LocalDate gradedOn,

        @NotNull
        GradingResult result,

        @Size(max = Grading.COMMENT_MAX_LENGTH)
        String comment


) {
}
