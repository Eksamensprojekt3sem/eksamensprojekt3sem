package dk.ek.eksamensprojekt.team;

import java.util.List;

record TeamDetailResponse(Long id, String name, String description, List<TeamMemberResponse> students,
                          List<TeamMemberResponse> instructors) {
}
