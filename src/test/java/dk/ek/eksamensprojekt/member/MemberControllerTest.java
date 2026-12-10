package dk.ek.eksamensprojekt.member;

import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;

@WebMvcTest(MemberController.class)
@WithMockUser(username = "parent@example.dk", roles = "Parent")
class MemberControllerTest {

    private static final String VALID_= """
    {
"""
}
