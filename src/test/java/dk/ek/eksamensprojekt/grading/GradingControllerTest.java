package dk.ek.eksamensprojekt.grading;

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

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@WebMvcTest(GradingController.class)
@Import(SecurityConfig.class)
class GradingControllerTest {

    private static final String VALID_BODY = """
        {"grade": "KYU_3", "gradedOn": "2026-12-03", "result": "PASSED_KALI", "comment": "Bestået"}
        """;

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    GradingService gradingService;

    @Test
    @WithMockUser(username = "instructor@example.dk", roles = "INSTRUCTOR")
    void instructorCanGetGradings() throws Exception {
        // Arrange
        GradingResponse grading = new GradingResponse(
                1L,
                BeltGrade.KYU_3,
                LocalDate.of(2026, 8, 20),
                GradingResult.PASSED_KALI,
                "Flot udvikling."
        );

        when(gradingService.getByMember(
                1L, "instructor@example.dk", true))
                .thenReturn(List.of(grading));

        // Act & Assert
        mockMvc.perform(get("/api/members/1/gradings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].grade").value("KYU_3"))
                .andExpect(jsonPath("$[0].gradedOn").value("2026-08-20"))
                .andExpect(jsonPath("$[0].result").value("PASSED_KALI"))
                .andExpect(jsonPath("$[0].comment").value("Flot udvikling."));

        verify(gradingService).getByMember(
                1L, "instructor@example.dk", true);
    }

    @Test
    @WithMockUser(username = "admin@example.dk", roles = "ADMIN")
    void adminCanGetGradings() throws Exception {
        // Arrange
        when(gradingService.getByMember(
                1L, "admin@example.dk", true))
                .thenReturn(List.of());

        // Act & Assert
        mockMvc.perform(get("/api/members/1/gradings"))
                .andExpect(status().isOk());

        verify(gradingService).getByMember(
                1L, "admin@example.dk", true);
    }

    @Test
    @WithMockUser(username = "member@example.dk", roles = "MEMBER")
    void memberCanGetGradings() throws Exception {
        // Arrange
        when(gradingService.getByMember(
                1L, "member@example.dk", false))
                .thenReturn(List.of());

        // Act & Assert
        mockMvc.perform(get("/api/members/1/gradings"))
                .andExpect(status().isOk());

        verify(gradingService).getByMember(
                1L, "member@example.dk", false);
    }

    @Test
    @WithMockUser(username = "parent@example.dk", roles = "PARENT")
    void parentCanGetGradings() throws Exception {
        // Arrange
        when(gradingService.getByMember(
                1L, "parent@example.dk", false))
                .thenReturn(List.of());

        // Act & Assert
        mockMvc.perform(get("/api/members/1/gradings"))
                .andExpect(status().isOk());

        verify(gradingService).getByMember(
                1L, "parent@example.dk", false);
    }

    @Test
    @WithMockUser(username = "member@example.dk", roles = "MEMBER")
    void returnsNotFoundWhenServiceThrowsException() throws Exception {
        // Arrange
        when(gradingService.getByMember(
                99L, "member@example.dk", false))
                .thenThrow(new NotFoundException(
                        "Medlemmet findes ikke"));

        // Act & Assert
        mockMvc.perform(get("/api/members/99/gradings"))
                .andExpect(status().isNotFound());

        verify(gradingService).getByMember(
                99L, "member@example.dk", false);
    }

    @Test
    void returnsUnauthorizedWithoutLogin() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/members/1/gradings"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(gradingService);
    }

    @Test
    @WithMockUser(roles = "INSTRUCTOR")
    void postAsInstructorReturns201() throws Exception {
        when(gradingService.create(eq(1L), any())).thenReturn(new GradingResponse(1L, BeltGrade.KYU_3, LocalDate.of(2026, 12, 3), GradingResult.PASSED_KALI, "Bestået"));

        mockMvc.perform(post("/api/members/1/gradings").with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.grade").value("KYU_3"));



    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void postAsAdminReturns201() throws Exception {
        when(gradingService.create(eq(1L), any())).thenReturn(new GradingResponse(1L, BeltGrade.KYU_3, LocalDate.of(2026, 12, 3), GradingResult.PASSED_KALI, "Bestået"));

        mockMvc.perform(post("/api/members/1/gradings").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.grade").value("KYU_3"));



    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void postMissingGradeReturns400() throws Exception {
        mockMvc.perform(post("/api/members/1/gradings").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"gradedOn\": \"2026-12-03\", \"result\": \"PASSED_KALI\", \"comment\": \"Bestået\"}"))
                .andExpect(status().isBadRequest());



    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void postMissingGradedOnReturns400() throws Exception {
        mockMvc.perform(post("/api/members/1/gradings").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"grade\": \"KYU_3\", \"result\": \"PASSED_KALI\", \"comment\": \"Bestået\"}"))
                .andExpect(status().isBadRequest());



    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void postMissingResultReturns400() throws Exception {
        mockMvc.perform(post("/api/members/1/gradings").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"grade\": \"KYU_3\", \"gradedOn\": \"2026-12-03\", \"comment\": \"Bestået\"}"))
                .andExpect(status().isBadRequest());



    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void postTooLongCommentReturns400() throws Exception {
        String longComment = "a".repeat(Grading.COMMENT_MAX_LENGTH + 1);
        mockMvc.perform(post("/api/members/1/gradings").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"grade\": \"KYU_3\", \"gradedOn\": \"2026-12-03\", \"result\": \"PASSED_KALI\", \"comment\": \"" + longComment + "\"}"))
                .andExpect(status().isBadRequest());



    }

    @Test
    @WithMockUser(roles = "INSTRUCTOR")
    void postUnknownMemberReturns404() throws Exception {
        when(gradingService.create(eq(99L), any())).thenThrow(new NotFoundException("Medlemmet findes ikke"));

        mockMvc.perform(post("/api/members/99/gradings").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isNotFound());



    }

    @Test
    @WithMockUser(roles = "MEMBER")
    void postAsMemberReturns403() throws Exception {
        mockMvc.perform(post("/api/members/1/gradings").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "PARENT")
    void postAsParentReturns403() throws Exception {
        mockMvc.perform(post("/api/members/1/gradings").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isForbidden());
    }

    @Test
    void postWithoutLoginReturns401() throws Exception {
        mockMvc.perform(post("/api/members/1/gradings").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isUnauthorized());



    }
}