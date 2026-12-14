package dk.ek.eksamensprojekt.event;

import dk.ek.eksamensprojekt.common.NotFoundException;
import dk.ek.eksamensprojekt.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EventController.class)
@Import(SecurityConfig.class)
class EventControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    EventService service;

    @Test
    @WithMockUser(roles = "MEMBER")
    void getByMonthReturns200WithEvents() throws Exception {
        EventResponse training = new EventResponse(1L, EventType.TRAINING, 2L, "Begyndertræning",
                LocalDateTime.of(2026, 12, 3, 18, 0),
                LocalDateTime.of(2026, 12, 3, 19, 30),
                RegistrationMode.PRE_REGISTERED);

        when(service.getByMonth(2026, 12, null, null)).thenReturn(List.of(training));

        mockMvc.perform(get("/api/events").param("year", "2026").param("month", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].type").value("TRAINING"))
                .andExpect(jsonPath("$[0].title").value("Begyndertræning"));
    }

    @Test
    @WithMockUser(roles = "MEMBER")
    void getByIdReturns200withEvent() throws Exception {
        EventDetailResponse event = new EventDetailResponse(1L, EventType.TRAINING, 2L, "Begynderhold", "Begyndertræning",
                null, LocalDateTime.of(2026, 12, 3, 18, 0),
                null, null, RegistrationMode.PRE_REGISTERED);

        when(service.getById(1L)).thenReturn(event);

        mockMvc.perform(get("/api/events/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @WithMockUser(roles = "MEMBER")
    void getByIdUnknownReturns404() throws Exception {
        when(service.getById(99L)).thenThrow(new NotFoundException("Eventet findes ikke."));

        mockMvc.perform(get("/api/events/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "MEMBER")
    void getById_asMember_returns200() throws Exception {
        mockMvc.perform(get("/api/events/1"))
                .andExpect(status().isOk());
    }

    @Test
    void getById_withoutLogin_returns401() throws Exception {
        mockMvc.perform(get("/api/events/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "PARENT")
    void getById_asParent_returns200() throws Exception {
        mockMvc.perform(get("/api/events/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "INSTRUCTOR")
    void getById_asInstructor_returns200() throws Exception {
        mockMvc.perform(get("/api/events/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getById_asAdmin_returns200() throws Exception {
        mockMvc.perform(get("/api/events/1"))
                .andExpect(status().isOk());
    }
}