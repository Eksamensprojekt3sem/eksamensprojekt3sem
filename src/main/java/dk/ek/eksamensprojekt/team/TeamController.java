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

    @GetMapping("/{id}/instructor-candidates")
    ResponseEntity<List<TeamMemberResponse>> getInstructorCandidates(@PathVariable Long id) {
        return ResponseEntity.ok(teamService.getInstructorCandidates(id));
    }
}
