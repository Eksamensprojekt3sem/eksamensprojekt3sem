package dk.ek.eksamensprojekt.registration;

import dk.ek.eksamensprojekt.account.AccountApi;
import dk.ek.eksamensprojekt.account.Role;
import dk.ek.eksamensprojekt.common.InvalidInputException;
import dk.ek.eksamensprojekt.member.MemberApi;
import dk.ek.eksamensprojekt.member.NewMember;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegistrationServiceTest {

    @Mock AccountApi accountApi;
    @Mock MemberApi memberApi;
    @InjectMocks RegistrationService registrationService;

    private static RegisterRequest.MemberDetails details() {
        return new RegisterRequest.MemberDetails(LocalDate.of(1980, 1, 1), "Testvej 1", "2500", "Valby", "0101800001");
    }

    @Test
    void register_member_createsAccountAndMember() {
        when(accountApi.register("Anna", "Andersen", "anna@example.com", "kodeord123", Role.MEMBER)).thenReturn(7L);

        registrationService.register(new RegisterRequest("Anna", "Andersen", "anna@example.com",
                "kodeord123", Role.MEMBER, details()));

        verify(memberApi).createMember(7L, new NewMember("Anna", "Andersen", LocalDate.of(1980, 1, 1),
                "Testvej 1", "2500", "Valby", "0101800001"));
    }

    @Test
    void register_parent_createsOnlyAccount() {
        when(accountApi.register("Peter", "Forælder", "peter@example.com", "kodeord123", Role.PARENT)).thenReturn(8L);

        registrationService.register(new RegisterRequest("Peter", "Forælder", "peter@example.com",
                "kodeord123", Role.PARENT, null));

        verify(accountApi).register("Peter", "Forælder", "peter@example.com", "kodeord123", Role.PARENT);
        verifyNoInteractions(memberApi);
    }

    @Test
    void register_memberWithoutMemberDetails_throwsInvalidInput() {
        RegisterRequest request = new RegisterRequest("Anna", "Andersen", "anna@example.com",
                "kodeord123", Role.MEMBER, null);

        assertThatThrownBy(() -> registrationService.register(request))
                .isInstanceOf(InvalidInputException.class);

        verifyNoInteractions(accountApi, memberApi);
    }

    @Test
    void register_parentWithMemberDetails_throwsInvalidInput() {
        RegisterRequest request = new RegisterRequest("Peter", "Forælder", "peter@example.com",
                "kodeord123", Role.PARENT, details());

        assertThatThrownBy(() -> registrationService.register(request))
                .isInstanceOf(InvalidInputException.class);

        verifyNoInteractions(accountApi, memberApi);
    }

    @Test
    void register_rejectedAccount_createsNoMember() {
        when(accountApi.register(any(), any(), any(), any(), any()))
                .thenThrow(new InvalidInputException("Rollen er ugyldig"));
        RegisterRequest request = new RegisterRequest("Anna", "Andersen", "anna@example.com",
                "kodeord123", Role.MEMBER, details());

        assertThatThrownBy(() -> registrationService.register(request))
                .isInstanceOf(InvalidInputException.class);

        verify(memberApi, never()).createMember(anyLong(), any());
    }
}
