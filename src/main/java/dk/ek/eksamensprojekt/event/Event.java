package dk.ek.eksamensprojekt.event;

import dk.ek.eksamensprojekt.common.InvalidInputException;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "events")
class Event {

    static final int TITLE_MAX_LENGTH = 100;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventType type;

    private Long teamId;

    @Column(nullable = false, length = TITLE_MAX_LENGTH)
    private String title;

    @Column(nullable = false)
    private LocalDateTime startsAt;

    private LocalDateTime endsAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RegistrationMode registrationMode;

    protected Event() {
        // required by JPA
    }

    private Event(EventType type, Long teamId, String title, LocalDateTime startsAt, LocalDateTime endsAt, RegistrationMode registrationMode) {
        this.type = type;
        this.teamId = teamId;
        this.title = title;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.registrationMode = registrationMode;
    }

    static Event create(EventType type, Long teamId, String title, LocalDateTime startsAt, LocalDateTime endsAt, RegistrationMode registrationMode) {
        if (type == null) {
            throw new InvalidInputException("Vælg en type.");
        }

        if (title == null || title.isBlank()) {
            throw new InvalidInputException("Titlen må ikke være tom.");
        }

        if (title.length() > TITLE_MAX_LENGTH) {
            throw new InvalidInputException("Titlen må højst være " + TITLE_MAX_LENGTH + " tegn.");
        }

        if (startsAt == null) {
            throw new InvalidInputException("Vælg et starttidspunkt.");
        }

        if (endsAt != null && !endsAt.isAfter(startsAt)) {
            throw new InvalidInputException("Sluttidspunktet skal være efter starttidspunktet.");
        }

        if (registrationMode == null) {
            throw new InvalidInputException("Vælg en tilmeldingsform.");
        }

        return new Event(type, teamId, title, startsAt, endsAt, registrationMode);
    }

    Long getId() {
        return id;
    }

    EventType getType() {
        return type;
    }

    Long getTeamId() {
        return teamId;
    }

    String getTitle() {
        return title;
    }

    LocalDateTime getStartsAt() {
        return startsAt;
    }

    LocalDateTime getEndsAt() {
        return endsAt;
    }

    RegistrationMode getRegistrationMode() {
        return registrationMode;
    }
}
