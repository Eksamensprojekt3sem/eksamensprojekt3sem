package dk.ek.eksamensprojekt.grading;

import dk.ek.eksamensprojekt.member.BeltGrade;

import java.time.LocalDate;

record GradingResponse(
        Long id,
        BeltGrade grade,
        LocalDate gradedOn,
        GradingResult result,
        String comment
) {

    static GradingResponse from(Grading grading) {
        return new GradingResponse(
                grading.getId(),
                grading.getGrade(),
                grading.getGradedOn(),
                grading.getResult(),
                grading.getComment()
        );
    }
}
