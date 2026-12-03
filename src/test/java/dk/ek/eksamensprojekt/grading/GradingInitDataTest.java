package dk.ek.eksamensprojekt.grading;

import dk.ek.eksamensprojekt.member.MemberApi;
import dk.ek.eksamensprojekt.member.MemberInfo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class GradingInitDataTest {

    @Autowired
    private GradingInitData gradingInitData;

    @Autowired
    private GradingRepository gradingRepository;

    @Autowired
    private MemberApi memberApi;

    @Test
    void createsExpectedNumberOfGradings() {
        assertEquals(4, gradingRepository.count());
    }

    @Test
    void createsMultipleGradingsForOneMember() {
        MemberInfo member = findMember("Peter", "Hansen");

        List<Grading> gradings = gradingRepository
                .findByMemberIdOrderByGradedOnDescIdDesc(member.id());

        assertEquals(3, gradings.size());

        assertTrue(gradings.stream().anyMatch(grading ->
                grading.getResult() == GradingResult.PASSED_KALI
                        && grading.getComment() != null
        ));

        assertTrue(gradings.stream().anyMatch(grading ->
                grading.getResult() == GradingResult.FAILED
                        && grading.getComment() != null
        ));

        assertTrue(gradings.stream().anyMatch(grading ->
                grading.getComment() == null
        ));
    }

    @Test
    void createsSingleGradingForAnotherMember() {
        MemberInfo member = findMember("Peter", "Larsen");

        List<Grading> gradings = gradingRepository
                .findByMemberIdOrderByGradedOnDescIdDesc(member.id());

        assertEquals(1, gradings.size());
    }

    @Test
    void leavesRemainingMembersWithoutGradings() {
        MemberInfo peterHansen = findMember("Peter", "Hansen");
        MemberInfo peterLarsen = findMember("Peter", "Larsen");

        List<MemberInfo> remainingMembers = memberApi.getAllMembers()
                .stream()
                .filter(member -> !member.id().equals(peterHansen.id()))
                .filter(member -> !member.id().equals(peterLarsen.id()))
                .toList();

        assertFalse(remainingMembers.isEmpty());

        for (MemberInfo member : remainingMembers) {
            assertTrue(gradingRepository
                    .findByMemberIdOrderByGradedOnDescIdDesc(member.id())
                    .isEmpty());
        }
    }

    @Test
    void latestPassedGradingMatchesMemberGrade() {
        for (MemberInfo member : memberApi.getAllMembers()) {

            gradingRepository
                    .findByMemberIdOrderByGradedOnDescIdDesc(member.id())
                    .stream()
                    .filter(grading ->
                            grading.getResult() == GradingResult.PASSED
                                    || grading.getResult() == GradingResult.PASSED_KALI)
                    .findFirst()
                    .ifPresent(grading ->
                            assertEquals(member.beltGrade(), grading.getGrade())
                    );
        }
    }

    @Test
    void doesNotCreateDuplicatesWhenRunTwice() {
        long countBefore = gradingRepository.count();

        assertEquals(4, countBefore);

        gradingInitData.run();
        gradingInitData.run();

        assertEquals(countBefore, gradingRepository.count());
    }

    private MemberInfo findMember(String firstName, String lastName) {
        return memberApi.getAllMembers()
                .stream()
                .filter(member -> member.firstName().equals(firstName)
                        && member.lastName().equals(lastName))
                .findFirst()
                .orElseThrow();
    }
}
