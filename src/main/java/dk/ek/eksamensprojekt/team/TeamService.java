package dk.ek.eksamensprojekt.team;

import dk.ek.eksamensprojekt.common.ConflictException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
class TeamService {

    private final TeamRepository teamRepository;

    TeamService(TeamRepository repository) {
        this.teamRepository = repository;
    }

    @Transactional
    TeamResponse create(CreateTeamRequest request) {
        String name = request.name().trim();

        if (teamRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Der findes allerede et hold med det navn.");
        }

        Team team = Team.create(name, request.description());
        Team saved = teamRepository.save(team);
        return TeamResponse.from(saved);
    }

    List<TeamResponse> getAll() {

        return teamRepository.findAll().stream()
                .sorted(Comparator.comparing(Team::getName, String.CASE_INSENSITIVE_ORDER))
                .map(TeamResponse::from)
                .toList();
    }
}