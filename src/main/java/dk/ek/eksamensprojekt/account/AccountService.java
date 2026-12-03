package dk.ek.eksamensprojekt.account;

import dk.ek.eksamensprojekt.common.ConflictException;
import dk.ek.eksamensprojekt.common.InvalidInputException;
import dk.ek.eksamensprojekt.common.NotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
class AccountService implements AccountApi {

    private static final Set<Role> SELF_REGISTRABLE_ROLES = Set.of(Role.MEMBER, Role.PARENT);
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    AccountService(AccountRepository accountRepository, PasswordEncoder passwordEncoder) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public Long getAccountId(String email) {
        return accountRepository.findByEmail(Account.normalizeEmail(email))
                .orElseThrow(() -> new NotFoundException("Kontoen findes ikke"))
                .getId();
    }

    @Override
    @Transactional
    public Long register(String firstName, String lastName, String email, String password, Role role) {
        if (!SELF_REGISTRABLE_ROLES.contains(role)) {
            throw new InvalidInputException("Du kan kun oprette dig som medlem eller som forælder");
        }

        String normalizedEmail = Account.normalizeEmail(email);
        if (accountRepository.findByEmail(normalizedEmail).isPresent()) {
            throw new ConflictException("Emailen findes allerede");
        }

        Account saved = accountRepository.save(Account.create(firstName, lastName, normalizedEmail,
                passwordEncoder.encode(password), role));
        return saved.getId();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> getAccountIdsByRole(Role role) {
        return accountRepository.findByRole(role).stream()
                .map(Account::getId)
                .toList();
    }
}