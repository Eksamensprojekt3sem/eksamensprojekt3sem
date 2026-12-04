package dk.ek.eksamensprojekt.grading;

import dk.ek.eksamensprojekt.common.InvalidInputException;
import dk.ek.eksamensprojekt.member.BeltGrade;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class GradingTest {

    private static final Long MEMBER_ID = 1L;
    private static final BeltGrade GRADE = BeltGrade.KYU_5;
    private static final LocalDate GRADED_ON = LocalDate.of(2026, 6, 15);
    private static final GradingResult RESULT = GradingResult.PASSED;

    @Test
    void createsValidGrading() {
        Grading grading = Grading.create(
                MEMBER_ID, GRADE, GRADED_ON, RESULT, "God graduering"
        );

        assertAll(
                () -> assertEquals(MEMBER_ID, grading.getMemberId()),
                () -> assertEquals(GRADE, grading.getGrade()),
                () -> assertEquals(GRADED_ON, grading.getGradedOn()),
                () -> assertEquals(RESULT, grading.getResult()),
                () -> assertEquals("God graduering", grading.getComment())
        );
    }

    @Test
    void rejectsMissingMemberId() {
        assertThrows(InvalidInputException.class, () ->
                Grading.create(null, GRADE, GRADED_ON, RESULT, null)
        );
    }

    @Test
    void rejectsMissingGrade() {
        assertThrows(InvalidInputException.class, () ->
                Grading.create(MEMBER_ID, null, GRADED_ON, RESULT, null)
        );
    }

    @Test
    void rejectsMissingGradedOn() {
        assertThrows(InvalidInputException.class, () ->
                Grading.create(MEMBER_ID, GRADE, null, RESULT, null)
        );
    }

    @Test
    void rejectsMissingResult() {
        assertThrows(InvalidInputException.class, () ->
                Grading.create(MEMBER_ID, GRADE, GRADED_ON, null, null)
        );
    }

    @Test
    void rejectsTooLongComment() {
        String comment = "a".repeat(Grading.COMMENT_MAX_LENGTH + 1);

        assertThrows(InvalidInputException.class, () ->
                Grading.create(MEMBER_ID, GRADE, GRADED_ON, RESULT, comment)
        );
    }

    @Test
    void acceptsMaximumCommentLength() {
        String comment = "a".repeat(Grading.COMMENT_MAX_LENGTH);

        Grading grading = Grading.create(
                MEMBER_ID, GRADE, GRADED_ON, RESULT, comment
        );

        assertEquals(comment, grading.getComment());
    }

    @Test
    void convertsEmptyCommentToNull() {
        Grading grading = Grading.create(
                MEMBER_ID, GRADE, GRADED_ON, RESULT, ""
        );

        assertNull(grading.getComment());
    }

    @Test
    void convertsBlankCommentToNull() {
        Grading grading = Grading.create(
                MEMBER_ID, GRADE, GRADED_ON, RESULT, "   "
        );

        assertNull(grading.getComment());
    }

    @Test
    void acceptsNullComment() {
        Grading grading = Grading.create(
                MEMBER_ID, GRADE, GRADED_ON, RESULT, null
        );

        assertNull(grading.getComment());
    }

    @Test
    void allowsGradeOnYesterday() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        Grading grading = Grading.create(
                MEMBER_ID, GRADE, yesterday, RESULT, "God graduering"
        );

        assertAll(
                () -> assertEquals(MEMBER_ID, grading.getMemberId()),
                () -> assertEquals(GRADE, grading.getGrade()),
                () -> assertEquals(yesterday, grading.getGradedOn()),
                () -> assertEquals(RESULT, grading.getResult()),
                () -> assertEquals("God graduering", grading.getComment())
        );
    }

    @Test
    void allowsGradeOnToday() {
        LocalDate today = LocalDate.now();
        Grading grading = Grading.create(
                MEMBER_ID, GRADE, today, RESULT, "God graduering"
        );

        assertAll(
                () -> assertEquals(MEMBER_ID, grading.getMemberId()),
                () -> assertEquals(GRADE, grading.getGrade()),
                () -> assertEquals(today, grading.getGradedOn()),
                () -> assertEquals(RESULT, grading.getResult()),
                () -> assertEquals("God graduering", grading.getComment())
        );
    }

    @Test
    void rejectsGradingOnInFuture() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        assertThrows(InvalidInputException.class, () ->
                Grading.create(MEMBER_ID, GRADE, tomorrow, RESULT, null)
        );
    }
}

