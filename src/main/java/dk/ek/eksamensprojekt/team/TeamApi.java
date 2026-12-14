package dk.ek.eksamensprojekt.team;

import java.util.List;

public interface TeamApi {
    boolean exists(Long teamId);

    List<TeamInfo> getAllTeams();

    /**
     * Henter et hold ud fra ID
     * @param teamId holdets unikke ID-nummer
     * @return holdets ID og navn
     * @throws dk.ek.eksamensprojekt.common.NotFoundException hvis holdet ikke findes
     */
    TeamInfo getTeam(Long teamId);

    List<Long> getMemberIds(Long teamId);
}
