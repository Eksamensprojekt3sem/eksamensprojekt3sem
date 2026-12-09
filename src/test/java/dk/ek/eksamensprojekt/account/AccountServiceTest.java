package dk.ek.eksamensprojekt.account;

import dk.ek.eksamensprojekt.common.ConflictException;
import dk.ek.eksamensprojekt.common.InvalidInputException;
import dk.ek.eksamensprojekt.common.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock AccountRepository accountRepository;
    @Mock PasswordEncoder passwordEncoder;
    @InjectMocks AccountService accountService;

    @Test
    void findTheAccountIdIgnoringCaseAndSpaces() {
        Account account = mock(Account.class);
        when(account.getId()).thenReturn(7L);
        when(accountRepository.findByEmail("instructor@example.dk")).thenReturn(Optional.of(account));

        Long id = accountService.getAccountId(" Instructor@example.Dk ");

        assertThat(id).isEqualTo(7L);
    }

    @Test
    void unknownEmailThrowsNotFoundException() {
        when(accountRepository.findByEmail("ukendt@example.dk")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.getAccountId("ukendt@example.dk"))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void register_saveAccountWithHashedPassword() {
        when(accountRepository.findByEmail("flemming@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("hemmelig123")).thenReturn("hashed");
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        accountService.register("Flemming", "Hansen", "flemming@example.com", "hemmelig123", Role.MEMBER);

        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);

        verify(accountRepository).save(captor.capture());
        assertThat(captor.getValue().getEmail()).isEqualTo("flemming@example.com");
        assertThat(captor.getValue().getPasswordHash()).isEqualTo("hashed");
    }

    @Test
    void register_returnsIdOfSavedAccount() {
        Account saved = mock(Account.class);
        when(saved.getId()).thenReturn(5L);
        when(passwordEncoder.encode("hemmelig123")).thenReturn("hashed");
        when(accountRepository.save(any(Account.class))).thenReturn(saved);

        Long id = accountService.register("Flemming", "Hansen", "flemming@example.com", "hemmelig123", Role.MEMBER);

        assertThat(id).isEqualTo(5L);
    }

    @Test
    void register_existingEmail_throwsConflict() {

        Account existingAccount = Account.create("Anna", "Andersen", "anna@example.com", "hashet-kodeord", Role.PARENT);
        when(accountRepository.findByEmail("anna@example.com")).thenReturn(Optional.of(existingAccount));

        assertThatThrownBy(() -> accountService.register("Anna", "Andersen", "anna@example.com", "kodeord123", Role.MEMBER))
                .isInstanceOf(ConflictException.class);

        verify(accountRepository, never()).save(any());
    }

    @Test
    void register_saveAccountwithTheRightRole() {
        when(passwordEncoder.encode("hemmelig123")).thenReturn("hashed");
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        accountService.register("Marcus", "Hansen", "marcus@example.com", "hemmelig123", Role.PARENT);
        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);

        verify(accountRepository).save(captor.capture());
        assertThat(captor.getValue().getPasswordHash()).isEqualTo("hashed");
        assertThat(captor.getValue().getRole()).isEqualTo(Role.PARENT);
    }

    @Test
    void register_invalidRoleAdmin_throwsInvalidInput() {

        assertThatThrownBy(() -> accountService.register("Marcus", "Hansen", "marcus@example.com", "Hemmelig123", Role.ADMIN))
                .isInstanceOf(InvalidInputException.class);

        verify(accountRepository, never()).save(any());
    }

    @Test
    void register_invalidRoleInstructor_throwsInvalidInput() {

        assertThatThrownBy(() -> accountService.register("Marcus", "Hansen", "marcus@example.com", "seacret123", Role.INSTRUCTOR))
                .isInstanceOf(InvalidInputException.class);

        verify(accountRepository, never()).save(any());
    }

    @Test
    void getAccountIdsByRole_returnsOnlyAccountsWithThatRole() {
        Account peter = mock(Account.class);
        Account mette = mock(Account.class);

        when(peter.getId()).thenReturn(1L);
        when(mette.getId()).thenReturn(2L);

        when(accountRepository.findByRole(Role.INSTRUCTOR)).thenReturn(List.of(peter, mette));

        List<Long> result = accountService.getAccountIdsByRole(Role.INSTRUCTOR);

        assertThat(result).containsExactly(1L, 2L);
    }

    @Test
    void getAccountIdsByRole_returnsEmptyListWhenNoAccountHasTheRole() {
        when(accountRepository.findByRole(Role.INSTRUCTOR)).thenReturn(List.of());

        List<Long> result = accountService.getAccountIdsByRole(Role.INSTRUCTOR);

        assertThat(result).isEmpty();
    }

    @Test
    void registerRejectsTabletRole() {
        assertThrows(InvalidInputException.class, () ->
                accountService.register("Test", "Tablet", "test-tablet@example.dk", "password123", Role.TABLET));
    }
}
