package dk.ek.eksamensprojekt.account;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class AccountRepositoryTest {

    @Autowired
    private AccountRepository accountRepository;

    @Test
    void findByRole_returnsOnlyAccountsWithThatRole() {
        Account mette = accountRepository.save(
                Account.create("Mette", "Hansen", "mette@example.com", "hash1", Role.INSTRUCTOR));
        accountRepository.save(
                Account.create("Sofie", "Nielsen", "sofie@example.com", "hash2", Role.MEMBER));
        accountRepository.save(
                Account.create("Jonas", "Larsen", "jonas@example.com", "hash3", Role.PARENT));

        List<Account> result = accountRepository.findByRole(Role.INSTRUCTOR);

        assertThat(result).extracting(Account::getId).containsExactly(mette.getId());
    }
}
