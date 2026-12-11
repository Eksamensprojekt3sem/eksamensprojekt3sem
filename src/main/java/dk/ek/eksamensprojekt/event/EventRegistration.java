package dk.ek.eksamensprojekt.event;

import dk.ek.eksamensprojekt.common.InvalidInputException;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "event_registration",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_event_registration_event_member",
                columnNames = {"event_id", "member_id"}
        )
)
class EventRegistration {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long eventId;

    @Column(nullable = false)
    private Long memberId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventRegistrationStatus status;

    @Column(nullable = false)
    private LocalDateTime registeredAt;

    protected EventRegistration() {
        // required by JPA
    }

    private EventRegistration(Long eventId, Long memberId) {
        this.eventId = eventId;
        this.memberId = memberId;
        this.status = EventRegistrationStatus.REGISTERED;
        this.registeredAt = LocalDateTime.now();
    }

    // Bruges ved første tilmelding
    static EventRegistration create(Long eventId, Long memberId) {
        if (eventId == null) {
            throw new InvalidInputException("Vælg et event.");
        }

        if (memberId == null) {
            throw new InvalidInputException("Vælg et medlem.");
        }

        return new EventRegistration(eventId, memberId);
    }

    // Bruges hvis man har afmeldt sig, men tilmelder sig igen
    void register() {
        if (status != EventRegistrationStatus.CANCELLED) {
            throw new InvalidInputException("Medlemmet er allerede tilmeldt.");
        }

        status = EventRegistrationStatus.REGISTERED;
        registeredAt = LocalDateTime.now();
    }

    // Bruges ved afmelding
    void cancel() {
        if (status != EventRegistrationStatus.REGISTERED) {
            throw new InvalidInputException("Medlemmet er allerede afmeldt.");
        }

        status = EventRegistrationStatus.CANCELLED;
    }

    Long getId() {
        return id;
    }

    Long getEventId() {
        return eventId;
    }

    Long getMemberId() {
        return memberId;
    }

    EventRegistrationStatus getStatus() {
        return status;
    }

    LocalDateTime getRegisteredAt() {
        return registeredAt;
    }
}
