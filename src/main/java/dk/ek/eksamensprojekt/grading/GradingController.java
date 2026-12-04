package dk.ek.eksamensprojekt.grading;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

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

    @PostMapping("/api/members/{memberId}/gradings")
    ResponseEntity<GradingResponse> create(@PathVariable Long memberId, @Valid @RequestBody CreateGradingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(gradingService.create(memberId, request));
    }
}
