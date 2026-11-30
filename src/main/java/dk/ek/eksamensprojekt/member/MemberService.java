package dk.ek.eksamensprojekt.member;

import dk.ek.eksamensprojekt.common.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
class MemberService {

    private final MemberRepository memberRepository;

    MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    List<MemberResponse> getAll(String name) {

        List<Member> members;

        if (name == null || name.isBlank()) {
            members = memberRepository.findAll();

        } else {

            members = memberRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(name, name);

        }
        return members.stream()
                .sorted(Comparator.comparing(Member::getLastName)
                        .thenComparing(Member::getFirstName))
                .map(member -> new MemberResponse(
                        member.getId(),
                        member.getFirstName(),
                        member.getLastName(),
                        member.getBeltGrade()
                )).toList();
    }

    @Transactional(readOnly = true)
    MemberResponse getById(Long id) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Medlemmet findes ikke"));

        return new MemberResponse(
                member.getId(),
                member.getFirstName(),
                member.getLastName(),
                member.getBeltGrade()
        );
    }
}
