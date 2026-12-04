package dk.ek.eksamensprojekt.member;

import dk.ek.eksamensprojekt.account.AccountApi;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@Order(2)
class MemberInitData implements CommandLineRunner {

    private final MemberRepository memberRepository;
    private final AccountApi accountApi;

    MemberInitData(MemberRepository memberRepository, AccountApi accountApi) {
        this.memberRepository = memberRepository;
        this.accountApi = accountApi;
    }

    @Override
    public void run(String... args) {
        if (memberRepository.count() == 0) {
            createSampleMembers();
        }

        createInstructorMember();
    }

    private void createSampleMembers() {
        Long member1Id = accountApi.getAccountId("member1@example.dk");
        Long member2Id = accountApi.getAccountId("member2@example.dk");
        Long parent1Id = accountApi.getAccountId("parent1@example.dk");
        Long parent2Id = accountApi.getAccountId("parent2@example.dk");

        List<Member> members = List.of(
                Member.create(member1Id, "Peter", "Hansen", LocalDate.of(1998, 4, 12), "Testvej 2", "2500", "Valby", null, BeltGrade.KYU_3),
                Member.create(member2Id, "Peter", "Larsen", LocalDate.of(1995, 11, 3), "Testvej 3", "2500", "Valby", null, BeltGrade.DAN_1),
                Member.create(parent1Id, "Petra", "Jensen", LocalDate.of(1976, 3, 4), "Testvej 4", "2500", "Valby", null, BeltGrade.KYU_10),
                Member.create(parent1Id, "Emma", "Jensen", LocalDate.of(2014, 5, 2), "Testvej 4", "2500", "Valby", null, BeltGrade.KYU_8),
                Member.create(parent1Id, "Oliver", "Jensen", LocalDate.of(2012, 9, 17), "Testvej 4", "2500", "Valby", null, BeltGrade.KYU_5),
                Member.create(parent1Id, "Lucas", "Jensen", LocalDate.of(2016, 1, 23), "Børnevej 7", "2400", "København NV", null, BeltGrade.KYU_2),
                Member.create(parent2Id, "Sofie", "Nielsen", LocalDate.of(2011, 6, 30), "Testvej 5", "2500", "Valby", null, BeltGrade.KYU_6),
                Member.create(parent2Id, "Mikkel", "Nielsen", LocalDate.of(2013, 2, 8), "Testvej 5", "2500", "Valby", null, BeltGrade.KYU_4),
                Member.create(parent2Id, "Freja", "Nielsen", LocalDate.of(2015, 10, 14), "Testvej 5", "2500", "Valby", null, BeltGrade.KYU_9),
                Member.create(parent2Id, "Anders", "Nielsen", LocalDate.of(2017, 7, 21), "Testvej 5", "2500", "Valby", null, BeltGrade.KYU_1));

        memberRepository.saveAll(members);
    }

    private void createInstructorMember() {
        Long instructorAccountId = accountApi.getAccountId("instructor@example.dk");

        if (memberRepository.findFirstByAccountId(instructorAccountId).isPresent()) {
            return;
        }

        memberRepository.save(Member.create(instructorAccountId, "Ida", "Instruktør",
                LocalDate.of(1990, 5, 15), "Testvej 1", "2500", "Valby", null, BeltGrade.DAN_1));

    }
}