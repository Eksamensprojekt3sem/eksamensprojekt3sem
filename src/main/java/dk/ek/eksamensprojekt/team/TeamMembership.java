package dk.ek.eksamensprojekt.team;

import dk.ek.eksamensprojekt.common.InvalidInputException;
import jakarta.persistence.*;

@Entity
@Table(name = "team_memberships",
        uniqueConstraints = @UniqueConstraint(columnNames = {"team_id", "member_id"}))
class TeamMembership {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long teamId;

    @Column(nullable = false)
    private Long memberId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TeamRole role;

    protected TeamMembership() {
        // required by JPA
    }

    private TeamMembership(Long teamId, Long memberId, TeamRole role) {
        this.teamId = teamId;
        this.memberId = memberId;
        this.role = role;
    }

    static TeamMembership create(Long teamId, Long memberId, TeamRole role) {
        if (teamId == null) {
            throw new InvalidInputException("Vælg et hold.");
        }

        if (memberId == null) {
            throw new InvalidInputException("Vælg et medlem.");
        }

        if (role == null) {
            throw new InvalidInputException("Vælg en rolle.");
        }

        return new TeamMembership(teamId, memberId, role);
    }

    Long getId() {
        return id;
    }

    Long getTeamId() {
        return teamId;
    }

    Long getMemberId() {
        return memberId;
    }

    TeamRole getRole() {
        return role;
    }
}
