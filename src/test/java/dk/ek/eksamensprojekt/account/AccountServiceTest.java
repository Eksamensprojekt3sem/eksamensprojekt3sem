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

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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

        accountService.register(new RegisterRequest("Flemming", "Baggersen", LocalDate.of(1960, 6, 15), "1230000586", "Nørrebrogade 200, 3tv", "2200", "København", "flemming@example.com", "hemmelig123", Role.MEMBER));

        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);

        verify(accountRepository).save(captor.capture());
        assertThat(captor.getValue().getEmail()).isEqualTo("flemming@example.com");
        assertThat(captor.getValue().getPasswordHash()).isEqualTo("hashed");
    }

    @Test
    void register_existingEmail_throwsConflict() {

        Account existingAccount = Account.create("Anna", "Andersen", LocalDate.of(1980, 1, 1), "0101800001", "Testvej 1", "2500", "Valby", "anna@example.com", "hashet-kodeord", Role.PARENT);
        when(accountRepository.findByEmail("anna@example.com")).thenReturn(Optional.of(existingAccount));
        RegisterRequest request = new RegisterRequest("Anna", "Andersen", LocalDate.of(1980, 1, 1), "0101800002", "Testvej 1", "2500", "Valby", "anna@example.com", "kodeord123", Role.MEMBER);

        assertThatThrownBy(() -> accountService.register(request))
                .isInstanceOf(ConflictException.class);

        verify(accountRepository, never()).save(any());
    }

    @Test
    void register_existingCpr_throwsConflict() {

        Account existingAccount = Account.create("Anna", "Andersen", LocalDate.of(1980, 1, 1), "0101800001", "Testvej 1", "2500", "Valby", "anna@example.com", "hashet-kodeord", Role.PARENT);
        when(accountRepository.findByCpr("0101800001")).thenReturn(Optional.of(existingAccount));
        RegisterRequest request = new RegisterRequest("Anna", "Andersen", LocalDate.of(1980, 1, 1), "0101800001", "Testvej 1", "2500", "Valby", "anna2@example.com", "kodeord123", Role.MEMBER);

        assertThatThrownBy(() -> accountService.register(request))
                .isInstanceOf(ConflictException.class);

        verify(accountRepository, never()).save(any());
    }

    @Test
    void register_saveAccountwithTheRightRole() {

        when(passwordEncoder.encode("hemmelig123")).thenReturn("hashed");

        accountService.register(new RegisterRequest("Marcus", "Wahlgren", LocalDate.of(1990, 4, 10), "1004900003", "Testvej 2", "2500", "Valby", "marcus@example.com", "hemmelig123", Role.PARENT));
        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);

        verify(accountRepository).save(captor.capture());
        assertThat(captor.getValue().getPasswordHash()).isEqualTo("hashed");
        assertThat(captor.getValue().getRole()).isEqualTo(Role.PARENT);
    }

    @Test
    void register_invalidRoleAdmin_throwsInvalidInput() {

        RegisterRequest request = new RegisterRequest("Marcus", "Wahlgren", LocalDate.of(2004, 10, 20), "1290067985", "Vesterbrogade 200, 1tv", "1735", "København", "marcus@example.com", "Hemmelig123", Role.ADMIN);

        assertThatThrownBy(() -> accountService.register(request))
                .isInstanceOf(InvalidInputException.class);

        verify(accountRepository, never()).save(any());
    }

    @Test
    void register_invalidRoleInstructor_throwsInvalidInput() {

        RegisterRequest request = new RegisterRequest("Marcus", "Wahlgren", LocalDate.of(1990, 4, 10), "1004900004", "Testvej 2", "2500", "Valby", "marcus@example.com", "seacret123", Role.INSTRUCTOR);

        assertThatThrownBy(() -> accountService.register(request))
                .isInstanceOf(InvalidInputException.class);

        verify(accountRepository, never()).save(any());
    }
}