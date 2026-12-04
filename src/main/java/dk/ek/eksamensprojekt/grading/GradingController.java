package dk.ek.eksamensprojekt.grading;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
class GradingController {

    private final GradingService gradingService;

    GradingController(GradingService gradingService) {
        this.gradingService = gradingService;
    }

    @GetMapping("/api/members/{memberId}/gradings")
    ResponseEntity<List<GradingResponse>> getGradings(@PathVariable Long memberId, Authentication authentication) {

        String callerEmail = authentication.getName();

        boolean staff = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                                || authority.getAuthority().equals("ROLE_INSTRUCTOR"));

         List<GradingResponse> gradingResponses = gradingService.getByMember(memberId, callerEmail, staff);

         return ResponseEntity.ok(gradingResponses);

    }
}
