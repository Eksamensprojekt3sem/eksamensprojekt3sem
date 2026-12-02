package dk.ek.eksamensprojekt.member;

import dk.ek.eksamensprojekt.common.InvalidInputException;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.Period;

@Entity
@Table(name = "members")
class Member {

    static final int NAME_MAX_LENGTH = 100;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long accountId;

    @Column(nullable = false, length = NAME_MAX_LENGTH)
    private String firstName;

    @Column(nullable = false, length = NAME_MAX_LENGTH)
    private String lastName;

    @Column(nullable = false)
    private LocalDate birthDate;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    private String postalCode;

    @Column(nullable = false)
    private String city;

    // Kun til kommunalt tilskud, derfor valgfri. Gemmes uden bindestreg.
    @Column
    private String cpr;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BeltGrade beltGrade;

    protected Member() {
    }

    private Member(Long accountId,
                   String firstName,
                   String lastName,
                   LocalDate birthDate,
                   String address,
                   String postalCode,
                   String city,
                   String cpr,
                   BeltGrade beltGrade) {
        this.accountId = accountId;
        this.firstName = firstName;
        this.lastName = lastName;
        if (birthDate == null) {
            throw new InvalidInputException("Et medlem skal have en fødselsdato.");
        }
        if (birthDate.isAfter(LocalDate.now())) {
            throw new InvalidInputException("Fødselsdatoen kan ikke ligge i fremtiden.");
        }
        this.birthDate = birthDate;
        this.address = requireNotBlank(address, "Et medlem skal have en adresse.");
        this.postalCode = requirePostalCode(postalCode);
        this.city = requireNotBlank(city, "Et medlem skal have en by.");
        this.cpr = normalizeCpr(cpr);
        this.beltGrade = beltGrade;
    }

    static Member create(Long accountId,
                         String firstName,
                         String lastName,
                         LocalDate birthDate,
                         String address,
                         String postalCode,
                         String city,
                         String cpr,
                         BeltGrade beltGrade) {
        return new Member(accountId, firstName, lastName, birthDate,
                address, postalCode, city, cpr, beltGrade);
    }

    private static String requireNotBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new InvalidInputException(message);
        }
        return value.trim();
    }

    private static String requirePostalCode(String postalCode) {
        String value = requireNotBlank(postalCode, "Et medlem skal have et postnummer.");
        if (!value.matches("\\d{4}")) {
            throw new InvalidInputException("Postnummer skal være 4 cifre.");
        }
        return value;
    }

    // CPR er valgfrit. Bindestreg og mellemrum fjernes, og der skal være 10 cifre.
    private static String normalizeCpr(String cpr) {
        if (cpr == null || cpr.isBlank()) {
            return null;
        }
        String digits = cpr.replaceAll("[\\s-]", "");
        if (!digits.matches("\\d{10}")) {
            throw new InvalidInputException("CPR-nummer skal bestå af 10 cifre.");
        }
        return digits;
    }

    void updateBeltGrade(BeltGrade beltGrade) {
        if (beltGrade == null) {
            throw new InvalidInputException("Vælg en bæltegrad.");
        }
        this.beltGrade = beltGrade;
    }

    Long getId() {
        return id;
    }

    Long getAccountId() {
        return accountId;
    }

    String getFirstName() {
        return firstName;
    }

    String getLastName() {
        return lastName;
    }

    LocalDate getBirthDate() {
        return birthDate;
    }

    int ageOn(LocalDate today) {
        return Period.between(birthDate, today).getYears();
    }

    String getAddress() {
        return address;
    }

    String getPostalCode() {
        return postalCode;
    }

    String getCity() {
        return city;
    }

    String getCpr() {
        return cpr;
    }

    BeltGrade getBeltGrade() {
        return beltGrade;
    }
}
