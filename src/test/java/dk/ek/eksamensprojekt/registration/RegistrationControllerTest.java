package dk.ek.eksamensprojekt.registration;

import dk.ek.eksamensprojekt.common.ConflictException;
import dk.ek.eksamensprojekt.common.InvalidInputException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RegistrationController.class)
@WithMockUser
class RegistrationControllerTest {

    private static final String MEMBER_BODY = """
            {"firstName": "Anna", "lastName": "Andersen",
             "email": "anna@example.com", "password": "kodeord123", "role": "MEMBER",
             "member": {"birthDate": "1980-01-01", "address": "Testvej 1",
                        "postalCode": "2500", "city": "Valby", "cpr": "010180-0001"}}
            """;

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    RegistrationService registrationService;

    private org.springframework.test.web.servlet.ResultActions register(String body) throws Exception {
        return mockMvc.perform(post("/api/register").with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    @Test
    void register_newMember_succesCreated() throws Exception {
        register(MEMBER_BODY).andExpect(status().isCreated());
    }

    @Test
    void register_newMemberWithoutCpr_succesCreated() throws Exception {
        register(MEMBER_BODY.replace(", \"cpr\": \"010180-0001\"", "")).andExpect(status().isCreated());
    }

    @Test
    void register_newParentWithoutMember_succesCreated() throws Exception {
        register("""
                {"firstName": "Peter", "lastName": "Forælder",
                 "email": "peter@example.com", "password": "kodeord123", "role": "PARENT"}
                """).andExpect(status().isCreated());
    }

    @Test
    void register_invalidEmail_returnsBadRequest() throws Exception {
        register(MEMBER_BODY.replace("anna@example.com", "ANNABANNANA")).andExpect(status().isBadRequest());
    }

    @Test
    void register_blankFirstName_returnsBadRequest() throws Exception {
        register(MEMBER_BODY.replace("\"Anna\"", "\" \"")).andExpect(status().isBadRequest());
    }

    @Test
    void register_shortPassword_returnsBadRequest() throws Exception {
        register(MEMBER_BODY.replace("kodeord123", "kode")).andExpect(status().isBadRequest());
    }

    @Test
    void register_futureBirthDate_returnsBadRequest() throws Exception {
        register(MEMBER_BODY.replace("1980-01-01", "2999-01-01")).andExpect(status().isBadRequest());
    }

    @Test
    void register_invalidPostalCode_returnsBadRequest() throws Exception {
        register(MEMBER_BODY.replace("\"2500\"", "\"25\"")).andExpect(status().isBadRequest());
    }

    @Test
    void register_invalidCpr_returnsBadRequest() throws Exception {
        register(MEMBER_BODY.replace("010180-0001", "01018000013232")).andExpect(status().isBadRequest());
    }

    @Test
    void register_existingEmail_returnsConflict() throws Exception {
        doThrow(new ConflictException("Emailen findes allerede")).when(registrationService).register(any());
        register(MEMBER_BODY).andExpect(status().isConflict());
    }

    @Test
    void register_invalidRole_returnsBadRequest() throws Exception {
        doThrow(new InvalidInputException("Rollen er ugyldig")).when(registrationService).register(any());
        register(MEMBER_BODY.replace("\"MEMBER\"", "\"ADMIN\"")).andExpect(status().isBadRequest());
    }

    @Test
    void register_missingCsrf_returnsForbidden() throws Exception {
        mockMvc.perform(post("/api/register").contentType(MediaType.APPLICATION_JSON).content(MEMBER_BODY))
                .andExpect(status().isForbidden());
    }
}
