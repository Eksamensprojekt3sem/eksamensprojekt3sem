package dk.ek.eksamensprojekt.team;

record TeamResponse(
        Long id,
        String name,
        String description
) {

    static TeamResponse from(Team team) {
        return new TeamResponse(team.getId(), team.getName(), team.getDescription());
    }
}
