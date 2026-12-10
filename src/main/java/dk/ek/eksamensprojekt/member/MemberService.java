package dk.ek.eksamensprojekt.member;

import dk.ek.eksamensprojekt.account.AccountApi;
import dk.ek.eksamensprojekt.common.NotFoundException;
import dk.ek.eksamensprojekt.fee.FeeApi;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
class MemberService implements MemberApi {

    private final MemberRepository memberRepository;
    private final AccountApi accountApi;
    private final FeeApi feeApi;

    MemberService(MemberRepository memberRepository, AccountApi accountApi, FeeApi feeApi) {
        this.memberRepository = memberRepository;
        this.accountApi = accountApi;
        this.feeApi = feeApi;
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
                .map(this::toResponse).toList();
    }

    @Override
    public MemberInfo getMember(Long id) {

        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Medlemmet blev ikke fundet."));

        return MemberInfo.from(member);
    }

    @Override
    @Transactional
    public void updateBeltGrade(Long memberId, BeltGrade beltGrade) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new NotFoundException("Medlemmet blev ikke fundet"));
        member.updateBeltGrade(beltGrade);
    }

    @Override
    public List<MemberInfo> getMembers(Collection<Long> ids) {

        return memberRepository.findAllById(ids)
                .stream()
                .map(MemberInfo::from)
                .toList();
    }

    @Override
    public List<MemberInfo> getAllMembers() {

        return memberRepository.findAll()
                .stream()
                .map(MemberInfo::from)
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

    @Override
    @Transactional(readOnly = true)
    public List<MemberInfo> getMembersByAccountIds(Collection<Long> accountIds) {
        if (accountIds.isEmpty()) {
            return List.of();
        }

        return memberRepository.findByAccountIdIn(accountIds).stream()
                .map(MemberInfo::from)
                .toList();
    }

    MemberResponse getById(Long id, String callerEmail, boolean staff) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Medlemmet findes ikke"));

        if (!staff) {
            Long callerAccountId = accountApi.getAccountId(callerEmail);

            if (callerAccountId == null || !callerAccountId.equals(member.getAccountId())) {
                throw new NotFoundException("Medlemmet findes ikke");
            }
        }

        return toResponse(member);
    }

    MemberResponse getMine(String callerEmail) {
        Long callerAccountId = accountApi.getAccountId(callerEmail);

        Member member = memberRepository.findFirstByAccountId(callerAccountId)
                .orElseThrow(() -> new NotFoundException("Medlemmet findes ikke"));

        return toResponse(member);
    }

    @Override
    public boolean isOwnedBy(Long memberId, Long accountId) {

       Member member = memberRepository.findById(memberId)
               .orElseThrow(() -> new NotFoundException("Medlemmet findes ikke."));

       return member.getAccountId().equals(accountId);
    }

    @Transactional
    MemberResponse createChild(String callerEmail, CreateChildRequest request) {
        Long accountId = accountApi.getAccountId(callerEmail);
        Member member = Member.create(accountId, request.firstName(), request.lastName(), request.birthDate(),
                request.address(), request.postalCode(), request.city(), request.cpr(), BeltGrade.KYU_10);

        Member saved = memberRepository.save(member);
        return toResponse(saved);
    }

    List<MemberResponse> getChildren(String callerEmail) {
        Long accountId = accountApi.getAccountId(callerEmail);

        List<MemberResponse> members = memberRepository.findByAccountId(accountId).stream()
                .sorted(Comparator.comparing(Member::getFirstName)
                        .thenComparing(Member::getLastName))
                .map(this::toResponse).toList();

        return members;
    }

    private MemberResponse toResponse(Member member) {
        Integer monthlyFee = feeApi.getMonthlyFee(member.ageOn(LocalDate.now()));
        return MemberResponse.from(member, monthlyFee);
    }
}