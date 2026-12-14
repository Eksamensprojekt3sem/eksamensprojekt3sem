package dk.ek.eksamensprojekt.member;

import dk.ek.eksamensprojekt.common.NotFoundException;
import dk.ek.eksamensprojekt.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MemberController.class)
@Import(SecurityConfig.class)
@WithMockUser(username = "parent@example.dk", roles = "PARENT")
class MemberControllerTest {

    private static final String VALID_BODY = """
                {"firstName": "Emma", "lastName": "Pedal", "birthDate": "2010-01-01", "address": "Testvej 1", 
                "postalCode": "2500", "city": "København"}
            """;

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    MemberService memberService;

    private ResultActions postChild(String body) throws Exception {
        return mockMvc.perform(post("/api/members/children").with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    @Test
    void postChild_validInput_returns201() throws Exception {
        when(memberService.createChild(any(), any()))
                .thenReturn(new MemberResponse(1L, "Emma", "Pedal", BeltGrade.KYU_10, 16, null));

        postChild(VALID_BODY)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName").value("Emma"));
    }

    @Test
    void postChild_blankFirstName_returns400() throws Exception {
        postChild(VALID_BODY.replace("\"Emma\"", "\"\""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void postChild_threeDigitPostalCode_returns400() throws Exception {
        postChild(VALID_BODY.replace("\"2500\"", "\"250\""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getChildren_returns200WithList() throws Exception {
        when(memberService.getChildren(any())).thenReturn(List.of(
                new MemberResponse(1L, "Emma", "Pedal", BeltGrade.KYU_10, 16, null),
                new MemberResponse(2L, "Oliver", "Pedal", BeltGrade.KYU_9, 12, null)));

        mockMvc.perform(get("/api/members/children"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getMember_ownChild_returnsMonthlyFee() throws Exception {
        when(memberService.getById(1L, "parent@example.dk", false))
                .thenReturn(new MemberResponse(1L, "Emma", "Pedal", BeltGrade.KYU_10, 12, 185));

        mockMvc.perform(get("/api/members/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.monthlyFee").value(185));
    }

    @Test
    @WithMockUser(username = "other@example.dk", roles = "PARENT")
    void getMember_otherParentsChild_returns404() throws Exception {
        when(memberService.getById(1L, "other@example.dk", false))
                .thenThrow(new NotFoundException("Medlemmet findes ikke"));

        mockMvc.perform(get("/api/members/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "MEMBER")
    void getChildren_asMember_returns403() throws Exception {
        mockMvc.perform(get("/api/members/children"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "INSTRUCTOR")
    void postChild_asInstructor_returns403() throws Exception {
        postChild(VALID_BODY)
                .andExpect(status().isForbidden());
    }

    @Test
    @WithAnonymousUser
    void getChildren_withoutLogin_returns401() throws Exception {
        mockMvc.perform(get("/api/members/children"))
                .andExpect(status().isUnauthorized());
    }
}