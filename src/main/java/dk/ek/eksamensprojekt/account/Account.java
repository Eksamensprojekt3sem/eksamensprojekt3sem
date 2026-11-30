package dk.ek.eksamensprojekt.account;

import dk.ek.eksamensprojekt.common.InvalidInputException;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.Locale;

@Entity
@Table(name = "accounts")
class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(nullable = false)
    private LocalDate birthDate;

    @Column(nullable = false, unique = true)
    private String cpr;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    private String postalCode;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    protected Account() {
        // required by JPA
    }

    private Account(String firstName, String lastName, LocalDate birthDate,
                    String cpr, String address, String postalCode,
                    String city, String email, String passwordHash, Role role) {
        this.firstName = requireNotBlank(firstName, "En konto skal have et fornavn.");
        this.lastName = requireNotBlank(lastName, "En konto skal have et efternavn.");
        if (birthDate == null) {
            throw new InvalidInputException("En konto skal have en fødselsdags dato.");
        }
        this.birthDate = birthDate;
        this.cpr = requireNotBlank(cpr, "En konto skal have et cpr nummer.");
        this.address = requireNotBlank(address, "En konto skal have en adresse.");
        this.postalCode = requireNotBlank(postalCode, "En konto skal have et postnummer.");
        this.city = requireNotBlank(city, "En konto skal have en by.");
        this.email = normalizeEmail(email);
        this.passwordHash = requireNotBlank(passwordHash, "En konto skal have en adgangskode.");
        if (role == null) {
            throw new InvalidInputException("En konto skal have en rolle.");
        }
        this.role = role;
    }

    static Account create(String firstName, String lastName, LocalDate birthDate,
                          String cpr, String address, String postalCode,
                          String city, String email, String passwordHash, Role role) {
        return new Account(firstName, lastName, birthDate, cpr, address,
                postalCode, city, email, passwordHash, role);
    }

    static String normalizeEmail(String email) {
        return requireNotBlank(email, "En konto skal have en e-mail.")
                .trim()
                .toLowerCase(Locale.ROOT);
    }

    private static String requireNotBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new InvalidInputException(message);
        }
        return value;
    }

    Long getId() {
        return id;
    }

    String getEmail() {
        return email;
    }

    String getPasswordHash() {
        return passwordHash;
    }

    Role getRole() {
        return role;
    }
}