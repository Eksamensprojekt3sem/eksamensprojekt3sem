package dk.ek.eksamensprojekt.grading;

import dk.ek.eksamensprojekt.member.BeltGrade;
import dk.ek.eksamensprojekt.member.MemberApi;
import dk.ek.eksamensprojekt.member.MemberInfo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@Order(3)
class GradingInitData implements CommandLineRunner {

    private final GradingRepository gradingRepository;
    private final MemberApi memberApi;

    GradingInitData(GradingRepository gradingRepository,
                    MemberApi memberApi) {
        this.gradingRepository = gradingRepository;
        this.memberApi = memberApi;
    }

    @Override
    public void run(String... args) {

        if (gradingRepository.count() > 0) {
            return;
        }

        List<MemberInfo> members = memberApi.getAllMembers();

        MemberInfo peterHansen = members.stream()
                .filter(member -> member.firstName().equals("Peter")
                        && member.lastName().equals("Hansen"))
                .findFirst()
                .orElseThrow();

        MemberInfo peterLarsen = members.stream()
                .filter(member -> member.firstName().equals("Peter")
                        && member.lastName().equals("Larsen"))
                .findFirst()
                .orElseThrow();

        gradingRepository.saveAll(List.of(

                Grading.create(
                        peterHansen.id(),
                        BeltGrade.KYU_4,
                        LocalDate.of(2026, 1, 10),
                        GradingResult.PASSED,
                        null
                ),

                Grading.create(
                        peterHansen.id(),
                        peterHansen.beltGrade(),
                        LocalDate.of(2026, 4, 15),
                        GradingResult.FAILED,
                        "Teknikken skal forbedres."
                ),

                Grading.create(
                        peterHansen.id(),
                        peterHansen.beltGrade(),
                        LocalDate.of(2026, 8, 20),
                        GradingResult.PASSED_KALI,
                        "Flot teknisk udvikling."
                ),

                Grading.create(
                        peterLarsen.id(),
                        peterLarsen.beltGrade(),
                        LocalDate.of(2026, 9, 15),
                        GradingResult.PASSED,
                        "God præstation."
                )
        ));
    }
}