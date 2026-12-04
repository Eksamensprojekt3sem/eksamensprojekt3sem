package dk.ek.eksamensprojekt.team;

import java.util.List;

public interface TeamApi {

    boolean exists(Long teamId);

    List<TeamInfo> getAllTeams();
}
