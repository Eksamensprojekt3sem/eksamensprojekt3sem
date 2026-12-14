package dk.ek.eksamensprojekt.event;

import dk.ek.eksamensprojekt.common.ConflictException;
import dk.ek.eksamensprojekt.common.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(EventRegistrationController.class)
@WithMockUser(username = "anna@example.dk", roles = "MEMBER")
class EventRegistrationControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    EventRegistrationService service;


    private ResultActions register(String body) throws Exception {
        return mockMvc.perform(post("/api/events/1/registrations").with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ResultActions cancel() throws Exception {
        return mockMvc.perform(delete("/api/events/1/registrations/5").with(csrf()));
    }

    @Test
    void register_validRequest_returnsCreated() throws Exception {
        register("{\"memberId\": 5}")
                .andExpect(status().isCreated())
                .andExpect(content().string(""));
    }

    @Test
    void register_missingMemberId_returnsBadRequest() throws Exception {
        register("{}").andExpect(status().isBadRequest());
    }

    @Test
    void register_unknownEvent_returnsNotFound() throws Exception {
        doThrow(new NotFoundException("Eventet findes ikke."))
                .when(service).register(1L, 5L, "anna@example.dk");

        register("{\"memberId\": 5}").andExpect(status().isNotFound());
    }

    @Test
    void register_alreadyRegistered_returnsConflict() throws Exception {
        doThrow(new ConflictException("Du er allerede tilmeldt."))
                .when(service).register(1L, 5L, "anna@example.dk");

        register("{\"memberId\": 5}").andExpect(status().isConflict());
    }

    @Test
    void cancel_validRequest_returnsNoContent() throws Exception {
        cancel().andExpect(status().isNoContent());
    }

    @Test
    void cancel_notRegistered_returnsNotFound() throws Exception {
        doThrow(new NotFoundException("Du er ikke tilmeldt."))
                .when(service).cancel(1L, 5L, "anna@example.dk");

        cancel().andExpect(status().isNotFound());
    }

    @Test
    void participants_existingEvent_returnsOk() throws Exception {
        when(service.getParticipants(1L)).thenReturn(List.of(new ParticipantResponse("Anna A.")));

        mockMvc.perform(get("/api/events/1/participants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].displayName").value("Anna A."));
    }

    @Test
    void myRegistrations_existingEvent_returnsOk() throws Exception {
        when(service.getMyRegistrations(1L, "anna@example.dk")).thenReturn(
                new MyRegistrationsResponse(true, List.of(
                        new MyRegistrationsResponse.MemberRegistration(5L, "Anna", "Andersen", true))));

        mockMvc.perform(get("/api/events/1/my-registrations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.open").value(true))
                .andExpect(jsonPath("$.members[0].memberId").value(5))
                .andExpect(jsonPath("$.members[0].registered").value(true));
    }
}
