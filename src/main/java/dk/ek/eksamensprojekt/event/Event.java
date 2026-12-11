package dk.ek.eksamensprojekt.event;

import dk.ek.eksamensprojekt.common.InvalidInputException;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "events")
class Event {

    static final int TITLE_MAX_LENGTH = 100;
    static final int DESCRIPTION_MAX_LENGTH = 1000;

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

    @Column(length = DESCRIPTION_MAX_LENGTH)
    private String description;

    private LocalDateTime registrationDeadline;

    protected Event() {
        // required by JPA
    }

    private Event(EventType type, Long teamId, String title,
                  LocalDateTime startsAt, LocalDateTime endsAt,
                  RegistrationMode registrationMode, String description,
                  LocalDateTime registrationDeadline) {
        this.type = type;
        this.teamId = teamId;
        this.title = title;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.registrationMode = registrationMode;
        this.description = description;
        this.registrationDeadline = registrationDeadline;
    }

    static Event create(EventType type, Long teamId, String title,
                        LocalDateTime startsAt, LocalDateTime endsAt,
                        RegistrationMode registrationMode, String description,
                        LocalDateTime registrationDeadline) {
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

        if (description != null && description.length() > DESCRIPTION_MAX_LENGTH) {
            throw new InvalidInputException(
                    "Beskrivelsen må højst være " + DESCRIPTION_MAX_LENGTH + " tegn.");
        }

        if (description != null && description.isBlank()) {
            description = null;
        }

        if (registrationDeadline != null && registrationDeadline.isAfter(startsAt)) {
            throw new InvalidInputException(
                    "Tilmeldingsfristen må ikke være efter starttidspunktet.");
        }

        return new Event(type, teamId, title, startsAt, endsAt,
                registrationMode, description, registrationDeadline);
    }

    boolean isOpenForRegistration(LocalDateTime now) {
        return now.isBefore(startsAt)
                && (registrationDeadline == null || !now.isAfter(registrationDeadline));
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

    String getDescription() {
        return description;
    }

    LocalDateTime getRegistrationDeadline() {
        return registrationDeadline;
    }
}
