package dk.ek.eksamensprojekt.member;

import dk.ek.eksamensprojekt.common.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;

@Service
class MemberService implements MemberApi {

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

    @Override
    public MemberInfo getMember(Long id) {

        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Medlemmet blev ikke fundet."));

        return toMemberInfo(member);
    }

    @Override
    public List<MemberInfo> getMembers(Collection<Long> ids) {

        return memberRepository.findAllById(ids)
                .stream()
                .map(this::toMemberInfo)
                .toList();
    }

    @Override
    public List<MemberInfo> getAllMembers() {

        return memberRepository.findAll()
                .stream()
                .map(this::toMemberInfo)
                .toList();
    }

    @Override
    @Transactional
    public Long createMember(Long accountId, NewMember newMember) {
        Member member = Member.create(accountId, newMember.firstName(), newMember.lastName(),
                newMember.birthDate(), newMember.address(), newMember.postalCode(),
                newMember.city(), newMember.cpr(), BeltGrade.KYU_10);

        return memberRepository.save(member).getId();
    }

    @Transactional(readOnly = true)
    MemberResponse getById(Long id) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Medlemmet findes ikke"));

        return MemberResponse.from(member);
    }

    private MemberInfo toMemberInfo(Member member) {
        return new MemberInfo(
                member.getId(),
                member.getFirstName(),
                member.getLastName(),
                member.getBeltGrade()
        );
    }
}