package dk.ek.eksamensprojekt.team;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Order(2)
class TeamInitData implements CommandLineRunner {

    private final TeamRepository teamRepository;

    TeamInitData(TeamRepository teamRepository) {
        this.teamRepository = teamRepository;
    }

    @Override
    public void run(String... args) {
        if (teamRepository.count() > 0) {
            return;
        }

        teamRepository.saveAll(List.of(
                Team.create("Børnehold", "Leg og grundteknik for børn"),
                Team.create("Begynderhold", "For nye medlemmer uanset alder"),
                Team.create("Øvede", "Træning og konkurrenceforberedelse"),
                Team.create("Voksenhold", "Træning for voksne")
        ));
    }
}
