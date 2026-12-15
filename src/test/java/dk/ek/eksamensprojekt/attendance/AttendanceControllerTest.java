package dk.ek.eksamensprojekt.attendance;

import dk.ek.eksamensprojekt.common.ConflictException;
import dk.ek.eksamensprojekt.common.InvalidInputException;
import dk.ek.eksamensprojekt.common.NotFoundException;
import dk.ek.eksamensprojekt.member.BeltGrade;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AttendanceController.class)
@WithMockUser(username = "tablet@example.dk", roles = "TABLET")
class AttendanceControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    AttendanceService service;

    private ResultActions checkIn() throws Exception {
        return mockMvc.perform(post("/api/checkin/events/1/members/5").with(csrf()));
    }

    private ResultActions members() throws Exception {
        return mockMvc.perform(get("/api/checkin/events/1/members"));
    }

    @Test
    void todaysEvents_returnsOkWithEvents() throws Exception {
        LocalDateTime start = LocalDateTime.of(2026, 12, 10, 18, 0);
        when(service.getTodaysEvents(any(LocalDateTime.class))).thenReturn(List.of(
                new CheckInEventResponse(1L, "Træning", start, start.plusMinutes(90), true)));

        mockMvc.perform(get("/api/checkin/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Træning"))
                .andExpect(jsonPath("$[0].open").value(true));
    }

    @Test
    void members_returnsOkWithMembers() throws Exception {
        when(service.getMembersToCheckIn(eq(1L), any(LocalDateTime.class))).thenReturn(List.of(
                new CheckInMemberResponse(5L, "Peter P.", BeltGrade.KYU_10, false)));

        members()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].memberId").value(5))
                .andExpect(jsonPath("$[0].displayName").value("Peter P."))
                .andExpect(jsonPath("$[0].checkedIn").value(false));
    }

    @Test
    void members_windowClosed_returnsBadRequest() throws Exception {
        when(service.getMembersToCheckIn(eq(1L), any(LocalDateTime.class)))
                .thenThrow(new InvalidInputException("Check-in er ikke åben."));

        members().andExpect(status().isBadRequest());
    }

    @Test
    void members_unknownEvent_returnsNotFound() throws Exception {
        when(service.getMembersToCheckIn(eq(1L), any(LocalDateTime.class)))
                .thenThrow(new InvalidInputException("Eventet findes ikke."));

        members().andExpect(status().isBadRequest());
    }

    @Test
    void checkIn_validRequest_returnsCreated() throws Exception {
        checkIn()
                .andExpect(status().isCreated())
                .andExpect(content().string(""));
    }

    @Test
    void checkIn_windowClosed_returnsBadRequest() throws Exception {
        doThrow(new InvalidInputException("Check-in er ikke åben."))
                .when(service).checkIn(eq(1L), eq(5L), any(LocalDateTime.class));

        checkIn().andExpect(status().isBadRequest());
    }

    @Test
    void checkIn_memberNotRegistered_returnsBadRequest() throws Exception {
        doThrow(new InvalidInputException("Du er ikke tilmeldt dette event."))
                .when(service).checkIn(eq(1L), eq(5L), any(LocalDateTime.class));

        checkIn().andExpect(status().isBadRequest());
    }

    @Test
    void checkIn_unknownEvent_returnsNotFound() throws Exception {
        doThrow(new NotFoundException("Eventet findes ikke."))
                .when(service).checkIn(eq(1L), eq(5L), any(LocalDateTime.class));

        checkIn().andExpect(status().isNotFound());
    }

    @Test
    void checkIn_alreadyCheckedIn_returnsConflict() throws Exception {
        doThrow(new ConflictException("Du er allerede tjekket ind."))
                .when(service).checkIn(eq(1L), eq(5L), any(LocalDateTime.class));

        checkIn().andExpect(status().isConflict());
    }
}
