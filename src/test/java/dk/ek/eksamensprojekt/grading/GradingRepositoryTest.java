package dk.ek.eksamensprojekt.grading;

import dk.ek.eksamensprojekt.member.BeltGrade;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class GradingRepositoryTest {

    @Autowired
    private GradingRepository gradingRepository;

    @Test
    void findsOnlyGradingsForSelectedMember() {
        Grading first = saveGrading(
                1L, LocalDate.of(2026, 3, 10)
        );

        Grading second = saveGrading(
                1L, LocalDate.of(2026, 6, 15)
        );

        saveGrading(
                2L, LocalDate.of(2026, 9, 20)
        );

        List<Grading> gradings = gradingRepository
                .findByMemberIdOrderByGradedOnDescIdDesc(1L);

        assertEquals(2, gradings.size());

        assertEquals(
                List.of(second.getId(), first.getId()),
                gradings.stream().map(Grading::getId).toList()
        );
    }

    @Test
    void sortsGradingsByNewestDateFirst() {
        Grading newest = saveGrading(
                1L, LocalDate.of(2026, 9, 20)
        );

        Grading oldest = saveGrading(
                1L, LocalDate.of(2026, 3, 10)
        );

        Grading middle = saveGrading(
                1L, LocalDate.of(2026, 6, 15)
        );

        List<Grading> gradings = gradingRepository
                .findByMemberIdOrderByGradedOnDescIdDesc(1L);

        assertEquals(
                List.of(newest.getId(), middle.getId(), oldest.getId()),
                gradings.stream().map(Grading::getId).toList()
        );
    }

    @Test
    void sortsByHighestIdWhenDatesAreEqual() {
        LocalDate date = LocalDate.of(2026, 6, 15);

        Grading first = saveGrading(1L, date);
        Grading second = saveGrading(1L, date);
        Grading third = saveGrading(1L, date);

        List<Grading> gradings = gradingRepository
                .findByMemberIdOrderByGradedOnDescIdDesc(1L);

        assertEquals(
                List.of(third.getId(), second.getId(), first.getId()),
                gradings.stream().map(Grading::getId).toList()
        );
    }

    private Grading saveGrading(Long memberId, LocalDate gradedOn) {
        return gradingRepository.saveAndFlush(
                Grading.create(
                        memberId,
                        BeltGrade.KYU_5,
                        gradedOn,
                        GradingResult.PASSED,
                        null
                )
        );
    }
}
