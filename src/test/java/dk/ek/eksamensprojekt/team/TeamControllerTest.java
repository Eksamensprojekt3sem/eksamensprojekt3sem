package dk.ek.eksamensprojekt.team;

import dk.ek.eksamensprojekt.common.ConflictException;
import dk.ek.eksamensprojekt.common.NotFoundException;
import dk.ek.eksamensprojekt.member.BeltGrade;
import dk.ek.eksamensprojekt.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TeamController.class)
@Import(SecurityConfig.class)
class TeamControllerTest {

    private static final String VALID_BODY = """
            {"name": "Børnehold", "description": "Hold for børn"}
            """;

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    TeamService teamService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void post_validTeam_returns201() throws Exception {
        when(teamService.create(any())).thenReturn(new TeamResponse(1L, "Børnehold", "Hold for børn"));

        mockMvc.perform(post("/api/teams").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Børnehold"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void post_missingName_returns400() throws Exception {
        mockMvc.perform(post("/api/teams").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"description\": \"Hold for børn\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void post_duplicateName_returns409() throws Exception {
        when(teamService.create(any())).thenThrow(new ConflictException("Der findes allerede et hold med det navn."));

        mockMvc.perform(post("/api/teams").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isConflict());
    }

    @Test
    void post_withoutLogin_returns401() throws Exception {
        mockMvc.perform(post("/api/teams").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "MEMBER")
    void get_loggedIn_returns200() throws Exception {
        when(teamService.getAll()).thenReturn(List.of(new TeamResponse(1L, "Børnehold", null)));

        mockMvc.perform(get("/api/teams"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Børnehold"));
    }

    @Test
    void get_withoutLogin_returns401() throws Exception {
        mockMvc.perform(get("/api/teams"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "INSTRUCTOR")
    void getTeam_asInstructor_returns200() throws Exception {
        when(teamService.getDetails(1L)).thenReturn(
                new TeamDetailResponse(1L, "Begynder", "For begyndere", List.of(), List.of()));

        mockMvc.perform(get("/api/teams/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Begynder"));
    }

    @Test
    @WithMockUser(roles = "MEMBER")
    void getTeam_asMember_returns403() throws Exception {
        mockMvc.perform(get("/api/teams/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "PARENT")
    void getTeam_asParent_returns403() throws Exception {
        mockMvc.perform(get("/api/teams/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    void getTeam_unauthenticated_returns401() throws Exception {
        mockMvc.perform(get("/api/teams/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "INSTRUCTOR")
    void getTeam_unknownId_returns404() throws Exception {
        when(teamService.getDetails(99L)).thenThrow(new NotFoundException("Hold findes ikke."));

        mockMvc.perform(get("/api/teams/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "INSTRUCTOR")
    void getUnassigned_asInstructor_returns200AndIsNotTreatedAsTeamId() throws Exception {
        when(teamService.getMembersWithoutTeam())
                .thenReturn(List.of(new TeamMemberResponse(1L, "Hans", "Hansen", 12, BeltGrade.DAN_1)));

        mockMvc.perform(get("/api/teams/unassigned-members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1));

        verify(teamService).getMembersWithoutTeam();
        verify(teamService, never()).getDetails(any());
    }

    @Test
    @WithMockUser(roles = "MEMBER")
    void getUnassigned_asMember_returns403() throws Exception {
        mockMvc.perform(get("/api/teams/unassigned-members"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "INSTRUCTOR")
    void getAvailableMembers_asInstructor_returns200() throws Exception {
        when(teamService.getAvailableMembers(1L)).thenReturn(List.of(new TeamMemberResponse(1L, "Hans", "Hansen", 12, BeltGrade.DAN_1)));

        mockMvc.perform(get("/api/teams/1/available-members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAvailableMembers_asAdmin_returns200() throws Exception {
        when(teamService.getAvailableMembers(1L)).thenReturn(List.of());

        mockMvc.perform(get("/api/teams/1/available-members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @WithMockUser(roles = "MEMBER")
    void getAvailableMembers_asMember_returns403() throws Exception {
        mockMvc.perform(get("/api/teams/1/available-members"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "INSTRUCTOR")
    void getAvailableMembers_unknownTeam_returns404() throws Exception {
        when(teamService.getAvailableMembers(99L)).thenThrow(new NotFoundException("Holdet findes ikke."));

        mockMvc.perform(get("/api/teams/99/available-members"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getInstructorCandidates_asAdmin_returns200() throws Exception {
        when(teamService.getInstructorCandidates(1L)).thenReturn(List.of(new TeamMemberResponse(1L, "Hans", "Hansen", 12, BeltGrade.DAN_1)));

        mockMvc.perform(get("/api/teams/1/instructor-candidates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    @WithMockUser(roles = "INSTRUCTOR")
    void getInstructorCandidates_asInstructor_returns403() throws Exception {
        mockMvc.perform(get("/api/teams/1/instructor-candidates"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "INSTRUCTOR")
    void addStudent_asInstructor_returns201() throws Exception {
        mockMvc.perform(post("/api/teams/1/members").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"memberId\": 2}"))
                .andExpect(status().isCreated());

        verify(teamService).addStudent(1L, 2L);
    }

    @Test
    @WithMockUser(roles = "INSTRUCTOR")
    void addStudent_missingMemberId_returns400() throws Exception {
        mockMvc.perform(post("/api/teams/1/members").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "INSTRUCTOR")
    void addStudent_unknownMember_returns404() throws Exception {
        doThrow(new NotFoundException("Medlemmet blev ikke fundet."))
                .when(teamService).addStudent(1L, 999L);

        mockMvc.perform(post("/api/teams/1/members").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"memberId\": 999}"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "INSTRUCTOR")
    void addStudent_alreadyOnTeam_returns409() throws Exception {
        doThrow(new ConflictException("Medlemmet er allerede på holdet."))
                .when(teamService).addStudent(1L, 2L);

        mockMvc.perform(post("/api/teams/1/members").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"memberId\": 2}"))
                .andExpect(status().isConflict());
    }

    @Test
    @WithMockUser(roles = "MEMBER")
    void addStudent_asMember_returns403() throws Exception {
        mockMvc.perform(post("/api/teams/1/members").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"memberId\": 2}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void addStudent_unauthenticated_returns401() throws Exception {
        mockMvc.perform(post("/api/teams/1/members").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"memberId\": 2}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "INSTRUCTOR")
    void removeStudent_asInstructor_returns204() throws Exception {
        mockMvc.perform(delete("/api/teams/1/members/2").with(csrf()))
                .andExpect(status().isNoContent());

        verify(teamService).removeStudent(1L, 2L);
    }

    @Test
    @WithMockUser(roles = "PARENT")
    void removeStudent_asParent_returns403() throws Exception {
        mockMvc.perform(delete("/api/teams/1/members/2").with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void addInstructor_asAdmin_returns201() throws Exception {
        mockMvc.perform(post("/api/teams/1/instructors").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"memberId\": 2}"))
                .andExpect(status().isCreated());

        verify(teamService).addInstructor(1L, 2L);
    }

    @Test
    @WithMockUser(roles = "INSTRUCTOR")
    void addInstructor_asInstructor_returns403() throws Exception {
        mockMvc.perform(post("/api/teams/1/instructors").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"memberId\": 2}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void removeInstructor_asAdmin_returns204() throws Exception {
        mockMvc.perform(delete("/api/teams/1/instructors/2").with(csrf()))
                .andExpect(status().isNoContent());

        verify(teamService).removeInstructor(1L, 2L);
    }

    @Test
    @WithMockUser(roles = "INSTRUCTOR")
    void removeInstructor_asInstructor_returns403() throws Exception {
        mockMvc.perform(delete("/api/teams/1/instructors/2").with(csrf()))
                .andExpect(status().isForbidden());
    }

}