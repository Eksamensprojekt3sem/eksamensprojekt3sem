package dk.ek.eksamensprojekt.team;

import dk.ek.eksamensprojekt.common.InvalidInputException;
import jakarta.persistence.*;

@Entity
@Table(name = "teams")
class Team {

    static final int NAME_MAX_LENGTH = 100;
    static final int DESCRIPTION_MAX_LENGTH = 200;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = NAME_MAX_LENGTH)
    private String name;

    @Column(length = DESCRIPTION_MAX_LENGTH)
    private String description;

    protected Team() {
        // Required by JPA
    }

    private Team(String name, String description) {
        this.name = name;
        this.description = description;
    }

    static Team create(String name, String description) {
        if (name == null || name.isBlank()) {
            throw new InvalidInputException("Navn må ikke være tomt");
        }
        name = name.trim();

        if (name.length() > NAME_MAX_LENGTH) {
            throw new InvalidInputException("Navnet må højst være " + NAME_MAX_LENGTH + " tegn");
        }

        if (description != null) {
            description = description.trim();
            if (description.isEmpty()) {
                description = null;
            }

            if (description != null && description.length() > DESCRIPTION_MAX_LENGTH) {
                throw new InvalidInputException("Beskrivelsen må højst være " + DESCRIPTION_MAX_LENGTH + " tegn");
            }
        }
        return new Team(name, description);
    }

    Long getId() {
        return id;
    }

    String getName() {
        return name;
    }

    String getDescription() {
        return description;
    }
}