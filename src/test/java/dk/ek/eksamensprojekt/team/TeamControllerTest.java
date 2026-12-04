package dk.ek.eksamensprojekt.team;

import dk.ek.eksamensprojekt.common.ConflictException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TeamController.class)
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
}