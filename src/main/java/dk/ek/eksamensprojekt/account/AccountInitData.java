package dk.ek.eksamensprojekt.account;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@Order(1)
class AccountInitData implements CommandLineRunner {

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminPassword;
    private final String instructorPassword;
    private final String memberParentPassword;

    AccountInitData(AccountRepository accountRepository,
                    PasswordEncoder passwordEncoder,
                    @Value("${SEED_ADMIN_PASSWORD}") String adminPassword,
                    @Value("${SEED_INSTRUCTOR_PASSWORD}") String instructorPassword,
                    @Value("${SEED_MEMBER_PASSWORD}") String memberParentPassword) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminPassword = adminPassword;
        this.instructorPassword = instructorPassword;
        this.memberParentPassword=memberParentPassword;
    }

    @Override
    public void run(String... args) {
        seed("Flemming", "Baggersen", LocalDate.of(1960, 6, 15), "1506600001", "Nørrebrogade 200, 3tv", "2200", "København", "admin@example.dk", adminPassword, Role.ADMIN);
        seed("Ida", "Instruktør", LocalDate.of(1985, 3, 12), "1203850002", "Testvej 1", "2500", "Valby", "instructor@example.dk", instructorPassword, Role.INSTRUCTOR);
        seed("Mads", "Medlem", LocalDate.of(2000, 5, 20), "2005000003", "Testvej 2", "2500", "Valby", "member1@example.dk", memberParentPassword, Role.MEMBER);
        seed("Mia", "Medlem", LocalDate.of(2001, 9, 1), "0109010004", "Testvej 3", "2500", "Valby", "member2@example.dk", memberParentPassword, Role.MEMBER);
        seed("Peter", "Forælder", LocalDate.of(1975, 11, 30), "3011750005", "Testvej 4", "2500", "Valby", "parent1@example.dk", memberParentPassword, Role.PARENT);
        seed("Pia", "Forælder", LocalDate.of(1978, 2, 14), "1402780006", "Testvej 5", "2500", "Valby", "parent2@example.dk", memberParentPassword, Role.PARENT);
    }

    private void seed(String firstName, String lastName, LocalDate birthDate,
                      String cpr, String address, String postalCode,
                      String city, String email, String rawPassword, Role role) {
        if (accountRepository.findByEmail(Account.normalizeEmail(email)).isPresent()) {
            return;
        }
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalStateException("Adgangskode til " + email + " mangler i .env");
        }
        accountRepository.save(Account.create(firstName, lastName, birthDate, cpr, address, postalCode,
                city, email, passwordEncoder.encode(rawPassword), role));
    }
}