package dk.ek.eksamensprojekt.grading;

import dk.ek.eksamensprojekt.member.MemberApi;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
class GradingService {

    private final GradingRepository gradingRepository;
    private final MemberApi memberApi;

    GradingService(GradingRepository gradingRepository,
                   MemberApi memberApi) {
        this.gradingRepository = gradingRepository;
        this.memberApi = memberApi;
    }

    List<GradingResponse> getByMember(Long memberId) {

        memberApi.getMember(memberId);

        return gradingRepository
                .findByMemberIdOrderByGradedOnDescIdDesc(memberId)
                .stream()
                .map(GradingResponse::from)
                .toList();
    }

    @Transactional
    GradingResponse create(Long memberId, CreateGradingRequest request) {

        memberApi.getMember(memberId);

        Grading grading = Grading.create(memberId, request.grade(), request.gradedOn(), request.result(), request.comment());

        Grading saved = gradingRepository.save(grading);

        return GradingResponse.from(saved);
    }
}