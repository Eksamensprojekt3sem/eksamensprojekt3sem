package dk.ek.eksamensprojekt.grading;

import dk.ek.eksamensprojekt.account.AccountApi;
import dk.ek.eksamensprojekt.common.InvalidInputException;
import dk.ek.eksamensprojekt.common.NotFoundException;
import dk.ek.eksamensprojekt.member.MemberApi;
import dk.ek.eksamensprojekt.member.MemberInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
class GradingService {

    private final GradingRepository gradingRepository;
    private final MemberApi memberApi;
    private final AccountApi accountApi;

    GradingService(GradingRepository gradingRepository,
                   MemberApi memberApi, AccountApi accountApi) {
        this.gradingRepository = gradingRepository;
        this.memberApi = memberApi;
        this.accountApi = accountApi;
    }

    List<GradingResponse> getByMember(Long memberId, String callerEmail, boolean staff) {

        memberApi.getMember(memberId);

        if (!staff) {
            Long accountId = accountApi.getAccountId(callerEmail);

            if (!memberApi.isOwnedBy(memberId, accountId)) {
                throw new NotFoundException("Medlemmet findes ikke");
            }
        }

        return gradingRepository
                .findByMemberIdOrderByGradedOnDescIdDesc(memberId)
                .stream()
                .map(GradingResponse::from)
                .toList();
    }

    @Transactional
    GradingResponse create(Long memberId, CreateGradingRequest request) {

        MemberInfo memberInfo = memberApi.getMember(memberId);

        if (request.grade().compareTo(memberInfo.beltGrade()) <= 0) {
            throw new InvalidInputException("Graden skal være højere end medlemmets nuværende grad.");
        }
        Grading grading = Grading.create(memberId, request.grade(), request.gradedOn(), request.result(), request.comment());

        Grading saved = gradingRepository.save(grading);

        if (request.result().promotes()) {
            memberApi.updateBeltGrade(memberId, request.grade());
        }

        return GradingResponse.from(saved);
    }
}