package dk.ek.eksamensprojekt.account;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Order(1)
class AccountInitData implements CommandLineRunner {

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminPassword;
    private final String instructorPassword;
    private final String memberParentPassword;
    private final String tabletPassword;

    AccountInitData(AccountRepository accountRepository,
                    PasswordEncoder passwordEncoder,
                    @Value("${SEED_ADMIN_PASSWORD}") String adminPassword,
                    @Value("${SEED_INSTRUCTOR_PASSWORD}") String instructorPassword,
                    @Value("${SEED_MEMBER_PASSWORD}") String memberParentPassword,
                    @Value("${SEED_TABLET_PASSWORD}") String tabletPassword) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminPassword = adminPassword;
        this.instructorPassword = instructorPassword;
        this.memberParentPassword = memberParentPassword;
        this.tabletPassword = tabletPassword;
    }

    @Override
    public void run(String... args) {
        seed("Flemming", "Baggesen", "admin@example.dk", adminPassword, Role.ADMIN);
        seed("Ida", "Instruktør", "instructor@example.dk", instructorPassword, Role.INSTRUCTOR);
        seed("Mads", "Medlem", "member1@example.dk", memberParentPassword, Role.MEMBER);
        seed("Mia", "Medlem", "member2@example.dk", memberParentPassword, Role.MEMBER);
        seed("Peter", "Forælder", "parent1@example.dk", memberParentPassword, Role.PARENT);
        seed("Pia", "Forælder", "parent2@example.dk", memberParentPassword, Role.PARENT);
        seed("Tablet", "Klubben", "tablet@example.dk", tabletPassword, Role.TABLET);
    }

    private void seed(String firstName, String lastName, String email,
                      String rawPassword, Role role) {
        if (accountRepository.findByEmail(Account.normalizeEmail(email)).isPresent()) {
            return;
        }
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalStateException("Adgangskode til " + email + " mangler i .env");
        }
        accountRepository.save(Account.create(firstName, lastName, email,
                passwordEncoder.encode(rawPassword), role));
    }
}