package dk.ek.eksamensprojekt.team;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
class TeamController {

    private final TeamService teamService;

    TeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    @PostMapping
    ResponseEntity<TeamResponse> createTeam(@Valid @RequestBody CreateTeamRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(teamService.create(request));
    }

    @GetMapping
    ResponseEntity<List<TeamResponse>> getAll() {
        return ResponseEntity.ok(teamService.getAll());
    }

    @GetMapping("/{id}")
    ResponseEntity<TeamDetailResponse> getTeam(@PathVariable Long id) {
        return ResponseEntity.ok(teamService.getDetails(id));
    }

    @GetMapping("/unassigned-members")
    ResponseEntity<List<TeamMemberResponse>> getUnassigned() {
        return ResponseEntity.ok(teamService.getMembersWithoutTeam());
    }

    @GetMapping("/{id}/available-members")
    ResponseEntity<List<TeamMemberResponse>> getAvailableMembers(@PathVariable Long id) {
        return ResponseEntity.ok(teamService.getAvailableMembers(id));
    }

    @GetMapping("/{id}/instructor-candidates")
    ResponseEntity<List<TeamMemberResponse>> getInstructorCandidates(@PathVariable Long id) {
        return ResponseEntity.ok(teamService.getInstructorCandidates(id));
    }

    @PostMapping("/{teamId}/members")
    ResponseEntity<Void> addStudent(@PathVariable Long teamId, @Valid @RequestBody AddTeamMemberRequest request) {
        teamService.addStudent(teamId, request.memberId());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{teamId}/members/{memberId}")
    ResponseEntity<Void> removeStudent(@PathVariable Long teamId, @PathVariable Long memberId) {
        teamService.removeStudent(teamId, memberId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PostMapping("/{teamId}/instructors")
    ResponseEntity<Void> addInstructor(@PathVariable Long teamId, @Valid @RequestBody AddTeamMemberRequest request) {
        teamService.addInstructor(teamId, request.memberId());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{teamId}/instructors/{memberId}")
    ResponseEntity<Void> removeInstructor(@PathVariable Long teamId, @PathVariable Long memberId) {
        teamService.removeInstructor(teamId, memberId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
