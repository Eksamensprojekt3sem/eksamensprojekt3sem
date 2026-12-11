package dk.ek.eksamensprojekt.attendance;

import dk.ek.eksamensprojekt.common.InvalidInputException;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "attendance",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_attendance_event_member",
                columnNames = {"event_id", "member_id"}
        )
)
class Attendance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long eventId;

    @Column(nullable = false)
    private Long memberId;

    @Column(nullable = false)
    private LocalDateTime checkedInAt;

    protected Attendance() {
        // required by JPA
    }

    private Attendance(Long eventId, Long memberId, LocalDateTime checkedInAt) {
        this.eventId = eventId;
        this.memberId = memberId;
        this.checkedInAt = checkedInAt;
    }

    static Attendance create(Long eventId, Long memberId, LocalDateTime checkedInAt) {
        if (eventId == null) {
            throw new InvalidInputException("Vælg et event.");
        }

        if (memberId == null) {
            throw new InvalidInputException("Vælg et medlem.");
        }

        if (checkedInAt == null) {
            throw new InvalidInputException("Tidspunktet for indtjekning mangler.");
        }

        return new Attendance(eventId, memberId, checkedInAt);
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

    LocalDateTime getCheckedInAt() {
        return checkedInAt;
    }
}
